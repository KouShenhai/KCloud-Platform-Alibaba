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

package org.laokou.common.tenant.constant;

/**
 * @author laokou
 */
public final class DSConstants {

	public static final String IOT = "iot";

	public static final String MASTER = "master";

	public static final String DOMAIN = "domain";

	public static final String GENERATOR = "generator";

	public static final class IoT {

		private IoT() {
		}

		/**
		 * 网关表.
		 */
		public static final String GATEWAY_TABLE = "iot_gateway";

		/**
		 * 网关指令表.
		 */
		public static final String GATEWAY_COMMAND_TABLE = "iot_gateway_command";

		/**
		 * 会话表.
		 */
		public static final String SESSION_TABLE = "iot_session";

		/**
		 * 数据源表.
		 */
		public static final String SOURCE_TABLE = "iot_source";

		/**
		 * 物模型表.
		 */
		public static final String THING_MODEL_TABLE = "iot_thing_model";

		/**
		 * 产品类别表.
		 */
		public static final String PRODUCT_CATEGORY_TABLE = "iot_product_category";

		/**
		 * 产品表.
		 */
		public static final String PRODUCT_TABLE = "iot_product";

		/**
		 * 设备表.
		 */
		public static final String DEVICE_TABLE = "iot_device";

		/**
		 * 设备历史属性表.
		 */
		public static final String DEVICE_PROPERTY_TABLE = "iot_device_property";

	}

	public static final class Master {

		private Master() {
		}

		/**
		 * 菜单表.
		 */
		public static final String MENU_TABLE = "sys_menu";

		/**
		 * 用户表.
		 */
		public static final String USER_TABLE = "sys_user";

		/**
		 * 部门表.
		 */
		public static final String DEPT_TABLE = "sys_dept";

		/**
		 * 角色表.
		 */
		public static final String ROLE_TABLE = "sys_role";

		/**
		 * 用户角色表.
		 */
		public static final String USER_ROLE_TABLE = "sys_user_role";

		/**
		 * 角色菜单表.
		 */
		public static final String ROLE_MENU_TABLE = "sys_role_menu";

		/**
		 * 角色部门表.
		 */
		public static final String ROLE_DEPT_TABLE = "sys_role_dept";

		/**
		 * OSS表.
		 */
		public static final String OSS_TABLE = "sys_oss";

		/**
		 * OSS日志表.
		 */
		public static final String OSS_LOG_TABLE = "sys_oss_log";

		/**
		 * 租户表.
		 */
		public static final String TENANT_TABLE = "sys_tenant";

	}

	public static final class Domain {

		private Domain() {
		}

		/**
		 * 通知日志表.
		 */
		public static final String NOTICE_LOG_TABLE = "sys_notice_log";

		/**
		 * 登录日志表.
		 */
		public static final String LOGIN_LOG_TABLE = "sys_login_log";

		/**
		 * 操作日志表.
		 */
		public static final String OPERATE_LOG_TABLE = "sys_operate_log";

	}

	private DSConstants() {
	}

}
