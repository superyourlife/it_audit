const { WORKFLOW_URL_PREFIX, WORKFLOW_ADMIN_URL_PREFIX, PARAM_URL_PREFIX, AUTH_URL_PREFIX } =
  (window as any).__PRODUCTION__KOCA__CONF__?.MODULE_API_PREFIX ?? {};
const moduleName = WORKFLOW_URL_PREFIX || "";
const moduleName2 = WORKFLOW_ADMIN_URL_PREFIX || "";
const paramUrlPrefix = PARAM_URL_PREFIX;
const authUrlPrefix = AUTH_URL_PREFIX;

const ApiList = {
  todoTaskListPage: "task/todoTaskListPage",
  taskFormDetail: "task/taskFormDetail",
  // 查询流程的流程状态（审批环节）
  taskHistory: "history/proInstanceTasks",
  // 获取流程的流程图数据
  getTaskGraphData: "coordinate/processInstance",
  // 审批暂存
  saveTaskFormData: "task/saveTaskFormData",
  // 批量通过审批
  batchCompleteTask: "task/batchCompleteTask",
  // 查询流程图模板
  queryProcessTemplate: "model/modelPage",
  // 新增流程模板
  addProcessTemplate: "model/createModel",
  // 复制流程模板
  copyProcessTemplate: "model/saveCopiedModel",

  // 修改流程模板
  updateProcessTemplate: "model/updateModel",
  // 删除流程模板
  deleteProcessTemplate: "model/deleteModel",
  // 导出模板
  exportProcessTemplate: "model/exportModel",
  // 导入模板
  importProcessTemplate: "model/importModel",
  // 流程分类
  categoryList: "category/categoryList",
  // 已办列表
  doneTasksPage: "task/doneTasksPage",
  // 我的申请列表
  myStartedProcessPage: "task/myStartedProcessPage",
  // 草稿列表
  draftPage: "process/draftPage",
  // 流程列表
  proSolutionPage: "processDef/proSolutionPage",
  // 收藏/取消流程
  collectProcess: "processDef/favorite/save",
  // 抄送列表
  // ccTaskListPage: "task/ccTaskListPage",
  ccTaskListPage: "task/ccProcessInstanceListPage",
  // 将未读改为已读
  readCcProcessInstance: "task/readCcProcessInstance",
  // 查询全部的人员数据
  userList: "user/userList",
  // 根据用户名查询人员数据
  getUserListByName: "user/getUserListByName",
  // 删除草稿
  deleteDraft: "process/deleteDraft",

  // 发起流程 -> 流程图
  processDefinition: "coordinate/processDefinition",
  // 发起流程 -> 流程表单
  processFormDetail: "process/processFormDetail",
  // 发起流程 -> 暂存
  saveProcessDraft: "process/saveProcessDraft",
  // 发起流程 -> 提交
  startProcessByForm: "biz/process/start",
  // 草稿箱 -> 查看草稿的数据
  draftDetail: "process/draftDetail",
  // 获取流程数据信息
  processSysForm: "history/sysFormElementValue",
  // 我的申请 -> 查看流程实例
  processInstanceDetail: "history/processInstanceDetail",
  // 我的已办 -> 查看流程数据
  instanceDiagramData: "task/instanceDiagramData",
  // 流程审批相关
  // 流程审批数据
  proInstanceTasks: "history/proInstanceTasks",
  // 审批提交（同意）
  completeTask: "biz/node/complete",
  // 抄送
  cc: "task/cc",
  // 移交
  handover: "biz/node/handover",
  // 向前加签
  beforeAddSign: "task/addSignBefore",
  // 向后加签
  afterAddSign: "task/addSignAfter",
  // 协助
  // assist: "task/assist",
  assist: "task/serialAssist",
  // 回退
  // rollback: "task/rollbackToDesTask",
  rollback: "biz/node/rollback",
  // reject: "task/rejectToStart",
  reject: "biz/node/reject",
  // 自由跳转
  jump: "biz/node/jump",
  // 否决
  veto: "processInst/endProcess",
  // 撤回
  // recallTask: "task/recallTask",
  recallTask: "biz/node/revoke",
  // 自定义节点
  generateFreeFlow: "task/generateFreeFlow",
  // 查询可回退节点
  rollbackProcessList: "task/historyActivityList",
  // 查询可驳回节点
  rejectProcessList: "task/union/rejectSubmitActivities",

  groupTree: "page/group/tree", // 页面分组树
  groupCreate: "page/group/create", // 新增分组
  groupUpdate: "page/group/update", // 更新分组
  groupDelete: "page/group/delete", // 删除分组

  pageList: "page/list", // 页面列表
  pageCreate: "page/create", // 新增页面
  pageUpdate: "page/update", // 更新页面
  pageDelete: "page/delete", // 删除页面
  pageCopy: "page/copy", // 复制页面
  pageMove: "page/move", // 移动页面
  savePageMeta: "page/meta/save", // 修改页面元数据
  pagePublish: "page/deploy", // 发布页面
  pageMetaData: "page/inst/meta/query", // 查询发布表单元数据

  fileUpload: "page/file/upload",
  fileDetail: "page/file/detail",
  fileDownload: "page/file/download",

  saveWorkflowPageTmpl: "page/tmpl/save", // 元数据存为模版
  getWorkflowPageTmplList: "page/tmpl/list", // 获取模版列表
  deleteWorkflowPageTmpl: "page/tmpl/delete", // 删除模版
  updateWorkflowPageTmpl: "page/tmpl/update", // 更新模版
  getWorkflowPageTmplDetail: "page/tmpl/detail", // 获取模版
  getWorkflowPageInstance: "page/inst/meta/query", // 获取页面实例
  metaInfo: "page/meta/query", // 查询页面（未发布）元数据

  // 业务组件
  getCurrentUser: "page/user/curr/query", // 查询当前用户
  downloadFile: "page/file/download", // 下载附件
  uploadFile: "page/file/upload", // 上传附件
  getFileDetail: "page/file/detail", // 查询附件详情
  getArea: "page/area/query", // 行政区域查询
  getDepartment: "page/dept/query", // 部门查询
  getEmployee: "page/user/query", // 人员查询
  getEmployeeName: "page/user/name/query", // 人员查询（回填用)

  // 复用区块
  saveSection: "page/section/create", // 保存区块
  sectionList: "page/section/tree", // 查询区块列表
  sectionMeta: "page/section/query", // 查询区块元数据

  pageSectionGroup: "page/section/group/tree", // 区块分组
  pageSectionList: "page/section/list", // 区块列表
  createSection: "page/section/create", // 新增区块
  deleteSection: "page/section/delete", // 删除区块
  updateSection: "page/section/update", // 更新区块

  createSectionGroup: "page/section/group/create", // 新增区块分组
  deleteSectionGroup: "page/section/group/delete", // 删除区块分组
  updateSectionGroup: "page/section/group/update", // 更新区块分组
  pageSectionGroupList: "page/section/group/list", // 区块分组列表

  // 流程方案配置：更新方案列表
  updateSolution: `processDef/updateSolution`,
  // 流程方案配置：复制方案
  copySolution: `processDef/copySolution`,
  // 流程方案配置：新增方案
  createSolution: `processDef/createSolution`,
  // 流程方案配置：删除方案
  deleteProSolution: `processDef/deleteProSolution`,
  // 流程方案配置：导入方案
  importSolution: `model/importSolution`,
  // 流程方案配置：导出方案
  exportSolution: `model/exportSolution`,
  // 流程方案配置：导出方案
  exportSolutionVersion: `model/exportSolutionInst`,
  // 流程方案配置：发布方案
  publishProSolution: `processDef/publishProSolution`,
  // 流程方案配置：撤回发布
  unDeployProSolution: `processDef/unDeployProSolution`,
  // 表单列表
  getForms: `form/getForms`,
  //
  beanQuery: `bean/query`,

  // 接口管理list
  beanQuerypage: `bean/querypage`,
  beanUpdate: `bean/update`,
  beanAdd: `bean/add`,
  beanBatchdelete: `/bean/batchdelete`,

  // 流程代理list
  delegatePage: `delegate/delegatePage`,
  // 流程代理删除
  revocationDelegate: `delegate/revocationDelegate`,
  // 可发起的流程
  processList: `processDef/processList`,
  // 校验代理流程参数
  validateRecordList: `delegate/validateRecordList`,
  // 保存新增的代理流程
  saveRecordList: `delegate/saveRecordList`,
  // 保存编辑的代理流程
  saveRecord: `delegate/saveRecord`,
  // 打开编辑弹窗详细数据
  delegateDetail: `delegate/delegateDetail`,
  // 代理日志
  delegateLogPage: "delegate/delegateLogPage",
  // 流程实例监控（管理员）
  processPage: `processInst/processPage`,
  // 流程实例监控（特权人）
  processPagePrivilege: `processInst/privilegedProcessPage`,
  // 挂起
  pendingProcess: `processInst/pendingProcess`,
  // 恢复
  activateProcess: `processInst/activateProcess`,
  // 结束
  endProcess: `processInst/endProcess`,
  // 删除
  deleteProcess: `processInst/deleteProcess`,
  // 分配执行人
  assignUser: `taskInst/assignUser`,
  // 解除执行人
  unassignUser: `taskInst/unassignUser`,

  // 查询选择处理人公式列表
  userScopeFunctions: "function/userScopeFunctions",

  // 详情页 抄送候选人列表
  ccUserScope: "userScope/union/cc",
  // 详情页 移交候选人列表
  handoverScope: "userScope/union/handover",
  // 详情页 协助候选人列表
  assistScope: "userScope/union/assist",
  // 详情页 向前加签候选人列表
  beforeAddSignScope: "userScope/union/beforeAddSign",
  // 详情页 向后加签候选人列表
  afterAddSignScope: "userScope/union/afterAddSign",
  // 附件相关
  // 查询节点下的附件
  getAttachment: "attachment/getAttachment",
  getAttachmentZip: "attachment/getAttachmentsForZip",
  // 附件上传
  uploadAttachment: "attachment/uploadAttachment",
  // 附件删除
  deleteAttachment: "attachment/deleteAttachment",
  // 查看节点下的附件列表
  getAttachmentIdsList: "attachment/getAttachmentIdsList",

  getAllTaskInfo: "processInst/getAllTaskInfo",

  getAllUserTask: "task/getAllUserTask",

  // 修改节点的处理人
  changAssignee: "task/changAssignee",
  getNodeInfo: "processInst/getAllTaskInfo",
  // 获取流程方案的版本
  getProcessIns: "processDef/solutionInstList",
  // 设置流程方案的主版本
  setValidStatus: "processDef/setValidStatus",
  // 删除流程方案的版本
  deleteSolutionInst: "processDef/deleteSolutionInst",
  // 获取流程方案版本的详情
  solutionInstDetail: "processDef/solutionInstDetail",
  // 完成人：公式
  assignFunctions: `function/assignFunctions`,
  // 完成人：公式下拉
  customVars: `function/customVars`,
  // 表单字段详情list
  getFormItems: `form/getFormItems`,
  // 完成人： 组织架构
  groups: `user/groups`,
  // 完成人： 组织分类
  groupTypes: `user/groupTypes`,
  // 完成人某个分类下的数据
  groupsPage: "user/groups/page",
  // 查询流程方案配置
  solutionDetail: "processDef/solutionDetail",

  // 消息通知
  allNotificationTypes: "notification/allTypes",
  allTemplateCodes: "notification/allSysTemplateCodes",
  allNodeCodes: "notification/activityOperationTypes", // 节点处的消息通知code
  notificationPage: "notification/template/page",
  addNotification: "notification/template/create",
  updateNotification: "notification/template/update",
  deleteNotification: "notification/template/delete",
  getNotificationDetail: "notification/template/detail",
  processUrgent: "urgent",
  getUrgentList: "urgent/recordPage",

  processVars: "sysFormElementKeys",

  // 特殊干预
  intervene: "special/operate",

  // 流程统计
  getProcessStatistics: "stats/queryTaskCost",
  queryProcInstStatus: "stats/queryProcInstStatus",
  queryUserInstList: "stats/doneProcessPage",

  // 获取字典数据

  getDict: "dicts",
  getCommentList: "comment/msg/list",
  saveComment: "comment/msg/save",
  getUserComment: "comment/msg/getByUserId",

  // 完成人用户列表
  userPage: "page/range/user-list",

  // 归档权限配置相关接口
  archivePermList: "archive/config/perm/list", // 权限规则列表
  archivePermAdd: "archive/config/perm/add", // 新增权限规则
  archivePermUpdate: "archive/config/perm/update", // 编辑权限规则
  archivePermDelete: "archive/config/perm/delete", // 删除权限规则
  archivePermToggle: "archive/config/perm/toggle", // 启用/禁用权限规则
  archiveConfigFields: "archive/config/fields", // 获取流程表单字段
  archiveSysFields: "archive/config/perm/spel-var", // 系统字段列表
  archivePermRules: "archive/permission-rules", // 流程权限规则列表
  archiveList: "archive/list", // 归档数据列表查询
};

const ApiList2 = {
  globalVarList: "globalVar/queryList", // 全局变量方法列表
  createGlobalVar: "globalVar/create", // 新建全局变量和方法
  updateGlobalVar: "globalVar/update", // 修改全局变量和方法
  deleteGlobalVar: "globalVar/delete", // 删除全局变量和方法
  userQueryAll: "api/user-query-all",
};

const ApiList3 = {
  dict: "dict/item/query",
};

const ApiList4 = {
  userInfo: "userInfo",
};

for (const key in ApiList) {
  ApiList[key] = moduleName + ApiList[key];
}

for (const key in ApiList2) {
  ApiList2[key] = moduleName2 + ApiList2[key];
}

for (const key in ApiList3) {
  ApiList3[key] = paramUrlPrefix + ApiList3[key];
}

for (const key in ApiList4) {
  ApiList4[key] = authUrlPrefix + ApiList4[key];
}

// 存入缓存，兼容旧版流程图，供旧版流程图设计器读取
const baseUrl = process.env.NODE_ENV === "development" ? "api/" : "";
window.localStorage.setItem("workflowBaseUrl", window.location.origin + "/" + baseUrl);

export default { ...ApiList, ...ApiList2, ...ApiList3, ...ApiList4 };
