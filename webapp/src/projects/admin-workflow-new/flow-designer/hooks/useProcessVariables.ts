import { watch, getCurrentInstance } from "vue";
import apiList from "/@/projects/admin-workflow-new/url.config";
export const useProcessVariables = (formIdRef) => {
  const { $http } = getCurrentInstance()?.proxy!;
  const processVariables = ref([]);

  watch(
    () => formIdRef.value,
    async (val) => {
      if (!val) {
        processVariables.value = [];
        return;
      }
      const data = await getProcessVariables(val);
      processVariables.value = data;
    },
    {
      immediate: true,
    },
  );

  async function getProcessVariables(val) {
    const { data } = await $http.get(apiList.getFormItems, {
      formId: val,
    });
    return data;
  }

  return {
    processVariables,
  };
};
