const moduleName = "it-situation/";

const ApiList: Record<string, string> = {
  formDefault: "api/warn-notice/regulator/form/default",
  formDownload: "api/warn-notice/regulator/form/download",
  formParse: "api/warn-notice/regulator/form/parse",
  formDraft: "api/warn-notice/institution/form/draft",
  formSubmit: "api/warn-notice/institution/form/submit",
  formReview: "api/warn-notice/regulator/form/review",
  regulatorPage: "api/warn-notice/regulator/page",
  publish: "api/warn-notice/regulator/send",
  regulatorDetail: "api/warn-notice/regulator/detail",
  regulatorDetailExport: "api/warn-notice/regulator/detail/export",
  regulatorFeedbackDetail: "api/warn-notice/regulator/feedback-detail",
  regulatorReceiptList: "api/warn-notice/regulator/receipt/list",
  regulatorCcInfoSearch: "api/warn-notice/institution/searchCCInfo",
  regulatorCcList: "api/warn-notice/regulator/cc/list",
  regulatorCcDetail: "api/warn-notice/regulator/ccDetail",
  urge: "api/warn-notice/regulator/urge",
  submitAudit: "api/warn-notice/regulator/audit",
  groupPage: "api/warning-notice/regulator/group/page",
  saveGroup: "api/warning-notice/regulator/group/save",
  groupDetail: "api/warning-notice/regulator/group/detail",
  deleteGroup: "api/warning-notice/regulator/group/delete",
  groupImportTemplate: "api/warning-notice/regulator/group/import-template",
  groupOrgSearch: "api/warning-notice/org/search",
  institutionPage: "api/warn-notice/institution/page",
  institutionTypeSummary: "api/warn-notice/institution/type-summary",
  institutionDetail: "api/warn-notice/institution/detail",
  submitFeedback: "api/warn-notice/institution/submit-feedback",
  institutionAudit: "api/warn-notice/institution/audit",
  institutionForward: "api/warn-notice/institution/forward",
  orgSearch: "api/warning-notice/org/search",
};

for (const key in ApiList) {
  ApiList[key] = moduleName + ApiList[key];
}

export default ApiList;
