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

package org.laokou.common.grpc.client.config;

import io.grpc.EquivalentAddressGroup;
import io.grpc.NameResolver;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author laokou
 */
class DiscoveryNameResolverTest {

	private DiscoveryClient discoveryClient;

	private NameResolver.Listener2 listener;

	private DiscoveryNameResolver resolver;

	private final String serviceId = "laokou-auth";

	@BeforeEach
	void setUp() {
		discoveryClient = Mockito.mock(DiscoveryClient.class);
		NameResolver.Args args = Mockito.mock(NameResolver.Args.class);
		listener = Mockito.mock(NameResolver.Listener2.class);

		Mockito.when(args.getServiceConfigParser()).thenReturn(Mockito.mock(NameResolver.ServiceConfigParser.class));

		resolver = new DiscoveryNameResolver(serviceId, "v1", discoveryClient);
	}

	@Test
	void testGetServiceAuthority() {
		Assertions.assertThat(resolver.getServiceAuthority()).isEqualTo(serviceId);
	}

	@Test
	void testStartAndResolve() throws InterruptedException {
		Map<String, String> metadata = new HashMap<>();
		metadata.put("grpc_port", "9091");
		ServiceInstance instance = new DefaultServiceInstance(serviceId + "-1", serviceId, "localhost", 9090, false,
				metadata);
		Mockito.when(discoveryClient.getInstances(serviceId)).thenReturn(List.of(instance));

		resolver.start(listener);

		// Wait for async execution
		Thread.sleep(200);

		ArgumentCaptor<NameResolver.ResolutionResult> resultCaptor = ArgumentCaptor
			.forClass(NameResolver.ResolutionResult.class);
		Mockito.verify(listener).onResult(resultCaptor.capture());

		NameResolver.ResolutionResult result = resultCaptor.getValue();
		List<EquivalentAddressGroup> list = result.getAddressesOrError().getValue();
		Assertions.assertThat(list).hasSize(1);
		Assertions.assertThat(list.getFirst().getAddresses().getFirst().toString()).contains("9091");
	}

	@Test
	void testResolveNoInstances() throws InterruptedException {
		Mockito.when(discoveryClient.getInstances(serviceId)).thenReturn(Collections.emptyList());

		resolver.start(listener);

		// Wait for async execution
		Thread.sleep(200);

		Mockito.verify(listener).onError(Mockito.any());
	}

	@Test
	void testRefresh() throws InterruptedException {
		Mockito.when(discoveryClient.getInstances(serviceId)).thenReturn(Collections.emptyList());
		resolver.start(listener);
		Thread.sleep(100);

		resolver.refresh();
		Thread.sleep(100);

		// verify called twice (start and refresh)
		Mockito.verify(discoveryClient, Mockito.times(2)).getInstances(serviceId);
	}

	@Test
	void testRefreshFromExternal() throws InterruptedException {
		Mockito.when(discoveryClient.getInstances(serviceId)).thenReturn(Collections.emptyList());
		resolver.start(listener);
		Thread.sleep(100);

		resolver.refreshFromExternal();
		Thread.sleep(100);

		Mockito.verify(discoveryClient, Mockito.times(2)).getInstances(serviceId);
	}

	@Test
	void testRefreshWithUnchangedAndUpdatedInstances() {
		Map<String, String> metadata = Map.of("grpc_port", "9091", "grpc_version", "v1");
		ServiceInstance instance1 = new DefaultServiceInstance(serviceId + "-1", serviceId, "127.0.0.1", 18000, false,
				metadata);
		ServiceInstance instance2 = new DefaultServiceInstance(serviceId + "-2", serviceId, "127.0.0.2", 18000, false,
				metadata);
		Mockito.when(discoveryClient.getInstances(serviceId)).thenReturn(List.of(instance1));

		resolver.start(listener);
		resolver.refresh();
		resolver.refresh();

		// Unchanged instances should not trigger duplicate onResult calls
		Mockito.verify(listener, Mockito.times(1)).onResult(Mockito.any());

		// Instance IP changes should trigger onResult with the new address
		Mockito.when(discoveryClient.getInstances(serviceId)).thenReturn(List.of(instance2));
		resolver.refresh();

		ArgumentCaptor<NameResolver.ResolutionResult> resultCaptor = ArgumentCaptor
			.forClass(NameResolver.ResolutionResult.class);
		Mockito.verify(listener, Mockito.times(2)).onResult(resultCaptor.capture());
		List<EquivalentAddressGroup> updatedAddresses = resultCaptor.getAllValues()
			.get(1)
			.getAddressesOrError()
			.getValue();
		Assertions.assertThat(updatedAddresses).hasSize(1);
		Assertions.assertThat(updatedAddresses.getFirst().getAddresses().getFirst().toString())
			.contains("127.0.0.2:9091");
	}

}
