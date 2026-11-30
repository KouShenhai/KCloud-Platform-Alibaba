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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.laokou.common.context.util.UserUtils;
import org.laokou.common.i18n.util.ObjectUtils;
import org.laokou.common.i18n.util.ParamValidator;
import org.laokou.iot.product.category.gatewayimpl.database.ProductCategoryMapper;
import org.laokou.iot.product.category.gatewayimpl.database.dataobject.ProductCategoryDO;
import org.laokou.iot.product.gatewayimpl.database.ProductMapper;
import org.laokou.iot.product.gatewayimpl.database.dataobject.ProductDO;
import org.laokou.iot.product.model.ProductA;
import org.laokou.iot.product.model.entity.ProductE;
import org.laokou.iot.product.model.enums.DeviceType;
import org.springframework.util.StringUtils;

import java.util.Arrays;

/**
 * @author laokou
 */
final class ProductParamValidator {

	private ProductParamValidator() {
	}

	static ParamValidator.Validate validateId(ProductA productA) {
		Long id = productA.getId();
		if (ObjectUtils.isNull(id)) {
			return ParamValidator.invalidate("产品ID不能为空");
		}
		return ParamValidator.validate();
	}

	static ParamValidator.Validate validateName(ProductA productA, ProductMapper productMapper) {
		ProductE productE = productA.getProductE();
		String name = productE.getName();
		if (!StringUtils.hasText(name)) {
			return ParamValidator.invalidate("产品名称不能为空");
		}
		if (name.length() > 50) {
			return ParamValidator.invalidate("产品名称长度不能超过50个字符");
		}
		if (productA.isSave() && productMapper.selectCount(Wrappers.lambdaQuery(ProductDO.class)
			.eq(ProductDO::getName, name)
			.eq(ProductDO::getTenantId, UserUtils.getTenantId())) > 0) {
			return ParamValidator.invalidate("产品名称已存在");
		}
		if (productA.isModify() && productMapper.selectCount(Wrappers.lambdaQuery(ProductDO.class)
			.eq(ProductDO::getName, name)
			.eq(ProductDO::getTenantId, UserUtils.getTenantId())
			.ne(ProductDO::getId, productE.getId())) > 0) {
			return ParamValidator.invalidate("产品名称已存在");
		}
		return ParamValidator.validate();
	}

	static ParamValidator.Validate validateCategoryId(ProductA productA, ProductCategoryMapper productCategoryMapper) {
		Long categoryId = productA.getProductE().getCategoryId();
		if (ObjectUtils.isNull(categoryId)) {
			return ParamValidator.invalidate("产品类别不能为空");
		}
		if (productCategoryMapper
			.selectCount(Wrappers.lambdaQuery(ProductCategoryDO.class).eq(ProductCategoryDO::getId, categoryId)) == 0) {
			return ParamValidator.invalidate("产品类别不存在");
		}
		return ParamValidator.validate();
	}

	static ParamValidator.Validate validateDeviceType(ProductA productA) {
		Integer deviceType = productA.getProductE().getDeviceType();
		if (ObjectUtils.isNull(deviceType)) {
			return ParamValidator.invalidate("设备类型不能为空");
		}
		if (!Arrays.stream(DeviceType.values()).map(DeviceType::getCode).toList().contains(deviceType)) {
			return ParamValidator.invalidate("设备类型不存在");
		}
		return ParamValidator.validate();
	}

	static ParamValidator.Validate validateCpId(ProductA productA) {
		Long cpId = productA.getProductE().getCpId();
		if (ObjectUtils.isNull(cpId)) {
			return ParamValidator.invalidate("通讯协议ID不能为空");
		}
		if (cpId < 1) {
			return ParamValidator.invalidate("通讯协议ID必须大于0");
		}
		return ParamValidator.validate();
	}

	static ParamValidator.Validate validateTpId(ProductA productA) {
		Long tpId = productA.getProductE().getTpId();
		if (ObjectUtils.isNull(tpId)) {
			return ParamValidator.invalidate("传输协议ID不能为空");
		}
		if (tpId < 1) {
			return ParamValidator.invalidate("传输协议ID必须大于0");
		}
		return ParamValidator.validate();
	}

}
