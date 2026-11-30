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

package org.laokou.iot.device.dto;

import lombok.Data;
import org.laokou.common.i18n.dto.PageQuery;

/**
 * 分页查询设备指令请求.
 *
 * @author laokou
 */
@Data
public class DeviceCommandPageQry extends PageQuery {

	/**
	 * 设备ID.
	 */
	private Long deviceId;

	/**
	 * 网关ID.
	 */
	private Long gatewayId;

	/**
	 * 下发指令.
	 */
	private String command;

	/**
	 * 指令下发状态 0成功 1失败.
	 */
	private Integer status;

	/**
	 * 指令回复状态 0成功 1失败.
	 */
	private Integer replyStatus;

}
