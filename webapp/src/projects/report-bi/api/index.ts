const moduleName = (window as any).__PRODUCTION__KOCA__CONF__.MODULE_API_PREFIX
  .REPORT_BI_URL_PREFIX;

const ApiList = {
  // 数据主题接口
  dataSetQuery: "report/bi/subject/tree", // 获取数据主题树形数据
  getBiTree: "report/bi/subject/tree",
  getBiFields: "report/bi/subject/field/list",
  getBiParams: "report/bi/subject/param/list",
  getPivotData: "report/bi/pivotTable/query",
  getAdhocData: "report/bi/adHoc/query",
  getMeta: "report/bi/table/meta/query",
  saveMeta: "report/bi/table/meta/save",
  exportAdhoc: "report/bi/adHoc/export",

  groupTree: "report/bi/table/group/tree", // 表格分组树
  groupCreate: "report/bi/table/group/create", // 新增分组
  groupUpdate: "report/bi/table/group/update", // 更新分组
  groupDelete: "report/bi/table/group/delete", // 删除分组

  tableList: "report/bi/table/page", // 表格列表
  tableCreate: "report/bi/table/create", // 新增表单
  tableUpdate: "report/bi/table/update", // 更新页面
  tableDelete: "report/bi/table/delete", // 删除页面
  tableCopy: "report/bi/table/copy", // 复制页面

  getTableFiles: "report/bi/table/export", // 获取表格数据

  queryHeaderConfig: "report/bi/table/config/query/{id}", // 查询导出配置
  saveHeaderConfig: "report/bi/table/config/save", // 保存导出配置

  groupData: "report/bi/table/group/tree/list", // 报表数据
  exportMeta: "report/bi/table/meta/export", // 导出报表元数据
};

for (const key in ApiList) {
  ApiList[key] = moduleName + ApiList[key];
}

export default ApiList;
