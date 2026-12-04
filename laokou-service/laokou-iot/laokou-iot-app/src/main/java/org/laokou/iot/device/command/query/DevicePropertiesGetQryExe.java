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
import org.jspecify.annotations.NonNull;
import org.laokou.common.context.util.UserUtils;
import org.laokou.common.i18n.common.exception.BizException;
import org.laokou.common.i18n.dto.Result;
import org.laokou.common.i18n.util.ObjectUtils;
import org.laokou.common.i18n.util.RedisKeyUtils;
import org.laokou.common.redis.util.RedisUtils;
import org.laokou.common.tenant.constant.DSConstants;
import org.laokou.iot.device.convertor.DeviceConvertor;
import org.laokou.iot.device.dto.DevicePropertiesGetQry;
import org.laokou.iot.device.dto.clientobject.DevicePropertiesCO;
import org.laokou.iot.device.gatewayimpl.database.DeviceMapper;
import org.laokou.iot.device.gatewayimpl.database.dataobject.DeviceDO;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 查看设备实时属性请求执行器.
 *
 * @author laokou
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DevicePropertiesGetQryExe {

	private final DeviceMapper deviceMapper;

	private final RedisUtils redisUtils;

	@SuppressWarnings({ "rawtypes" })
	public Result<DevicePropertiesCO> execute(DevicePropertiesGetQry qry) {
		try {
			DynamicDataSourceContextHolder.push(DSConstants.IOT);
			DeviceDO deviceDO = deviceMapper.selectById(qry.getId());
			if (ObjectUtils.isNull(deviceDO)) {
				throw new BizException("B_Device_NotFound", "设备不存在");
			}
			String devicePropertiesKey = RedisKeyUtils.getDevicePropertiesKey(UserUtils.getTenantCode(),
					deviceDO.getSn());
			DefaultRedisScript<@NonNull List> script = new DefaultRedisScript<>(
					"return redis.call('HMGET', KEYS[1], 'timestamp', 'data')", List.class);
			List<?> values = redisUtils.redisTemplate().execute(script, List.of(devicePropertiesKey));
			Object ts = !values.isEmpty() ? values.getFirst() : null;
			Object data = values.size() > 1 ? values.get(1) : null;
			return Result.ok(DeviceConvertor.toClientObject(deviceDO, ts, data));
		}
		catch (Exception ex) {
			log.error("查看设备实时属性失败，错误信息：{}", ex.getMessage(), ex);
			throw ex;
		}
		finally {
			DynamicDataSourceContextHolder.clear();
		}
	}

}
