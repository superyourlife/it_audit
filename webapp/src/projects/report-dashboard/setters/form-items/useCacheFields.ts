import { getCurrentInstance, ref } from "vue";
import apiList from "/@/projects/report-dashboard/api";
import { requestWithCache } from "/@/projects/report-dashboard/utils/cache";

export const useCacheFields = () => {
  const fieldsMap = ref({});
  const { $http } = getCurrentInstance()?.proxy!;

  const requestFields = async (datasetId) => {
    if (!datasetId) return;

    const [fields] = await requestWithCache(datasetId, () =>
      Promise.all([
        $http!
          .get(apiList.getBiFields, { id: datasetId })
          .then((r) => r.data.filter((i) => i.isShow !== "0")),
        //$http!.get(apiList.getBiParams, { id: datasetRef.value.id }).then((r) => r.data),
      ]),
    );
    fieldsMap.value[datasetId] = fields.map((i) => ({
      label: i.fieldName,
      value: i.id,
      type: "LITERAL",
    }));
  };

  return {
    fieldsMap,
    requestFields,
  };
};
