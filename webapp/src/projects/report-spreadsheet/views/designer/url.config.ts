const { SPREADSHEET_URL_PREFIX } =
  (window as any).__PRODUCTION__KOCA__CONF__?.MODULE_API_PREFIX ?? {};

const ApiList = {
  buildSlashHeader: "report/spreadsheet/header/draw", // 斜表头
  uploadImg2Oss: "report/spreadsheet/img/upload", // 单元格图片/背景图片上传
  queryImgPage: "report/spreadsheet/img/page", //单元格图片/背景图片分页查询
  queryDataSubjectTree: "report/spreadsheet/subject/tree", // 查询数据主题树
  queryDataSubjectParamList: "report/spreadsheet/subject/param/list", // 查询报表主题参数列表
  queryDataSubjectFieldList: "report/spreadsheet/subject/field/list", // 查询数据主题字段列表
  queryReportMeta: "report/spreadsheet/meta/query", //查询报表元数据
  saveReportMeta: "report/spreadsheet/meta/save", //保存报表元数据
  querySysParamList: "report/spreadsheet/system/param/list", // 系统参数列表
  queryDictList: "report/dict/all", // 查询系统字典列表
  editReport: "report/spreadsheet/rename", // 修改报表名称

  uploadImg: "report/spreadsheet/img/upload", // 上传图片(背景,单元格)
  imgList: "report/spreadsheet/img/page", // 图片列表

  signList: "report/spreadsheet/sign/list", // 签章列表
  fontFileList: "report/spreadsheet/config/list-fonts", // 字体文件列表
};

for (const key in ApiList) {
  ApiList[key] = SPREADSHEET_URL_PREFIX + ApiList[key];
}

export default ApiList;
