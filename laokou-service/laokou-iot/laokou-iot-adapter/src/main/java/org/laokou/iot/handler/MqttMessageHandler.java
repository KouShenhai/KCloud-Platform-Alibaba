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

package org.laokou.iot.handler;

import lombok.extern.slf4j.Slf4j;
import org.apache.pulsar.client.api.SubscriptionType;
import org.apache.pulsar.common.schema.SchemaType;
import org.apache.pulsar.spring.annotation.PulsarListener;
import org.apache.pulsar.spring.annotation.PulsarListeners;
import org.apache.pulsar.spring.listener.AckMode;
import org.apache.pulsar.spring.listener.Acknowledgement;
import org.jspecify.annotations.NonNull;
import org.laokou.common.core.util.CollectionExtUtils;
import org.laokou.common.core.util.ForyJsonUtils;
import org.laokou.common.i18n.util.RedisKeyUtils;
import org.laokou.common.i18n.util.ResourceExtUtils;
import org.laokou.common.mqtt.client.GatewayCommandFutureManager;
import org.laokou.common.mqtt.client.MqttForyFactory;
import org.laokou.common.mqtt.client.message.MqttMessageType;
import org.laokou.common.mqtt.client.message.UpCommandReplyGatewayMessage;
import org.laokou.common.mqtt.client.message.UpReportPropertiesDeviceMessage;
import org.laokou.common.mqtt.client.message.UpReportPropertiesGatewayMessage;
import org.laokou.common.redis.util.RedisUtils;
import org.laokou.iot.device.command.DevicePropertySaveCmdExe;
import org.laokou.iot.gateway.model.enums.Command;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

/**
 * @author laokou
 */
@Slf4j
@Component
public final class MqttMessageHandler {

	private final RedisUtils redisUtils;

	private final DevicePropertySaveCmdExe devicePropertySaveCmdExe;

	private final DefaultRedisScript<@NonNull Long> script;

	private final ExecutorService virtualTaskExecutor;

	private final GatewayCommandFutureManager gatewayCommandFutureManager;

	public MqttMessageHandler(RedisUtils redisUtils, DevicePropertySaveCmdExe devicePropertySaveCmdExe,
			ExecutorService virtualTaskExecutor, GatewayCommandFutureManager gatewayCommandFutureManager)
			throws IOException {
		this.redisUtils = redisUtils;
		this.devicePropertySaveCmdExe = devicePropertySaveCmdExe;
		this.virtualTaskExecutor = virtualTaskExecutor;
		this.gatewayCommandFutureManager = gatewayCommandFutureManager;
		this.script = new DefaultRedisScript<>(
				ResourceExtUtils.getResource("lua/set_properties.lua").getContentAsString(StandardCharsets.UTF_8),
				Long.class);
	}

	// @formatter:off
	@PulsarListeners(value = {
		@PulsarListener(
			topics = "persistent://${system-settings.tenant-code}/gateway/" + MqttMessageType.UP_REPORT_PROPERTIES_DEVICE_MESSAGE_TOPIC,
			subscriptionName = "${system-settings.tenant-code}",
			schemaType = SchemaType.BYTES,
			batch = true,
			ackMode = AckMode.BATCH,
			subscriptionType = SubscriptionType.Shared,
			consumerCustomizer = "mqttMessageConsumerCustomizer"
		)
	})
	public void handleIotUpReportPropertiesDeviceMessage(List<byte[]> messages) {
		if (CollectionExtUtils.isEmpty(messages)) {
			return;
		}
		List<Object> list = messages.stream().map(MqttForyFactory.INSTANCE::deserialize).toList();
		List<UpReportPropertiesDeviceMessage> deviceMessages = list.stream()
			.map(UpReportPropertiesDeviceMessage.class::cast)
			.toList();
		// 使用虚拟线程并发执行，但等待全部完成后再返回以保证 ACK 语义
		CompletableFuture<Void> cacheFuture = CompletableFuture.runAsync(() -> setPropertiesCache(list), virtualTaskExecutor);
		CompletableFuture<Void> dbFuture =  CompletableFuture.runAsync(() -> devicePropertySaveCmdExe.executeBatch(deviceMessages), virtualTaskExecutor);
		CompletableFuture.allOf(cacheFuture, dbFuture).join();
	}
	// @formatter:on

	// @formatter:off
	@PulsarListeners(value = {
		@PulsarListener(
			topics = "persistent://${system-settings.tenant-code}/gateway/" + MqttMessageType.UP_REPORT_PROPERTIES_GATEWAY_MESSAGE_TOPIC,
			subscriptionName = "${system-settings.tenant-code}",
			schemaType = SchemaType.BYTES,
			ackMode = AckMode.MANUAL,
			subscriptionType = SubscriptionType.Exclusive
		)
	})
	public void handleIotUpReportPropertiesGatewayMessage(byte[] message, Acknowledgement ack) {
		if (message == null) {
			return;
		}
			setPropertiesCache(Collections.singletonList(MqttForyFactory.INSTANCE.deserialize(message)));
			ack.acknowledge();
	}
	// @formatter:on

	// @formatter:off
	@PulsarListeners(value = {
		@PulsarListener(
			topics = "persistent://${system-settings.tenant-code}/gateway/" + MqttMessageType.UP_COMMAND_REPLY_GATEWAY_MESSAGE_TOPIC,
			subscriptionName = "${system-settings.tenant-code}",
			schemaType = SchemaType.BYTES,
			ackMode = AckMode.MANUAL,
			subscriptionType = SubscriptionType.Shared
		)
	})
	// @formatter:on
	public void handleUpCommandReplyGatewayMessage(byte[] msg, Acknowledgement ack) {
		if (MqttForyFactory.INSTANCE
			.deserialize(msg) instanceof UpCommandReplyGatewayMessage upCommandReplyGatewayMessage) {
			switch (Command.getByCode(upCommandReplyGatewayMessage.getCommand())) {
				case REBOOT_GATEWAY -> handleAsyncGatewayCommandReply(upCommandReplyGatewayMessage);
				case READ_DEVICE_PROPERTIES, WRITE_DEVICE_PROPERTIES ->
					handleGatewayCommandReply(upCommandReplyGatewayMessage);
			}
		}
		ack.acknowledge();
	}

	private void handleAsyncGatewayCommandReply(UpCommandReplyGatewayMessage upCommandReplyGatewayMessage) {

	}

	private void handleGatewayCommandReply(UpCommandReplyGatewayMessage upCommandReplyGatewayMessage) {
		CompletableFuture<UpCommandReplyGatewayMessage> future = gatewayCommandFutureManager
			.remove(upCommandReplyGatewayMessage.getRequestId());
		if (future != null) {
			future.complete(upCommandReplyGatewayMessage);
		}
	}

	private void setPropertiesCache(List<Object> list) {
		List<String> keys = new ArrayList<>(list.size());
		List<Object> args = new ArrayList<>(list.size() * 2);
		for (Object obj : list) {
			if (obj instanceof UpReportPropertiesGatewayMessage msg) {
				keys.add(RedisKeyUtils.getGatewayPropertiesKey(msg.getTenantCode(), msg.getGatewaySn()));
				args.add(msg.getTimestamp());
				args.add(ForyJsonUtils.toJsonStr(msg.getProperties()));
			}
			else if (obj instanceof UpReportPropertiesDeviceMessage msg) {
				keys.add(RedisKeyUtils.getDevicePropertiesKey(msg.getTenantCode(), msg.getDeviceSn()));
				args.add(msg.getTimestamp());
				args.add(ForyJsonUtils.toJsonStr(msg.getProperties()));
			}
		}
		if (keys.isEmpty()) {
			return;
		}
		Long changed = redisUtils.execute(script, keys, args.toArray());
		log.debug("Set properties cache changed:{}", changed);
	}

}
