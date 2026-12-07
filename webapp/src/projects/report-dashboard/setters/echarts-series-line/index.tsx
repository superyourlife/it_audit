import { defineComponent, ref, watch } from "vue";
import { set } from "lodash-es";
import { emitUpdateChart } from "@/projects/report-dashboard/utils/useEvents";
import { useI18n } from "@szkingdom.koca/template/hooks";

interface ISeriesLineConfig {
  smooth?: boolean;
  lineStyle: {
    type?: "solid" | "dashed" | "dotted";
    width?: number;
  };
  showSymbol?: boolean;
  connectNulls?: boolean;
}

export default defineComponent({
  name: "EChartsSeriesLine",
  props: {
    modelValue: {
      type: Object,
      default: () => ({
        lineStyle: {},
      }),
    },
    nodeId: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue", "change"],
  setup(props, { emit }) {
    const { t } = useI18n();

    const lineTypeOptions = [
      { label: t("reportDashboard.setters.echartsLine.curveLine"), value: true },
      { label: t("reportDashboard.setters.echartsLine.straightLine"), value: false },
    ];
    const lineStyleTypeOptions = [
      { label: t("reportDashboard.setters.echartsLine.solidLine"), value: "solid" },
      { label: t("reportDashboard.setters.echartsLine.dashedLine"), value: "dashed" },
      { label: t("reportDashboard.setters.echartsLine.dottedLine"), value: "dotted" },
    ];
    const emptyOptions = [
      { label: t("reportDashboard.setters.echartsLine.continuousLine"), value: false },
      { label: t("reportDashboard.setters.echartsLine.brokenLine"), value: true },
    ];

    // TODO 比较奇怪，computed get/set的方式不行，只好ref + watch
    const val = ref<ISeriesLineConfig>({
      ...props.modelValue,
      showSymbol: props.modelValue.showSymbol ?? true,
    } as any);

    watch(
      () => val.value,
      () => {
        emit("update:modelValue", val.value);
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
              <span>{t("reportDashboard.setters.echartsLine.lineType")}</span>
            </div>
            <div class="bi-setter-item__content">
              <kui-radio-group
                isButton
                size="small"
                options={lineTypeOptions}
                v-model={val.value.smooth}
              />
            </div>
          </div>
          <div class="bi-setter-item">
            <div class="bi-setter-item__header">
              <span>{t("reportDashboard.setters.echartsLine.lineStyle")}</span>
            </div>
            <div class="bi-setter-item__content">
              <kui-radio-group
                isButton
                size="small"
                options={lineStyleTypeOptions}
                modelValue={val.value.lineStyle?.type || true}
                onUpdate:modelValue={(v) => set(val.value, "lineStyle.type", v)}
              />
            </div>
          </div>
          <div class="bi-setter-item">
            <div class="bi-setter-item__header">
              <span>{t("reportDashboard.setters.echartsLine.lineWidth")}</span>
            </div>
            <div class="bi-setter-item__content">
              <kui-number
                size="small"
                modelValue={val.value.lineStyle?.width || true}
                onUpdate:modelValue={(v) => set(val.value, "lineStyle.width", v)}
                width="100%"
                min={1}
              />
            </div>
          </div>
          <div class="bi-setter-item">
            <div class="bi-setter-item__header">
              <span>{t("reportDashboard.setters.echartsLine.showSymbol")}</span>
            </div>
            <div class="bi-setter-item__content">
              <kui-switch size="small" v-model={val.value.showSymbol} />
            </div>
          </div>
          <div class="bi-setter-item">
            <div class="bi-setter-item__header">
              <span>{t("reportDashboard.setters.echartsLine.connectNulls")}</span>
            </div>
            <div class="bi-setter-item__content">
              <kui-radio-group
                isButton
                size="small"
                options={emptyOptions}
                v-model={val.value.connectNulls}
              />
            </div>
          </div>
        </div>
      );
    };
  },
});
