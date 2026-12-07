import { defineComponent, ref, watch, inject } from "vue";
import { emitUpdateChart } from "@/projects/report-dashboard/utils/useEvents";
import StyleSettings from "@/projects/report-dashboard/setters/style-settings";
import { useI18n } from "@szkingdom.koca/template/hooks";

interface ISeriesBarConfig {
  ringWidth: number;
  outerRadius: number;
  ringCenterText: string;
  ringCenterTextStyle: any;
}

export default defineComponent({
  name: "EChartsSeriesPie",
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
    const rootModel = inject<any>("rootModel");
    const { t } = useI18n();
    const val = ref<ISeriesBarConfig>({
      ringWidth: props.modelValue?.radius?.[0] || 0,
      outerRadius: props.modelValue?.radius?.[1] || 0,
      ringCenterText: props.modelValue.ringCenterText || "",
      ringCenterTextStyle: props.modelValue.ringCenterTextStyle || {},
    });

    const componentType = computed(() => {
      return rootModel?.value?.componentType;
    });

    const updateValue = () => {
      let r: any = null;
      if (componentType.value !== "KuiVeRing") {
        r = {
          radius: [0, val.value.outerRadius],
        };
      } else {
        r = {
          radius: [val.value.outerRadius - val.value.ringWidth, val.value.outerRadius],
          ringCenterText: val.value.ringCenterText,
          ringCenterTextStyle: val.value.ringCenterTextStyle || {},
        };
      }
      if (r.radius[0] === 0 && r.radius[1] === 0) {
        delete r.radius;
      }
      emit("update:modelValue", r);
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
              <span>{t("reportDashboard.setters.echartsPie.pieRadius")}</span>
            </div>
            <div class="bi-setter-item__content">
              <kui-slider
                v-model={val.value.outerRadius}
                max={200}
                input-size="small"
                style="width: 100%"
                show-input
                show-input-controls={false}
              />
            </div>
          </div>

          {componentType.value === "KuiVeRing" && (
            <>
              <div class="bi-setter-item">
                <div class="bi-setter-item__header">
                  <span>{t("reportDashboard.setters.echartsPie.ringWidth")}</span>
                </div>
                <div class="bi-setter-item__content">
                  <kui-slider
                    v-model={val.value.ringWidth}
                    max={200}
                    input-size="small"
                    style="width: 100%"
                    show-input
                    show-input-controls={false}
                  />
                </div>
              </div>
              <div class="bi-setter-item">
                <div class="bi-setter-item__header">
                  <span>{t("reportDashboard.setters.echartsPie.ringCenterText")}</span>
                </div>
                <div class="bi-setter-item__content">
                  <kui-input v-model={val.value.ringCenterText} size="small" style="width: 100%" />
                </div>
              </div>
              <div class="bi-setter-item">
                <div class="bi-setter-item__header">
                  <span>{t("reportDashboard.setters.echartsPie.ringCenterTextStyle")}</span>
                </div>
                <div class="bi-setter-item__content">
                  <StyleSettings v-model={val.value.ringCenterTextStyle} style="width: 100%" />
                </div>
              </div>
            </>
          )}
        </div>
      );
    };
  },
});
