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

package org.laokou.iot.gateway.config;

import org.jspecify.annotations.NonNull;
import org.laokou.common.context.util.UserUtils;
import org.laokou.common.core.util.CollectionExtUtils;
import org.laokou.common.core.util.ForyJsonUtils;
import org.laokou.common.i18n.util.RedisKeyUtils;
import org.laokou.common.redis.util.RedisUtils;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;
import java.util.Map;

/**
 * @author laokou
 */
public record GatewayStatusManager(RedisUtils redisUtils) {

	@SuppressWarnings({ "rawtypes" })
	public boolean isOffline(String gatewaySn) {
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

}
