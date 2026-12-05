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

package org.laokou.admin.menu.i18n.command;

import lombok.RequiredArgsConstructor;
import org.laokou.admin.menu.i18n.ability.I18nMenuDomainService;
import org.laokou.admin.menu.i18n.convertor.I18nMenuConvertor;
import org.laokou.admin.menu.i18n.dto.I18nMenuModifyCmd;
import org.laokou.admin.menu.i18n.factory.I18nMenuDomainFactory;
import org.laokou.admin.menu.i18n.model.I18nMenuA;
import org.laokou.common.domain.annotation.CommandLog;
import org.laokou.common.mybatisplus.util.TransactionalUtils;
import org.springframework.stereotype.Component;

/**
 * 修改国际化菜单命令执行器.
 *
 * @author laokou
 */
@Component
@RequiredArgsConstructor
public class I18nMenuModifyCmdExe {

	private final I18nMenuDomainService i18nMenuDomainService;

	private final TransactionalUtils transactionalUtils;

	@CommandLog
	public void executeVoid(I18nMenuModifyCmd cmd) {
		I18nMenuA i18nMenuA = I18nMenuDomainFactory.createI18nMenuA().create(I18nMenuConvertor.toEntity(cmd.getCo()));
		transactionalUtils.executeInTransaction(() -> {
			// 校验参数
			i18nMenuA.checkI18nMenuParam();
			i18nMenuDomainService.updateI18nMenu(i18nMenuA);
		}, "更新国际化菜单");
	}

}
