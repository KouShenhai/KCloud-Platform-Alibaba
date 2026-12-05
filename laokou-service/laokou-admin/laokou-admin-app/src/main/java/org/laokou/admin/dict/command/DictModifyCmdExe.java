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

package org.laokou.admin.dict.command;

import lombok.RequiredArgsConstructor;
import org.laokou.admin.dict.dto.DictModifyCmd;
import org.laokou.admin.dict.factory.DictDomainFactory;
import org.laokou.admin.dict.model.DictA;
import org.laokou.common.domain.annotation.CommandLog;
import org.laokou.common.mybatisplus.util.TransactionalUtils;
import org.springframework.stereotype.Component;
import org.laokou.admin.dict.convertor.DictConvertor;
import org.laokou.admin.dict.ability.DictDomainService;

/**
 * 修改字典命令执行器.
 *
 * @author laokou
 */
@Component
@RequiredArgsConstructor
public class DictModifyCmdExe {

	private final DictDomainService dictDomainService;

	private final TransactionalUtils transactionalUtils;

	@CommandLog
	public void executeVoid(DictModifyCmd cmd) {
		DictA dictA = DictDomainFactory.createDictA().create(DictConvertor.toEntity(cmd.getCo()));
		transactionalUtils.executeInTransaction(() -> {
			// 校验参数
			dictA.checkDictParam();
			dictDomainService.updateDict(dictA);
		}, "更新字典");
	}

}
