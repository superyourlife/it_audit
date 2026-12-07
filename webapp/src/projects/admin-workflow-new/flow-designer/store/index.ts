import apiList from "/@/projects/admin-workflow-new/url.config";

function createStore() {
  const instance = getCurrentInstance()!;
  const proxy = instance?.proxy;
  const states = reactive({
    processSysVars: [],
    processFormVars: [],
    isVarsInit: false, // 是否初始化过系统变量
    globalFormId: "",
  });

  const mutations = {
    getSysVars: async () => {
      const { data } = await (proxy as any)?.$http.get(apiList.processVars);
      if (data) {
        states.processSysVars = Object.keys(data).map((key) => ({
          value: key,
          label: data[key],
        }));
        states.isVarsInit = true;
      }
    },
    getFormVars: async (formId) => {
      if (!formId && !states.globalFormId) return;
      const { data } = await (proxy as any)?.$http.get(
        apiList.getFormItems + `?formId=${formId || states.globalFormId}`
      );
      if (data?.length) {
        states.processFormVars = data.map((item) => ({
          value: item.id,
          label: item.itemName,
        }));
      }
    },
    setGlobalFormId: (formId: string) => {
      states.globalFormId = formId;
    },
  };

  return {
    states,
    mutations,
  };
}

export default createStore;
