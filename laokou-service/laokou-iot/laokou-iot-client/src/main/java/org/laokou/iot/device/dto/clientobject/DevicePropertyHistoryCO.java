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

package org.laokou.iot.device.dto.clientobject;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.laokou.common.i18n.common.constant.DateConstants;
import org.laokou.common.i18n.dto.ClientObject;

import java.time.Instant;
import java.util.Map;

/**
 * 设备历史属性客户端对象.
 *
 * @author laokou
 */
@Data
@Schema(name = "设备历史属性客户端对象", description = "设备历史属性客户端对象")
public class DevicePropertyHistoryCO extends ClientObject {

	@Schema(name = "ID", description = "ID")
	private Long id;

	@Schema(name = "设备ID", description = "设备ID")
	private Long deviceId;

	@Schema(name = "设备序列号", description = "设备序列号")
	private String deviceSn;

	@Schema(name = "设备名称", description = "设备名称")
	private String deviceName;

	@Schema(name = "网关序列号", description = "网关序列号")
	private String gatewaySn;

	@Schema(name = "设备属性", description = "设备属性")
	private Map<String, Object> properties;

	@Schema(name = "上报时间", description = "上报时间")
	@JsonFormat(pattern = DateConstants.YYYY_B_MM_B_DD_HH_R_MM_R_SS, timezone = DateConstants.DEFAULT_TIMEZONE)
	private Instant reportTime;

	@Schema(name = "创建时间", description = "创建时间")
	@JsonFormat(pattern = DateConstants.YYYY_B_MM_B_DD_HH_R_MM_R_SS, timezone = DateConstants.DEFAULT_TIMEZONE)
	private Instant createTime;

}
