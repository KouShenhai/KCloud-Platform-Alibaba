import {
	pageDevicePropertyHistory,
	type DeviceId,
	type DevicePropertyHistory,
	type DevicePropertyHistoryPageQry,
} from '@/services/iot/device';
import { useIntl } from '@@/exports';
import { ProTable } from '@ant-design/pro-components';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { Descriptions, message, Space, Tag, Typography } from 'antd';
import { useRef } from 'react';

type HistoryQueryParams = {
	current?: number;
	pageSize?: number;
	gatewaySn?: string;
	startDate?: string;
	endDate?: string;
};

type DevicePropertyHistoryTableProps = {
	deviceId: DeviceId;
	deviceSn?: string | null;
};

export const DevicePropertyHistoryTable = ({
	deviceId,
	deviceSn,
}: DevicePropertyHistoryTableProps) => {
	const intl = useIntl();
	const t = (id: string, values?: Record<string, any>) =>
		intl.formatMessage({ id }, values);
	const actionRef = useRef<ActionType | null>(null);

	const getPageQueryParam = (
		params: HistoryQueryParams,
	): DevicePropertyHistoryPageQry => {
		const pageSize = params.pageSize ?? 10;
		const pageNum = params.current ?? 1;
		return {
			deviceId,
			deviceSn: deviceSn || undefined,
			gatewaySn: params.gatewaySn?.trim() || undefined,
			pageSize,
			pageNum,
			pageIndex: pageSize * (pageNum - 1),
			params: {
				startTime: params.startDate
					? `${params.startDate} 00:00:00`
					: undefined,
				endTime: params.endDate
					? `${params.endDate} 23:59:59`
					: undefined,
			},
		};
	};

	const formatValue = (value: unknown) => {
		if (value === null || value === undefined) {
			return '—';
		}
		return typeof value === 'string' ? value : JSON.stringify(value);
	};

	const columns: ProColumns<DevicePropertyHistory>[] = [
		{
			title: t('common.number'),
			dataIndex: 'index',
			valueType: 'indexBorder',
			width: 75,
		},
		{
			title: t('iot.device.history.reportTime'),
			key: 'reportTime',
			dataIndex: 'reportTime',
			valueType: 'dateTime',
			hideInSearch: true,
			width: 170,
		},
		{
			title: t('iot.device.history.reportTime'),
			dataIndex: 'reportTimeRange',
			valueType: 'dateRange',
			hideInTable: true,
			fieldProps: {
				placeholder: [
					t('common.selectStartTime'),
					t('common.selectEndTime'),
				],
			},
			search: {
				transform: (value) => ({
					startDate: value[0],
					endDate: value[1],
				}),
			},
		},
		{
			title: t('iot.device.history.gatewaySn'),
			dataIndex: 'gatewaySn',
			valueType: 'text',
			width: 160,
			ellipsis: true,
		},
		{
			title: t('iot.device.history.properties'),
			dataIndex: 'properties',
			hideInSearch: true,
			render: (_, record) => {
				const entries = Object.entries(record?.properties ?? {});
				if (entries.length === 0) {
					return '—';
				}
				const previewEntries = entries.slice(0, 4);
				return (
					<Space size={[4, 4]} wrap>
						{previewEntries.map(([key, value]) => (
							<Tag key={key}>
								{key}: {formatValue(value)}
							</Tag>
						))}
						{entries.length > 4 && (
							<Tag color="blue">+{entries.length - 4}</Tag>
						)}
					</Space>
				);
			},
		},
	];

	return (
		<ProTable<DevicePropertyHistory, HistoryQueryParams>
			key={String(deviceId)}
			actionRef={actionRef}
			columns={columns}
			request={async (params) => {
				const res = await pageDevicePropertyHistory(
					getPageQueryParam(params),
				);
				if (res.code !== 'OK') {
					throw new Error(res.msg || t('iot.device.history.error'));
				}
				return {
					data: res.data?.records ?? [],
					total: Number(res.data?.total ?? 0),
					success: true,
				};
			}}
			onRequestError={() => {
				message.error(t('iot.device.history.error'));
			}}
			rowKey="id"
			pagination={{
				showQuickJumper: true,
				showSizeChanger: false,
				pageSize: 10,
			}}
			search={{
				layout: 'vertical',
				defaultCollapsed: true,
			}}
			locale={{ emptyText: t('iot.device.history.empty') }}
			expandable={{
				expandedRowRender: (record) => {
					const entries = Object.entries(record?.properties ?? {});
					if (entries.length === 0) {
						return (
							<Typography.Text type="secondary">
								{t('iot.device.preview.empty')}
							</Typography.Text>
						);
					}
					return (
						<Descriptions
							column={{ xs: 1, sm: 2, md: 3 }}
							size="small"
							bordered
							items={entries.map(([key, value]) => ({
								key,
								label: key,
								children: (
									<Typography.Text
										style={{ overflowWrap: 'anywhere' }}
									>
										{formatValue(value)}
									</Typography.Text>
								),
							}))}
						/>
					);
				},
			}}
			dateFormatter="string"
			toolbar={{
				title: t('iot.device.history.title'),
				tooltip: t('iot.device.history.title'),
			}}
		/>
	);
};
