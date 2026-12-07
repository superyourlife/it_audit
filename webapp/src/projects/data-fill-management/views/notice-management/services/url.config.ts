const moduleName = "it-situation/";

const ApiList: Record<string, string> = {
  regulatorPage: "api/work-notice/regulator/page",
  regulatorDetail: "api/work-notice/regulator/detail",
  regulatorOrgPage: "api/work-notice/regulator/org/page",
  saveNotice: "api/work-notice/regulator/save",
  urgeNotice: "api/work-notice/regulator/urge",
  institutionPage: "api/work-notice/institution/page",
  institutionDetail: "api/work-notice/institution/detail",
  regulatorReportYear: "api/data-report/data/regulatorGetReportYear",
  dataReportQuery: "api/data-report/query",
};

for (const key in ApiList) {
  ApiList[key] = moduleName + ApiList[key];
}

export default ApiList;
