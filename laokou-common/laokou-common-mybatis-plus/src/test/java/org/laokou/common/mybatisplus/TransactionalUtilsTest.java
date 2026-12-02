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

package org.laokou.common.mybatisplus;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.laokou.common.i18n.util.InstantUtils;
import org.laokou.common.mybatisplus.util.TransactionalUtils;
import org.laokou.common.testcontainers.util.DockerImageNames;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestConstructor;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;

/**
 * @author laokou
 */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@RequiredArgsConstructor
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class TransactionalUtilsTest {

	private final TestUserMapper testUserMapper;

	private final TransactionalUtils transactionalUtils;

	@Container
	static PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageNames.postgresql()).withUsername("root")
		.withPassword("laokou123")
		.withInitScripts("init.sql")
		.withDatabaseName("kcloud_platform_test");

	@DynamicPropertySource
	static void configureProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.dynamic.datasource.master.url", postgres::getJdbcUrl);
	}

	@Test
	void test_withoutResult() {
		Assertions.assertThatNoException()
			.isThrownBy(() -> transactionalUtils.executeInTransaction(() -> testUserMapper.insert(getTestUserDO()),
					"保存测试用户"));
		Assertions
			.assertThat(testUserMapper.selectCount(
					Wrappers.lambdaQuery(MybatisUtilsTest.TestUserDO.class).eq(MybatisUtilsTest.TestUserDO::getId, 9L)))
			.isEqualTo(1);
		transactionalUtils.executeInTransaction("master", () -> testUserMapper.deleteTestUser(List.of(9L)), "删除测试用户");
		Assertions
			.assertThat(testUserMapper.selectCount(
					Wrappers.lambdaQuery(MybatisUtilsTest.TestUserDO.class).eq(MybatisUtilsTest.TestUserDO::getId, 9L)))
			.isZero();
	}

	private MybatisUtilsTest.TestUserDO getTestUserDO() {
		MybatisUtilsTest.TestUserDO testUserDO = new MybatisUtilsTest.TestUserDO();
		testUserDO.setName("李四");
		testUserDO.setCreator(1L);
		testUserDO.setEditor(1L);
		testUserDO.setCreateTime(InstantUtils.now());
		testUserDO.setUpdateTime(InstantUtils.now());
		testUserDO.setVersion(0);
		testUserDO.setTenantId(1L);
		testUserDO.setDeptId(1L);
		testUserDO.setDelFlag(0);
		testUserDO.setId(9L);
		return testUserDO;
	}

}
