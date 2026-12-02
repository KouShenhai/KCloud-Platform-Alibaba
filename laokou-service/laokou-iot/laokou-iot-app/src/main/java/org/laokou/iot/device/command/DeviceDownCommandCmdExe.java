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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.laokou.common.core.util.MapUtils;
import org.laokou.common.domain.annotation.CommandLog;
import org.laokou.common.i18n.common.exception.BizException;
import org.laokou.common.i18n.util.ObjectUtils;
import org.laokou.common.tenant.constant.DSConstants;
import org.laokou.iot.device.dto.DeviceDownCommandCmd;
import org.laokou.iot.device.gatewayimpl.database.DeviceMapper;
import org.laokou.iot.device.gatewayimpl.database.dataobject.DeviceDO;
import org.laokou.iot.gateway.command.GatewayDownCommandCmdExe;
import org.laokou.iot.gateway.dto.GatewayDownCommandCmd;
import org.laokou.iot.gateway.dto.clientobject.GatewayCommandReplyCO;
import org.laokou.iot.gateway.gatewayimpl.database.GatewayMapper;
import org.laokou.iot.gateway.gatewayimpl.database.dataobject.GatewayDO;
import org.laokou.iot.gateway.model.enums.Command;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

/**
 * 下发设备属性指令执行器【读取/写入设备属性】.
 *
 * @author laokou
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceDownCommandCmdExe {

	private final DeviceMapper deviceMapper;

	private final GatewayMapper gatewayMapper;

	private final GatewayDownCommandCmdExe gatewayDownCommandCmdExe;

	@CommandLog
	public CompletableFuture<GatewayCommandReplyCO> execute(DeviceDownCommandCmd cmd, Command command)
			throws ExecutionException, InterruptedException, TimeoutException {
		if (ObjectUtils.isNull(cmd) || ObjectUtils.isNull(cmd.getDeviceId())) {
			throw new BizException("B_Device_IdIsNull", "设备ID不能为空");
		}
		if (command == Command.WRITE_DEVICE_PROPERTIES && MapUtils.isEmpty(cmd.getParam())) {
			throw new BizException("B_Device_WritePropertiesParamIsEmpty", "写入设备属性参数不能为空");
		}
		Long gatewayId;
		try {
			DynamicDataSourceContextHolder.push(DSConstants.IOT);
			DeviceDO deviceDO = deviceMapper.selectById(cmd.getDeviceId());
			if (ObjectUtils.isNull(deviceDO)) {
				throw new BizException("B_Device_NotFound", "设备不存在");
			}
			gatewayId = ObjectUtils.isNotNull(cmd.getGatewayId()) ? cmd.getGatewayId() : deviceDO.getGatewayId();
			if (ObjectUtils.isNull(gatewayId)) {
				throw new BizException("B_Device_GatewayIdIsNull", "设备未绑定网关，请先选择网关");
			}
			GatewayDO gatewayDO = gatewayMapper.selectById(gatewayId);
			if (ObjectUtils.isNull(gatewayDO)) {
				throw new BizException("B_Gateway_NotFound", "网关不存在");
			}
		}
		finally {
			DynamicDataSourceContextHolder.clear();
		}
		GatewayDownCommandCmd gatewayDownCommandCmd = new GatewayDownCommandCmd();
		gatewayDownCommandCmd.setGatewayId(gatewayId);
		gatewayDownCommandCmd.setDeviceId(cmd.getDeviceId());
		gatewayDownCommandCmd.setCommand(command.getCode());
		gatewayDownCommandCmd.setParam(cmd.getParam());
		return gatewayDownCommandCmdExe.execute(gatewayDownCommandCmd);
	}

}
