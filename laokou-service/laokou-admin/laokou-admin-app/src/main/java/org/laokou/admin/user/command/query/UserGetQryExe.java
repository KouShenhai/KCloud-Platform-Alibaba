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

package org.laokou.admin.user.command.query;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import lombok.RequiredArgsConstructor;
import org.laokou.admin.log.oss.gatewayimpl.database.OssLogMapper;
import org.laokou.admin.log.oss.gatewayimpl.database.dataobject.OssLogDO;
import org.laokou.admin.user.convertor.UserConvertor;
import org.laokou.admin.user.dto.UserGetQry;
import org.laokou.admin.user.dto.clientobject.UserCO;
import org.laokou.admin.user.gatewayimpl.database.UserMapper;
import org.laokou.admin.user.gatewayimpl.database.UserRoleMapper;
import org.laokou.common.i18n.dto.Result;
import org.laokou.common.i18n.util.ObjectUtils;
import org.laokou.common.tenant.constant.DSConstants;
import org.springframework.stereotype.Component;

/**
 * 查看用户请求执行器.
 *
 * @author laokou
 */
@Component
@RequiredArgsConstructor
public class UserGetQryExe {

	private final UserMapper userMapper;

	private final UserRoleMapper userRoleMapper;

	private final OssLogMapper adminOssLogMapper;

	public Result<UserCO> execute(UserGetQry qry) throws Exception {
		UserCO userCO = UserConvertor.toClientObject(userMapper.selectById(qry.getId()));
		userCO.setRoleIds(userRoleMapper.selectRoleIdsByUserId(qry.getId()));
		userCO.setAvatarUrl(getAvatarUrl(userCO.getAvatar()));
		return Result.ok(userCO);
	}

	private String getAvatarUrl(Long avatar) {
		try {
			DynamicDataSourceContextHolder.push(DSConstants.DOMAIN);
			OssLogDO ossLogDO = adminOssLogMapper.selectById(avatar);
			if (ObjectUtils.isNotNull(ossLogDO)) {
				return ossLogDO.getUrl();
			}
			return null;
		}
		finally {
			DynamicDataSourceContextHolder.poll();
		}
	}

}
