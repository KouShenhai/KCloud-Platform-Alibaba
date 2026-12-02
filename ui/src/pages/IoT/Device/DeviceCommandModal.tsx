import {
	readDevicePropertiesCommand,
	writeDevicePropertiesCommand,
	type DeviceCommandReply,
	type DeviceId,
} from '@/services/iot/device';
import { pageThingModel } from '@/services/iot/thingModel';
import { useIntl } from '@@/exports';
import {
	ModalForm,
	ProFormList,
	ProFormSelect,
	ProFormText,
} from '@ant-design/pro-components';
import { Alert, Col, message, Row, Table, Typography } from 'antd';
import React, { useEffect, useMemo, useState } from 'react';
import { v7 as uuidV7 } from 'uuid';

export type DeviceCommandMode = 'read' | 'write';

interface DeviceCommandModalProps {
	open: boolean;
	mode: DeviceCommandMode;
	device: {
		id: DeviceId;
		sn?: string | null;
		name?: string | null;
		gatewayId?: DeviceId | null;
	};
	gatewayOptions: { label: string; value: number | string }[];
	realtimePropertyKeys?: string[];
	onClose: () => void;
	onSuccess?: () => void;
}

const parsePropertyValue = (raw: string): unknown => {
	const trimmed = raw.trim();
	if (trimmed === 'true') return true;
	if (trimmed === 'false') return false;
	if (trimmed !== '' && !Number.isNaN(Number(trimmed))) {
		return Number(trimmed);
	}
	if (
		(trimmed.startsWith('{') && trimmed.endsWith('}')) ||
		(trimmed.startsWith('[') && trimmed.endsWith(']'))
	) {
		try {
			return JSON.parse(trimmed);
		} catch {
			return raw;
		}
	}
	return raw;
};

export const DeviceCommandModal: React.FC<DeviceCommandModalProps> = ({
	open,
	mode,
	device,
	gatewayOptions,
	realtimePropertyKeys = [],
	onClose,
	onSuccess,
}) => {
	const intl = useIntl();
	const t = (id: string, values?: Record<string, any>) =>
		intl.formatMessage({ id }, values);
	const [submitting, setSubmitting] = useState(false);
	const [thingModelOptions, setThingModelOptions] = useState<
		{ label: string; value: string }[]
	>([]);
	const [reply, setReply] = useState<DeviceCommandReply | null>(null);

	useEffect(() => {
		if (!open) {
			setReply(null);
			return;
		}
		pageThingModel({
			pageNum: 1,
			pageSize: 500,
			pageIndex: 0,
		})
			.then((res) => {
				const records = res?.data?.records || [];
				setThingModelOptions(
					records.map((item: any) => ({
						label: item?.name
							? `${item.name} (${item.code})`
							: item?.code,
						value: item?.code,
					})),
				);
			})
			.catch(console.log);
	}, [open]);

	const propertyOptions = useMemo(() => {
		const map = new Map<string, { label: string; value: string }>();
		thingModelOptions.forEach((opt) => {
			if (opt.value) {
				map.set(opt.value, opt);
			}
		});
		realtimePropertyKeys.forEach((key) => {
			if (key && key !== 'timestamp' && !map.has(key)) {
				map.set(key, { label: key, value: key });
			}
		});
		return Array.from(map.values());
	}, [thingModelOptions, realtimePropertyKeys]);

	const replyRows = useMemo(() => {
		return Object.entries(reply?.payload ?? {}).map(([name, value]) => ({
			name,
			value,
		}));
	}, [reply]);

	return (
		<ModalForm
			open={open}
			title={
				mode === 'read'
					? `${t('iot.device.command.readTitle')} - ${device.name || device.sn || device.id}`
					: `${t('iot.device.command.writeTitle')} - ${device.name || device.sn || device.id}`
			}
			width={680}
			modalProps={{
				destroyOnClose: true,
				maskClosable: false,
				onCancel: onClose,
			}}
			initialValues={{
				gatewayId: device.gatewayId ?? undefined,
				properties: [],
				writeItems: [{ code: '', value: '' }],
			}}
			submitter={{
				submitButtonProps: {
					loading: submitting,
				},
			}}
			onFinish={async (values) => {
				setSubmitting(true);
				setReply(null);
				const requestId = uuidV7();
				try {
					if (mode === 'read') {
						const propsList: string[] = Array.isArray(
							values.properties,
						)
							? values.properties
									.map((p: string) => p?.trim())
									.filter(Boolean)
							: [];
						const res = await readDevicePropertiesCommand(
							{
								deviceId: Number(device.id),
								gatewayId: values.gatewayId
									? Number(values.gatewayId)
									: undefined,
								command: 'read_device_properties',
								param:
									propsList.length > 0
										? { properties: propsList }
										: {},
							},
							requestId,
						);
						const data = res?.data;
						setReply(data ?? null);
						if (data?.message === 'OK') {
							message.success(
								t('iot.device.command.readSuccess'),
							);
						} else if (data?.message) {
							message.error(data.message);
						}
						onSuccess?.();
						return false;
					} else {
						const param: Record<string, unknown> = {};
						(values.writeItems || []).forEach((item: any) => {
							const code = item?.code?.trim();
							if (code) {
								param[code] = parsePropertyValue(
									String(item?.value ?? ''),
								);
							}
						});
						const res = await writeDevicePropertiesCommand(
							{
								deviceId: Number(device.id),
								gatewayId: values.gatewayId
									? Number(values.gatewayId)
									: undefined,
								command: 'write_device_properties',
								param,
							},
							requestId,
						);
						const data = res?.data;
						setReply(data ?? null);
						if (data?.message === 'OK') {
							message.success(
								t('iot.device.command.writeSuccess'),
							);
							onSuccess?.();
							onClose();
							return true;
						}
						if (data?.message) {
							message.error(data.message);
						}
						onSuccess?.();
						return false;
					}
				} finally {
					setSubmitting(false);
				}
			}}
		>
			<ProFormSelect
				name="gatewayId"
				label={t('iot.device.gatewayId')}
				placeholder={t('iot.device.placeholder.gatewayId')}
				options={gatewayOptions}
				rules={[
					{
						required: true,
						message: t('iot.device.required.gatewayId'),
					},
				]}
			/>

			{mode === 'read' ? (
				<ProFormSelect
					name="properties"
					label={t('iot.device.command.properties')}
					placeholder={t('iot.device.command.placeholder.properties')}
					mode="tags"
					options={propertyOptions}
				/>
			) : (
				<ProFormList
					name="writeItems"
					label={t('iot.device.command.writeItems')}
					copyIconProps={false}
					creatorButtonProps={{
						creatorButtonText: t('iot.device.command.addItem'),
					}}
					rules={[
						{
							validator: async (_, value) => {
								if (!value || value.length === 0) {
									throw new Error(
										t(
											'iot.device.command.required.writeItems',
										),
									);
								}
							},
						},
					]}
				>
					<Row gutter={16}>
						<Col span={12}>
							<ProFormSelect
								name="code"
								label={t('iot.device.command.propertyCode')}
								placeholder={t(
									'iot.device.command.placeholder.propertyCode',
								)}
								options={propertyOptions}
								showSearch
								fieldProps={{
									allowClear: true,
								}}
								rules={[
									{
										required: true,
										message: t(
											'iot.device.command.required.propertyCode',
										),
									},
								]}
							/>
						</Col>
						<Col span={12}>
							<ProFormText
								name="value"
								label={t('iot.device.command.propertyValue')}
								placeholder={t(
									'iot.device.command.placeholder.propertyValue',
								)}
								rules={[
									{
										required: true,
										message: t(
											'iot.device.command.required.propertyValue',
										),
									},
								]}
							/>
						</Col>
					</Row>
				</ProFormList>
			)}

			{reply && (
				<div style={{ marginTop: 12 }}>
					<Alert
						type={reply.message === 'OK' ? 'success' : 'error'}
						showIcon
						message={`${t('iot.device.command.replyResult')}: ${reply.message || '—'}`}
						style={{ marginBottom: replyRows.length > 0 ? 12 : 0 }}
					/>
					{replyRows.length > 0 && (
						<Table
							size="small"
							rowKey="name"
							pagination={false}
							dataSource={replyRows}
							columns={[
								{
									title: t('iot.device.preview.propertyName'),
									dataIndex: 'name',
									width: '40%',
								},
								{
									title: t(
										'iot.device.preview.propertyValue',
									),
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
					)}
				</div>
			)}
		</ModalForm>
	);
};
