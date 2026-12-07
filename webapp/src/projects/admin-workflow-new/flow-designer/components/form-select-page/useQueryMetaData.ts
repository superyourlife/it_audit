import ApiList from "../../../url.config";
export const useQueryMetaData = (instance, props) => {
  const { $http } = instance.proxy;
  const formVersion = ref(props.version);
  const formCode = ref(props.code);
  const metaData = ref(props.metaData);

  async function queryPageInfo() {
    metaData.value = null;
    const params = {
      code: formCode.value,
      version: formVersion.value,
    };
    const { data } = await $http.get(ApiList.pageMetaData, params);
    try {
      metaData.value = JSON.parse(data.workflowPageMeta);
    } catch (error) {
      metaData.value = null;
    }
  }

  return {
    formVersion,
    formCode,
    metaData,
    queryPageInfo,
  };
};
