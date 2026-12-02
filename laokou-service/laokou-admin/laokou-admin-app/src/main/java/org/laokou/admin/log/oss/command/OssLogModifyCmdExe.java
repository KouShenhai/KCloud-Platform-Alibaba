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

package org.laokou.admin.log.oss.command;

import lombok.RequiredArgsConstructor;
import org.laokou.admin.log.oss.ability.OssLogDomainService;
import org.laokou.admin.log.oss.convertor.OssLogConvertor;
import org.laokou.admin.log.oss.dto.OssLogModifyCmd;
import org.laokou.common.domain.annotation.CommandLog;
import org.laokou.common.mybatisplus.util.TransactionalUtils;
import org.laokou.common.tenant.constant.DSConstants;
import org.springframework.stereotype.Component;

/**
 * 修改OSS日志命令执行器.
 *
 * @author laokou
 */
@Component
@RequiredArgsConstructor
public class OssLogModifyCmdExe {

	private final OssLogDomainService ossLogDomainService;

	private final TransactionalUtils transactionalUtils;

	@CommandLog
	public void executeVoid(OssLogModifyCmd cmd) {
		// 校验参数
		transactionalUtils.executeInTransaction(DSConstants.DOMAIN,
				() -> ossLogDomainService.updateOssLog(OssLogConvertor.toEntity(cmd.getCo())), "更新OSS日志");
	}

}
