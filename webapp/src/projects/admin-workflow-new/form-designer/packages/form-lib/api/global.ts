import { getCurrentInstance } from "vue";
import apiList from "../../../url.config";

export const useGlobalApi = () => {
  const { $http } = getCurrentInstance()?.proxy!;
  const httpClient = $http;

  // 流程管理后端删除了该接口
  /**
   *
   */
  // function queryGlobalFncVar() {
  // return httpClient.get(apiList.globalVarList, {});
  // }

  function queryGlobalDetail() {}

  function saveGlobalFncVar(data) {
    return httpClient.post(apiList.createGlobalVar, data);
  }

  function updateGlobalFncVar(data) {
    return httpClient.post(apiList.updateGlobalVar, data);
  }

  function deleteGlobalFncVar(data) {
    return httpClient.post(apiList.deleteGlobalVar, data);
  }
  return {
    // queryGlobalFncVar,
    queryGlobalDetail,
    saveGlobalFncVar,
    updateGlobalFncVar,
    deleteGlobalFncVar,
  };
};
