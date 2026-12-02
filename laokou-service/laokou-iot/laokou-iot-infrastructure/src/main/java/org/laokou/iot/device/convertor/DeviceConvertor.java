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

package org.laokou.iot.device.convertor;

import org.laokou.common.core.util.ForyJsonUtils;
import org.laokou.common.core.util.MapUtils;
import org.laokou.common.i18n.util.InstantUtils;
import org.laokou.common.i18n.util.ObjectUtils;
import org.laokou.common.mqtt.client.message.UpReportPropertiesDeviceMessage;
import org.laokou.iot.device.dto.clientobject.DeviceCO;
import org.laokou.iot.device.dto.clientobject.DevicePropertiesCO;
import org.laokou.iot.device.dto.clientobject.DevicePropertyHistoryCO;
import org.laokou.iot.device.factory.DeviceDomainFactory;
import org.laokou.iot.device.gatewayimpl.database.dataobject.DeviceDO;
import org.laokou.iot.device.gatewayimpl.database.dataobject.DevicePropertyDO;
import org.laokou.iot.device.model.DeviceA;
import org.laokou.iot.device.model.DevicePropertyA;
import org.laokou.iot.device.model.entity.DeviceE;
import org.laokou.iot.device.model.entity.DevicePropertyE;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 *
 * 设备转换器.
 *
 * @author laokou
 */
public final class DeviceConvertor {

	private DeviceConvertor() {
	}

	public static DeviceDO toDataObject(DeviceA deviceA) {
		DeviceDO deviceDO = new DeviceDO();
		DeviceE deviceE = deviceA.getDeviceE();
		deviceDO.setId(deviceA.getId());
		deviceDO.setSn(deviceE.getSn());
		deviceDO.setName(deviceE.getName());
		deviceDO.setStatus(deviceE.getStatus());
		deviceDO.setLongitude(deviceE.getLongitude());
		deviceDO.setLatitude(deviceE.getLatitude());
		deviceDO.setImgUrl(deviceE.getImgUrl());
		deviceDO.setAddress(deviceE.getAddress());
		deviceDO.setRemark(deviceE.getRemark());
		deviceDO.setProductId(deviceE.getProductId());
		deviceDO.setGatewayId(deviceE.getGatewayId());
		return deviceDO;
	}

	public static List<DeviceCO> toClientObjects(List<DeviceDO> list) {
		return list.stream().map(DeviceConvertor::toClientObject).toList();
	}

	public static DeviceCO toClientObject(DeviceDO deviceDO) {
		if (ObjectUtils.isNull(deviceDO)) {
			return null;
		}
		DeviceCO deviceCO = new DeviceCO();
		deviceCO.setId(deviceDO.getId());
		deviceCO.setSn(deviceDO.getSn());
		deviceCO.setName(deviceDO.getName());
		deviceCO.setStatus(deviceDO.getStatus());
		deviceCO.setLongitude(deviceDO.getLongitude());
		deviceCO.setLatitude(deviceDO.getLatitude());
		deviceCO.setImgUrl(deviceDO.getImgUrl());
		deviceCO.setAddress(deviceDO.getAddress());
		deviceCO.setRemark(deviceDO.getRemark());
		deviceCO.setProductId(deviceDO.getProductId());
		deviceCO.setGatewayId(deviceDO.getGatewayId());
		deviceCO.setCreateTime(deviceDO.getCreateTime());
		return deviceCO;
	}

	public static DeviceE toEntity(DeviceCO deviceCO) {
		return DeviceDomainFactory.createDeviceE()
			.toBuilder()
			.id(deviceCO.getId())
			.sn(deviceCO.getSn())
			.name(deviceCO.getName())
			.status(deviceCO.getStatus())
			.longitude(deviceCO.getLongitude())
			.latitude(deviceCO.getLatitude())
			.imgUrl(deviceCO.getImgUrl())
			.address(deviceCO.getAddress())
			.remark(deviceCO.getRemark())
			.productId(deviceCO.getProductId())
			.gatewayId(deviceCO.getGatewayId())
			.build();
	}

	@SuppressWarnings("unchecked")
	public static DevicePropertiesCO toClientObject(DeviceDO deviceDO, Object obj1, Object obj2) {
		DevicePropertiesCO devicePropertiesCO = new DevicePropertiesCO();
		devicePropertiesCO.setId(deviceDO.getId());
		devicePropertiesCO.setSn(deviceDO.getSn());
		devicePropertiesCO.setName(deviceDO.getName());
		devicePropertiesCO.setStatus(deviceDO.getStatus());
		devicePropertiesCO.setGatewayId(deviceDO.getGatewayId());
		if (obj1 instanceof String str) {
			devicePropertiesCO.setTimestamp(Long.parseLong(str));
		}
		if (obj2 instanceof String str) {
			devicePropertiesCO.setProperties(ForyJsonUtils.toBean(str, Map.class));
		}
		return devicePropertiesCO;
	}

	public static DevicePropertyE toEntity(UpReportPropertiesDeviceMessage msg, DeviceDO deviceDO) {
		return DeviceDomainFactory.createDevicePropertyE()
			.toBuilder()
			.deviceId(ObjectUtils.isNotNull(deviceDO) ? deviceDO.getId() : null)
			.deviceSn(msg.getDeviceSn())
			.deviceName(StringUtils.hasText(msg.getDeviceName()) ? msg.getDeviceName()
					: (ObjectUtils.isNotNull(deviceDO) ? deviceDO.getName() : null))
			.gatewaySn(msg.getGatewaySn())
			.properties(MapUtils.isNotEmpty(msg.getProperties()) ? ForyJsonUtils.toJsonStr(msg.getProperties()) : "{}")
			.reportTime(ObjectUtils.isNotNull(msg.getTimestamp())
					? InstantUtils.getInstantOfTimestamp(msg.getTimestamp()) : InstantUtils.now())
			.tenantId(ObjectUtils.isNotNull(deviceDO) ? deviceDO.getTenantId() : 1L)
			.deptId(ObjectUtils.isNotNull(deviceDO) ? deviceDO.getDeptId() : 1L)
			.creator(0L)
			.build();
	}

	public static DevicePropertyDO toDataObject(DevicePropertyA devicePropertyA) {
		DevicePropertyDO devicePropertyDO = new DevicePropertyDO();
		DevicePropertyE devicePropertyE = devicePropertyA.getDevicePropertyE();
		devicePropertyDO.setId(devicePropertyA.getId());
		devicePropertyDO.setDeviceId(devicePropertyE.getDeviceId());
		devicePropertyDO.setDeviceSn(devicePropertyE.getDeviceSn());
		devicePropertyDO.setDeviceName(devicePropertyE.getDeviceName());
		devicePropertyDO.setGatewaySn(devicePropertyE.getGatewaySn());
		devicePropertyDO.setProperties(devicePropertyE.getProperties());
		devicePropertyDO.setReportTime(devicePropertyE.getReportTime());
		devicePropertyDO.setCreateTime(devicePropertyA.getCreateTime());
		devicePropertyDO.setCreator(devicePropertyE.getCreator());
		devicePropertyDO.setEditor(devicePropertyE.getCreator());
		devicePropertyDO.setTenantId(devicePropertyE.getTenantId());
		devicePropertyDO.setDeptId(devicePropertyE.getDeptId());
		return devicePropertyDO;
	}

	public static List<DevicePropertyHistoryCO> toHistoryClientObjects(List<DevicePropertyDO> list) {
		return list.stream().map(DeviceConvertor::toHistoryClientObject).toList();
	}

	@SuppressWarnings("unchecked")
	public static DevicePropertyHistoryCO toHistoryClientObject(DevicePropertyDO devicePropertyDO) {
		DevicePropertyHistoryCO co = new DevicePropertyHistoryCO();
		co.setId(devicePropertyDO.getId());
		co.setDeviceId(devicePropertyDO.getDeviceId());
		co.setDeviceSn(devicePropertyDO.getDeviceSn());
		co.setDeviceName(devicePropertyDO.getDeviceName());
		co.setGatewaySn(devicePropertyDO.getGatewaySn());
		if (StringUtils.hasText(devicePropertyDO.getProperties())) {
			co.setProperties(ForyJsonUtils.toBean(devicePropertyDO.getProperties(), Map.class));
		}
		else {
			co.setProperties(Collections.emptyMap());
		}
		co.setReportTime(devicePropertyDO.getReportTime());
		co.setCreateTime(devicePropertyDO.getCreateTime());
		return co;
	}

}
