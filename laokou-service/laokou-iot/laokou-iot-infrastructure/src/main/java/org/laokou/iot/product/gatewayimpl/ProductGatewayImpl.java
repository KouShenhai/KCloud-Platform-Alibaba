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

package org.laokou.iot.product.gatewayimpl;

import lombok.RequiredArgsConstructor;
import org.laokou.iot.product.convertor.ProductConvertor;
import org.laokou.iot.product.gateway.ProductGateway;
import org.laokou.iot.product.gatewayimpl.database.ProductMapper;
import org.laokou.iot.product.gatewayimpl.database.dataobject.ProductDO;
import org.laokou.iot.product.model.ProductA;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 *
 * 产品网关实现.
 *
 * @author laokou
 */
@Component
@RequiredArgsConstructor
public class ProductGatewayImpl implements ProductGateway {

	private final ProductMapper productMapper;

	@Override
	public void createProduct(ProductA productA) {
		productMapper.insert(ProductConvertor.toDataObject(productA));
	}

	@Override
	public void updateProduct(ProductA productA) {
		ProductDO productDO = ProductConvertor.toDataObject(productA);
		productDO.setVersion(productMapper.selectVersion(productA.getId()));
		productMapper.updateById(productDO);
	}

	@Override
	public void deleteProduct(Long[] ids) {
		productMapper.deleteByIds(Arrays.asList(ids));
	}

}
