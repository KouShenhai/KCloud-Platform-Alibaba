import {
	DeviceCommandModal,
	type DeviceCommandMode,
} from '@/pages/IoT/Device/DeviceCommandModal';
import { DeviceDrawer } from '@/pages/IoT/Device/DeviceDrawer';
import { DevicePreviewDrawer } from '@/pages/IoT/Device/DevicePreviewDrawer';
import {
	exportDevice,
	getDeviceById,
	importDevice,
	pageDevice,
	removeDevice,
} from '@/services/iot/device';
import { pageGateway } from '@/services/iot/gateway';
import { pageProduct } from '@/services/iot/product';
import { trim } from '@/utils/format';
import { useAccess, useIntl } from '@@/exports';
import {
	DeleteOutlined,
	DownloadOutlined,
	PlusOutlined,
	UploadOutlined,
} from '@ant-design/icons';
import { ProColumns, ProTable } from '@ant-design/pro-components';
import type { ActionType } from '@ant-design/pro-components';
import { Button, message, Modal, Tag, Upload } from 'antd';
import type { UploadProps } from 'antd';
import { TableRowSelection } from 'antd/es/table/interface';
import { useEffect, useRef, useState } from 'react';
import { v7 as uuidV7 } from 'uuid';

type TableColumns = {
	id: number;
	sn: string | undefined;
	name: string | undefined;
	status: number | undefined;
	productId: number | undefined;
	gatewayId: number | undefined;
	longitude: number | undefined;
	latitude: number | undefined;
	imgUrl: string | undefined;
	address: string | undefined;
	remark: string | undefined;
	createTime: string | undefined;
};

export default () => {
	const access = useAccess();
	const intl = useIntl();
	const t = (id: string, values?: Record<string, any>) =>
		intl.formatMessage({ id }, values);
	const actionRef = useRef<ActionType | null>(null);
	const [modalVisit, setModalVisit] = useState(false);
	const [previewDevice, setPreviewDevice] = useState<TableColumns>();
	const [commandState, setCommandState] = useState<{
		mode: DeviceCommandMode;
		device: TableColumns;
	} | null>(null);
	const [dataSource, setDataSource] = useState<any>({});
	const [title, setTitle] = useState('');
	const [readOnly, setReadOnly] = useState(false);
	const [ids, setIds] = useState<any>([]);
	const [productOptions, setProductOptions] = useState<
		{ label: string; value: number | string }[]
	>([]);
	const [productMap, setProductMap] = useState<Record<string, string>>({});
	const [gatewayOptions, setGatewayOptions] = useState<
		{ label: string; value: number | string }[]
	>([]);
	const [gatewayMap, setGatewayMap] = useState<Record<string, string>>({});
	const [requestId, setRequestId] = useState('');
	const [importLoading, setImportLoading] = useState(false);
	const [exportLoading, setExportLoading] = useState(false);
	const [exportParam, setExportParam] = useState<any>({});

	const loadProductOptions = async () => {
		const res = await pageProduct({
			pageNum: 1,
			pageSize: 1000,
			pageIndex: 0,
		});
		const records = res?.data?.records || [];
		const map: Record<string, string> = {};
		const options = records.map((item: any) => {
			map[String(item?.id)] = item?.name;
			return { label: item?.name, value: item?.id };
		});
		setProductMap(map);
		setProductOptions(options);
	};

	const loadGatewayOptions = async () => {
		const res = await pageGateway({
			pageNum: 1,
			pageSize: 1000,
			pageIndex: 0,
		});
		const records = res?.data?.records || [];
		const map: Record<string, string> = {};
		const options = records.map((item: any) => {
			map[String(item?.id)] = item?.name || item?.sn;
			return {
				label: item?.name ? `${item.name} (${item.sn})` : item?.sn,
				value: item?.id,
			};
		});
		setGatewayMap(map);
		setGatewayOptions(options);
	};

	useEffect(() => {
		loadProductOptions().catch(console.log);
		loadGatewayOptions().catch(console.log);
	}, []);

	const getPageQueryParam = (params: any) => {
		const param = {
			pageSize: params?.pageSize,
			pageNum: params?.current,
			pageIndex: params?.pageSize * (params?.current - 1),
			sn: trim(params?.sn),
			name: trim(params?.name),
			status: params?.status,
			productId: params?.productId,
			gatewayId: params?.gatewayId,
			params: {
				startTime: params?.startDate
					? `${params.startDate} 00:00:00`
					: undefined,
				endTime: params?.endDate
					? `${params.endDate} 23:59:59`
					: undefined,
			},
		};
		setExportParam(param);
		return param;
	};

	const uploadProps: UploadProps = {
		showUploadList: false,
		accept: '.xls,.xlsx',
		beforeUpload: (file) => {
			setImportLoading(true);
			importDevice({}, [file])
				.then((res) => {
					if (res.code === 'OK') {
						message.success(t('toast.importSuccess')).then();
						// @ts-ignore
						actionRef?.current?.reload();
					}
				})
				.finally(() => {
					setImportLoading(false);
				});
			return false;
		},
	};

	const rowSelection: TableRowSelection<TableColumns> = {
		onChange: (selectedRowKeys) => {
			const selectedIds: number[] = [];
			selectedRowKeys.forEach((item) => {
				selectedIds.push(item as number);
			});
			setIds(selectedIds);
		},
	};

	const columns: ProColumns<TableColumns>[] = [
		{
			title: t('common.number'),
			dataIndex: 'index',
			valueType: 'indexBorder',
			width: 85,
		},
		{
			title: t('iot.device.sn'),
			dataIndex: 'sn',
			valueType: 'text',
			ellipsis: true,
			fieldProps: {
				placeholder: t('iot.device.placeholder.sn'),
			},
		},
		{
			title: t('iot.device.name'),
			dataIndex: 'name',
			valueType: 'text',
			ellipsis: true,
			fieldProps: {
				placeholder: t('iot.device.placeholder.name'),
			},
		},
		{
			title: t('iot.device.status'),
			key: 'status',
			dataIndex: 'status',
			valueType: 'select',
			ellipsis: true,
			fieldProps: {
				placeholder: t('iot.device.placeholder.status'),
				options: [
					{
						value: 0,
						label: t('iot.device.status.online'),
					},
					{
						value: 1,
						label: t('iot.device.status.offline'),
					},
				],
			},
			render: (_, record) => (
				<Tag color={record?.status === 0 ? 'green' : 'red'}>
					{t(
						record?.status === 0
							? 'iot.device.status.online'
							: 'iot.device.status.offline',
					)}
				</Tag>
			),
		},
		{
			title: t('iot.device.productId'),
			key: 'productId',
			dataIndex: 'productId',
			valueType: 'select',
			ellipsis: true,
			fieldProps: {
				placeholder: t('iot.device.placeholder.productId'),
				options: productOptions,
			},
			render: (_, record) => {
				return record?.productId !== undefined &&
					record?.productId !== null
					? productMap[String(record.productId)] || record.productId
					: '-';
			},
		},
		{
			title: t('iot.device.gatewayId'),
			key: 'gatewayId',
			dataIndex: 'gatewayId',
			valueType: 'select',
			ellipsis: true,
			fieldProps: {
				placeholder: t('iot.device.placeholder.gatewayId'),
				options: gatewayOptions,
			},
			render: (_, record) => {
				return record?.gatewayId !== undefined &&
					record?.gatewayId !== null
					? gatewayMap[String(record.gatewayId)] || record.gatewayId
					: '-';
			},
		},
		{
			title: t('iot.device.address'),
			dataIndex: 'address',
			valueType: 'text',
			hideInSearch: true,
			ellipsis: true,
		},
		{
			title: t('common.createTime'),
			key: 'createTime',
			dataIndex: 'createTime',
			valueType: 'dateTime',
			hideInSearch: true,
			width: 160,
			ellipsis: true,
		},
		{
			title: t('common.createTime'),
			dataIndex: 'createTimeValue',
			valueType: 'dateRange',
			hideInTable: true,
			fieldProps: {
				placeholder: [
					t('common.selectStartTime'),
					t('common.selectEndTime'),
				],
			},
			search: {
				transform: (value) => {
					return {
						startDate: value[0],
						endDate: value[1],
					};
				},
			},
		},
		{
			title: t('common.operation'),
			valueType: 'option',
			key: 'option',
			width: 300,
			render: (_, record) => [
				access.canDevicePreview && (
					<a
						key="preview"
						onClick={() => setPreviewDevice(record)}
					>
						{t('iot.device.preview.button')}
					</a>
				),
				access.canDownReadDevicePropertiesCommand && (
					<a
						key="read"
						onClick={() =>
							setCommandState({ mode: 'read', device: record })
						}
					>
						{t('iot.device.command.readButton')}
					</a>
				),
				access.canDownWriteDevicePropertiesCommand && (
					<a
						key="write"
						onClick={() =>
							setCommandState({ mode: 'write', device: record })
						}
					>
						{t('iot.device.command.writeButton')}
					</a>
				),
				access.canDeviceGetDetail && (
					<a
						key="get"
						onClick={() => {
							getDeviceById({ id: record?.id }).then((res) => {
								setTitle(t('iot.device.view'));
								setDataSource(res?.data);
								setModalVisit(true);
								setReadOnly(true);
							});
						}}
					>
						{t('common.view')}
					</a>
				),
				access.canDeviceModify && (
					<a
						key="modify"
						onClick={() => {
							getDeviceById({ id: record?.id }).then((res) => {
								setTitle(t('iot.device.modify'));
								setDataSource(res?.data);
								setModalVisit(true);
								setReadOnly(false);
							});
						}}
					>
						{t('common.modify')}
					</a>
				),
				access.canDeviceRemove && (
					<a
						key="remove"
						onClick={() => {
							Modal.confirm({
								title: t('confirm.deleteTitle'),
								content: t('confirm.deleteContent'),
								okText: t('common.ok'),
								cancelText: t('common.cancel'),
								onOk: () => {
									removeDevice([record?.id]).then((res) => {
										if (res.code === 'OK') {
											message
												.success(t('toast.deleteSuccess'))
												.then();
											// @ts-ignore
											actionRef?.current?.reload();
										}
									});
								},
							});
						}}
					>
						{t('common.delete')}
					</a>
				),
			],
		},
	];

	return (
		<>
			{access.canDevicePreview && previewDevice && (
				<DevicePreviewDrawer
					key={previewDevice.id}
					id={previewDevice.id}
					gatewayMap={gatewayMap}
					gatewayOptions={gatewayOptions}
					onClose={() => setPreviewDevice(undefined)}
				/>
			)}

			{commandState && (
				<DeviceCommandModal
					open={Boolean(commandState)}
					mode={commandState.mode}
					device={commandState.device}
					gatewayOptions={gatewayOptions}
					onClose={() => setCommandState(null)}
				/>
			)}

			<DeviceDrawer
				modalVisit={modalVisit}
				setModalVisit={setModalVisit}
				title={title}
				readOnly={readOnly}
				dataSource={dataSource}
				productOptions={productOptions}
				gatewayOptions={gatewayOptions}
				onComponent={async () => {
					// @ts-ignore
					actionRef?.current?.reload();
				}}
				requestId={requestId}
				setRequestId={setRequestId}
			/>

			<ProTable<TableColumns>
				actionRef={actionRef}
				columns={columns}
				request={async (params) => {
					// 表单搜索项会从 params 传入，传递给后端接口。
					return pageDevice(getPageQueryParam(params)).then((res) => {
						return Promise.resolve({
							data: res?.data?.records,
							total: parseInt(res?.data?.total || 0),
							success: true,
						});
					});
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
				rowSelection={{ ...rowSelection }}
				toolBarRender={() => [
					access.canDeviceSave && (
						<Button
							key="save"
							type="primary"
							icon={<PlusOutlined />}
							onClick={() => {
								setTitle(t('iot.device.insert'));
								setRequestId(uuidV7());
								setReadOnly(false);
								setModalVisit(true);
								setDataSource({
									id: undefined,
									sn: '',
									name: '',
									status: 1,
									productId: undefined,
									gatewayId: undefined,
									longitude: undefined,
									latitude: undefined,
									imgUrl: '',
									address: '',
									remark: '',
								});
							}}
						>
							{t('common.insert')}
						</Button>
					),
					access.canDeviceRemove && (
						<Button
							key="remove"
							type="primary"
							danger
							icon={<DeleteOutlined />}
							onClick={() => {
								if (ids.length === 0) {
									message
										.warning(t('toast.selectAtLeastOne'))
										.then();
									return;
								}
								Modal.confirm({
									title: t('confirm.deleteTitle'),
									content: t('confirm.deleteContent'),
									okText: t('common.ok'),
									cancelText: t('common.cancel'),
									onOk: async () => {
										removeDevice(ids).then((res) => {
											if (res.code === 'OK') {
												message
													.success(t('toast.deleteSuccess'))
													.then();
												// @ts-ignore
												actionRef?.current?.reload();
											}
										});
									},
								});
							}}
						>
							{t('common.delete')}
						</Button>
					),
					access.canDeviceImport && (
						<Upload key="import" {...uploadProps}>
							<Button
								loading={importLoading}
								icon={<UploadOutlined />}
							>
								{t('common.import')}
							</Button>
						</Upload>
					),
					access.canDeviceExport && (
						<Button
							key="export"
							type="primary"
							ghost
							loading={exportLoading}
							icon={<DownloadOutlined />}
							onClick={() => {
								setExportLoading(true);
								exportDevice(exportParam).finally(() => {
									setExportLoading(false);
								});
							}}
						>
							{t('iot.device.export')}
						</Button>
					),
				]}
				dateFormatter="string"
				toolbar={{
					title: t('menu.iot.device.device'),
					tooltip: t('menu.iot.device.device'),
				}}
			/>
		</>
	);
};
