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

package org.laokou.iot.device.gatewayimpl;

import lombok.RequiredArgsConstructor;
import org.laokou.iot.device.convertor.DeviceConvertor;
import org.laokou.iot.device.gateway.DeviceGateway;
import org.laokou.iot.device.gatewayimpl.database.DeviceMapper;
import org.laokou.iot.device.gatewayimpl.database.DevicePropertyMapper;
import org.laokou.iot.device.gatewayimpl.database.dataobject.DeviceDO;
import org.laokou.iot.device.model.DeviceA;
import org.laokou.iot.device.model.DevicePropertyA;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 *
 * 设备网关实现.
 *
 * @author laokou
 */
@Component
@RequiredArgsConstructor
public class DeviceGatewayImpl implements DeviceGateway {

	private final DeviceMapper deviceMapper;

	private final DevicePropertyMapper devicePropertyMapper;

	@Override
	public void createDevice(DeviceA deviceA) {
		deviceMapper.insert(DeviceConvertor.toDataObject(deviceA));
	}

	@Override
	public void updateDevice(DeviceA deviceA) {
		DeviceDO deviceDO = DeviceConvertor.toDataObject(deviceA);
		deviceDO.setVersion(deviceMapper.selectVersion(deviceA.getId()));
		deviceMapper.updateById(deviceDO);
	}

	@Override
	public void deleteDevice(Long[] ids) {
		deviceMapper.deleteByIds(Arrays.asList(ids));
	}

	@Override
	public void createDeviceProperty(DevicePropertyA devicePropertyA) {
		devicePropertyMapper.insert(DeviceConvertor.toDataObject(devicePropertyA));
	}

}
