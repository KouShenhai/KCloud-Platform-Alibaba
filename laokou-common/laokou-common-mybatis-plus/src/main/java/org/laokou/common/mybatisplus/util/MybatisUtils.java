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

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;

/**
 * @author why
 * @author laokou
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class MybatisUtils {

	private final SqlSessionFactory sqlSessionFactory;

	/**
	 * 批量新增.
	 * @param dataList 集合
	 * @param partitionSize 分组大小
	 * @param clazz 类型
	 * @param <DO> 泛型
	 * @param <MAPPER> mapper泛型
	 * @param consumer 函数
	 * @param timeout 超时时间
	 */
	public <DO, MAPPER extends CrudMapper<?, ?, DO>> void batch(List<DO> dataList, int partitionSize, int timeout,
			Class<MAPPER> clazz, BiConsumer<MAPPER, DO> consumer, ExecutorService virtualTaskExecutor) {
		if (CollectionExtUtils.isNotEmpty(dataList)) {
			try {
				// 数据分组
				List<List<DO>> partition = Lists.partition(dataList, partitionSize);
				AtomicBoolean rollback = new AtomicBoolean(false);
				CyclicBarrier cyclicBarrier = new CyclicBarrier(partition.size());
				// 虚拟线程
				List<Callable<Boolean>> futures = partition.stream().map(item -> (Callable<Boolean>) () -> {
					handleBatch(timeout, item, clazz, consumer, rollback, cyclicBarrier);
					return true;
				}).toList();
				// 执行任务
				virtualTaskExecutor.invokeAll(futures);
				if (rollback.get()) {
					throw new BizException("B_DS_TransactionRolledBack", "事务已回滚");
				}
			}
			catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
				log.error("SQL执行失败，错误信息：{}", ex.getMessage(), ex);
				throw new BizException("B_DS_ExecuteFailed", ex.getMessage(), ex);
			}
		}
	}

	private <DO, MAPPER extends CrudMapper<?, ?, DO>> void handleBatch(int timeout, List<DO> item, Class<MAPPER> clazz,
			BiConsumer<MAPPER, DO> consumer, AtomicBoolean rollback, CyclicBarrier cyclicBarrier) {
		SqlSession sqlSession = sqlSessionFactory.openSession(ExecutorType.BATCH, false);
		MAPPER mapper = sqlSession.getMapper(clazz);
		try {
			for (DO d : item) {
				// sqlSession.insert()
				consumer.accept(mapper, d);
			}
			// 刷入批处理
			sqlSession.flushStatements();
			// 清理缓存防止 OOM
			sqlSession.clearCache();
			// 阻塞线程
			cyclicBarrier.await(timeout, TimeUnit.SECONDS);
			// 提交事务
			sqlSession.commit();
		}
		catch (Exception e) {
			handleException(rollback, e, cyclicBarrier);
		}
		finally {
			if (rollback.get()) {
				sqlSession.rollback();
			}
			sqlSession.close();
		}
	}

	private void handleException(AtomicBoolean rollback, Exception ex, CyclicBarrier cyclicBarrier) {
		// 回滚标识
		rollback.set(true);
		log.error("批量插入数据异常，已设置回滚标识，错误信息：{}", ex.getMessage(), ex);
		cyclicBarrier.reset();
	}

}
