import { useAppStoreWithOut } from "@szkingdom.koca/template/store/modules";
const ApiList = {
  queryPageLogSummary: "biz/log/queryPageLogSummary",
  queryPageLogDetail: "biz/log/queryPageLogDetail",
  addLogApi: "biz/log/addLogApi",
  removeLogApi: "biz/log/removeLogApi",
  modifyLogApi: "biz/log/modifyLogApi",
  queryPageLogApi: "biz/log/queryPageLogApi",
  querySummaryTemplate: "biz/log/querySummaryTemplate",
  addSummaryTemplate: "biz/log/addSummaryTemplate",
  updateSummaryTemplate: "biz/log/updateSummaryTemplate",
  deleteSummaryTemplate: "biz/log/deleteSummaryTemplate",
  queryDetailTemplate: "biz/log/queryDetailTemplate",
  addDetailTemplate: "biz/log/addDetailTemplate",
  updateDetailTemplate: "biz/log/updateDetailTemplate",
  deleteDetailTemplate: "biz/log/deleteDetailTemplate",
  getDict: "dict/item/query/page",
  queryLogDetail: "biz/log/queryLogDetail",
};

export function getApiList(): { [key: string]: string } {
  const appStore = useAppStoreWithOut();
  const apiList = {};
  for (const key in ApiList) {
    // 判断路径是否以 "biz/" 开头
    if (ApiList[key].startsWith("biz/")) {
      apiList[key] = appStore.apiPrefix.BIZLOG_URL_PREFIX + ApiList[key];
    } else {
      apiList[key] = appStore.apiPrefix.PARAM_URL_PREFIX + ApiList[key];
    }
  }
  return apiList;
}
