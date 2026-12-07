import { defineComponent, ref, watch } from "vue";
import { set } from "lodash-es";
import { emitUpdateChart } from "@/projects/report-dashboard/utils/useEvents";
import { useI18n } from "@szkingdom.koca/template/hooks";

interface ISeriesBarConfig {
  barWidth?: number;
  itemStyle?: {
    borderRadius?: number;
  };
}

export default defineComponent({
  name: "EChartsSeriesBar",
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
    const val = ref<ISeriesBarConfig>(props.modelValue as any);

    watch(
      () => val.value,
      () => {
        emit("update:modelValue", {
          ...val.value,
        });
        emitUpdateChart(props.nodeId);
      },
      {
        deep: true,
      },
    );

    return () => {
      return (
        <div>
          <div class="bi-setter-item">
            <div class="bi-setter-item__header">
              <span>{t("reportDashboard.setters.echartsBar.barWidth")}</span>
            </div>
            <div class="bi-setter-item__content">
              <kui-number v-model={val.value.barWidth} size="small" style="width: 100%" />
            </div>
          </div>

          <div class="bi-setter-item">
            <div class="bi-setter-item__header">
              <span>{t("reportDashboard.setters.echartsBar.borderRadius")}</span>
            </div>
            <div class="bi-setter-item__content">
              <kui-number
                modelValue={val.value.itemStyle?.borderRadius}
                onUpdate:modelValue={(v) => set(val.value, "itemStyle.borderRadius", v)}
                size="small"
                style="width: 100%"
              />
            </div>
          </div>
        </div>
      );
    };
  },
});
