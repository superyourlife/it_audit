import { defineComponent, ref, watch } from "vue";
import { emitUpdateChart } from "@/projects/report-dashboard/utils/useEvents";
import { useI18n } from "@szkingdom.koca/template/hooks";

interface ISeriesScatterConfig {
  symbolSize: number;
}

export default defineComponent({
  name: "EChartsSeriesScatter",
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
  emits: ["update:modelValue", "change"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const val = ref<ISeriesScatterConfig>(props.modelValue as any);

    const updateValue = () => {
      emit("update:modelValue", val.value);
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
              <span>{t("reportDashboard.setters.echartsScatter.dataPointSize")}</span>
            </div>
            <div class="bi-setter-item__content">
              <kui-slider
                v-model={val.value.symbolSize}
                max={100}
                input-size="small"
                style="width: 100%"
                show-input
                show-input-controls={false}
              />
            </div>
          </div>
        </div>
      );
    };
  },
});
