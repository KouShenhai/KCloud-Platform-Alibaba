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

package org.laokou.iot.session.service;

import lombok.RequiredArgsConstructor;
import org.laokou.common.i18n.dto.Page;
import org.laokou.common.i18n.dto.Result;
import org.laokou.iot.session.api.SessionsServiceI;
import org.laokou.iot.session.command.SessionCloseCmdExe;
import org.laokou.iot.session.command.SessionModifyCmdExe;
import org.laokou.iot.session.command.SessionOpenCmdExe;
import org.laokou.iot.session.command.SessionRemoveCmdExe;
import org.laokou.iot.session.command.SessionSaveCmdExe;
import org.laokou.iot.session.command.query.SessionGetQryExe;
import org.laokou.iot.session.command.query.SessionListQryExe;
import org.laokou.iot.session.command.query.SessionPageQryExe;
import org.laokou.iot.session.dto.SessionCloseCmd;
import org.laokou.iot.session.dto.SessionGetQry;
import org.laokou.iot.session.dto.SessionModifyCmd;
import org.laokou.iot.session.dto.SessionOpenCmd;
import org.laokou.iot.session.dto.SessionPageQry;
import org.laokou.iot.session.dto.SessionRemoveCmd;
import org.laokou.iot.session.dto.SessionSaveCmd;
import org.laokou.iot.session.dto.clientobject.SessionCO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 会话接口实现类.
 *
 * @author laokou
 */
@Service
@RequiredArgsConstructor
public class SessionsServiceImpl implements SessionsServiceI {

	private final SessionSaveCmdExe sessionSaveCmdExe;

	private final SessionModifyCmdExe sessionModifyCmdExe;

	private final SessionRemoveCmdExe sessionRemoveCmdExe;

	private final SessionPageQryExe sessionPageQryExe;

	private final SessionGetQryExe sessionGetQryExe;

	private final SessionOpenCmdExe sessionOpenCmdExe;

	private final SessionCloseCmdExe sessionCloseCmdExe;

	private final SessionListQryExe sessionListQryExe;

	@Override
	public void openSession(SessionOpenCmd cmd) {
		sessionOpenCmdExe.executeVoid(cmd);
	}

	@Override
	public void closeSession(SessionCloseCmd cmd) {
		sessionCloseCmdExe.executeVoid(cmd);
	}

	@Override
	public void saveSession(SessionSaveCmd cmd) {
		sessionSaveCmdExe.executeVoid(cmd);
	}

	@Override
	public void modifySession(SessionModifyCmd cmd) {
		sessionModifyCmdExe.executeVoid(cmd);
	}

	@Override
	public void removeSession(SessionRemoveCmd cmd) {
		sessionRemoveCmdExe.executeVoid(cmd);
	}

	@Override
	public Result<Page<SessionCO>> pageSession(SessionPageQry qry) {
		return sessionPageQryExe.execute(qry);
	}

	@Override
	public Result<List<SessionCO>> listSession() {
		return sessionListQryExe.execute();
	}

	@Override
	public Result<SessionCO> getSessionById(SessionGetQry qry) {
		return sessionGetQryExe.execute(qry);
	}

}
