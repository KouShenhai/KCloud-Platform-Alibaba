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

package org.laokou.iot.product.service.validator;

import lombok.RequiredArgsConstructor;
import org.laokou.common.i18n.util.ParamValidator;
import org.laokou.iot.product.category.gatewayimpl.database.ProductCategoryMapper;
import org.laokou.iot.product.gatewayimpl.database.ProductMapper;
import org.laokou.iot.product.model.ProductA;
import org.laokou.iot.product.model.validator.ProductParamValidator;
import org.springframework.stereotype.Component;

/**
 * @author laokou
 */
@Component("modifyProductParamValidator")
@RequiredArgsConstructor
public class ModifyProductParamValidator implements ProductParamValidator {

	private final ProductMapper productMapper;

	private final ProductCategoryMapper productCategoryMapper;

	@Override
	public void validateProduct(ProductA productA) {
		ParamValidator.validate(productA.getValidateName(),
				// 校验产品ID
				org.laokou.iot.product.service.validator.ProductParamValidator.validateId(productA),
				// 校验产品名称
				org.laokou.iot.product.service.validator.ProductParamValidator.validateName(productA, productMapper),
				// 校验产品类别
				org.laokou.iot.product.service.validator.ProductParamValidator.validateCategoryId(productA,
						productCategoryMapper),
				// 校验设备类型
				org.laokou.iot.product.service.validator.ProductParamValidator.validateDeviceType(productA),
				// 校验通讯协议ID
				org.laokou.iot.product.service.validator.ProductParamValidator.validateCpId(productA),
				// 校验传输协议ID
				org.laokou.iot.product.service.validator.ProductParamValidator.validateTpId(productA));
	}

}
