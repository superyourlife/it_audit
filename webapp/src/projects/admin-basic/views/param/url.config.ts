import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
const { getApiPrefix } = useRootSetting();
const moduleName = getApiPrefix.value.PARAM_URL_PREFIX;

const ApiList = {
  // param
  queryParamInfo: "par/query", // 系统参数查询
  queryParamInfoPage: "par/query/page", // 系统参数查询
  addParamInfo: "par/add", // 系统参数新增
  updateParamInfo: "par/update", // 系统参数修改
  addParamInfoOrg: "par/org/add", // 机构参数新增
  updateParamInfoOrg: "par/org/update", // 机构参数修改

  // dict
  queryDictInfo: "dict/query", // 字典查询
  queryDictInfoPage: "dict/query/page", // 字典查询(page)
  addDictInfo: "dict/add", // 字典新增
  updateDictInfo: "dict/update", // 字典修改
  deleteDictInfo: "dict/delete", // 字典删除
  queryDictItemInfo: "dict/item/query", // 数据字典项查询
  queryDictItemInfoPage: "dict/item/query/page", // 数据字典项分页查询
  addDictItem: "dict/item/add", // 数据字典项新增
  updateDictItem: "dict/item/update", // 数据字典项修改
  delDictItem: "dict/item/delete", // 字典项删除

  // menu
  queryMenuTree: "menu/query", // 菜单查询
  addMenuInfo: "menu/add", // 菜单查询
  updateMenuInfo: "menu/update", // 菜单信息保存
  // getMenuByAuth: "server/menu/query/auth",  // 对应权限菜单查询（暂未实现）
  saveMenuDrag: "menu/drag", // 菜单拖拽

  // menu group
  addMenuGroup: "menu/group/add", // 添加菜单分组
  updateMenuGroup: "menu/group/update", // 编辑菜单分组
  deleteMenuGroup: "menu/group/delete", // 删除菜单分组
  queryMenuGroupPage: "menu/group/page", // 分页查询菜单分组
  saveGroupMenu: "menu/group/save-menu", // 修改菜单分组的菜单权限
  queryGroupMenu: "menu/group/query-menu", // 查询菜单分组下的菜单权限
};

for (const key in ApiList) {
  ApiList[key] = moduleName + ApiList[key];
}

export default ApiList;
