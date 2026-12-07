import { computed, defineComponent, ref } from "vue";
import DatasetPicker from "@/projects/report-dashboard/components/dataset-picker";
import DatasetFields from "@/projects/report-dashboard/components/dataset-fields";
import { useFields } from "@/projects/report-dashboard/utils";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "DatasetPanel",
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const showDatasetList = ref(false);

    const state = computed({
      get() {
        return props.modelValue;
      },
      set(v) {
        emit("update:modelValue", v);
      },
    });

    const datasetRef = computed({
      get() {
        return { id: state.value.pickModel.datasetId };
      },
      set(v) {
        state.value.pickModel.datasetId = v;
      },
    });

    const { fieldState, loadingField } = useFields(datasetRef);

    const handleChangeDataset = (dataset) => {
      datasetRef.value = dataset.id;
      if (state.value.pickModel.dimensions?.length) {
        state.value.pickModel.dimensions.length = 0;
      }
      if (state.value.pickModel.measures?.length) {
        state.value.pickModel.measures.length = 0;
      }
    };

    return () => {
      return (
        <>
          {state.value.pickModel.datasetId ? (
            <DatasetFields
              v-loading={loadingField.value}
              fieldState={fieldState}
              dataset={{ name: state.value.pickModel.datasetName }}
              onSwitchDataset={() => (showDatasetList.value = true)}
            />
          ) : (
            <div style="display: flex; flex-direction: column; align-items: center;">
              <kui-empty image empty-text={t("reportDashboard.designerLayout.noData")} />
              <kui-button onClick={() => (showDatasetList.value = true)}>
                {t("reportDashboard.designerLayout.selectDataset")}
              </kui-button>
            </div>
          )}
          <DatasetPicker
            v-model={showDatasetList.value}
            onConfirm={handleChangeDataset}
            datasetId={datasetRef.value.id}
            onUpdateName={(name) => (state.value.pickModel.datasetName = name)}
          />
        </>
      );
    };
  },
});
