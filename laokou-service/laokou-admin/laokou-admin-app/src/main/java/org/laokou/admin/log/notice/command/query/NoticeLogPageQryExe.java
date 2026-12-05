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

package org.laokou.admin.log.notice.command.query;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.laokou.admin.log.notice.convertor.NoticeLogConvertor;
import org.laokou.admin.log.notice.dto.NoticeLogPageQry;
import org.laokou.admin.log.notice.dto.clientobject.NoticeLogCO;
import org.laokou.admin.log.notice.gatewayimpl.database.NoticeLogMapper;
import org.laokou.admin.log.notice.gatewayimpl.database.dataobject.NoticeLogDO;
import org.laokou.common.i18n.dto.Page;
import org.laokou.common.i18n.dto.Result;
import org.laokou.common.tenant.constant.DSConstants;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 分页查询通知日志请求执行器.
 *
 * @author laokou
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NoticeLogPageQryExe {

	private final NoticeLogMapper adminNoticeLogMapper;

	public Result<Page<NoticeLogCO>> execute(NoticeLogPageQry qry) {
		try {
			DynamicDataSourceContextHolder.push(DSConstants.DOMAIN);
			List<NoticeLogDO> list = adminNoticeLogMapper.selectObjectPage(qry);
			long total = adminNoticeLogMapper.selectObjectCount(qry);
			return Result.ok(Page.create(NoticeLogConvertor.toClientObjects(list), total));
		}
		catch (Exception e) {
			log.error("查询通知日志列表失败，错误信息：{}", e.getMessage(), e);
			return Result.ok(Page.create(Collections.emptyList(), 0));
		}
		finally {
			DynamicDataSourceContextHolder.poll();
		}
	}

}
