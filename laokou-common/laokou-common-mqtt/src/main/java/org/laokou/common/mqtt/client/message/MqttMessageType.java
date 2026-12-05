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

package org.laokou.common.mqtt.client.message;

import io.netty.handler.codec.mqtt.MqttQoS;
import io.netty.handler.codec.mqtt.MqttTopicSubscription;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;

/***
 * mqtt消息类型枚举.
 *
 * @author laokou
 */
@Getter
public enum MqttMessageType {

	UP_COMMAND_REPLY_GATEWAY_MESSAGE("up_command_reply_gateway_message", "网关指令回复【上行】") {
		@Override
		public String getTopic() {
			return "up/+/command/reply";
		}

		@Override
		public String getMqTopic() {
			return null;
		}

		@Override
		MqttQoS getMqttQos() {
			return MqttQoS.AT_LEAST_ONCE;
		}

		@Override
		public int getNumPartitions() {
			return 0;
		}

		@Override
		public boolean isShared() {
			return false;
		}

	},

	UP_COMMAND_REPLY_ASYNC_GATEWAY_MESSAGE("up_command_reply_async_gateway_message", "网关指令回复异步【上行】") {
		@Override
		public String getTopic() {
			return "up/+/+/command/reply";
		}

		@Override
		public String getMqTopic() {
			return UP_COMMAND_REPLY_GATEWAY_MESSAGE_TOPIC;
		}

		@Override
		MqttQoS getMqttQos() {
			return MqttQoS.AT_LEAST_ONCE;
		}

		@Override
		public int getNumPartitions() {
			return 2;
		}

		@Override
		public boolean isShared() {
			return true;
		}

	},

	UP_REPORT_OTA_GATEWAY_MESSAGE("up_report_ota_gateway_message", "上报网关固件信息【上行】") {
		@Override
		public String getTopic() {
			return "up/+/+/ota/report";
		}

		@Override
		public String getMqTopic() {
			return "iot-up-report-ota-gateway-message";
		}

		@Override
		MqttQoS getMqttQos() {
			return MqttQoS.AT_LEAST_ONCE;
		}

		@Override
		public int getNumPartitions() {
			return 1;
		}

		@Override
		public boolean isShared() {
			return true;
		}

	},

	DOWN_REPORT_OTA_REPLY_GATEWAY_MESSAGE("down_report_ota_reply_gateway_message", "上报网关固件信息回复【下发】") {
		@Override
		public String getTopic() {
			return "up/+/+/ota/report/reply";
		}

		@Override
		public String getMqTopic() {
			return "iot-down-report-ota-reply-gateway-message";
		}

		@Override
		MqttQoS getMqttQos() {
			return MqttQoS.AT_LEAST_ONCE;
		}

		@Override
		public int getNumPartitions() {
			return 1;
		}

		@Override
		public boolean isShared() {
			return true;
		}

	},

	UP_UPGRADE_OTA_GATEWAY_MESSAGE("up_upgrade_ota_gateway_message", "升级网关固件【上行】") {
		@Override
		public String getTopic() {
			return "up/+/+/ota/upgrade";
		}

		@Override
		public String getMqTopic() {
			return "iot-up-upgrade-ota-gateway-message";
		}

		@Override
		MqttQoS getMqttQos() {
			return MqttQoS.AT_LEAST_ONCE;
		}

		@Override
		public int getNumPartitions() {
			return 1;
		}

		@Override
		public boolean isShared() {
			return true;
		}

	},

	DOWN_UPGRADE_OTA_REPLY_GATEWAY_MESSAGE("down_upgrade_ota_reply_gateway_message", "升级网关固件回复【下发】") {
		@Override
		public String getTopic() {
			return "down/+/+/ota/upgrade/reply";
		}

		@Override
		public String getMqTopic() {
			return "iot-down-upgrade-ota-reply-gateway-message";
		}

		@Override
		MqttQoS getMqttQos() {
			return MqttQoS.AT_LEAST_ONCE;
		}

		@Override
		public int getNumPartitions() {
			return 1;
		}

		@Override
		public boolean isShared() {
			return true;
		}

	},

	UP_UPGRADE_OTA_PROGRESS_GATEWAY_MESSAGE("up_upgrade_ota_progress_gateway_message", "升级网关固件进度【上行】") {
		@Override
		public String getTopic() {
			return "up/+/+/ota/upgrade/process";
		}

		@Override
		public String getMqTopic() {
			return "iot-up-upgrade-ota-process-gateway-message";
		}

		@Override
		MqttQoS getMqttQos() {
			return MqttQoS.AT_LEAST_ONCE;
		}

		@Override
		public int getNumPartitions() {
			return 1;
		}

		@Override
		public boolean isShared() {
			return true;
		}

	},

	UP_REPORT_PROPERTIES_GATEWAY_MESSAGE("up_report_properties_gateway_message", "上报网关属性【上行】") {
		@Override
		public String getTopic() {
			return "up/+/+/properties/report";
		}

		@Override
		public String getMqTopic() {
			return UP_REPORT_PROPERTIES_GATEWAY_MESSAGE_TOPIC;
		}

		@Override
		MqttQoS getMqttQos() {
			return MqttQoS.AT_MOST_ONCE;
		}

		@Override
		public int getNumPartitions() {
			return 2;
		}

		@Override
		public boolean isShared() {
			return true;
		}

	},

	UP_REPORT_PROPERTIES_DEVICE_MESSAGE("up_report_properties_device_message", "上报设备属性【上行】") {
		@Override
		public String getTopic() {
			return "up/+/+/+/properties/report";
		}

		@Override
		public String getMqTopic() {
			return UP_REPORT_PROPERTIES_DEVICE_MESSAGE_TOPIC;
		}

		@Override
		MqttQoS getMqttQos() {
			return MqttQoS.AT_MOST_ONCE;
		}

		@Override
		public int getNumPartitions() {
			return 4;
		}

		@Override
		public boolean isShared() {
			return true;
		}

	},

	UP_ALARM_EVENT_DEVICE_MESSAGE("up_event_device_message", "设备报警事件【上行】") {

		@Override
		public String getTopic() {
			return "up/+/+/+/event/alarm";
		}

		@Override
		public String getMqTopic() {
			return "iot-up-alarm-event-device-message";
		}

		@Override
		MqttQoS getMqttQos() {
			return MqttQoS.AT_LEAST_ONCE;
		}

		@Override
		public int getNumPartitions() {
			return 2;
		}

		@Override
		public boolean isShared() {
			return true;
		}

	};

	private final String code;

	private final String desc;

	MqttMessageType(String code, String desc) {
		this.code = code;
		this.desc = desc;
	}

	public abstract String getTopic();

	public abstract String getMqTopic();

	abstract MqttQoS getMqttQos();

	public abstract int getNumPartitions();

	public abstract boolean isShared();

	public static List<MqttTopicSubscription> getTopics(String tenantCode, String clientId) {
		ArrayList<MqttTopicSubscription> list = new ArrayList<>(values().length);
		list.addAll(Arrays.stream(values())
			.filter(item -> !item.isShared())
			.map(item -> new MqttTopicSubscription(item.getTopic().replace("\\+", Matcher.quoteReplacement(clientId)),
					item.getMqttQos()))
			.toList());
		list.addAll(Arrays.stream(values())
			.filter(MqttMessageType::isShared)
			.map(item -> new MqttTopicSubscription(
					String.format("$share/iot/%s",
							item.getTopic().replaceFirst("\\+", Matcher.quoteReplacement(tenantCode))),
					item.getMqttQos()))
			.toList());
		return list;
	}

	public static final String UP_REPORT_PROPERTIES_DEVICE_MESSAGE_TOPIC = "iot-up-report-properties-device-message";

	public static final String UP_REPORT_PROPERTIES_GATEWAY_MESSAGE_TOPIC = "iot-up-report-properties-gateway-message";

	public static final String UP_COMMAND_REPLY_GATEWAY_MESSAGE_TOPIC = "iot-up-command-reply-gateway-message";

}
