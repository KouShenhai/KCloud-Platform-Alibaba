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

package org.laokou.iot.device.command.query;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.laokou.common.i18n.dto.Page;
import org.laokou.common.i18n.dto.Result;
import org.laokou.common.i18n.util.ObjectUtils;
import org.laokou.common.tenant.constant.DSConstants;
import org.laokou.iot.device.convertor.DeviceConvertor;
import org.laokou.iot.device.dto.DevicePropertyHistoryPageQry;
import org.laokou.iot.device.dto.clientobject.DevicePropertyHistoryCO;
import org.laokou.iot.device.gatewayimpl.database.DeviceMapper;
import org.laokou.iot.device.gatewayimpl.database.DevicePropertyMapper;
import org.laokou.iot.device.gatewayimpl.database.dataobject.DeviceDO;
import org.laokou.iot.device.gatewayimpl.database.dataobject.DevicePropertyDO;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 分页查询设备历史属性请求执行器.
 *
 * @author laokou
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DevicePropertyHistoryPageQryExe {

	private final DeviceMapper deviceMapper;

	private final DevicePropertyMapper devicePropertyMapper;

	public Result<Page<DevicePropertyHistoryCO>> execute(DevicePropertyHistoryPageQry qry) {
		try {
			DynamicDataSourceContextHolder.push(DSConstants.IOT);
			if (ObjectUtils.isNotNull(qry.getDeviceId()) && !StringUtils.hasText(qry.getDeviceSn())) {
				DeviceDO deviceDO = deviceMapper.selectById(qry.getDeviceId());
				if (ObjectUtils.isNotNull(deviceDO)) {
					qry.setDeviceSn(deviceDO.getSn());
				}
			}
			List<DevicePropertyDO> list = devicePropertyMapper.selectObjectPage(qry);
			long total = devicePropertyMapper.selectObjectCount(qry);
			return Result.ok(Page.create(DeviceConvertor.toHistoryClientObjects(list), total));
		}
		catch (Exception ex) {
			log.error("分页查询设备历史属性失败，错误信息：{}", ex.getMessage(), ex);
			throw ex;
		}
		finally {
			DynamicDataSourceContextHolder.clear();
		}
	}

}
