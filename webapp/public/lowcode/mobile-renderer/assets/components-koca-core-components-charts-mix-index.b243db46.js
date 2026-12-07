import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, a as openBlock, c as createBlock, b as withCtx, e as createVNode, i as index$h } from "./index.11e532eb.js";
import _sfc_main$1 from "./components-koca-core-components-charts-index.9fdfd52a.js";
import "./canvas.a9f63150.js";
import "./resize-sensor.e7233ed3.js";
import "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  columnBarBorderCircle: false,
  columnLinearType: "none",
  columnLinearOpacity: 1,
  columnColorStop: 0,
  areaGradient: false,
  areaOpacity: 0.2,
  lineWidth: 2,
  enableScroll: false,
  disableXAxisGrid: true,
  disableYAxisGrid: false,
  yAxisGridType: "solid",
  yAxisGridColor: "#cccccc",
  yAxisDashLength: 8
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    color: null,
    chartData: null,
    columnWidth: null,
    columnSeriesGap: null,
    columnBarBorderCircle: { type: Boolean },
    columnBarBorderRadius: null,
    columnLinearType: null,
    columnLinearOpacity: null,
    columnCustomColor: null,
    columnColorStop: null,
    areaGradient: { type: Boolean },
    areaOpacity: null,
    lineWidth: null,
    enableScroll: { type: Boolean },
    disableXAxisGrid: { type: Boolean },
    disableYAxisGrid: { type: Boolean },
    yAxisData: null,
    yAxisGridType: null,
    yAxisGridColor: null,
    yAxisDashLength: null
  }, {
    ...props
  }),
  setup(__props) {
    const props2 = __props;
    return (_ctx, _cache) => {
      const _component_v_uni_view = index$h;
      return openBlock(), createBlock(_component_v_uni_view, null, {
        default: withCtx(() => [
          createVNode(_sfc_main$1, {
            type: "mix",
            options: {
              color: props2.color,
              padding: [15, 15, 0, 5],
              enableScroll: props2.enableScroll,
              legend: {},
              xAxis: {
                disableGrid: props2.disableXAxisGrid
              },
              yAxis: {
                disableGrid: props2.disableYAxisGrid,
                gridType: props2.yAxisGridType,
                gridColor: props2.yAxisGridColor,
                dashLength: props2.yAxisDashLength,
                showTitle: true,
                splitNumber: 5,
                padding: 10,
                data: props2.yAxisData
              },
              extra: {
                mix: {
                  column: {
                    width: props2.columnWidth,
                    seriesGap: props2.columnSeriesGap,
                    barBorderCircle: props2.columnBarBorderCircle,
                    barBorderRadius: props2.columnBarBorderRadius,
                    linearType: props2.columnLinearType,
                    linearOpacity: props2.columnLinearOpacity,
                    customColor: props2.columnCustomColor,
                    colorStop: props2.columnColorStop
                  },
                  area: { gradient: props2.areaGradient, opacity: props2.areaOpacity },
                  line: { width: props2.lineWidth }
                }
              }
            },
            chartData: props2.chartData
          }, null, 8, ["options", "chartData"])
        ]),
        _: 1
      });
    };
  }
});
export {
  _sfc_main as default
};
