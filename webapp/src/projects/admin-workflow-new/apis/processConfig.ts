import { getCurrentInstance } from "vue";
import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
const { getApiPrefix } = useRootSetting();
const moduleName = getApiPrefix.value.WORKFLOW_URL_PREFIX || "workflow/";

export const useProcessConfigApis = () => {
  const { $http } = getCurrentInstance()?.proxy!;

  const saveProcessConfig = async (solutionId: string, payload) => {
    const url = `${moduleName}processDef/${solutionId}/save`;
    return await $http.put(url, payload);
  };

  return {
    saveProcessConfig,
  };
};
