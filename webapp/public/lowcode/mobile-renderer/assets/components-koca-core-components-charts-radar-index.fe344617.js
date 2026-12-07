import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, a as openBlock, c as createBlock, b as withCtx, e as createVNode, i as index$h } from "./index.11e532eb.js";
import _sfc_main$1 from "./components-koca-core-components-charts-index.9fdfd52a.js";
import "./canvas.a9f63150.js";
import "./resize-sensor.e7233ed3.js";
import "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  gridType: "radar",
  gridColor: "#CCCCCC",
  gridCount: 3,
  gridEval: 1,
  radius: 0,
  axisLabel: false,
  axisLabelTofix: 0,
  labelShow: true,
  labelColor: "#666666",
  labelPointShow: false,
  labelPointRadius: 3,
  labelPointColor: "#CCCCCC",
  opacity: 0.2,
  border: false,
  borderWidth: 2,
  linearType: "none",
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
    gridType: null,
    gridColor: null,
    gridCount: null,
    gridEval: null,
    radius: null,
    axisLabel: { type: Boolean },
    axisLabelTofix: null,
    labelShow: { type: Boolean },
    labelColor: null,
    labelPointShow: { type: Boolean },
    labelPointRadius: null,
    labelPointColor: null,
    opacity: null,
    border: { type: Boolean },
    borderWidth: null,
    max: null,
    linearType: null,
    customColor: null,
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
            type: "radar",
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
              extra: { radar: { gridType: props2.gridType, gridColor: props2.gridColor, gridCount: props2.gridCount, gridEval: props2.gridEval, radius: props2.radius, axisLabel: props2.axisLabel, axisLabelTofix: props2.axisLabelTofix, labelShow: props2.labelShow, labelColor: props2.labelColor, labelPointShow: props2.labelPointShow, labelPointRadius: props2.labelPointRadius, labelPointColor: props2.labelPointColor, opacity: props2.opacity, border: props2.border, borderWidth: props2.borderWidth, max: props2.max, linearType: props2.linearType, customColor: props2.customColor } }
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
