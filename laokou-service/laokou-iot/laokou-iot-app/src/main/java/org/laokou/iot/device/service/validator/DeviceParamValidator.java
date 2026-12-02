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

package org.laokou.iot.device.service.validator;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.laokou.common.context.util.UserUtils;
import org.laokou.common.i18n.util.ObjectUtils;
import org.laokou.common.i18n.util.ParamValidator;
import org.laokou.iot.device.gatewayimpl.database.DeviceMapper;
import org.laokou.iot.device.gatewayimpl.database.dataobject.DeviceDO;
import org.laokou.iot.device.model.DeviceA;
import org.laokou.iot.device.model.entity.DeviceE;
import org.laokou.iot.device.model.enums.State;
import org.laokou.iot.gateway.gatewayimpl.database.GatewayMapper;
import org.laokou.iot.gateway.gatewayimpl.database.dataobject.GatewayDO;
import org.laokou.iot.product.gatewayimpl.database.ProductMapper;
import org.laokou.iot.product.gatewayimpl.database.dataobject.ProductDO;
import org.springframework.util.StringUtils;

import java.util.Arrays;

/**
 * @author laokou
 */
final class DeviceParamValidator {

	private DeviceParamValidator() {
	}

	static ParamValidator.Validate validateId(DeviceA deviceA, DeviceMapper deviceMapper) {
		Long id = deviceA.getId();
		if (ObjectUtils.isNull(id)) {
			return ParamValidator.invalidate("设备ID不能为空");
		}
		if (id < 1) {
			return ParamValidator.invalidate("设备ID错误");
		}
		if (deviceMapper.selectCount(Wrappers.lambdaQuery(DeviceDO.class).eq(DeviceDO::getId, id)) == 0) {
			return ParamValidator.invalidate("设备不存在");
		}
		return ParamValidator.validate();
	}

	static ParamValidator.Validate validateSn(DeviceA deviceA, DeviceMapper deviceMapper) {
		DeviceE deviceE = deviceA.getDeviceE();
		String sn = deviceE.getSn();
		if (!StringUtils.hasText(sn)) {
			return ParamValidator.invalidate("设备序列号不能为空");
		}
		if (sn.length() > 64) {
			return ParamValidator.invalidate("设备序列号不能超过64个字符");
		}
		if (deviceA.isSave() && deviceMapper.selectCount(Wrappers.lambdaQuery(DeviceDO.class)
			.eq(DeviceDO::getSn, sn)
			.eq(DeviceDO::getTenantId, UserUtils.getTenantId())) > 0) {
			return ParamValidator.invalidate("设备序列号已存在");
		}
		if (deviceA.isModify() && deviceMapper.selectCount(Wrappers.lambdaQuery(DeviceDO.class)
			.eq(DeviceDO::getSn, sn)
			.eq(DeviceDO::getTenantId, UserUtils.getTenantId())
			.ne(DeviceDO::getId, deviceE.getId())) > 0) {
			return ParamValidator.invalidate("设备序列号已存在");
		}
		return ParamValidator.validate();
	}

	static ParamValidator.Validate validateName(DeviceA deviceA) {
		String name = deviceA.getDeviceE().getName();
		if (!StringUtils.hasText(name)) {
			return ParamValidator.invalidate("设备名称不能为空");
		}
		if (name.length() > 50) {
			return ParamValidator.invalidate("设备名称不能超过50个字符");
		}
		return ParamValidator.validate();
	}

	static ParamValidator.Validate validateStatus(DeviceA deviceA) {
		Integer status = deviceA.getDeviceE().getStatus();
		if (ObjectUtils.isNull(status)) {
			return ParamValidator.invalidate("设备状态不能为空");
		}
		if (!Arrays.stream(State.values()).map(State::getCode).toList().contains(status)) {
			return ParamValidator.invalidate("设备状态不存在");
		}
		return ParamValidator.validate();
	}

	static ParamValidator.Validate validateProductId(DeviceA deviceA, ProductMapper productMapper) {
		Long productId = deviceA.getDeviceE().getProductId();
		if (ObjectUtils.isNull(productId)) {
			return ParamValidator.invalidate("产品ID不能为空");
		}
		if (productMapper.selectCount(Wrappers.lambdaQuery(ProductDO.class).eq(ProductDO::getId, productId)) == 0) {
			return ParamValidator.invalidate("产品不存在");
		}
		return ParamValidator.validate();
	}

	static ParamValidator.Validate validateGatewayId(DeviceA deviceA, GatewayMapper gatewayMapper) {
		Long gatewayId = deviceA.getDeviceE().getGatewayId();
		if (ObjectUtils.isNull(gatewayId)) {
			return ParamValidator.validate();
		}
		if (gatewayMapper.selectCount(Wrappers.lambdaQuery(GatewayDO.class).eq(GatewayDO::getId, gatewayId)) == 0) {
			return ParamValidator.invalidate("网关不存在");
		}
		return ParamValidator.validate();
	}

	static ParamValidator.Validate validateRemark(DeviceA deviceA) {
		String remark = deviceA.getDeviceE().getRemark();
		if (StringUtils.hasText(remark) && remark.length() > 400) {
			return ParamValidator.invalidate("设备备注不能超过400个字符");
		}
		return ParamValidator.validate();
	}

}
