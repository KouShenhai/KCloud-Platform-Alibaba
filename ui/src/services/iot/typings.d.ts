declare namespace API {
	type ProductCO = {
		extValues?: Record<string, any>;
		/** ID */
		id?: number;
		/** 产品名称 */
		name?: string;
		/** 产品类别 */
		categoryId?: number;
		/** 设备类型 1直连设备 2网关设备 3监控设备 */
		deviceType?: number;
		/** 产品图片URL */
		imgUrl?: string;
		/** 通讯协议ID */
		cpId?: number;
		/** 传输协议ID */
		tpId?: number;
		/** 备注 */
		remark?: string;
		/** 创建时间 */
		createTime?: string;
	};

	type ProductCategoryCO = {
		extValues?: Record<string, any>;
		/** ID */
		Id?: number;
		/** 产品类别名称 */
		name?: string;
		/** 排序 */
		sort?: number;
		/** 产品类别父节点ID */
		pid?: number;
		/** 备注 */
		remark?: string;
		/** 创建时间 */
		creatTime?: string;
	};

	type DeviceExportCmd = {
		pageNum?: number;
		pageSize?: number;
		pageIndex?: number;
		sqlFilter?: string;
		params?: Record<string, any>;
		sn?: string;
		name?: string;
		status?: number;
		longitude?: number;
		latitude?: number;
		imgUrl?: string;
		address?: string;
		remark?: string;
		productId?: number;
		gatewayId?: number;
	};

	type DeviceModifyCmd = {
		co?: DeviceCO;
	};

	type DevicePageQry = {
		pageNum?: number;
		pageSize?: number;
		pageIndex?: number;
		sqlFilter?: string;
		params?: Record<string, any>;
		sn?: string;
		name?: string;
		status?: number;
		longitude?: number;
		latitude?: number;
		imgUrl?: string;
		address?: string;
		remark?: string;
		productId?: number;
		gatewayId?: number;
	};

	type DeviceSaveCmd = {
		co?: DeviceCO;
	};

	type DeviceDownCommandCmd = {
		gatewayId?: number;
		deviceId?: number;
		command?: string;
		param?: Record<string, any>;
	};

	type getByIdParams = {
		id: number;
	};

	type ThingModelCO = {
		extValues?: Record<string, any>;
		/** ID */
		Id?: number;
		/** 物模型名称 */
		name?: string;
		/** 物模型编码 */
		code?: string;
		/** 物模型数据类型 int long text enum boolean */
		dataType?: string;
		/** 物模型排序 */
		sort?: number;
		/** 物模型规格 */
		spec?: string;
		/** 物模型备注 */
		remark?: string;
		/** 创建时间 */
		createTime?: string;
	};

	type ProductCategoryExportCmd = {
		pageNum?: number;
		pageSize?: number;
		pageIndex?: number;
		sqlFilter?: string;
		params?: Record<string, any>;
		name?: string;
		sort?: number;
		pid?: number;
		remark?: string;
	};

	type ProductCategoryModifyCmd = {
		co?: ProductCategoryCO;
	};

	type ProductCategoryPageQry = {
		pageNum?: number;
		pageSize?: number;
		pageIndex?: number;
		sqlFilter?: string;
		params?: Record<string, any>;
		name?: string;
		sort?: number;
		pid?: number;
		remark?: string;
	};

	type ProductCategorySaveCmd = {
		co?: ProductCategoryCO;
	};

	type ProductExportCmd = {
		pageNum?: number;
		pageSize?: number;
		pageIndex?: number;
		sqlFilter?: string;
		params?: Record<string, any>;
		name?: string;
		categoryId?: number;
		deviceType?: number;
		imgUrl?: string;
		cpId?: number;
		tpId?: number;
		remark?: string;
	};

	type ProductModifyCmd = {
		co?: ProductCO;
	};

	type ProductPageQry = {
		pageNum?: number;
		pageSize?: number;
		pageIndex?: number;
		sqlFilter?: string;
		params?: Record<string, any>;
		name?: string;
		categoryId?: number;
		deviceType?: number;
		imgUrl?: string;
		cpId?: number;
		tpId?: number;
		remark?: string;
	};

	type ProductSaveCmd = {
		co?: ProductCO;
	};

	type Result = {
		/** 状态编码 */
		code?: string;
		/** 响应描述 */
		msg?: string;
		/** 响应结果 */
		data?: any;
		/** 链路ID */
		traceId?: string;
		/** 标签ID */
		spanId?: string;
	};

	type DeviceCO = {
		extValues?: Record<string, any>;
		/** ID */
		id?: number;
		/** 设备序列号 */
		sn?: string;
		/** 设备名称 */
		name?: string;
		/** 设备状态 0在线 1离线 */
		status?: number;
		/** 设备经度 */
		longitude?: number;
		/** 设备纬度 */
		latitude?: number;
		/** 设备图片URL */
		imgUrl?: string;
		/** 设备地址 */
		address?: string;
		/** 设备备注 */
		remark?: string;
		/** 产品ID */
		productId?: number;
		/** 网关ID */
		gatewayId?: number;
		/** 创建时间 */
		createTime?: string;
	};

	type ThingModelModifyCmd = {
		co?: ThingModelCO;
	};

	type ThingModelPageQry = {
		pageNum?: number;
		pageSize?: number;
		pageIndex?: number;
		sqlFilter?: string;
		params?: Record<string, any>;
		name?: string;
		code?: string;
		dataType?: string;
		category?: number;
		type?: string;
		expression?: string;
		sort?: number;
		specs?: string;
		remark?: string;
	};

	type ThingModelSaveCmd = {
		co?: ThingModelCO;
	};

	type ThingThingModelExportCmd = {
		pageNum?: number;
		pageSize?: number;
		pageIndex?: number;
		sqlFilter?: string;
		params?: Record<string, any>;
		name?: string;
		code?: string;
		dataType?: string;
		category?: number;
		type?: string;
		expression?: string;
		sort?: number;
		specs?: string;
		remark?: string;
	};

	type SessionCO = {
		extValues?: Record<string, any>;
		/** ID */
		id?: number;
		/** Connection name */
		name?: string;
		/** Host */
		host?: string;
		/** Port */
		port?: number;
		/** Username */
		username?: string;
		/** Password */
		password?: string;
		/** State **/
		state?: number;
		/** Created time */
		createTime?: string;
	};

	type SessionGetByIdParams = {
		id: number;
	};

	type SessionModifyCmd = {
		co?: SessionCO;
	};

	type SessionListQry = {};

	type SessionPageQry = {
		pageNum?: number;
		pageSize?: number;
		pageIndex?: number;
		sqlFilter?: string;
		params?: Record<string, any>;
		name?: string;
		state?: number;
	};

	type SessionSaveCmd = {
		co?: SessionCO;
	};

	type SourceCO = {
		extValues?: Record<string, any>;
		id?: number;
		name?: string;
		endpoint?: string;
		type?: string;
		username?: string;
		password?: string;
	};

	type SourceExportCmd = true;

	type SourceModifyCmd = {
		co?: SourceCO;
	};

	type SourcePageQry = {
		pageNum?: number;
		pageSize?: number;
		pageIndex?: number;
		sqlFilter?: string;
		params?: Record<string, any>;
	};

	type SourceSaveCmd = {
		co?: SourceCO;
	};

	type GatewayCO = {
		extValues?: Record<string, any>;
		/** ID */
		id?: number;
		/** 网关标识 */
		gatewayKey?: string;
		/** 网关名称 */
		name?: string;
		/** 网关状态 0在线 1离线 */
		status?: number;
		/** 产品ID */
		productId?: number;
		/** 网关地址 */
		address?: string;
		/** 网关经度 */
		longitude?: number;
		/** 网关纬度 */
		latitude?: number;
		/** 网关备注 */
		remark?: string;
		/** 创建时间 */
		createTime?: string;
	};

	type GatewaySaveCmd = {
		co?: GatewayCO;
	};

	type GatewayModifyCmd = {
		co?: GatewayCO;
	};

	type DownGatewayCommandCmd = {
		gatewayId?: number;
		deviceId?: number;
		command?: string;
		execMode?: string;
		param?: Record<string, any>;
	};

	type GatewayPageQry = {
		pageNum?: number;
		pageSize?: number;
		pageIndex?: number;
		sqlFilter?: string;
		params?: Record<string, any>;
		gatewayKey?: string;
		name?: string;
		status?: number;
		productId?: number;
	};

	type GatewayExportCmd = {
		pageNum?: number;
		pageSize?: number;
		pageIndex?: number;
		sqlFilter?: string;
		params?: Record<string, any>;
		gatewayKey?: string;
		name?: string;
		status?: number;
		productId?: number;
	};

	type GatewayRebootCmd = {
		gatewayId?: number;
	};

	type GatewayReadPropertyCmd = {
		gatewayId?: number;
		deviceKey?: string;
		identifiers?: string[];
	};

	type GatewayWritePropertyCmd = {
		gatewayId?: number;
		deviceKey?: string;
		properties?: Record<string, any>;
	};

	type GatewayCommandLogPageQry = {
		pageNum?: number;
		pageSize?: number;
		pageIndex?: number;
		sqlFilter?: string;
		params?: Record<string, any>;
		gatewayId?: number;
	};

	type GatewayCommandLogCO = {
		extValues?: Record<string, any>;
		/** ID */
		id?: number;
		/** 指令ID */
		commandId?: number;
		/** 网关ID */
		gatewayId?: number;
		/** 网关标识 */
		gatewayKey?: string;
		/** 指令类型 1重启网关 2读取设备属性 3写入设备属性 */
		type?: number;
		/** 设备标识 */
		deviceKey?: string;
		/** 指令内容 */
		payload?: string;
		/** 指令状态 0待处理 1成功 2失败 */
		status?: number;
		/** 指令回执 */
		result?: string;
		/** 创建时间 */
		createTime?: string;
	};

}
