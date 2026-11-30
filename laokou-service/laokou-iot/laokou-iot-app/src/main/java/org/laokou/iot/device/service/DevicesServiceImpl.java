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

package org.laokou.iot.device.service;

import lombok.RequiredArgsConstructor;
import org.laokou.common.i18n.dto.Page;
import org.laokou.common.i18n.dto.Result;
import org.laokou.iot.device.api.DevicesServiceI;
import org.laokou.iot.device.command.DeviceDownCommandCmdExe;
import org.laokou.iot.device.command.DeviceExportCmdExe;
import org.laokou.iot.device.command.DeviceImportCmdExe;
import org.laokou.iot.device.command.DeviceModifyCmdExe;
import org.laokou.iot.device.command.DeviceRemoveCmdExe;
import org.laokou.iot.device.command.DeviceSaveCmdExe;
import org.laokou.iot.device.command.query.DeviceCommandPageQryExe;
import org.laokou.iot.device.command.query.DeviceGetQryExe;
import org.laokou.iot.device.command.query.DevicePageQryExe;
import org.laokou.iot.device.command.query.DevicePropertiesGetQryExe;
import org.laokou.iot.device.command.query.DevicePropertyHistoryPageQryExe;
import org.laokou.iot.device.dto.DeviceCommandPageQry;
import org.laokou.iot.device.dto.DeviceDownCommandCmd;
import org.laokou.iot.device.dto.DeviceExportCmd;
import org.laokou.iot.device.dto.DeviceGetQry;
import org.laokou.iot.device.dto.DeviceImportCmd;
import org.laokou.iot.device.dto.DeviceModifyCmd;
import org.laokou.iot.device.dto.DevicePageQry;
import org.laokou.iot.device.dto.DevicePropertiesGetQry;
import org.laokou.iot.device.dto.DevicePropertyHistoryPageQry;
import org.laokou.iot.device.dto.DeviceRemoveCmd;
import org.laokou.iot.device.dto.DeviceSaveCmd;
import org.laokou.iot.device.dto.clientobject.DeviceCO;
import org.laokou.iot.device.dto.clientobject.DevicePropertiesCO;
import org.laokou.iot.device.dto.clientobject.DevicePropertyHistoryCO;
import org.laokou.iot.gateway.dto.clientobject.GatewayCommandCO;
import org.laokou.iot.gateway.dto.clientobject.GatewayCommandReplyCO;
import org.laokou.iot.gateway.model.enums.Command;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

/**
 *
 * 设备接口实现类.
 *
 * @author laokou
 */
@Service
@RequiredArgsConstructor
public class DevicesServiceImpl implements DevicesServiceI {

	private final DeviceSaveCmdExe deviceSaveCmdExe;

	private final DeviceModifyCmdExe deviceModifyCmdExe;

	private final DeviceRemoveCmdExe deviceRemoveCmdExe;

	private final DeviceImportCmdExe deviceImportCmdExe;

	private final DeviceExportCmdExe deviceExportCmdExe;

	private final DevicePageQryExe devicePageQryExe;

	private final DeviceGetQryExe deviceGetQryExe;

	private final DevicePropertiesGetQryExe devicePropertiesGetQryExe;

	private final DevicePropertyHistoryPageQryExe devicePropertyHistoryPageQryExe;

	private final DeviceDownCommandCmdExe deviceDownCommandCmdExe;

	private final DeviceCommandPageQryExe deviceCommandPageQryExe;

	@Override
	public void saveDevice(DeviceSaveCmd cmd) {
		deviceSaveCmdExe.executeVoid(cmd);
	}

	@Override
	public void modifyDevice(DeviceModifyCmd cmd) {
		deviceModifyCmdExe.executeVoid(cmd);
	}

	@Override
	public void removeDevice(DeviceRemoveCmd cmd) {
		deviceRemoveCmdExe.executeVoid(cmd);
	}

	@Override
	public void importDevice(DeviceImportCmd cmd) {
		deviceImportCmdExe.executeVoid(cmd);
	}

	@Override
	public void exportDevice(DeviceExportCmd cmd) {
		deviceExportCmdExe.executeVoid(cmd);
	}

	@Override
	public Result<Page<DeviceCO>> pageDevice(DevicePageQry qry) {
		return devicePageQryExe.execute(qry);
	}

	@Override
	public Result<DeviceCO> getDeviceById(DeviceGetQry qry) {
		return deviceGetQryExe.execute(qry);
	}

	@Override
	public Result<DevicePropertiesCO> getDevicePropertiesById(DevicePropertiesGetQry qry) {
		return devicePropertiesGetQryExe.execute(qry);
	}

	@Override
	public Result<Page<DevicePropertyHistoryCO>> pageDevicePropertyHistory(DevicePropertyHistoryPageQry qry) {
		return devicePropertyHistoryPageQryExe.execute(qry);
	}

	@Override
	public CompletableFuture<GatewayCommandReplyCO> downReadDevicePropertiesCommand(DeviceDownCommandCmd cmd)
			throws ExecutionException, InterruptedException, TimeoutException {
		return deviceDownCommandCmdExe.execute(cmd, Command.READ_DEVICE_PROPERTIES);
	}

	@Override
	public CompletableFuture<GatewayCommandReplyCO> downWriteDevicePropertiesCommand(DeviceDownCommandCmd cmd)
			throws ExecutionException, InterruptedException, TimeoutException {
		return deviceDownCommandCmdExe.execute(cmd, Command.WRITE_DEVICE_PROPERTIES);
	}

	@Override
	public Result<Page<GatewayCommandCO>> pageDeviceCommand(DeviceCommandPageQry qry) {
		return deviceCommandPageQryExe.execute(qry);
	}

}
