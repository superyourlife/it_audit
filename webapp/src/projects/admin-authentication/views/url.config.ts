import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
const { getApiPrefix } = useRootSetting();
const moduleName = getApiPrefix.value.AUTHCENTER_URL_PREFIX;

const ApiList = {
  queryAppList: "app/list", // 应用管理list
  getAppById: "app/detail", // 项详细信息
  createApp: "app/create", // 增
  updataApp: "app/update", // 改
  deleteApp: "app/delete", // 删

  refreshSelect: "app/refresh-secret", // 刷新应用秘钥
  disableApp: "app/disable", // 禁用
  enableApp: "app/enable", // 启用

  eventlogList: "event-log/list", // 日志list

  online: "auth/user/online", // 在线用户
  kick: "auth/user/kick", // 踢人下线
};

for (const key in ApiList) {
  ApiList[key] = moduleName + ApiList[key];
}

export default ApiList;
