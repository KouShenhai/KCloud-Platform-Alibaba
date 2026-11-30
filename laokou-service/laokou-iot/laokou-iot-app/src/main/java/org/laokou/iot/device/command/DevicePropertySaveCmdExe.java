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

package org.laokou.iot.device.command;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.laokou.common.mqtt.client.message.UpReportPropertiesDeviceMessage;
import org.laokou.common.mybatisplus.util.TransactionalUtils;
import org.laokou.common.tenant.constant.DSConstants;
import org.laokou.iot.device.ability.DeviceDomainService;
import org.laokou.iot.device.convertor.DeviceConvertor;
import org.laokou.iot.device.factory.DeviceDomainFactory;
import org.laokou.iot.device.gatewayimpl.database.DeviceMapper;
import org.laokou.iot.device.gatewayimpl.database.dataobject.DeviceDO;
import org.laokou.iot.device.model.DevicePropertyA;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 保存设备历史属性命令执行器.
 *
 * @author laokou
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DevicePropertySaveCmdExe {

	private final DeviceMapper deviceMapper;

	private final DeviceDomainService deviceDomainService;

	private final TransactionalUtils transactionalUtils;

	public void executeBatch(List<UpReportPropertiesDeviceMessage> messages) {
		if (messages == null || messages.isEmpty()) {
			return;
		}
		try {
			DynamicDataSourceContextHolder.push(DSConstants.IOT);
			Map<String, DeviceDO> deviceMap = new HashMap<>(messages.size());
			for (UpReportPropertiesDeviceMessage msg : messages) {
				if (msg == null || !StringUtils.hasText(msg.getDeviceSn())) {
					continue;
				}
				DeviceDO deviceDO = deviceMap.computeIfAbsent(msg.getDeviceSn(), sn -> deviceMapper
					.selectOne(Wrappers.lambdaQuery(DeviceDO.class).eq(DeviceDO::getSn, sn).last("limit 1")));
				DevicePropertyA devicePropertyA = DeviceDomainFactory.createDevicePropertyA()
					.create(DeviceConvertor.toEntity(msg, deviceDO));
				transactionalUtils
					.executeInTransaction(() -> deviceDomainService.createDeviceProperty(devicePropertyA));
			}
		}
		catch (Exception ex) {
			log.error("保存设备历史属性失败，错误信息：{}", ex.getMessage(), ex);
		}
		finally {
			DynamicDataSourceContextHolder.clear();
		}
	}

}
