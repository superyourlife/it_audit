import { computed, ref, reactive, watch, provide, getCurrentInstance } from "vue";
import apiList from "/@/projects/report-bi/api";

export function useFields(datasetRef) {
  const { $http } = getCurrentInstance()?.proxy!;
  const loadingField = ref(false);
  const fieldState = reactive({
    dimensionList: [] as any[],
    measureList: [] as any[],
    paramList: [] as any[],
  });
  let resolve: any;
  const signal = new Promise((r) => {
    resolve = r;
  });

  const optionsList = computed(() => {
    return [
      ...fieldState.dimensionList.map((i) => ({
        raw: { ...i },
        label: i.fieldName,
        value: i.id,
        type: "LITERAL",
        fieldCategory: i.fieldCategory,
      })),
      ...fieldState.measureList.map((i) => ({
        raw: { ...i },
        label: i.fieldName,
        value: i.id,
        type: "LITERAL",
        fieldCategory: i.fieldCategory,
      })),
      ...fieldState.paramList.map((i) => ({
        raw: { ...i },
        label: i.description || i.paramName,
        value: i.id,
        type: "DATASET_PARAM",
      })),
    ];
  });

  const queryDetail = async () => {
    if (!datasetRef.value?.id) return;
    try {
      loadingField.value = true;
      const [fields, params] = await Promise.all([
        $http!
          .get(apiList.getBiFields, { id: datasetRef.value.id })
          .then((r) => r.data.filter((i) => i.isShow !== "0")),
        $http!.get(apiList.getBiParams, { id: datasetRef.value.id }).then((r) => r.data),
      ]);
      fieldState.dimensionList = fields.filter((i) => i.fieldCategory === "DIMENSION");
      fieldState.measureList = fields.filter((i) => i.fieldCategory !== "DIMENSION");
      fieldState.paramList = params.filter((i) => i.isSystemParam !== "TRUE");
    } finally {
      loadingField.value = false;
      resolve?.();
    }
  };

  watch(
    () => datasetRef.value,
    (v, oldV) => {
      if (v?.id !== oldV?.id) {
        queryDetail();
      }
    },
    { immediate: true },
  );

  provide("fieldOptionsList", optionsList);

  return {
    loadingField,
    optionsList,
    fieldState,
    signal,
  };
}
