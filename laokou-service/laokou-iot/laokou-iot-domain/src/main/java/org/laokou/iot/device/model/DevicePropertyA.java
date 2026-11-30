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

package org.laokou.iot.device.model;

import lombok.Getter;
import org.laokou.common.i18n.annotation.Entity;
import org.laokou.common.i18n.common.IdGenerator;
import org.laokou.common.i18n.dto.AggregateRoot;
import org.laokou.common.i18n.util.InstantUtils;
import org.laokou.iot.device.model.entity.DevicePropertyE;

import java.io.Serial;

/**
 * 设备历史属性聚合根.
 *
 * @author laokou
 */
@Entity
@Getter
public class DevicePropertyA extends AggregateRoot {

	@Serial
	private static final long serialVersionUID = 1L;

	private DevicePropertyE devicePropertyE;

	private final transient IdGenerator idGenerator;

	public DevicePropertyA(IdGenerator idGenerator) {
		this.idGenerator = idGenerator;
	}

	public DevicePropertyA create(DevicePropertyE devicePropertyE) {
		this.devicePropertyE = devicePropertyE;
		super.createTime = InstantUtils.now();
		super.id = idGenerator.getId();
		return this;
	}

}
