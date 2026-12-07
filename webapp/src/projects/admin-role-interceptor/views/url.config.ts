import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
const { getApiPrefix } = useRootSetting();
const moduleName = getApiPrefix.value.PARAM_URL_PREFIX;

const ApiList = {
  // role control column
  addRoleColumn: "roleColumnInfo/add", // 新增角色接口列信息
  deleteRoleColumn: "roleColumnInfo/delete", // 删除角色接口列信息
  saveRoleColumn: "roleColumnInfo/modify", // 修改角色接口列信息
  queryRoleColumn: "roleColumnInfo/queryRoleColumnInfo", // 查询角色接口列信息
  queryRoleInfo: "roleColumnInfo/queryRoleInfo", // 查询角色列表
};

for (const key in ApiList) {
  ApiList[key] = moduleName + ApiList[key];
}

export default ApiList;
