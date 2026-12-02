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

package org.laokou.iot.session.command;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pulsar.spring.core.PulsarTemplate;
import org.laokou.common.context.util.UserUtils;
import org.laokou.common.fory.config.ForyFactory;
import org.laokou.common.fory.constant.ForyConstants;
import org.laokou.common.mqtt.client.util.PulsarUtils;
import org.laokou.common.mybatisplus.util.TransactionalUtils;
import org.laokou.common.tenant.constant.DSConstants;
import org.laokou.iot.session.ability.SessionDomainService;
import org.laokou.iot.session.convertor.SessionConvertor;
import org.laokou.iot.session.dto.SessionCloseCmd;
import org.laokou.iot.session.dto.event.CloseSessionEvent;
import org.laokou.iot.session.factory.SessionDomainFactory;
import org.laokou.iot.session.model.SessionA;
import org.laokou.iot.session.model.enums.MqTopic;
import org.laokou.iot.session.model.enums.OperateType;
import org.laokou.iot.session.model.enums.State;
import org.springframework.stereotype.Component;

/**
 * 关闭会话命令执行器.
 *
 * @author laokou
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SessionCloseCmdExe {

	private final SessionDomainService sessionDomainService;

	private final TransactionalUtils transactionalUtils;

	private final PulsarTemplate<Object> pulsarTemplate;

	static {
		ForyFactory.INSTANCE.register(org.laokou.iot.session.dto.event.CloseSessionEvent.class, ForyConstants.C_250);
	}

	public void executeVoid(SessionCloseCmd cmd) {
		try {
			DynamicDataSourceContextHolder.push(DSConstants.IOT);
			SessionA sessionA = SessionDomainFactory.createSessionA()
				.create(SessionConvertor.toEntity(cmd.getId(), State.CLOSE), OperateType.CLOSE);
			// 校验参数
			sessionA.checkSessionParam();
			transactionalUtils.executeInTransaction(() -> sessionDomainService.updateSessionState(sessionA),
					"修改会话状态【关闭】");
			pulsarTemplate.sendAsync(
					PulsarUtils.getSessionTopic(UserUtils.getTenantCode(), MqTopic.CLOSE_SESSION_MESSAGE_TOPIC),
					ForyFactory.INSTANCE.serialize(new CloseSessionEvent(cmd.getId())));
		}
		finally {
			DynamicDataSourceContextHolder.clear();
		}
	}

}
