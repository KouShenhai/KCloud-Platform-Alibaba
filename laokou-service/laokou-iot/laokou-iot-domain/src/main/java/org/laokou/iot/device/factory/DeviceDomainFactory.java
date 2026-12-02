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

package org.laokou.iot.device.factory;

import org.laokou.common.i18n.util.SpringContextUtils;
import org.laokou.iot.device.model.DeviceA;
import org.laokou.iot.device.model.DevicePropertyA;
import org.laokou.iot.device.model.entity.DeviceE;
import org.laokou.iot.device.model.entity.DevicePropertyE;

/**
 * @author laokou
 */
public final class DeviceDomainFactory {

	private DeviceDomainFactory() {
	}

	public static DeviceE createDeviceE() {
		return SpringContextUtils.getBeanProvider(DeviceE.class);
	}

	public static DeviceA createDeviceA() {
		return SpringContextUtils.getBeanProvider(DeviceA.class);
	}

	public static DevicePropertyE createDevicePropertyE() {
		return SpringContextUtils.getBeanProvider(DevicePropertyE.class);
	}

	public static DevicePropertyA createDevicePropertyA() {
		return SpringContextUtils.getBeanProvider(DevicePropertyA.class);
	}

}
