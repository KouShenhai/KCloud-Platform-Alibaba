import {
	DeviceCommandModal,
	type DeviceCommandMode,
} from './DeviceCommandModal';
import { DeviceCommandTable } from './DeviceCommandTable';
import { DevicePropertyHistoryTable } from './DevicePropertyHistoryTable';
import {
	getDevicePropertiesById,
	type DeviceId,
	type DeviceProperties,
} from '@/services/iot/device';
import { formatTimestamp } from '@/utils/format';
import { useAccess, useIntl } from '@@/exports';
import {
	EditOutlined,
	ReadOutlined,
	ReloadOutlined,
} from '@ant-design/icons';
import {
	Button,
	Descriptions,
	Drawer,
	Space,
	Table,
	Tabs,
	Tag,
	Typography,
} from 'antd';
import { useCallback, useEffect, useState } from 'react';

type DevicePreviewProps = {
	id: DeviceId;
	gatewayMap: Record<string, string>;
	gatewayOptions: { label: string; value: number | string }[];
	onClose: () => void;
};

export const DevicePreviewDrawer = ({
	id,
	gatewayMap,
	gatewayOptions,
	onClose,
}: DevicePreviewProps) => {
	const access = useAccess();
	const intl = useIntl();
	const t = (key: string) => intl.formatMessage({ id: key });
	const [snapshot, setSnapshot] = useState<DeviceProperties | null>(null);
	const [loading, setLoading] = useState(false);
	const [commandMode, setCommandMode] = useState<DeviceCommandMode | null>(
		null,
	);
	const [commandRefreshKey, setCommandRefreshKey] = useState(0);

	const loadRealtimeProperties = useCallback(() => {
		setLoading(true);
		getDevicePropertiesById({ id })
			.then(({ data }) => {
				if (data?.timestamp) {
					setSnapshot({
						...data,
						properties: {
							timestamp: formatTimestamp(data.timestamp),
							...(data.properties ?? {}),
						},
					});
				} else {
					setSnapshot(data ?? null);
				}
			})
			.catch((err) => {
				console.error(err);
			})
			.finally(() => {
				setLoading(false);
			});
	}, [id]);

	useEffect(() => {
		loadRealtimeProperties();
	}, [loadRealtimeProperties]);

	const rows = Object.entries(snapshot?.properties ?? {}).map(
		([name, value]) => ({ name, value }),
	);
	const isOnline = snapshot?.status === 0;
	const gatewayName =
		snapshot?.gatewayId !== undefined && snapshot?.gatewayId !== null
			? gatewayMap[String(snapshot.gatewayId)] ||
				String(snapshot.gatewayId)
			: '—';

	const tabItems = [
		{
			key: 'realtime',
			label: t('iot.device.preview.realtime'),
			children: (
				<Table
					size="small"
					rowKey="name"
					dataSource={rows}
					loading={loading}
					pagination={false}
					locale={{ emptyText: t('iot.device.preview.empty') }}
					columns={[
						{
							title: t('iot.device.preview.propertyName'),
							dataIndex: 'name',
							width: '35%',
						},
						{
							title: t('iot.device.preview.propertyValue'),
							dataIndex: 'value',
							render: (value: unknown) => (
								<Typography.Text
									style={{ overflowWrap: 'anywhere' }}
								>
									{typeof value === 'string'
										? value
										: JSON.stringify(value)}
								</Typography.Text>
							),
						},
					]}
				/>
			),
		},
		...(access.canDevicePropertyHistoryPage
			? [
					{
						key: 'history',
						label: t('iot.device.preview.history'),
						children: (
							<DevicePropertyHistoryTable
								key={`history-${id}`}
								deviceId={id}
								deviceSn={snapshot?.sn}
							/>
						),
					},
				]
			: []),
		...(access.canDeviceCommandPage
			? [
					{
						key: 'commands',
						label: t('iot.device.command.title'),
						children: (
							<DeviceCommandTable
								key={`commands-${id}`}
								deviceId={id}
								refreshKey={commandRefreshKey}
							/>
						),
					},
				]
			: []),
	];

	return (
		<>
			<Drawer
				open
				title={t('iot.device.preview.title')}
				width={1200}
				closable={false}
				keyboard={false}
				onClose={onClose}
				extra={
					<Space>
						<Button
							icon={<ReloadOutlined />}
							loading={loading}
							onClick={loadRealtimeProperties}
						>
							{t('iot.device.preview.refresh')}
						</Button>
						{access.canDownReadDevicePropertiesCommand &&
							snapshot && (
								<Button
									type="primary"
									ghost
									icon={<ReadOutlined />}
									onClick={() => setCommandMode('read')}
								>
									{t('iot.device.command.readButton')}
								</Button>
							)}
						{access.canDownWriteDevicePropertiesCommand &&
							snapshot && (
								<Button
									type="primary"
									icon={<EditOutlined />}
									onClick={() => setCommandMode('write')}
								>
									{t('iot.device.command.writeButton')}
								</Button>
							)}
					</Space>
				}
				styles={{ footer: { textAlign: 'right' } }}
				footer={
					<Button onClick={onClose}>{t('common.close')}</Button>
				}
			>
				{snapshot && (
					<>
						<Descriptions
							size="small"
							column={{ xs: 1, sm: 2, md: 4 }}
							items={[
								{
									key: 'sn',
									label: t('iot.device.sn'),
									children: snapshot.sn || '—',
								},
								{
									key: 'name',
									label: t('iot.device.name'),
									children: snapshot.name || '—',
								},
								{
									key: 'gateway',
									label: t('iot.device.gatewayId'),
									children: gatewayName,
								},
								{
									key: 'status',
									label: t('iot.device.status'),
									children: (
										<Tag color={isOnline ? 'green' : 'red'}>
											{t(
												isOnline
													? 'iot.device.status.online'
													: 'iot.device.status.offline',
											)}
										</Tag>
									),
								},
								{
									key: 'reportTime',
									label: t('iot.device.preview.reportTime'),
									children: snapshot.timestamp
										? formatTimestamp(snapshot.timestamp)
										: '—',
								},
							]}
						/>
						<Tabs items={tabItems} />
					</>
				)}
			</Drawer>

			{snapshot && commandMode && (
				<DeviceCommandModal
					open={Boolean(commandMode)}
					mode={commandMode}
					device={{
						id,
						sn: snapshot.sn,
						name: snapshot.name,
						gatewayId: snapshot.gatewayId,
					}}
					gatewayOptions={gatewayOptions}
					realtimePropertyKeys={Object.keys(
						snapshot.properties ?? {},
					)}
					onClose={() => setCommandMode(null)}
					onSuccess={() => {
						loadRealtimeProperties();
						setCommandRefreshKey((k) => k + 1);
					}}
				/>
			)}
		</>
	);
};
