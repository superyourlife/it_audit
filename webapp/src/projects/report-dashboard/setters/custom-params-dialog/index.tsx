import { defineComponent, computed, inject } from "vue";
import { cloneDeep } from "lodash-es";
import { ElMessage } from "element-plus";
import { emitRefreshChart } from "@/projects/report-dashboard/utils/useEvents";
import { useFields } from "@/projects/report-dashboard/utils/useFields";
import { getOperatorOptions } from "@/projects/report-dashboard/utils/const";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "CustomParamsDialog",
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
    nodeId: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const rootModel = inject<any>("rootModel");
    const datasetRef = computed(() => {
      return {
        id: rootModel?.value?.datasetId,
      };
    });
    const { optionsList, optionsMap } = useFields(datasetRef);
    const tableItems = ref([
      {
        label: t("reportDashboard.setters.customParamsDialog.table.field"),
        prop: "id",
      },
      {
        label: t("reportDashboard.settingsPane.conditionRules.operator"),
        prop: "operator",
      },
      {
        label: t("reportDashboard.settingsPane.conditionRules.value"),
        prop: "value",
        width: 250,
      },
    ]);

    const visible = ref(false);
    const list = ref([]);
    const val = computed<any>({
      get() {
        return props.modelValue;
      },
      set(v) {
        emit("update:modelValue", v);
      },
    });

    const openDialog = () => {
      if (!datasetRef.value.id) {
        ElMessage.error(t("reportDashboard.datasetPicker.selectDatasetError"));
        return;
      }
      list.value = cloneDeep(val.value?.data || []);
      visible.value = true;
    };

    const handleConfirm = () => {
      val.value.data = list.value.map((i: any) => ({
        ...i,
        label: optionsMap.value?.[i.id]?.label,
        value: optionsMap.value?.[i.id]?.raw?.fieldType === "INTEGER" ? Number(i.value) : i.value,
        type: optionsMap.value?.[i.id]?.type || "LITERAL",
      }));
      emitRefreshChart(props.nodeId);
      visible.value = false;
    };

    const handleEnableChange = () => {
      emitRefreshChart(props.nodeId);
    };

    return () => {
      return (
        <>
          <kui-checkbox
            modelValue={!!val.value.enable}
            onUpdate:modelValue={(v) => (val.value.enable = !!v)}
            onChange={handleEnableChange}
            size="small"
          >
            {t("reportDashboard.settingsPane.common.enable")}
          </kui-checkbox>
          {val.value.enable && (
            <>
              <kui-button type="default" width="100%" size="small" onClick={openDialog}>
                {t("reportDashboard.settingsPane.data.editCustomFilter")}
              </kui-button>
              <kui-dialog
                title={t("reportDashboard.settingsPane.data.editCustomFilter")}
                v-model={visible.value}
                ok-callback={handleConfirm}
              >
                <kui-table-edit
                  style="width: 100%"
                  showOverflowTooltip={false}
                  items={tableItems.value}
                  v-model={list.value}
                >
                  {{
                    id_edit: (obj) => {
                      return (
                        <kui-select
                          v-model={obj.id}
                          width="100px"
                          options={optionsList.value}
                          clearable={true}
                        />
                      );
                    },
                    operator_edit: (obj) => {
                      return (
                        <kui-select
                          v-model={obj.operator}
                          options={getOperatorOptions(t)}
                          width="100px"
                        />
                      );
                    },
                    value_edit: (obj) => {
                      if (["between", "not_between"].includes(obj.operator)) {
                        return (
                          <>
                            <kui-input
                              v-model={obj.value}
                              width="100px"
                              placeholder={t(
                                "reportDashboard.setters.customParamsDialog.placeholder.startValue",
                              )}
                              style="margin-right: 10px"
                            />
                            <kui-input
                              v-model={obj.value1}
                              width="100px"
                              placeholder={t(
                                "reportDashboard.setters.customParamsDialog.placeholder.endValue",
                              )}
                            />
                          </>
                        );
                      }
                      if (["is_null", "is_not_null"].includes(obj.operator)) {
                        return null;
                      }
                      return <kui-input v-model={obj.value} width="100px" />;
                    },
                  }}
                </kui-table-edit>
              </kui-dialog>
            </>
          )}
        </>
      );
    };
  },
});
