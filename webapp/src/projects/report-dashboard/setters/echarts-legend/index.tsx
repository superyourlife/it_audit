import { defineComponent, reactive } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import StyleSettings from "@/projects/report-dashboard/setters/style-settings";
import { emitUpdateChart } from "@/projects/report-dashboard/utils/useEvents";
import bottomLegend from "/@/assets/icons/bottom-legend.svg";
import leftLegend from "/@/assets/icons/left-legend.svg";
import rightLegend from "/@/assets/icons/right-legend.svg";
import topLegend from "/@/assets/icons/top-legend.svg";
import noLegend from "/@/assets/icons/no-legend.svg";

export default defineComponent({
  name: "EChartsLegend",
  props: {
    nodeId: {
      type: String,
      default: "",
    },
    modelValue: {
      type: Object,
      // 默认上方中间
      default: () => ({
        show: true,
        orient: "horizontal",
        top: 0,
        left: "center",
      }),
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const options = [
      {
        title: t("reportDashboard.setters.echartsLegend.none"),
        content: <kui-svg-icon data={noLegend} />,
        value: "none",
        config: {
          show: false,
        },
      },
      {
        title: t("reportDashboard.setters.echartsLegend.top"),
        content: <kui-svg-icon data={topLegend} />,
        value: "top",
        config: {
          show: true,
          orient: "horizontal",
          top: 0,
        },
      },
      {
        title: t("reportDashboard.setters.echartsLegend.bottom"),
        content: <kui-svg-icon data={bottomLegend} />,
        value: "bottom",
        config: {
          show: true,
          orient: "horizontal",
          bottom: 0,
        },
      },
      {
        title: t("reportDashboard.setters.echartsLegend.left"),
        content: <kui-svg-icon data={leftLegend} />,
        value: "left",
        config: {
          show: true,
          orient: "vertical",
          left: 0,
        },
      },
      {
        title: t("reportDashboard.setters.echartsLegend.right"),
        content: <kui-svg-icon data={rightLegend} />,
        value: "right",
        config: {
          show: true,
          orient: "vertical",
          right: 0,
        },
      },
    ];
    const verticalOptions = [
      { label: t("reportDashboard.setters.echartsLegend.vertical.top"), value: "top" },
      { label: t("reportDashboard.setters.echartsLegend.vertical.middle"), value: "middle" },
      { label: t("reportDashboard.setters.echartsLegend.vertical.bottom"), value: "bottom" },
    ];
    const horizontalOptions = [
      { label: t("reportDashboard.setters.echartsLegend.horizontal.left"), value: "left" },
      { label: t("reportDashboard.setters.echartsLegend.horizontal.center"), value: "center" },
      { label: t("reportDashboard.setters.echartsLegend.horizontal.right"), value: "right" },
    ];
    const state = reactive({
      model: {
        show: true,
        orient: "horizontal",
        top: 0,
        left: "center",
        textStyle: {
          color: "#333",
          fontSize: 12,
          fontWeight: "normal",
          fontStyle: "normal",
        },
        ...props.modelValue,
      },
    });
    watch(
      () => state.model,
      (val) => {
        emit("update:modelValue", val);
        emitUpdateChart(props.nodeId);
      },
      { deep: true },
    );
    const currentCheck = computed(() => {
      return options.find(
        (i) =>
          (props.modelValue.show === false && i.config.show === props.modelValue.show) ||
          (i.config.orient === props.modelValue.orient &&
            i.config[i.value] === props.modelValue[i.value]),
      );
    });
    const handleClickPosition = (position) => {
      const newVal = { ...position.config };
      // 根据orient，获取控制其对齐的属性
      const getKey = (orient) => (orient === "vertical" ? "top" : "left");
      // 获得当前对齐的属性值
      const curPos = props.modelValue[getKey(props.modelValue.orient)];
      if (position.config.orient !== props.modelValue.orient) {
        // orient变化，需要转换当前对齐的属性值
        const inverseKeyMap = {
          top: "left",
          middle: "center",
          bottom: "right",
          left: "top",
          center: "middle",
          right: "bottom",
        };
        newVal[getKey(position.config.orient)] = inverseKeyMap[curPos];
      } else {
        newVal[getKey(position.config.orient)] = curPos;
      }
      state.model = {
        textStyle: state.model.textStyle,
        ...newVal,
      };
    };

    return () => {
      return (
        <div class="bils">
          <div class="bils-position-container">
            {options.map((i) => (
              <kui-tooltip effect="dark" content={i.title} placement="top-start">
                <div
                  class={["bils-position-item", currentCheck.value?.title === i.title && "checked"]}
                  onClick={() => handleClickPosition(i)}
                >
                  {i.content}
                </div>
              </kui-tooltip>
            ))}
          </div>
          {props.modelValue.orient === "vertical" ? (
            <kui-radio-group
              size="small"
              v-model={state.model.top}
              options={verticalOptions}
              isButton
            />
          ) : (
            <kui-radio-group
              size="small"
              v-model={state.model.left}
              options={horizontalOptions}
              isButton
            />
          )}
          <StyleSettings v-model={state.model.textStyle} style="margin-top: 6px" />
        </div>
      );
    };
  },
});
