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

package org.laokou.iot.device.gateway;

import org.laokou.iot.device.model.DeviceA;
import org.laokou.iot.device.model.DevicePropertyA;

/**
 *
 * 设备网关【防腐】.
 *
 * @author laokou
 */
public interface DeviceGateway {

	/**
	 * 新增设备.
	 */
	void createDevice(DeviceA deviceA);

	/**
	 * 修改设备.
	 */
	void updateDevice(DeviceA deviceA);

	/**
	 * 删除设备.
	 */
	void deleteDevice(Long[] ids);

	/**
	 * 新增设备历史属性.
	 */
	void createDeviceProperty(DevicePropertyA devicePropertyA);

}
