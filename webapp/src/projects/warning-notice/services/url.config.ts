const moduleName = "it-situation/";

const ApiList: Record<string, string> = {
  profile: "api/warn-notice/profile",
  formDefault: "api/warn-notice/regulator/form/default",
  formDownload: "api/warn-notice/regulator/form/download",
  formParse: "api/warn-notice/regulator/form/parse",
  regulatorPage: "api/warn-notice/regulator/page",
  saveDraft: "api/warn-notice/regulator/save-draft",
  deleteDraft: "api/warn-notice/regulator/delete-draft",
  send: "api/warn-notice/regulator/send",
  orgsWithoutAccount: "api/warn-notice/regulator/orgs-without-account",
  recognizeOrgs: "api/warn-notice/regulator/recognize-orgs",
  defaultGroups: "api/warn-notice/regulator/default-groups",
  audit: "api/warn-notice/regulator/audit",
  regulatorDetail: "api/warn-notice/regulator/detail",
  regulatorDetailExport: "api/warn-notice/regulator/detail/export",
  receiptList: "api/warn-notice/regulator/receipt/list",
  feedbackDetail: "api/warn-notice/regulator/feedback-detail",
  review: "api/warn-notice/regulator/review",
  urge: "api/warn-notice/regulator/urge",
  withdrawPreview: "api/warn-notice/regulator/withdraw-preview",
  withdraw: "api/warn-notice/regulator/withdraw",
  archive: "api/warn-notice/regulator/archive",
  schedulePage: "api/warn-notice/regulator/schedule/page",
  scheduleDetail: "api/warn-notice/regulator/schedule/detail",
  scheduleUpdate: "api/warn-notice/regulator/schedule/update",
  scheduleTerminate: "api/warn-notice/regulator/schedule/terminate",
  institutionPage: "api/warn-notice/institution/page",
  institutionSummary: "api/warn-notice/institution/summary",
  institutionTypeSummary: "api/warn-notice/institution/type-summary",
  institutionReminds: "api/warn-notice/institution/reminds",
  institutionDetail: "api/warn-notice/institution/detail",
  feedbackDraft: "api/warn-notice/institution/feedback/draft",
  feedbackSubmit: "api/warn-notice/institution/feedback/submit",
  forward: "api/warn-notice/institution/forward",
  ccPage: "api/warn-notice/institution/cc/page",
  ccDetail: "api/warn-notice/institution/cc/detail",
  opinionPage: "api/warn-notice/institution/opinion/page",
  opinionDetail: "api/warn-notice/institution/opinion/detail",
  groupPage: "api/warning-notice/regulator/group/page",
  saveGroup: "api/warning-notice/regulator/group/save",
  groupDetail: "api/warning-notice/regulator/group/detail",
  deleteGroup: "api/warning-notice/regulator/group/delete",
  groupImportTemplate: "api/warning-notice/regulator/group/import-template",
  groupOrgSearch: "api/warning-notice/org/search",
  orgSearch: "api/warning-notice/org/search",
};

for (const key in ApiList) {
  ApiList[key] = moduleName + ApiList[key];
}

export default ApiList;
