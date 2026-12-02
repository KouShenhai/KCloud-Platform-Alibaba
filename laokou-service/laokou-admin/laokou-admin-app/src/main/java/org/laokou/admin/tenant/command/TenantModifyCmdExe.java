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

package org.laokou.admin.tenant.command;

import lombok.RequiredArgsConstructor;
import org.laokou.admin.tenant.ability.TenantDomainService;
import org.laokou.admin.tenant.convertor.TenantConvertor;
import org.laokou.admin.tenant.dto.TenantModifyCmd;
import org.laokou.common.domain.annotation.CommandLog;
import org.laokou.common.mybatisplus.util.TransactionalUtils;
import org.springframework.stereotype.Component;

/**
 * 修改租户命令执行器.
 *
 * @author laokou
 */
@Component
@RequiredArgsConstructor
public class TenantModifyCmdExe {

	private final TenantDomainService tenantDomainService;

	private final TransactionalUtils transactionalUtils;

	@CommandLog
	public void executeVoid(TenantModifyCmd cmd) {
		// 校验参数
		transactionalUtils.executeInTransaction(
				() -> tenantDomainService.updateTenant(TenantConvertor.toEntity(cmd.getCo())), "更新租户");
	}

}
