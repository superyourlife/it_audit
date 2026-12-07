import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
const { getApiPrefix } = useRootSetting();
const moduleName = getApiPrefix.value.PARAM_URL_PREFIX;
const maskItemApiPrefix = "mask/item/";
const maskItemPermApiPrefix = "mask/perm/";
const ApiList = {};
const MaskItemApiList = {
  // mask item manage rest api
  addMaskItem: "add", // 新增脱敏项
  queryMaskItem: "query-page", // 分页查询脱敏项
  queryAllMaskItem: "query-all", // 查询脱敏项
  modifyMaskItem: "modify", // 修改脱敏项
  removeMaskItem: "remove", // 删除脱敏项

  // mask item field rest api
  queryMaskItemField: "query-field", // 查询脱敏项
  addMaskItemFiled: "add-field", // 新增脱敏项字段
  removeMaskItemFiled: "remove-field", // 删除脱敏项字段

  // mask item permission rest api
  queryMaskItemPerm: ""
};

const MaskItemPermApiList = {

  // mask item permission rest api
  queryMaskItemPerm: "query-page",
  saveMaskItemPerm: "save",
  queryMaskItemPermPenu: "menu",
  removeMaskItemPerm: "remove",
  queryUserInfoSimple: "user/query-simple", // 人员信息查询（简约）
};

const UserApiList = {

  // user info rest api
  queryUserInfoSimple: "user/query-simple", // 人员信息查询（简约）
};

for (const key in MaskItemApiList) {
  ApiList[key] = moduleName + maskItemApiPrefix + MaskItemApiList[key];
}

for (const key in MaskItemPermApiList) {
  ApiList[key] = moduleName + maskItemPermApiPrefix + MaskItemPermApiList[key];
}

for (const key in UserApiList) {
  ApiList[key] = moduleName  + UserApiList[key];
}

export default ApiList;
