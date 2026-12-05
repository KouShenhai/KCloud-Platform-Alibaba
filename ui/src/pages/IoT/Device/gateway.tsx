import { GatewayDrawer } from '@/pages/IoT/Device/GatewayDrawer';
import { GatewayPreviewDrawer } from '@/pages/IoT/Device/GatewayPreviewDrawer';
import {
	getGatewayById,
	pageGateway,
	rebootGatewayCommand,
	removeGateway,
} from '@/services/iot/gateway';
import { trim } from '@/utils/format';
import { useAccess, useIntl } from '@@/exports';
import { DeleteOutlined, PlusOutlined } from '@ant-design/icons';
import { ProColumns, ProTable } from '@ant-design/pro-components';
import type { ActionType } from '@ant-design/pro-components';
import { Button, message, Modal } from 'antd';
import { TableRowSelection } from 'antd/es/table/interface';
import {useEffect, useRef, useState} from 'react';
import { v7 as uuidV7 } from 'uuid';
import {listSession} from "@/services/iot/session";

type TableColumns = {
	id: number;
	sn: string | undefined;
	name: string | undefined;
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
	const [previewGateway, setPreviewGateway] = useState<TableColumns>();
	const [dataSource, setDataSource] = useState<any>({});
	const [title, setTitle] = useState('');
	const [readOnly, setReadOnly] = useState(false);
	const [ids, setIds] = useState<any>([]);
	const [requestId, setRequestId] = useState('');
	const [sessionOptions, setSessionOptions] = useState([])
	const rebootModalOpen = useRef(false);

	const confirmReboot = (record: TableColumns) => {
		if (rebootModalOpen.current) return;
		rebootModalOpen.current = true;
		const rebootRequestId = uuidV7();
		Modal.confirm({
			title: t('iot.gateway.reboot.title'),
			content: t('iot.gateway.reboot.confirm', {
				name: record.name || record.sn || String(record.id),
			}),
			okText: t('common.ok'),
			cancelText: t('common.cancel'),
			okButtonProps: { danger: true },
			afterClose: () => {
				rebootModalOpen.current = false;
			},
			onOk: async () => {
				rebootGatewayCommand({
					gatewayId: record?.id,
					execMode: 'async',
					command: 'reboot_gateway',
				}, rebootRequestId).then(res => {
					// @ts-ignore
					if (res?.data?.message === 'OK') {
						message.success(t('iot.gateway.reboot.success'));
					// @ts-ignore
					} else if (res?.data?.message) {
						// @ts-ignore
						message.error(res?.data?.message);
					}
				})
			},
		});
	};

	const getSession = async () => {
		const  res = await listSession({});
		setSessionOptions(res?.data?.map((item: any) => ({
			label: item.name,
			value: item.id
		})))
	}

	const getPageQueryParam = (params: any) => {
		return {
			pageSize: params?.pageSize,
			pageNum: params?.current,
			pageIndex: params?.pageSize * (params?.current - 1),
			sn: trim(params?.sn),
			name: trim(params?.name),
			params: {
				startTime: params?.startDate
					? `${params.startDate} 00:00:00`
					: undefined,
				endTime: params?.endDate
					? `${params.endDate} 23:59:59`
					: undefined,
			},
		};
	};

	const rowSelection: TableRowSelection<TableColumns> = {
		onChange: (selectedRowKeys) => {
			const ids: number[] = [];
			selectedRowKeys.forEach((item) => {
				ids.push(item as number);
			});
			setIds(ids);
		},
	};

	useEffect(() => {
		getSession().catch(console.log)
	}, []);

	const columns: ProColumns<TableColumns>[] = [
		{
			title: t('common.number'),
			dataIndex: 'index',
			valueType: 'indexBorder',
			width: 85,
		},
		{
			title: t('iot.gateway.sn'),
			dataIndex: 'sn',
			valueType: 'text',
			ellipsis: true,
			fieldProps: {
				placeholder: t('iot.gateway.placeholder.sn'),
			},
		},
		{
			title: t('iot.gateway.name'),
			dataIndex: 'name',
			valueType: 'text',
			ellipsis: true,
			fieldProps: {
				placeholder: t('iot.gateway.placeholder.name'),
			},
		},
		{
			title: t('common.createTime'),
			key: 'createTime',
			dataIndex: 'createTime',
			valueType: 'dateTime',
			search: false,
			width: 160,
			ellipsis: true,
		},
		{
			title: t('common.createTime'),
			key: 'createTimeRange',
			dataIndex: 'createTimeRange',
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
			render: (_, record) => [
				access.canGatewayPreview && (
					<a
						key="preview"
						onClick={() => setPreviewGateway(record)}
					>
						{t('iot.gateway.preview.button')}
					</a>
				),
				access.canDownRebootGatewayCommand &&  (
					<a key="reboot" onClick={() => confirmReboot(record)}>
						{t('iot.gateway.reboot.button')}
					</a>
				),
				access.canGatewayGetDetail && (
					<a
						key="get"
						onClick={() => {
							getGatewayById({ id: record?.id }).then((res) => {
								setTitle(t('iot.gateway.view'));
								setDataSource(res?.data);
								setModalVisit(true);
								setReadOnly(true);
							});
						}}
					>
						{t('common.view')}
					</a>
				),
				access.canGatewayModify && (
					<a
						key="modify"
						onClick={() => {
							getGatewayById({ id: record?.id }).then((res) => {
								setTitle(t('iot.gateway.modify'));
								setDataSource(res?.data);
								setModalVisit(true);
								setReadOnly(false);
							});
						}}
					>
						{t('common.modify')}
					</a>
				),
				access.canGatewayRemove && (
					<a
						key="remove"
						onClick={() => {
							Modal.confirm({
								title: t('confirm.deleteTitle'),
								content: t('confirm.deleteContent'),
								okText: t('common.ok'),
								cancelText: t('common.cancel'),
								onOk: () => {
									removeGateway([record?.id]).then((res) => {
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
			{access.canGatewayPreview && previewGateway && (
				<GatewayPreviewDrawer
					key={previewGateway.id}
					id={previewGateway.id}
					onClose={() => setPreviewGateway(undefined)}
				/>
			)}
			<GatewayDrawer
				modalVisit={modalVisit}
				setModalVisit={setModalVisit}
				title={title}
				readOnly={readOnly}
				dataSource={dataSource}
				onComponent={async () => {
					// @ts-ignore
					actionRef?.current?.reload();
				}}
				requestId={requestId}
				setRequestId={setRequestId}
				sessionOptions={sessionOptions}
			/>

			<ProTable<TableColumns>
				actionRef={actionRef}
				columns={columns}
				request={async (params) => {
					return pageGateway(getPageQueryParam(params)).then((res) => {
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
					access.canGatewaySave && (
						<Button
							key="save"
							type="primary"
							icon={<PlusOutlined />}
							onClick={() => {
								setTitle(t('iot.gateway.insert'));
								setRequestId(uuidV7());
								setReadOnly(false);
								setModalVisit(true);
								setDataSource({
									id: undefined,
									gatewayKey: '',
									name: '',
									status: 0,
									productId: undefined,
									address: '',
									longitude: undefined,
									latitude: undefined,
									remark: '',
								});
							}}
						>
							{t('common.insert')}
						</Button>
					),
					access.canGatewayRemove && (
						<Button
							key="remove"
							type="primary"
							danger
							icon={<DeleteOutlined />}
							onClick={() => {
								if (ids.length === 0) {
									message.warning(t('toast.selectAtLeastOne')).then();
									return;
								}
								Modal.confirm({
									title: t('confirm.deleteTitle'),
									content: t('confirm.deleteContent'),
									okText: t('common.ok'),
									cancelText: t('common.cancel'),
									onOk: async () => {
										removeGateway(ids).then((res) => {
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
				]}
				dateFormatter="string"
				toolbar={{
					title: t('menu.iot.device.gateway'),
					tooltip: t('menu.iot.device.gateway'),
				}}
			/>
		</>
	);
};
