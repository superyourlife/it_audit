import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, a as openBlock, c as createBlock, b as withCtx, e as createVNode, i as index$h } from "./index.11e532eb.js";
import _sfc_main$1 from "./components-koca-core-components-charts-index.9fdfd52a.js";
import "./canvas.a9f63150.js";
import "./resize-sensor.e7233ed3.js";
import "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  upLineColor: "#f04864",
  upFillColor: "#f04864",
  downLineColor: "#2fc25b",
  downFillColor: "#2fc25b",
  averageShow: true,
  enableScroll: true,
  disableXAxisGrid: true,
  disableYAxisGrid: false,
  yAxisGridType: "solid",
  yAxisGridColor: "#cccccc",
  yAxisDashLength: 8,
  chartData: {}
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    color: null,
    chartData: null,
    upLineColor: null,
    upFillColor: null,
    downLineColor: null,
    downFillColor: null,
    averageShow: { type: Boolean },
    averageName: null,
    averageDay: null,
    averageColor: null,
    enableScroll: { type: Boolean },
    disableXAxisGrid: { type: Boolean },
    disableYAxisGrid: { type: Boolean },
    yAxisGridType: null,
    yAxisGridColor: null,
    yAxisDashLength: null,
    yAxisMinValue: null,
    yAxisMaxValue: null,
    yAxisValueToFix: null,
    yAxisValueUnit: null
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
            type: "candle",
            options: {
              color: props2.color,
              padding: [15, 15, 0, 5],
              enableScroll: props2.enableScroll,
              legend: {},
              xAxis: {
                labelCount: 4,
                itemCount: 40,
                gridColor: "#CCCCCC",
                gridType: "solid",
                dashLength: 4,
                scrollShow: true,
                scrollAlign: "left",
                scrollColor: "#A6A6A6",
                scrollBackgroundColor: "#EFEBEF",
                disableGrid: props2.disableXAxisGrid
              },
              yAxis: {
                disableGrid: props2.disableYAxisGrid,
                gridType: props2.yAxisGridType,
                gridColor: props2.yAxisGridColor,
                dashLength: props2.yAxisDashLength,
                data: [
                  {
                    min: props2.yAxisMinValue,
                    max: props2.yAxisMaxValue,
                    tofix: props2.yAxisValueToFix,
                    unit: props2.yAxisValueUnit
                  }
                ]
              },
              extra: {
                candle: {
                  color: {
                    upLine: props2.upLineColor,
                    upFill: props2.upFillColor,
                    downLine: props2.downLineColor,
                    downFill: props2.downFillColor
                  },
                  average: {
                    show: props2.averageShow,
                    name: props2.averageName,
                    day: props2.averageDay,
                    color: props2.averageColor
                  }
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
