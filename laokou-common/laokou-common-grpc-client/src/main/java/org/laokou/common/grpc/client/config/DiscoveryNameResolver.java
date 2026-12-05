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

import io.grpc.Attributes;
import io.grpc.EquivalentAddressGroup;
import io.grpc.NameResolver;
import io.grpc.Status;
import io.grpc.StatusOr;
import org.laokou.common.core.util.CollectionExtUtils;
import org.laokou.common.i18n.util.ObjectUtils;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * @author laokou
 */
final class DiscoveryNameResolver extends NameResolver {

	private final String serviceId;

	private final String version;

	private final DiscoveryClient discoveryClient;

	private final List<ServiceInstance> serviceInstances;

	private final AtomicBoolean resolving;

	private Listener2 listener;

	public DiscoveryNameResolver(String serviceId, String version, DiscoveryClient discoveryClient) {
		this.serviceId = serviceId;
		this.version = version;
		this.discoveryClient = discoveryClient;
		this.serviceInstances = new CopyOnWriteArrayList<>();
		this.resolving = new AtomicBoolean(false);
	}

	@Override
	public String getServiceAuthority() {
		return serviceId;
	}

	@Override
	public void shutdown() {
		this.serviceInstances.clear();
	}

	@Override
	public void start(Listener2 listener2) {
		this.listener = listener2;
		resolve();
	}

	@Override
	public void refresh() {
		resolve();
	}

	public void refreshFromExternal() {
		if (ObjectUtils.isNotNull(listener)) {
			resolve();
		}
	}

	private void resolve() {
		if (this.resolving.compareAndSet(false, true)) {
			try {
				resolveInternal();
			}
			finally {
				this.resolving.set(false);
			}
		}
	}

	private void resolveInternal() {
		List<ServiceInstance> newServiceInstanceList = this.discoveryClient.getInstances(this.serviceId)
			.stream()
			.filter(item -> ObjectUtils.equals(version, getGrpcVersion(item)))
			.toList();
		if (CollectionExtUtils.isEmpty(newServiceInstanceList)) {
			this.serviceInstances.clear();
			listener.onError(Status.UNAVAILABLE.withDescription("No servers found for " + serviceId));
			return;
		}
		if (!isUpdateServiceInstance(serviceInstances, newServiceInstanceList)) {
			return;
		}
		this.serviceInstances.clear();
		this.serviceInstances.addAll(newServiceInstanceList);
		this.listener.onResult(ResolutionResult.newBuilder()
			.setAddressesOrError(StatusOr.fromValue(toAddresses(newServiceInstanceList)))
			.build());
	}

	private boolean isUpdateServiceInstance(List<ServiceInstance> serviceInstances,
			List<ServiceInstance> newServiceInstanceList) {
		if (serviceInstances.size() != newServiceInstanceList.size()) {
			return true;
		}
		Set<String> oldSet = serviceInstances.stream().map(this::getAddressStr).collect(Collectors.toSet());
		Set<String> newSet = newServiceInstanceList.stream().map(this::getAddressStr).collect(Collectors.toSet());
		return !ObjectUtils.equals(oldSet, newSet);
	}

	private List<EquivalentAddressGroup> toAddresses(List<ServiceInstance> newServiceInstanceList) {
		List<EquivalentAddressGroup> addresses = new ArrayList<>(newServiceInstanceList.size());
		for (ServiceInstance serviceInstance : newServiceInstanceList) {
			addresses.add(toAddress(serviceInstance));
		}
		return addresses;
	}

	private EquivalentAddressGroup toAddress(ServiceInstance serviceInstance) {
		String host = serviceInstance.getHost();
		int port = getGrpcPost(serviceInstance);
		return new EquivalentAddressGroup(new InetSocketAddress(host, port), getAttributes(serviceInstance));
	}

	private Attributes getAttributes(ServiceInstance serviceInstance) {
		return Attributes.newBuilder()
			.set(Attributes.Key.create("serviceId"), serviceId)
			.set(Attributes.Key.create("instanceId"), serviceInstance.getInstanceId())
			.build();
	}

	private String getAddressStr(ServiceInstance serviceInstance) {
		return serviceInstance.getHost() + ":" + getGrpcPost(serviceInstance);
	}

	private int getGrpcPost(ServiceInstance serviceInstance) {
		Map<String, String> metadata = serviceInstance.getMetadata();
		if (ObjectUtils.isNotNull(metadata) && !metadata.isEmpty()) {
			return Integer.parseInt(metadata.getOrDefault("grpc_port", "9090"));
		}
		return 9090;
	}

	private String getGrpcVersion(ServiceInstance serviceInstance) {
		Map<String, String> metadata = serviceInstance.getMetadata();
		if (ObjectUtils.isNotNull(metadata) && !metadata.isEmpty()) {
			return metadata.getOrDefault("grpc_version", "v1");
		}
		return "v1";
	}

}
