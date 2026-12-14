const moduleName = "it-situation/";

const ApiList: Record<string, string> = {
  importValidate: "api/data-report/data/import/validate",
  importConfirm: "api/data-report/data/import/confirm",
  transportPolicy: "api/data-report/data/transportPolicy",
  reportFormList: "api/data-report/data/getReportFormList",
  ownerOrg: "api/data-report/data/getOwnerOrg",
  allOrg: "api/data-report/data/getAllOrg",
  reportData: "api/data-report/data/getReportData",
  regionTree: "api/data-report/data/getRegionTree",
  save: "api/data-report/data/save",
  needCreateRealtimeTask: "api/data-report/data/needCreateRealtimeTask",
  selectByCategoryCode: "api/data-report/data/selectByCategoryCode",
  downloadByCategoryCode: "api/data-report/data/downloadReportRecord",
  downloadReportTemplate: "api/data-report/data/downloadReportTemplate",
  dictByCategoryCode: "api/data-report/data/getDictByCategoryCode",
  dataTypeByName: "api/data-report/data/getDataTypeByName",
};

for (const key in ApiList) {
  ApiList[key] = moduleName + ApiList[key];
}

export default ApiList;
