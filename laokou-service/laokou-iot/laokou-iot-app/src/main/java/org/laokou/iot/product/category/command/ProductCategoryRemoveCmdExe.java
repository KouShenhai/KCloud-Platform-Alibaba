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

package org.laokou.iot.product.category.command;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.laokou.common.domain.annotation.CommandLog;
import org.laokou.common.mybatisplus.util.TransactionalUtils;
import org.laokou.common.tenant.constant.DSConstants;
import org.laokou.iot.product.category.ability.ProductCategoryDomainService;
import org.laokou.iot.product.category.dto.ProductCategoryRemoveCmd;
import org.springframework.stereotype.Component;

/**
 *
 * 删除产品类别命令执行器.
 *
 * @author laokou
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductCategoryRemoveCmdExe {

	private final ProductCategoryDomainService productCategoryDomainService;

	private final TransactionalUtils transactionalUtils;

	@CommandLog
	public void executeVoid(ProductCategoryRemoveCmd cmd) {
		transactionalUtils.executeInTransaction(DSConstants.IOT,
				() -> productCategoryDomainService.deleteProductCategory(cmd.getIds()), "删除产品类别");
	}

}
