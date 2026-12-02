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

import lombok.RequiredArgsConstructor;
import org.laokou.common.i18n.util.ParamValidator;
import org.laokou.iot.device.gatewayimpl.database.DeviceMapper;
import org.laokou.iot.device.model.DeviceA;
import org.laokou.iot.device.model.validator.DeviceParamValidator;
import org.laokou.iot.gateway.gatewayimpl.database.GatewayMapper;
import org.laokou.iot.product.gatewayimpl.database.ProductMapper;
import org.springframework.stereotype.Component;

/**
 * @author laokou
 */
@Component("modifyDeviceParamValidator")
@RequiredArgsConstructor
public class ModifyDeviceParamValidator implements DeviceParamValidator {

	private final DeviceMapper deviceMapper;

	private final ProductMapper productMapper;

	private final GatewayMapper gatewayMapper;

	@Override
	public void validateDevice(DeviceA deviceA) {
		ParamValidator.validate(deviceA.getValidateName(),
				// 校验设备ID
				org.laokou.iot.device.service.validator.DeviceParamValidator.validateId(deviceA, deviceMapper),
				// 校验设备序列号
				org.laokou.iot.device.service.validator.DeviceParamValidator.validateSn(deviceA, deviceMapper),
				// 校验设备名称
				org.laokou.iot.device.service.validator.DeviceParamValidator.validateName(deviceA),
				// 校验设备状态
				org.laokou.iot.device.service.validator.DeviceParamValidator.validateStatus(deviceA),
				// 校验产品ID
				org.laokou.iot.device.service.validator.DeviceParamValidator.validateProductId(deviceA, productMapper),
				// 校验网关ID
				org.laokou.iot.device.service.validator.DeviceParamValidator.validateGatewayId(deviceA, gatewayMapper),
				// 校验设备备注
				org.laokou.iot.device.service.validator.DeviceParamValidator.validateRemark(deviceA));
	}

}
