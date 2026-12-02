/* eslint-disable */
import type { GatewayCommand } from '@/services/iot/gateway';
import { request } from '@umijs/max';

export type DeviceId = string | number;

export type DeviceProperties = {
	id?: DeviceId | null;
	sn?: string | null;
	name?: string | null;
	status?: number | null;
	gatewayId?: DeviceId | null;
	timestamp?: string | number | null;
	properties?: Record<string, unknown> | null;
};

export type DevicePropertyHistory = {
	id: DeviceId;
	deviceId?: DeviceId | null;
	deviceSn?: string | null;
	deviceName?: string | null;
	gatewaySn?: string | null;
	properties?: Record<string, unknown> | null;
	reportTime?: string | number | null;
	createTime?: string | number | null;
};

export type DevicePropertyHistoryPageQry = {
	deviceId?: DeviceId;
	deviceSn?: string;
	gatewaySn?: string;
	pageNum: number;
	pageSize: number;
	pageIndex: number;
	params?: {
		startTime?: string;
		endTime?: string;
	};
};

export type DeviceCommandPageQry = {
	deviceId: DeviceId;
	gatewayId?: DeviceId;
	pageNum: number;
	pageSize: number;
	pageIndex: number;
	command?: string;
	status?: number;
	replyStatus?: number;
	params?: {
		startTime?: string;
		endTime?: string;
	};
};

export type DeviceCommandReply = {
	payload?: Record<string, unknown> | null;
	message?: string | null;
};

type DeviceResponse<T> = {
	code: string;
	msg?: string;
	data?: T | null;
};

/** 修改设备 修改设备 PUT /api/v1/devices */
export async function modifyDevice(
	body: API.DeviceModifyCmd,
	options?: { [key: string]: any },
) {
	return request<any>('/api-proxy/iot/api/v1/devices', {
		method: 'PUT',
		headers: {
			'Content-Type': 'application/json',
		},
		data: body,
		...(options || {}),
	});
}

/** 保存设备 保存设备 POST /api/v1/devices */
export async function saveDevice(
	body: API.DeviceSaveCmd,
	requestId: string,
	options?: { [key: string]: any },
) {
	return request<any>('/api-proxy/iot/api/v1/devices', {
		method: 'POST',
		headers: {
			'request-id': requestId,
			'Content-Type': 'application/json',
		},
		data: body,
		...(options || {}),
	});
}

/** 删除设备 删除设备 DELETE /api/v1/devices */
export async function removeDevice(
	body: number[],
	options?: { [key: string]: any },
) {
	return request<any>('/api-proxy/iot/api/v1/devices', {
		method: 'DELETE',
		headers: {
			'Content-Type': 'application/json',
		},
		data: body,
		...(options || {}),
	});
}

/** 查看设备详情 查看设备详情 GET /api/v1/devices/${param0} */
export async function getDeviceById(
	// 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
	params: API.getByIdParams,
	options?: { [key: string]: any },
) {
	const { id: param0, ...queryParams } = params;
	return request<API.Result>(`/api-proxy/iot/api/v1/devices/${param0}`, {
		method: 'GET',
		params: { ...queryParams },
		...(options || {}),
	});
}

/** 查看设备实时属性 GET /api/v1/devices/${id}/properties */
export async function getDevicePropertiesById(
	{ id }: { id: DeviceId },
	options?: { [key: string]: any },
) {
	return request<DeviceResponse<DeviceProperties>>(
		`/api-proxy/iot/api/v1/devices/${id}/properties`,
		{
			method: 'GET',
			...(options || {}),
		},
	);
}

/** 分页查询设备历史属性 POST /api/v1/devices/properties/history/page */
export async function pageDevicePropertyHistory(
	body: DevicePropertyHistoryPageQry,
	options?: { [key: string]: any },
) {
	return request<
		DeviceResponse<{ records: DevicePropertyHistory[]; total: number | string }>
	>('/api-proxy/iot/api/v1/devices/properties/history/page', {
		method: 'POST',
		headers: {
			'Content-Type': 'application/json',
		},
		data: body,
		...(options || {}),
	});
}

/** 下发读取设备属性指令 POST /api/v1/devices/commands/read-device-properties-command */
export async function readDevicePropertiesCommand(
	body: API.DeviceDownCommandCmd,
	requestId: string,
	options?: { [key: string]: any },
) {
	return request<DeviceResponse<DeviceCommandReply>>(
		'/api-proxy/iot/api/v1/devices/commands/read-device-properties-command',
		{
			method: 'POST',
			headers: {
				'request-id': requestId,
				'Content-Type': 'application/json',
			},
			data: body,
			...(options || {}),
		},
	);
}

/** 下发写入设备属性指令 POST /api/v1/devices/commands/write-device-properties-command */
export async function writeDevicePropertiesCommand(
	body: API.DeviceDownCommandCmd,
	requestId: string,
	options?: { [key: string]: any },
) {
	return request<DeviceResponse<DeviceCommandReply>>(
		'/api-proxy/iot/api/v1/devices/commands/write-device-properties-command',
		{
			method: 'POST',
			headers: {
				'request-id': requestId,
				'Content-Type': 'application/json',
			},
			data: body,
			...(options || {}),
		},
	);
}

/** 分页查询设备指令列表 POST /api/v1/devices/commands/page */
export async function pageDeviceCommand(
	body: DeviceCommandPageQry,
	options?: { [key: string]: any },
) {
	return request<
		DeviceResponse<{ records: GatewayCommand[]; total: number | string }>
	>('/api-proxy/iot/api/v1/devices/commands/page', {
		method: 'POST',
		headers: {
			'Content-Type': 'application/json',
		},
		data: body,
		...(options || {}),
	});
}

/** 导出设备 导出设备 POST /api/v1/devices/export */
export async function exportDevice(
	body: API.DeviceExportCmd,
	options?: { [key: string]: any },
) {
	return request<any>('/api-proxy/iot/api/v1/devices/export', {
		method: 'POST',
		headers: {
			'Content-Type': 'application/json',
		},
		data: body,
		...(options || {}),
	});
}

/** 导入设备 导入设备 POST /api/v1/devices/import */
export async function importDevice(
	body: {},
	file?: File[],
	options?: { [key: string]: any },
) {
	const formData = new FormData();

	if (file) {
		file.forEach((f) => formData.append('file', f || ''));
	}

	Object.keys(body).forEach((ele) => {
		const item = (body as any)[ele];

		if (item !== undefined && item !== null) {
			if (typeof item === 'object' && !(item instanceof File)) {
				if (item instanceof Array) {
					item.forEach((f) => formData.append(ele, f || ''));
				} else {
					formData.append(ele, JSON.stringify(item));
				}
			} else {
				formData.append(ele, item);
			}
		}
	});

	return request<any>('/api-proxy/iot/api/v1/devices/import', {
		method: 'POST',
		data: formData,
		requestType: 'form',
		...(options || {}),
	});
}

/** 分页查询设备列表 分页查询设备列表 POST /api/v1/devices/page */
export async function pageDevice(
	body: API.DevicePageQry,
	options?: { [key: string]: any },
) {
	return request<API.Result>('/api-proxy/iot/api/v1/devices/page', {
		method: 'POST',
		headers: {
			'Content-Type': 'application/json',
		},
		data: body,
		...(options || {}),
	});
}
