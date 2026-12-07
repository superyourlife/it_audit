import { httpClient } from "@szkingdom.koca/template/utils";

const urlPrefix =
  (window as any)?.__PRODUCTION__KOCA__CONF__?.MODULE_API_PREFIX?.REPORT_BI_URL_PREFIX || "";

const apiList = {
  // 分组管理
  groupTree: "report/dashboard/group/tree", // 表格分组树
  groupCreate: "report/dashboard/group/create", // 新增分组
  groupUpdate: "report/dashboard/group/update", // 更新分组
  groupDelete: "report/dashboard/group/delete", // 删除分组
  groupData: "report/dashboard/group/tree/list", // 表格数据
  exportMeta: "report/dashboard/meta/export", // 导出报表元数据

  // 表格crud
  tableList: "report/dashboard/page", // 表格列表
  tableCreate: "report/dashboard/create", // 新增表单
  tableUpdate: "report/dashboard/update", // 更新页面
  tableDelete: "report/dashboard/delete", // 删除页面
  tableCopy: "report/dashboard/copy", // 复制页面

  // 数据主题
  dataSetQuery: "report/dashboard/subject/tree", // 获取数据主题树形数据
  getBiFields: "report/dashboard/subject/field/list", // 获取数据主题的字段
  getBiParams: "report/dashboard/subject/param/list", // 获取数据主题的参数

  // 元数据
  getPageMeta: "report/dashboard/meta/query",
  savePageMeta: "report/dashboard/meta/save",

  // 大屏背景图片管理
  uploadBackgroundImage: "report/dashboard/img/upload", // 上传背景图片
  queryBackgroundImageList: "report/dashboard/img/page", // 查询背景图片
  deleteBackgroundImage: "report/dashboard/img/delete", // 删除背景图片
  getBackgroundImage: "report/dashboard/img/download/#{fileCode}", // 获取背景图片

  // 数据
  getData: "report/dashboard/chart/data",
};

const ApiList = Object.keys(apiList).reduce(
  (obj, key) => {
    obj[key] = `${urlPrefix}${apiList[key]}`;
    return obj;
  },
  {} as Record<string, string>,
);

export default ApiList;

export function getPageMeta(payload: { id: any }): Promise<{ data: string }> {
  return httpClient.get(ApiList.getPageMeta, payload);
}

export function savePageMeta(payload: { id: any; meta: string }): Promise<any> {
  return httpClient.post(ApiList.savePageMeta, payload);
}
