import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
const { getApiPrefix } = useRootSetting();
const moduleName = getApiPrefix.value.USER_URL_PREFIX;

const ApiList = {
  // baisc
  basicExport: "export", // 导出接口
  templateDownload: "template/download", // 导入模板文件下载
  // user
  queryUserInfoAll: "api/custom/user-query-all", // 人员信息查询（综合）
  queryOrgNames: "api/custom/org-names", // 机构名称模糊查询
  queryUserDetail: "user/detail", // 人员信息查询（详情）
  queryUserDetailBex: "api/user-detail", // 人员信息查询（详情）
  queryUserInfoSimple: "user/query-simple", // 人员信息查询（简约）
  queryUserInfoSimpleBex: "api/user-query-simple", // 人员信息查询（简约）
  addUserInfo: "user/add", // 人员信息新增
  updateUserInfo: "user/update", // 人员信息修改
  saveUserRole: "user/role/save", // 人员角色保存
  saveUserOrg: "user/org/save", // 人员机构保存
  userFreezeUrl: "user/freeze", // 人员冻结
  userUnfreezeUrl: "user/unfreeze", // 人员解冻
  userCancelUrl: "user/cancel", // 人员注销
  userPwdReset: "pwd/reset", // 人员密码重置
  batchPwdReset: "pwd/batchReset", //批量密码重置
  uploadAvatar: "user/icon/upload",
  avatarDownload: "user/icon/download",
  tempDownload: "temp/download",
  fileUploadAndAnalysis: "file/uploadAndAnalysis",
  fileImport: "file/import",
  fileExport: "file/export",

  // menu-auth
  queryMenuGrant: "menu-grant/query", // 授权菜单权限查询
  queryUserMenuExec: "menu-exec/query-user", // 人员菜单执行权限查询
  saveUserMenuExec: "menu-exec/save-user", // 人员菜单执行权限设置
  queryRoleMenuExec: "menu-exec/query-role", // 角色菜单执行权限查询
  saveRoleMenuExec: "menu-exec/save-role", // 角色菜单执行权限设置

  // role
  queryRoleInfo: "role/query-page", // 角色信息查询（分页）
  addRoleInfo: "role/add", // 角色信息新增
  updateRoleInfo: "role/update", // 角色信息修改
  queryRoleInfoSimple: "role/query-simple", // 角色信息查询（简约）
  queryRoleUserInfo: "role/user/query", // 角色人员信息查询
  saveRoleUserInfo: "role/user/save", // 角色人员信息保存
  queryTenantMenuGrant: "tenant/grant-menu", // 授权租户菜单权限查询
  queryRoleMenuGroup: "role/query-group", // 角色菜单分组
  saveRoleMenuGroup: "role/save-group", // 保存角色的菜单分组
  // org
  queryOrgTreeUrl: "org/query-tree", // 机构信息查询（tree）
  queryOrgDetail: "org/detail", // 机构信息查询（详情）
  addOrgInfo: "org/add", // 机构信息新增
  updateOrgInfo: "org/update", // 机构信息修改
  queryOrgUserInfo: "org/user/query", // 机构人员信息查询
  saveOrgUserInfo: "org/user/save", // 机构人员信息保存

  // own
  queryOwnUserBex: "api/own-user-query", // 个人信息查询
  queryOwnUser: "own/user/query", // 个人信息查询
  updateOwnUser: "own/user/update", // 个人信息修改
  updateOwnPwd: "own/pwd/update", // 个人密码修改
  getOwnMenuExec: "menu-exec/query", // 查询当前登录人员菜单权限

  // menu
  queryMenuTree: "menu/query", // 菜单查询

  // message
  queryBacklogPage: "api/backlog-page", // 消息通知查询
  updateBacklogStatus: "api/update-backlog-status", // 修改消息状态
};

for (const key in ApiList) {
  ApiList[key] = moduleName + ApiList[key];
}

export default ApiList;
