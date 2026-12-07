import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
const { getApiPrefix } = useRootSetting();
const moduleName = getApiPrefix.value.SUBJECT_URL_PREFIX;

const ApiList = {
  querySubjectList: "report/subject/group/tree/list", // 分层查询数据主题列表数据
  exportSubjectMeta: "report/subject/meta/export", // 导出数据主题元数据
  bexServiceList: "report/subject/bex/service/list",
  bexServiceCreate: "report/subject/bex/service/create",
  bexServiceUpdate: "report/subject/bex/service/update",
  bexServiceDelete: "report/subject/bex/service/delete",
  datasourceTree: "report/subject/datasource/tree/query",
  datasourceList: "report/subject/datasource/metadata/list",
  datasourceFieldList: "report/subject/datasource/metadata/field/list",
  paramList: "report/subject/system/param/list",
  paramScan: "report/subject/param/scan",
  subjectDict: "report/subject/dict",
  functionList: "report/subject/calcite/function/list",
  subjectDetail: "report/subject/detail",
  subjectPreview: "report/subject/preview",
  subjectPreviewById: "report/subject/previewById",
  subjectSave: "report/subject/save",
  sqlPreview: "report/subject/sql/preview",
  tablePreview: "report/subject/table/preview",
  procedurePreview: "report/subject/procedure/preview",
  bexPreview: "report/subject/bex/preview",
  subjectRename: "report/subject/rename",
  subjectMove: "report/subject/move",
  subjectDelete: "report/subject/delete",
  sbujectCopy: "report/subject/copy",
  subjectCacheUpdate: "report/subject/cache/update",
  subjectCacheClean: "report/subject/cache/clean",
  subjectParamList: "report/subject/param/list",
  nl2sql: "report/subject/sql/nl2sql",
  groupTree: "report/subject/group/tree/query",
  groupCreate: "report/subject/group/create",
  groupUpdate: "report/subject/group/update",
  groupMove: "report/subject/group/move",
  groupDelete: "report/subject/group/delete",
  subjectBaseinfo: "report/subject/baseinfo/query",
  permEnable: "report/subject/perm/row/enable",
  permQuery: "report/subject/perm/row/query",
  permSave: "report/subject/perm/row/save",
  permDelete: "report/subject/perm/row/delete",
  colPermEnable: "report/subject/perm/col/enable",
  colPermQuery: "report/subject/perm/col/query",
  colPermSave: "report/subject/perm/col/save",
  colPermDelete: "report/subject/perm/col/delete",
};

for (const key in ApiList) {
  ApiList[key] = moduleName + ApiList[key];
}

export default ApiList;
