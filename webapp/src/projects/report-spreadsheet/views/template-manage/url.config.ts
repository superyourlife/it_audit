/*
 * @Author: xiongfuquan
 * @Date: 2024-06-07 17:53:04
 * @LastEditors: xiongfuquan
 * @LastEditTime: 2024-08-08 17:29:47
 * @Descripttion:
 */
const { SPREADSHEET_URL_PREFIX } =
  (window as any).__PRODUCTION__KOCA__CONF__?.MODULE_API_PREFIX ?? {};

const ApiList = {
  groupTree: "report/spreadsheet/group/tree", // 表格分组树
  groupCreate: "report/spreadsheet/group/create", // 新增分组
  groupUpdate: "report/spreadsheet/group/update", // 更新分组
  groupDelete: "report/spreadsheet/group/delete", // 删除分组

  tableList: "report/spreadsheet/page", // 表格列表
  tableCreate: "report/spreadsheet/create", // 新增表单
  tableUpdate: "report/spreadsheet/update", // 更新页面
  tableDelete: "report/spreadsheet/delete", // 删除页面
  tableCopy: "report/spreadsheet/copy", // 复制页面

  getTableFiles: "report/spreadsheet/export", // 获取表格数据

  queryHeaderConfig: "report/spreadsheet/config/query/{id}", // 查询导出配置
  saveHeaderConfig: "report/spreadsheet/config/save", // 保存导出配置

  groupData: "report/spreadsheet/group/tree/list", // 报表数据
  exportMeta: "report/spreadsheet/meta/export", // 导出报表元数据

  signList: "report/spreadsheet/sign/page",
  signUpload: "report/spreadsheet/sign/upload",
  signDownload: "report/spreadsheet/sign/download",
  signDelete: "report/spreadsheet/sign/delete",
  signUpdate: "report/spreadsheet/sign/update",
};

for (const key in ApiList) {
  ApiList[key] = SPREADSHEET_URL_PREFIX + ApiList[key];
}

export default ApiList;
