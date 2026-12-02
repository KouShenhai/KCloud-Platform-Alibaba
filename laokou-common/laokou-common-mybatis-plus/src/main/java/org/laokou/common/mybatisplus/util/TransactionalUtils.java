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

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.laokou.common.i18n.common.exception.BizException;
import org.laokou.common.i18n.common.exception.GlobalException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.function.Consumer;

/**
 * @author laokou
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionalUtils {

	private final TransactionTemplate transactionTemplate;

	// @formatter:off
	public void executeInTransaction(DatabaseExecutorVoid executor, String name) {
		transactionTemplate.executeWithoutResult(action(executor, name));
	}

	public void executeInTransaction(String dsName, DatabaseExecutorVoid executor, String name) {
		try{
			DynamicDataSourceContextHolder.push(dsName);
			transactionTemplate.executeWithoutResult(action(executor, name));
		} finally {
			DynamicDataSourceContextHolder.clear();
		}
	}

	private Consumer<TransactionStatus> action(DatabaseExecutorVoid executor, String name) {
		return status -> {
			try {
				executor.execute();
			} catch (GlobalException gex) {
				status.setRollbackOnly();
				throw gex;
			}
			catch (Exception ex) {
				status.setRollbackOnly();
				log.error("{}失败，错误信息：{}", name, ex.getMessage(), ex);
				throw new BizException("B_DS_OperateFailed", ex.getMessage(), ex);
			}
		};
	}

	@FunctionalInterface
	public interface DatabaseExecutorVoid {

		void execute() throws Exception;

	}
    // @formatter:on

}
