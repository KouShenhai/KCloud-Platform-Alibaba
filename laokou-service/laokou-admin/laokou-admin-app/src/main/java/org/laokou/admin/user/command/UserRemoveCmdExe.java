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

package org.laokou.admin.user.command;

import lombok.RequiredArgsConstructor;
import org.laokou.admin.user.ability.UserDomainService;
import org.laokou.admin.user.convertor.UserConvertor;
import org.laokou.admin.user.dto.UserRemoveCmd;
import org.laokou.admin.user.factory.UserDomainFactory;
import org.laokou.admin.user.model.UserA;
import org.laokou.admin.user.model.enums.OperateType;
import org.laokou.common.domain.annotation.CommandLog;
import org.laokou.common.mybatisplus.util.TransactionalUtils;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * 删除用户命令执行器.
 *
 * @author laokou
 */
@Component
@RequiredArgsConstructor
public class UserRemoveCmdExe {

	private final UserDomainService userDomainService;

	private final TransactionalUtils transactionalUtils;

	@CommandLog
	public void executeVoid(UserRemoveCmd cmd) throws Exception {
		Long[] ids = cmd.getIds();
		UserA userA = UserDomainFactory.createUserA()
			.create(UserConvertor.toEntity(Arrays.asList(ids)), OperateType.REMOVE);
		transactionalUtils.executeInTransaction(() -> {
			// 校验用户参数
			userA.checkUserParam();
			userDomainService.deleteUser(ids);
		}, "删除用户");
	}

}
