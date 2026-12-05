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

package org.laokou.iot.gateway.command;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import io.netty.handler.codec.mqtt.MqttQoS;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.laokou.common.context.util.UserUtils;
import org.laokou.common.core.util.CollectionExtUtils;
import org.laokou.common.core.util.ForyJsonUtils;
import org.laokou.common.domain.annotation.CommandLog;
import org.laokou.common.i18n.common.exception.BizException;
import org.laokou.common.i18n.common.exception.GlobalException;
import org.laokou.common.i18n.util.RedisKeyUtils;
import org.laokou.common.mqtt.client.GatewayCommandFutureManager;
import org.laokou.common.mqtt.client.MqttClientManager;
import org.laokou.common.mqtt.client.MqttForyFactory;
import org.laokou.common.mqtt.client.SpringMqttClientProperties;
import org.laokou.common.mqtt.client.message.UpCommandReplyGatewayMessage;
import org.laokou.common.mybatisplus.util.TransactionalUtils;
import org.laokou.common.redis.util.RedisUtils;
import org.laokou.common.tenant.constant.DSConstants;
import org.laokou.iot.device.gatewayimpl.database.DeviceMapper;
import org.laokou.iot.device.gatewayimpl.database.dataobject.DeviceDO;
import org.laokou.iot.gateway.ability.GatewayDomainService;
import org.laokou.iot.gateway.convertor.GatewayConvertor;
import org.laokou.iot.gateway.dto.GatewayDownCommandCmd;
import org.laokou.iot.gateway.dto.clientobject.GatewayCommandReplyCO;
import org.laokou.iot.gateway.factory.GatewayDomainFactory;
import org.laokou.iot.gateway.gatewayimpl.database.GatewayMapper;
import org.laokou.iot.gateway.gatewayimpl.database.dataobject.GatewayDO;
import org.laokou.iot.gateway.model.GatewayCommandA;
import org.laokou.iot.gateway.model.enums.ExecMode;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * @author laokou
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GatewayDownCommandCmdExe {

	private final GatewayMapper gatewayMapper;

	private final DeviceMapper deviceMapper;

	private final TransactionalUtils transactionalUtils;

	private final GatewayDomainService gatewayDomainService;

	private final MqttClientManager mqttClientManager;

	private final SpringMqttClientProperties springMqttClientProperties;

	private final GatewayCommandFutureManager gatewayCommandFutureManager;

	private final ExecutorService virtualThreadExecutor;

	private final RedisUtils redisUtils;

	@CommandLog
	public CompletableFuture<GatewayCommandReplyCO> execute(GatewayDownCommandCmd cmd)
			throws ExecutionException, InterruptedException, TimeoutException {
		try {
			DynamicDataSourceContextHolder.push(DSConstants.IOT);
			GatewayDO gatewayDO = getGateway(cmd.getGatewayId());
			DeviceDO deviceDO = getDevice(cmd.getDeviceId());
			GatewayCommandA gatewayCommandA = GatewayDomainFactory.createGatewayCommandA()
				.create(GatewayConvertor.toEntity(gatewayDO, deviceDO, cmd.getCommand(), cmd.getParam(),
						springMqttClientProperties));
			// 校验类型
			gatewayCommandA.checkCommand();
			// 判断网关状态
			if (isGatewayOffline(gatewayDO.getSn())) {
				return CompletableFuture.completedFuture(new GatewayCommandReplyCO(null, "网关已离线"))
					.whenCompleteAsync((_, _) -> createGatewayCommand(new UpCommandReplyGatewayMessage(),
							gatewayCommandA, "网关已离线"));
			}
			return switch (ExecMode.getByCode(cmd.getExecMode())) {
				case SYNC -> doDown(gatewayCommandA, gatewayDO, cmd);
				case ASYNC -> doAsyncDown();
			};
		}
		catch (GlobalException gex) {
			throw gex;
		}
		catch (Exception ex) {
			log.error("下发网关指令失败，错误信息：{}", ex.getMessage(), ex);
			throw ex;
		}
		finally {
			DynamicDataSourceContextHolder.clear();
		}
	}

	private void createGatewayCommand(UpCommandReplyGatewayMessage reply, GatewayCommandA gatewayCommandA,
			String message) {
		gatewayCommandA.getReplyInfo(reply.getPayload(), reply.getMessage(), reply.getTimestamp(), message);
		transactionalUtils.executeInTransaction(DSConstants.IOT,
				() -> gatewayDomainService.createGatewayCommand(gatewayCommandA), "创建网关指令");
	}

	@SuppressWarnings({ "rawtypes" })
	private boolean isGatewayOffline(String gatewaySn) {
		String gatewayPropertiesKey = RedisKeyUtils.getGatewayPropertiesKey(UserUtils.getTenantCode(), gatewaySn);
		DefaultRedisScript<@NonNull List> script = new DefaultRedisScript<>(
				"return redis.call('HMGET', KEYS[1], 'timestamp', 'data')", List.class);
		List<?> values = redisUtils.redisTemplate().execute(script, List.of(gatewayPropertiesKey));
		if (CollectionExtUtils.isNotEmpty(values) && values.getFirst() instanceof String str1
				&& values.get(1) instanceof String str2) {
			Map map = ForyJsonUtils.toBean(str2, Map.class);
			long timestamp = Long.parseLong(str1);
			long interval = (long) map.get("interval");
			return System.currentTimeMillis() > timestamp + interval * 1000L;
		}
		return true;
	}

	private GatewayDO getGateway(Long gatewayId) {
		if (gatewayId == null) {
			throw new BizException("B_Gateway_IdIsNull", "网关ID不能为空");
		}
		GatewayDO gatewayDO = gatewayMapper.selectById(gatewayId);
		if (gatewayDO == null) {
			throw new BizException("B_Gateway_NotFound", "网关不存在");
		}
		return gatewayDO;
	}

	private DeviceDO getDevice(Long deviceId) {
		if (deviceId == null) {
			return null;
		}
		DeviceDO deviceDO = deviceMapper.selectById(deviceId);
		if (deviceDO == null) {
			throw new BizException("B_Device_NotFound", "设备不存在");
		}
		return deviceDO;
	}

	private CompletableFuture<GatewayCommandReplyCO> doAsyncDown() {
		return CompletableFuture.completedFuture(new GatewayCommandReplyCO(Collections.emptyMap(), "指令已下发"));
	}

	private CompletableFuture<GatewayCommandReplyCO> doDown(GatewayCommandA gatewayCommandA, GatewayDO gatewayDO,
			GatewayDownCommandCmd cmd) {
		// 监听回复指令
		CompletableFuture<UpCommandReplyGatewayMessage> future = gatewayCommandFutureManager
			.put(gatewayCommandA.getId(), new CompletableFuture<>())
			.completeOnTimeout(GatewayConvertor.toMessage(), springMqttClientProperties.getCommandReplyTimeoutSeconds(),
					TimeUnit.SECONDS)
			.whenComplete((_, _) -> gatewayCommandFutureManager.remove(gatewayCommandA.getId()));
		// 发布 MQTT 消息
		return CompletableFuture.runAsync(
				() -> mqttClientManager.publish(gatewayDO.getSessionId(),
						gatewayCommandA.getGatewayCommandE().getTopic(),
						MqttForyFactory.INSTANCE.serialize(GatewayConvertor.toMessage(gatewayCommandA,
								springMqttClientProperties, cmd.getParam())),
						MqttQoS.AT_LEAST_ONCE),
				virtualThreadExecutor)
			.whenComplete((_, err) -> {
				if (err != null) {
					future.completeExceptionally(err);
				}
			})
			.whenCompleteAsync((_, err) -> {
				if (err != null) {
					createGatewayCommand(new UpCommandReplyGatewayMessage(), gatewayCommandA,
							err.getCause().getMessage());
				}
			}, virtualThreadExecutor)
			.thenCompose(_ -> future)
			.thenApplyAsync(reply -> {
				virtualThreadExecutor.execute(() -> createGatewayCommand(reply, gatewayCommandA, null));
				return new GatewayCommandReplyCO(reply.getPayload(), reply.getMessage());
			}, virtualThreadExecutor);
	}

}
