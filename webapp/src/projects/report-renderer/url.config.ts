const { SPREADSHEET_URL_PREFIX, PARAM_URL_PREFIX } =
  (window as any).__PRODUCTION__KOCA__CONF__?.MODULE_API_PREFIX ?? {};

const apiList = {
  queryReportSchema: "report/spreadsheet/render/{id}", // 查询报表渲染元数据
  export: "report/spreadsheet/export", // 导出
  queryReportMeta: "report/spreadsheet/meta/query", // 查询报表设计元数据
  queryReportParamDefault: "report/spreadsheet/param/parse/{id}", // 查询报表参数默认值
};

for (const key in apiList) {
  apiList[key] = SPREADSHEET_URL_PREFIX + apiList[key];
}

const apiList1 = {
  dict: "dict/item/query",
};

for (const key in apiList1) {
  apiList[key] = PARAM_URL_PREFIX + apiList1[key];
}

export default apiList;
