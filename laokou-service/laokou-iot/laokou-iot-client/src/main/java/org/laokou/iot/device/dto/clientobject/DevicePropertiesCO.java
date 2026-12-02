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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.laokou.common.i18n.dto.ClientObject;

import java.util.Map;

/**
 * 设备实时属性客户端对象.
 *
 * @author laokou
 */
@Data
@Schema(name = "设备实时属性客户端对象", description = "设备实时属性客户端对象")
public class DevicePropertiesCO extends ClientObject {

	@Schema(name = "设备ID", description = "设备ID")
	private Long id;

	@Schema(name = "设备序列号", description = "设备序列号")
	private String sn;

	@Schema(name = "设备名称", description = "设备名称")
	private String name;

	@Schema(name = "设备状态 0在线 1离线", description = "设备状态 0在线 1离线")
	private Integer status;

	@Schema(name = "网关ID", description = "网关ID")
	private Long gatewayId;

	@Schema(name = "时间戳", description = "时间戳")
	private Long timestamp;

	@Schema(name = "设备实时属性", description = "设备实时属性")
	private Map<String, Object> properties;

}
