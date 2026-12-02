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

package org.laokou.iot.device.api;

import org.laokou.common.i18n.dto.Page;
import org.laokou.common.i18n.dto.Result;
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

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

/**
 *
 * 设备接口.
 *
 * @author laokou
 */
public interface DevicesServiceI {

	/**
	 * 保存设备.
	 * @param cmd 保存命令
	 */
	void saveDevice(DeviceSaveCmd cmd);

	/**
	 * 修改设备.
	 * @param cmd 修改命令
	 */
	void modifyDevice(DeviceModifyCmd cmd);

	/**
	 * 删除设备.
	 * @param cmd 删除命令
	 */
	void removeDevice(DeviceRemoveCmd cmd);

	/**
	 * 导入设备.
	 * @param cmd 导入命令
	 */
	void importDevice(DeviceImportCmd cmd);

	/**
	 * 导出设备.
	 * @param cmd 导出命令
	 */
	void exportDevice(DeviceExportCmd cmd);

	/**
	 * 分页查询设备.
	 * @param qry 分页查询请求
	 */
	Result<Page<DeviceCO>> pageDevice(DevicePageQry qry);

	/**
	 * 查看设备.
	 * @param qry 查看请求
	 */
	Result<DeviceCO> getDeviceById(DeviceGetQry qry);

	/**
	 * 查看设备实时属性.
	 * @param qry 查看设备实时属性请求
	 */
	Result<DevicePropertiesCO> getDevicePropertiesById(DevicePropertiesGetQry qry);

	/**
	 * 分页查询设备历史属性.
	 * @param qry 分页查询设备历史属性请求
	 */
	Result<Page<DevicePropertyHistoryCO>> pageDevicePropertyHistory(DevicePropertyHistoryPageQry qry);

	/**
	 * 下发读取设备属性指令.
	 * @param cmd 下发命令
	 */
	CompletableFuture<GatewayCommandReplyCO> downReadDevicePropertiesCommand(DeviceDownCommandCmd cmd)
			throws ExecutionException, InterruptedException, TimeoutException;

	/**
	 * 下发写入设备属性指令.
	 * @param cmd 下发命令
	 */
	CompletableFuture<GatewayCommandReplyCO> downWriteDevicePropertiesCommand(DeviceDownCommandCmd cmd)
			throws ExecutionException, InterruptedException, TimeoutException;

	/**
	 * 分页查询设备指令.
	 * @param qry 分页查询请求
	 */
	Result<Page<GatewayCommandCO>> pageDeviceCommand(DeviceCommandPageQry qry);

}
