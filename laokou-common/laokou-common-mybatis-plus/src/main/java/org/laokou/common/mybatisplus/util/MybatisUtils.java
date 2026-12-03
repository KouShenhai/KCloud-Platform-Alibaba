/*
 * Copyright (c) 2022-2026 KCloud-Platform-IoT Author or Authors. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package org.laokou.common.mybatisplus.util;

import com.google.common.collect.Lists;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.ExecutorType;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.laokou.common.core.util.CollectionExtUtils;
import org.laokou.common.i18n.common.exception.BizException;
import org.laokou.common.mybatisplus.mapper.CrudMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;

/**
 * @author laokou
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MybatisUtils {

	private static final int DEFAULT_FLUSH_SIZE = 5000;

	private final SqlSessionFactory sqlSessionFactory;

	/**
	 * 批量写入结果，便于调用方对失败分片做重试或告警.
	 */
	public record BatchResult<DO>(int successCount, List<List<DO>> failedShards) {
		public boolean hasFailures() {
			return !failedShards.isEmpty();
		}
	}

	/**
	 * 大数据量并发分片批量写入（分片级事务 + 并发限流）.
	 * @param dataList 数据集合（建议上游按批传入，如每次 5~10 万条，避免内存撑爆）
	 * @param partitionSize 每个事务提交的条数（建议 2000~5000）
	 * @param maxConcurrency 最大并发数（建议 4~8，严禁超过连接池上限）
	 * @param clazz Mapper 类型
	 * @param consumer 执行函数（建议底层 SQL 具备幂等性）
	 * @param virtualTaskExecutor 虚拟线程执行器
	 */
	public <DO, MAPPER extends CrudMapper<?, ?, DO>> BatchResult<DO> batch(List<DO> dataList, int partitionSize,
			int maxConcurrency, Class<MAPPER> clazz, BiConsumer<MAPPER, DO> consumer,
			ExecutorService virtualTaskExecutor) {

		if (CollectionExtUtils.isEmpty(dataList)) {
			return new BatchResult<>(0, Collections.emptyList());
		}
		if (partitionSize <= 0 || maxConcurrency <= 0) {
			throw new IllegalArgumentException("partitionSize 和 maxConcurrency 必须大于 0");
		}

		List<List<DO>> partitions = Lists.partition(dataList, partitionSize);
		Semaphore semaphore = new Semaphore(maxConcurrency);
		AtomicInteger successCount = new AtomicInteger(0);
		List<List<DO>> failedShards = Collections.synchronizedList(new ArrayList<>());

		// 如果项目用了 DynamicDataSource / 多租户 ThreadLocal，在此处先获取主线程上下文
		// String dsKey = DynamicDataSourceContextHolder.peek();

		List<Callable<Void>> tasks = partitions.stream().map(shard -> (Callable<Void>) () -> {
			semaphore.acquire();
			try {
				// 恢复子线程上下文：DynamicDataSourceContextHolder.push(dsKey);
				executeShard(shard, clazz, consumer);
				successCount.addAndGet(shard.size());
			}
			catch (Throwable ex) {
				log.error("分片批量写入失败，分片大小：{}，错误信息：{}", shard.size(), ex.getMessage(), ex);
				failedShards.add(shard);
			}
			finally {
				// 清理子线程上下文：DynamicDataSourceContextHolder.poll();
				semaphore.release();
			}
			return null;
		}).toList();

		try {
			virtualTaskExecutor.invokeAll(tasks);
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			log.error("批量写入任务被中断：{}", ex.getMessage(), ex);
			throw new BizException("B_DS_ExecuteFailed", "批量写入任务被中断", ex);
		}

		return new BatchResult<>(successCount.get(), failedShards);
	}

	private <DO, MAPPER extends CrudMapper<?, ?, DO>> void executeShard(List<DO> shard, Class<MAPPER> clazz,
			BiConsumer<MAPPER, DO> consumer) {
		try (SqlSession sqlSession = sqlSessionFactory.openSession(ExecutorType.BATCH, false)) {
			try {
				MAPPER mapper = sqlSession.getMapper(clazz);
				int size = shard.size();
				for (int i = 0; i < size; i++) {
					consumer.accept(mapper, shard.get(i));
					// 分批刷盘并清缓存，避免 OOM 与单次 packet 过大
					if ((i + 1) % DEFAULT_FLUSH_SIZE == 0 || i == size - 1) {
						sqlSession.flushStatements();
						sqlSession.clearCache();
					}
				}
				sqlSession.commit();
			}
			catch (Throwable ex) {
				try {
					sqlSession.rollback();
				}
				catch (Throwable rollbackEx) {
					ex.addSuppressed(rollbackEx);
				}
				throw ex;
			}
		}
	}

}
