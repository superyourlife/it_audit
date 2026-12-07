import { defineComponent, ref, watch } from "vue";
import { emitUpdateChart } from "@/projects/report-dashboard/utils/useEvents";
import StyleSettings from "@/projects/report-dashboard/setters/style-settings";
import LocateData from "/@/projects/report-dashboard/assets/data/pca-code.json";
import { useI18n } from "@szkingdom.koca/template/hooks";

interface ISeriesMapConfig {
  nameMap: any;
  position: string;
  label: {
    show: boolean;
  };
  itemStyle: {
    areaColor: string;
  };
  emphasis: {
    itemStyle: {
      areaColor: string;
    };
  };
}

export default defineComponent({
  name: "EChartsSeriesMap",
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
    const val = ref<ISeriesMapConfig>({
      nameMap: props.modelValue.nameMap
        ? JSON.stringify(props.modelValue?.nameMap || {}, null, 2)
        : JSON.stringify({}),
      label: {
        show: false,
        ...(props.modelValue.label || {}),
      },
      itemStyle: {
        areaColor: props.modelValue.itemStyle?.areaColor,
      },
      emphasis: {
        itemStyle: {
          areaColor: props.modelValue?.emphasis?.itemStyle?.areaColor,
        },
      },
      position: props.modelValue.position,
    });

    const updateValue = () => {
      emit("update:modelValue", {
        ...val.value,
        nameMap: JSON.parse(val.value.nameMap || "{}"),
      });
      emitUpdateChart(props.nodeId);
    };

    watch(() => val.value, updateValue, {
      deep: true,
    });

    return () => {
      return (
        <div>
          <div class="bi-setter-item">
            <div class="bi-setter-item__header">
              <span>{t("reportDashboard.setters.echartsMap.showAreaText")}</span>
            </div>
            <div class="bi-setter-item__content">
              <kui-switch v-model={val.value.label.show} style="width: 100%" />
            </div>
          </div>

          {val.value.label.show && (
            <div class="bi-setter-item">
              <div class="bi-setter-item__header">
                <span>{t("reportDashboard.setters.echartsMap.textStyle")}</span>
              </div>
              <div class="bi-setter-item__content">
                <StyleSettings v-model={val.value.label} style="width: 100%" />
              </div>
            </div>
          )}

          <div class="bi-setter-item">
            <div class="bi-setter-item__header">
              <span>{t("reportDashboard.setters.echartsMap.mapAreaColor")}</span>
            </div>
            <div class="bi-setter-item__content">
              <el-color-picker size="small" show-alpha v-model={val.value.itemStyle.areaColor} />
            </div>
          </div>

          <div class="bi-setter-item">
            <div class="bi-setter-item__header">
              <span>{t("reportDashboard.setters.echartsMap.highlightMapAreaColor")}</span>
            </div>
            <div class="bi-setter-item__content">
              <el-color-picker
                size="small"
                show-alpha
                v-model={val.value.emphasis.itemStyle.areaColor}
              />
            </div>
          </div>

          <div class="bi-setter-item">
            <div class="bi-setter-item__header">
              <span>{t("reportDashboard.setters.echartsMap.switchProvinceCity")}</span>
            </div>
            <div class="bi-setter-item__content">
              <kui-tree-select
                clearable={true}
                filterable={true}
                checkStrictly={true}
                size="small"
                style="width: 100%"
                data={LocateData}
                v-model={val.value.position}
              />
            </div>
          </div>
        </div>
      );
    };
  },
});
