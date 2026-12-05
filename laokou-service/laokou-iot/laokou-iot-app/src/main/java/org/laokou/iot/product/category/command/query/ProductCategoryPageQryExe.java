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

package org.laokou.iot.product.category.command.query;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import lombok.RequiredArgsConstructor;
import org.laokou.common.i18n.dto.Page;
import org.laokou.common.i18n.dto.Result;
import org.laokou.common.tenant.constant.DSConstants;
import org.laokou.iot.product.category.convertor.ProductCategoryConvertor;
import org.laokou.iot.product.category.dto.ProductCategoryPageQry;
import org.laokou.iot.product.category.dto.clientobject.ProductCategoryCO;
import org.laokou.iot.product.category.gatewayimpl.database.ProductCategoryMapper;
import org.laokou.iot.product.category.gatewayimpl.database.dataobject.ProductCategoryDO;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 分页查询产品类别请求执行器.
 *
 * @author laokou
 */
@Component
@RequiredArgsConstructor
public class ProductCategoryPageQryExe {

	private final ProductCategoryMapper productCategoryMapper;

	public Result<Page<ProductCategoryCO>> execute(ProductCategoryPageQry qry) {
		try {
			DynamicDataSourceContextHolder.push(DSConstants.IOT);
			List<ProductCategoryDO> list = productCategoryMapper.selectObjectPage(qry);
			long total = productCategoryMapper.selectObjectCount(qry);
			return Result.ok(Page.create(ProductCategoryConvertor.toClientObjects(list), total));
		}
		finally {
			DynamicDataSourceContextHolder.poll();
		}
	}

}
