import { defineComponent, h, ref, onMounted, onBeforeUnmount } from "vue";
import {
  KuiVePie,
  KuiVeLine,
  KuiVeMap,
  KuiVeScatter,
  KuiVeFunnel,
  KuiVeRadar,
  KuiVeBar,
  KuiVeRing,
  KuiVeHistogram,
  KuiVeCandle,
  KuiVeWordcloud,
  KuiVeHeatmap,
  KuiVeSankey,
} from "@szkingdom.koca/charts";
import "./index.scss";

const type2Comp = {
  KuiVePie,
  KuiVeLine,
  KuiVeMap,
  KuiVeScatter,
  KuiVeFunnel,
  KuiVeRadar,
  KuiVeBar,
  KuiVeRing,
  KuiVeHistogram,
  KuiVeCandle,
  KuiVeWordcloud,
  KuiVeHeatmap,
  KuiVeSankey,
};

export default defineComponent({
  name: "BaseChart",
  props: {
    componentType: {
      type: String,
      default: "",
    },
  },
  emits: ["highlight", "downplay"],
  setup(props, { attrs, emit, expose }) {
    const chart = ref();

    const handleHighlight = (e) => {
      emit("highlight", e);
    };

    const handleDownplay = (e) => {
      emit("downplay", e);
    };

    onMounted(() => {
      if (!chart.value?.chart) return;
      // 监听高亮事件（用于图表联动）
      chart.value.chart.on("highlight", handleHighlight);
      // 监听取消高亮事件
      chart.value.chart.on("downplay", handleDownplay);
    });

    onBeforeUnmount(() => {
      if (!chart.value?.chart) return;
      chart.value.chart.off("highlight", handleHighlight);
      chart.value.chart.off("downplay", handleDownplay);
    });

    expose({
      chart,
    });

    return () => {
      if (!props.componentType) {
        return null;
      }
      return h(type2Comp[props.componentType], {
        ...attrs,
        ref: chart,
      });
    };
  },
});
