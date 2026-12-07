import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, a as openBlock, c as createBlock, b as withCtx, e as createVNode, i as index$h } from "./index.11e532eb.js";
import _sfc_main$1 from "./components-koca-core-components-charts-index.9fdfd52a.js";
import "./canvas.a9f63150.js";
import "./resize-sensor.e7233ed3.js";
import "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  type: "default",
  width: 15,
  labelColor: "#666666",
  labelOffset: 13,
  startAngle: 0.75,
  endAngle: 0.25,
  startNumber: 0,
  endNumber: 100,
  splitLineFixRadius: 0,
  splitLineSplitNumber: 10,
  splitLineWidth: 15,
  splitLineColor: "#FFFFFF",
  splitLineChildNumber: 5,
  splitLineChildWidth: 5,
  pointerWidth: 15,
  pointerColor: "auto",
  enableScroll: false,
  disableXAxisGrid: true,
  disableYAxisGrid: false,
  yAxisGridType: "solid",
  yAxisGridColor: "#cccccc",
  yAxisDashLength: 8,
  yAxisMinValue: 0
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    color: null,
    chartData: null,
    type: null,
    width: null,
    labelColor: null,
    labelOffset: null,
    startAngle: null,
    endAngle: null,
    startNumber: null,
    endNumber: null,
    formatter: null,
    format: null,
    splitLineFixRadius: null,
    splitLineSplitNumber: null,
    splitLineWidth: null,
    splitLineColor: null,
    splitLineChildNumber: null,
    splitLineChildWidth: null,
    pointerWidth: null,
    pointerColor: null,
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
            type: "gauge",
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
                data: [
                  {
                    min: props2.yAxisMinValue,
                    max: props2.yAxisMaxValue,
                    tofix: props2.yAxisValueToFix,
                    unit: props2.yAxisValueUnit
                  }
                ]
              },
              extra: { gauge: { type: props2.type, width: props2.width, labelColor: props2.labelColor, labelOffset: props2.labelOffset, startAngle: props2.startAngle, endAngle: props2.endAngle, startNumber: props2.startNumber, endNumber: props2.endNumber, formatter: props2.formatter, format: props2.format, splitLine: { fixRadius: props2.splitLineFixRadius, splitNumber: props2.splitLineSplitNumber, width: props2.splitLineWidth, color: props2.splitLineColor, childNumber: props2.splitLineChildNumber, childWidth: props2.splitLineChildWidth }, pointer: { width: props2.pointerWidth, color: props2.pointerColor } } }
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
