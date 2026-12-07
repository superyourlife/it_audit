/*
 * @Author: your name
 * @Date: 2021-11-03 11:12:29
 * @LastEditTime: 2022-12-03 13:32:35
 * @LastEditors: Please set LastEditors
 * @Description: In User Settings Edit
 * @FilePath: \project\src\projects\dap\api\api.js
 */
// import { app$ } from 'szkingdom.yf.koca-template/lib/store';
// import Vue from 'vue';
import { useAppStoreWithOut } from "@szkingdom.koca/template/store/modules";
const appStore = useAppStoreWithOut();
export const moduleName = appStore.apiPrefix.METADATA_URL_PREFIX;
/* 开发默认*/
export const defaultUrl = moduleName + "api/defaultUrl"; // 默认请求地址(开发时地址暂未确定)
// 查询用户
export const qryUser = appStore.apiPrefix.SYSTEM_URL_PREFIX + "user-query-all";
export const queryOrg = appStore.apiPrefix.USER_URL_PREFIX + "org/query-tree";
export const didaQueryExecLog = moduleName + "api/proxy-queryServerLog"; // 查询json配置
export const downExecLog = moduleName + "api/proxy-downloadServerLog"; // 下载json配置
export const dictRemark = moduleName + "dict/query"; // 查字典remark
// 文件管理
export const queryDipFile4Page = moduleName + "file/queryDipFile4Page"; //分页查询
export const queryAllFiles = moduleName + "file/queryAllFiles"; //全查询
export const dipFileUpload = moduleName + "file/dipFileUpload"; //文件上传
export const dipFileDelete = moduleName + "file/dipFileDelete"; //文件删除

/** 数据源管理》驱动管理 */
export const dipDataSourceDriverQuery = moduleName + "api/dapDataSourceDriverQuery"; //查询
export const dipDataSourceDriverAdd = moduleName + "api/dapDataSourceDriverAdd"; //新增
export const dipDataSourceDriverModify = moduleName + "api/dapDataSourceDriverModify"; //修改
export const dipDataSourceDriverRemove = moduleName + "api/dapDataSourceDriverRemove"; //删除
/** 数据源管理》连接管理 */
export const dipDataSourceConnectionAdd = moduleName + "api/dapDataSourceConnectionAdd"; //新增
export const dipDataSourceConnectionModify = moduleName + "api/dapDataSourceConnectionModify"; //修改
export const dipDataSourceConnectionRemove = moduleName + "api/dapDataSourceConnectionRemove"; //删除
export const dipDataSourceConnectionTest = moduleName + "api/dapDataSourceConnectionTest"; //测试连接
export const metadataTableDetailAgainGet = moduleName + "api/metadataTableDetailAgainGet"; //重新采集
export const dipMetaDataTableQueryTablesByCoon =
  moduleName + "api/dapMetaDataTableQueryTablesByCoon"; //通过连接查询元数据信息
export const dipMetaDataTableQueryById = moduleName + "api/dapMetaDataTableQueryById"; //查询表信息
export const dipMetaDataTableRemove = moduleName + "api/dapMetaDataTableRemove"; //删除表信息
export const dipMetaDataTableRemoveBatch = moduleName + "api/dapMetaDataTableRemoveBatch"; //批量删除表信息
export const dipMetaDataTableaAdTableAndColumnBatch =
  moduleName + "api/dapMetaDataTableaAdTableAndColumnBatch"; //导入元数据信息
export const dipMetaDataTableaUpdateCount = moduleName + "api/dapMetaDataTableaUpdateCount"; //更新行数
export const dipMetaDataTableaUpdateCountBatch =
  moduleName + "api/dapMetaDataTableaUpdateCountBatch"; //批量更新行数
export const dipMetaDataColumnUpdateBatch = moduleName + "api/dapMetaDataColumnUpdateBatch"; //批量更新字段
export const dipMetaDataColumnUpdate = moduleName + "api/dapMetaDataColumnUpdate"; //更新字段
export const dapMetaDataColumnModify = moduleName + "api/dapMetaDataColumnModify"; // 修改kafka字段
export const dataSourceConnectionQueryAll = moduleName + "api/dataSourceConnectionQueryAll"; // 数据源连接 树结构
export const listDatasourceAvailableTag = moduleName + "api/listDatasourceAvailableTag";

// 目录编目
export const assetRePull = moduleName + "api/assetRePull"; // 重新编目
export const assetGetSchema = moduleName + "api/assetGetSchema"; // 重新编目

// 资产目录
export const dapAssetsMenuCount = moduleName + "api/dapAssetsMenuCount"; //查询数据资产
export const dapAssetsQueryDetail = moduleName + "api/dapAssetsQueryDetailPage"; //查询数据资产连接详情
export const dapAssetsTableDetail = moduleName + "api/dapAssetsTableDetail"; //查看资产中表结构详情
export const dapAssetsPartitionDetail = moduleName + "api/dapAssetsPartitionDetail"; //查看资产中表分区详情
export const dapAssetsDataPreview = moduleName + "api/dapAssetsDataPreview"; //查看资产中表数据预览
export const dapAssetsUpdateChineseName = moduleName + "api/dapAssetsUpdateChineseName"; //修改资产中表中文名
export const dapAssetsUpdateDescribe = moduleName + "api/dapAssetsUpdateDescribe"; //修改资产中表中文名
export const assetMapQuery = moduleName + "api/assetMapQuery"; //资产地图查询
export const dapAssetsUpdateColumnChinese = moduleName + "api/dapAssetsUpdateColumnChinese"; //资产地图查询
export const queryBloodRelation = moduleName + "api/queryBloodRelation"; //血缘关系查询
export const dapAssetsQuerySchema = moduleName + "api/dapAssetsQuerySchema";
export const dapAssetsUpdateSchemaApplication = moduleName + "api/dapAssetsUpdateSchemaApplication";
export const dapAssetsUpdateSecretDegree = moduleName + "api/dapAssetsUpdateSecretDegree";
export const dapAssetsUpdateColumnSecretDegree =
  moduleName + "api/dapAssetsUpdateColumnSecretDegree";
export const dapAssetsUpdateColumnDescribe = moduleName + "api/dapAssetsUpdateColumnDescribe";

// 血缘解析
export const buildBloodRelation = moduleName + "api/buildBloodRelation"; //血缘解析
export const collectBloodGetCollectProgress = moduleName + "api/collectBloodGetCollectProgress";

// 血缘解析任务
export const dapTaskBloodRalatioParseQueryByPrimaryKey =
  moduleName + "api/dapTaskBloodRalatioParseQueryByPrimaryKey"; // 查询DapTaskBloodRalatioParse
export const dapTaskBloodRalatioParseAdd = moduleName + "api/dapTaskBloodRalatioParseAdd"; // 添加DapTaskBloodRalatioParse
export const dapTaskBloodRalatioParseModify = moduleName + "api/dapTaskBloodRalatioParseModify"; // 修改DapTaskBloodRalatioParse||||||| .r666
// 元数据管理
export const dapDataSourceConnectionQuery = moduleName + "api/dapDataSourceConnectionQuery";
export const dapTaskMetaDataMonitorQueryPage = moduleName + "api/dapTaskMetaDataMonitorQueryPage"; //查询任务调度计划
export const dapTaskMetaDataMonitorQueryByPrimaryKe =
  moduleName + "api/dapTaskMetaDataMonitorQueryByPrimaryKe"; //查询单条任务详情
export const dapTaskMetaDataMonitorAdd = moduleName + "api/dapTaskMetaDataMonitorAdd"; //添加任务
export const dapTaskMetaDataMonitorModify = moduleName + "api/dapTaskMetaDataMonitorModify"; //修改任务
export const dapTaskMetaDataMonitorRemove = moduleName + "api/dapTaskMetaDataMonitorRemove"; //删除任务
export const getAllTable = moduleName + "api/getAllTable"; //查询schame下所有表
export const dapMetaDataMonitorSubTaskQueryByPrimaryKey =
  moduleName + "api/dapMetaDataMonitorSubTaskQueryByPrimaryKey"; // 查询子任务详情
export const dapMetaDataMonitorSubTaskAdd = moduleName + "api/dapMetaDataMonitorSubTaskAdd"; //添加子任务
export const dapMetaDataMonitorSubTaskModify = moduleName + "api/dapMetaDataMonitorSubTaskModify"; //修改子任务
export const dapMetaDataMonitorSubTaskRemove = moduleName + "api/dapMetaDataMonitorSubTaskRemove"; //删除子任务
export const dapMetaDataMonitorObjectQueryByPrimaryKey =
  moduleName + "api/dapMetaDataMonitorObjectQueryByPrimaryKey"; //查询子任务扫描对象
export const dapMetaDataMonitorObjectAdd = moduleName + "api/dapMetaDataMonitorObjectAdd"; //添加子任务扫描对象
export const dapMetaDataMonitorObjectModify = moduleName + "api/dapMetaDataMonitorObjectModify"; // 修改扫描对象
export const dapMetaDataMonitorObjectRemove = moduleName + "api/dapMetaDataMonitorObjectRemove"; // 删除扫描对象
export const dapMetaDataMonitorSubTaskQueryAll =
  moduleName + "api/dapMetaDataMonitorSubTaskQueryAll"; //查询所有子任务
export const dapMetaDataMonitorObjectQueryBySubTaskId =
  moduleName + "api/dapMetaDataMonitorObjectQueryBySubTaskId"; //查询子任务扫描对象
export const dapMetaDataMonitorObjectCoonQuery =
  moduleName + "api/dapMetaDataMonitorObjectCoonQuery"; //查询数据源连接
export const dapMetaDataMonitorObjectdataBaseQuery =
  moduleName + "api/dapMetaDataMonitorObjectdataBaseQuery"; //查询数据库
export const dapMetaDataMonitorObjectSubTaskIdCreate =
  moduleName + "api/dapMetaDataMonitorObjectSubTaskIdCreate"; //生成子任务id
export const metadataQueryDependRelation = moduleName + "api/metadataQueryDependRelation"; //查询元数据对象被引用列表
export const metadataHisQueryByTableId = moduleName + "api/metadataHisQueryByTableId"; //查询元数据变更列表
export const metadataHisQueryById = moduleName + "api/metadataHisQueryById"; //查询元数据变更详情
// 元数据-任务管理
export const metadataScanTaskQueryPage = moduleName + "api/metadataScanTaskQueryPage"; //分页查询元数据变更检测任务
export const metadataScanTaskAdd = moduleName + "api/metadataScanTaskAdd"; //新增元数据变更检测任务
export const metadataScanTaskRemoveBatch = moduleName + "api/metadataScanTaskRemoveBatch"; //删除元数据变更检测任务
export const metadataScanTaskModify = moduleName + "api/metadataScanTaskModify"; //修改元数据变更检测任务
export const metadataRunScanTask = moduleName + "api/metadataRunScanTask"; //运行元数据变更检测任务
export const metadataStartScanTask = moduleName + "api/metadataStartScanTask"; //启动元数据变更检测任务调度
export const metadataStopScanTask = moduleName + "api/metadataStopScanTask"; //停止元数据变更检测任务调度
export const metadataScanInstanceQueryPage = moduleName + "api/metadataScanInstanceQueryPage"; //分页查询元数据变更检测任务执行实例

export const metaDataQueryPage = moduleName + "api/metaDataQueryPage"; //分页查询元数据表
export const dataTypeConfigQueryAll = moduleName + "api/dataTypeConfigQueryAll"; //查数据类型
export const metaDataAdd = moduleName + "api/metaDataAdd"; //新增
export const metaDataRemoveBatch = moduleName + "api/metaDataRemoveBatch"; //修改
export const metaDataModify = moduleName + "api/metaDataModify"; //删除
export const metaDataCollectListSchema = moduleName + "api/metaDataCollectListSchema"; //查模式
export const collectMetadata = moduleName + "api/collectMetadata"; //增量采集元数据
export const reCollectMetadataDetail = moduleName + "api/reCollectMetadataDetail"; //重新采集元数据
export const metaDataQueryByPrimaryKey = moduleName + "api/metaDataQueryByPrimaryKey"; //查单条
export const collectMetadataGetCollectProgress =
  moduleName + "api/collectMetadataGetCollectProgress"; //查进度
export const metaDataImportMetaData = moduleName + "api/metaDataImportMetaData"; //导入
export const metaDataExportMetaData = moduleName + "api/metaDataExportMetaData"; //导出
export const metaDataExportAtomIndices = moduleName + "api/metaDataExportAtomIndices"; //导出原子指标

// 应用管理
export const dapDataSourceApplicationQueryAll = moduleName + "api/dapDataSourceApplicationQueryAll"; //查询所有应用
export const dapDataSourceApplicationAdd = moduleName + "api/dapDataSourceApplicationAdd"; //添加应用
export const dapDataSourceApplicationModify = moduleName + "api/dapDataSourceApplicationModify"; //修改应用
export const dapDataSourceApplicationRemove = moduleName + "api/dapDataSourceApplicationRemove"; //删除应用
export const dapDataSourceApplicationUpdateBatch =
  moduleName + "api/dapDataSourceApplicationUpdateBatch"; //应用上移下移
// 资产确认
export const dapAssetConfirmFolder = moduleName + "api/dapAssetConfirmFolder"; // 查询系统树
export const dapAssetConfirmQueryTableAll = moduleName + "api/dapAssetConfirmQueryTableAll"; //查询系统所有资产
export const dapAssetConfirmQueryTableNotConfirm =
  moduleName + "api/dapAssetConfirmQueryTableNotConfirm"; //查询未确认资产
export const dapAssetConfirmDatabase = moduleName + "api/dapAssetConfirmDatabase"; // 数据库确认资产
export const dapAssetConfirmSchema = moduleName + "api/dapAssetConfirmSchema"; // 模式确认资产
export const dapAssetConfirmTable = moduleName + "api/dapAssetConfirmTable"; // 表确认资产
export const dapAssetsMenuDictItem = moduleName + "api/dapAssetsMenuDictItem"; // 应用系统字典查询
// 元数据变动情况
export const dapAssetsChangeByType = moduleName + "api/dapAssetsChangeByType"; // 查询最新变动情况
export const dapAssetsChangeFolder = moduleName + "api/dapAssetsChangeFolder"; // 查询最新变动目录
export const dapAssetsChangeByTypeAndName = moduleName + "api/dapAssetsChangeByTypeAndName"; // 查询最新变动历史
export const dapAssetsChangeAll = moduleName + "api/dapAssetsChangeAll"; // 查询最新变动历史
export const dapAssetsChangeAllCount = moduleName + "api/dapAssetsChangeAllCount"; // 查询历史变动总条数

// 数据开发
// 任务开发
export const tmpTaskRemove = moduleName + "api/tmpTaskRemove"; // 单条删除任务
export const tmpTaskRemoveBatch = moduleName + "api/tmpTaskRemoveBatch"; // 批量删除任务

// 管理中心
export const mnpTemplateQueryAll = moduleName + "api/mnpTemplateQueryAll"; // 模板管理-查询模板
export const mnpTemplateAdd = moduleName + "api/mnpTemplateAdd"; // 模板管理-添加模板
export const mnpTemplateRemove = moduleName + "api/mnpTemplateRemove"; // 模板管理-删除模板
export const mnpTemplateContentQueryByPrimaryKey =
  moduleName + "api/mnpTemplateContentQueryByPrimaryKey"; // 模板管理-查询模板内容
export const mnpTemplateContentAddOrModify = moduleName + "api/mnpTemplateContentAddOrModify"; // 模板管理-模板内容修改
export const mnpTemplateParamQuery = moduleName + "api/mnpTemplateParamQuery"; // 模板管理-模板内容修改

export const mnpTopicAdd = moduleName + "api/mnpTopicAdd"; // 主题管理-添加主题
export const mnpTopicModify = moduleName + "api/mnpTopicModify"; // 主题管理-修改主题
export const mnpTopicRemove = moduleName + "api/mnpTopicRemove"; // 主题管理-删除主题
export const mnpTopicQueryAll = moduleName + "api/mnpTopicQueryAll"; // 主题管理-查询主题
export const mnpSubscribeQueryAll = moduleName + "api/mnpSubscribeQueryAll"; // 订阅管理-查询订阅
export const subscribeUseridQuery = moduleName + "api/subscribeUseridQuery"; // 订阅管理-查询订阅者
export const mnpSubscribeAdd = moduleName + "api/mnpSubscribeAdd"; // 订阅管理-添加订阅
export const mnpSubscribeModify = moduleName + "api/mnpSubscribeModify"; // 订阅管理-修改订阅
export const mnpSubscribeRemoveBatch = moduleName + "api/mnpSubscribeRemoveBatch"; // 订阅管理-批量删除订阅
export const unsubscribe = moduleName + "api/unsubscribe"; // 订阅管理-取消订阅
export const mnpSubscribeRemove = moduleName + "api/mnpSubscribeRemove"; // 订阅管理-单条删除
export const mnpSubscribeQueryByPrimaryKey = moduleName + "api/mnpSubscribeQueryByPrimaryKey"; // 订阅管理-查询单条信息

// 实时数据开发
export const tmpTaskFlinkPackageAdd = moduleName + "api/tmpTaskFlinkPackageAdd"; // package类型新增
export const tmpTaskFlinkPackageModify = moduleName + "api/tmpTaskFlinkPackageModify"; //package修改
export const tmpTaskFlinkPackageBatch = moduleName + "api/tmpTaskFlinkPackageBatch"; //移动
export const tmpTaskFlinkPackageRemoveBatch = moduleName + "api/tmpTaskFlinkPackageRemoveBatch"; //删除
export const tmpTaskFlinkPackageCopy = moduleName + "api/tmpTaskFlinkPackageCopy"; //复制
export const tmpTaskFlinkPackageOne = moduleName + "api/tmpTaskFlinkPackageOne"; //单条查询数据

// 数据开发-库管理
export const queryDbDataSource = moduleName + "api/queryDbDataSource";
export const queryPageDbinfo = moduleName + "api/queryPageDbinfo";
export const queryDbinfo = moduleName + "api/queryDbinfo";
export const dropDb = moduleName + "api/dropDb";
export const modDbinfo = moduleName + "api/modDbinfo";
export const createDb = moduleName + "api/createDb";

// 数据开发-表管理
export const modTbinfo = moduleName + "api/modTbinfo";
export const createTable = moduleName + "api/createTable";
export const dropTable = moduleName + "api/dropTable";
export const queryDbTbInfoPage = moduleName + "api/queryDbTbInfoPage";
export const queryTableInfo = moduleName + "api/queryTableInfo";
export const queryTableAllFields = moduleName + "api/queryTableAllFields";
export const queryTablePartitionInfo = moduleName + "api/queryTablePartitionInfo";
export const importWareHouseTableFile = moduleName + "api/importWareHouseTableFile";

export const createWareHouseTable = moduleName + "api/createWareHouseTable";
export const dropWareHouseTable = moduleName + "api/dropWareHouseTable";
export const queryWareHouseDbDataType = moduleName + "api/queryWareHouseDbDataType";
export const queryAllWareHouseTable = moduleName + "api/queryAllWareHouseTable";
export const queryAllWareHouseLevel = moduleName + "api/queryAllWareHouseLevel";
export const queryDetailByWareHouseLevel = moduleName + "api/queryDetailByWareHouseLevel";
export const queryWareHouseTableInfo = moduleName + "api/queryWareHouseTableInfo";
export const queryWareHouseTableKeyFields = moduleName + "api/queryWareHouseTableKeyFields";
export const queryWareHouseTableAllFields = moduleName + "api/queryWareHouseTableAllFields";
export const queryWareHouseTablePartitionInfo = moduleName + "api/queryWareHouseTablePartitionInfo";
export const queryWareHouseTablesPageBySource = moduleName + "api/queryWareHouseTablesPageBySource";

// 数据开发-存储过程
export const pageProcedure = moduleName + "api/pageProcedure";
export const getProcedureSql = moduleName + "api/getProcedureSql";
export const editProcedure = moduleName + "api/editProcedure";
export const deleteProcedure = moduleName + "api/deleteProcedure";

/** 数据源管理》连接管理 */
export const dapMetaDataColumnQuery = moduleName + "api/dapMetaDataColumnQuery"; //查询表字段信息
