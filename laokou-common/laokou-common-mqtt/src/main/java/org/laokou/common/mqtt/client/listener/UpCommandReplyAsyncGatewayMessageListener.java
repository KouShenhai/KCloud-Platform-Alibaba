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

package org.laokou.common.mqtt.client.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pulsar.client.api.MessageId;
import org.apache.pulsar.spring.core.PulsarTemplate;
import org.jspecify.annotations.NonNull;
import org.laokou.common.core.config.SystemSettingsProperties;
import org.laokou.common.mqtt.client.message.MqttMessageType;
import org.laokou.common.mqtt.client.util.PulsarUtils;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * 网关指令回复消息【上行】处理器.
 *
 * @author laokou
 */
@Slf4j
@Component
@RequiredArgsConstructor
final class UpCommandReplyAsyncGatewayMessageListener implements MessageListener {

	private final PulsarTemplate<@NonNull Object> pulsarTemplate;

	private final SystemSettingsProperties systemSettingsProperties;

	@Override
	public CompletableFuture<MessageId> onMessage(MqttMessage message) {
		return pulsarTemplate.sendAsync(
				PulsarUtils.getGatewayTopic(systemSettingsProperties.getTenantCode(), getMessageType().getMqTopic()),
				message.payload());
	}

	@Override
	public MqttMessageType getMessageType() {
		return MqttMessageType.UP_COMMAND_REPLY_ASYNC_GATEWAY_MESSAGE;
	}

}
