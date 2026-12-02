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

package org.laokou.iot.product.model.enums;

import lombok.Getter;
import org.laokou.common.i18n.util.EnumParser;

/**
 * 产品设备类型枚举.
 *
 * @author laokou
 */
@Getter
public enum DeviceType {

	DIRECT(1, "直连设备"),

	GATEWAY(2, "网关设备"),

	MONITOR(3, "监控设备");

	private final Integer code;

	private final String desc;

	DeviceType(Integer code, String desc) {
		this.code = code;
		this.desc = desc;
	}

	public static DeviceType getByCode(Integer code) {
		return EnumParser.parse(DeviceType.class, DeviceType::getCode, code);
	}

}
