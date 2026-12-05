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

package org.laokou.admin.role.command;

import lombok.RequiredArgsConstructor;
import org.laokou.admin.role.ability.RoleDomainService;
import org.laokou.admin.role.convertor.RoleConvertor;
import org.laokou.admin.role.dto.RoleModifyAuthorityCmd;
import org.laokou.admin.role.factory.RoleDomainFactory;
import org.laokou.admin.role.model.RoleA;
import org.laokou.admin.role.model.enums.OperateType;
import org.laokou.common.domain.annotation.CommandLog;
import org.laokou.common.mybatisplus.util.TransactionalUtils;
import org.springframework.stereotype.Component;

/**
 * 修改角色权限命令执行器.
 *
 * @author laokou
 */
@Component
@RequiredArgsConstructor
public class RoleModifyAuthorityCmdExe {

	private final RoleDomainService roleDomainService;

	private final TransactionalUtils transactionalUtils;

	@CommandLog
	public void executeVoid(RoleModifyAuthorityCmd cmd) throws InterruptedException {
		RoleA roleA = RoleDomainFactory.createRoleA()
			.create(RoleConvertor.toEntity(cmd.getCo()), OperateType.MODIFY_AUTHORITY);
		transactionalUtils.executeInTransaction(() -> {
			// 校验参数
			roleA.checkRoleParam();
			roleDomainService.updateAuthorityRole(roleA);
		}, "更新角色权限");
	}

}
