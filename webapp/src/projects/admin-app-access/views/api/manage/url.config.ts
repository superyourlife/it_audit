/*
 * <p>文件名称: ${file_name}</p>
 * <p>项目描述: KOCA 金证云原生平台 V1.0.0</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: 版权所有(C)2019-2020</p>
 */
/*
 * @Description:
 * @Author:
 * @Date: 2019-10-31 16:44:43
 * @LastEditors: wuqianyun wuqianyun@szkingdom.com
 */
const ApiList = {
  // 接口调用授权
  // queryServiceList: "api-auth/service/page", // 查询已授权服务
  queryServiceList: "api-auth/api/query/page", // 查询已授权服务
  deleteAuthedInterface: "api-auth/api/delete", // 删除已授权接口
  // authApp: "api-auth/api/auth", // 应用授权
  authApp: "api-auth/api/add", // 应用授权
  // queryNAuthedInterface: "api-auth/api/page", // 查询未授权接口
  queryNAuthedInterface: "api-auth/api/page", // 查询未授权接口
  queryAuthedInterface: "api-auth/api/query", // 查询已授权接口
  pageAuthedInterface: "api-auth/api/query/page", // 分页查询已授权的接口
  getAllAppList: "api-auth/access-app/get-all", // 查询所有应用
  queryNServiceList: "api-auth/service", // 查询未授权服务
  getVersionList: "api-auth/api/versions", // 查询版本

  // 第三方应用信息管理
  commonAppInterface: "api-auth/access-app", // 增删改共用
  getAppList: "api-auth/access-app/page", // 查询接入应用
  delIpAdress: "api-auth/black-white-list", // 增删Ip地址共用
  getIpAdressList: "api-auth/black-white-list/query", // 查询已添加Ip地址
  getSecurityCode: "api-auth/access-app/get-security", // 获取安全码

  // 第三方接口管理
  addApi: "authorizable/api-add", // 新增接口
  delApi: "authorizable/api-delete", // 删除接口
  updateApi: "authorizable/api-update", // 查询接口
  queryApi: "authorizable/api-query", // 查询接口
  // queryApi: "authorizable/api-all", // 查询接口
};

export function getApiList(instance) {
  const apiList = {};
  const moduleName = (instance as any).$app.apiPrefix.USER_URL_PREFIX;
  for (const key in ApiList) {
    apiList[key] = moduleName + ApiList[key];
  }
  return apiList as any;
}
