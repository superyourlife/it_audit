import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, a as openBlock, c as createBlock, b as withCtx, e as createVNode, i as index$h } from "./index.11e532eb.js";
import _sfc_main$1 from "./components-koca-core-components-charts-index.9fdfd52a.js";
import "./canvas.a9f63150.js";
import "./resize-sensor.e7233ed3.js";
import "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  type: "funnel",
  activeOpacity: 0.3,
  activeWidth: 10,
  border: true,
  borderWidth: 2,
  borderColor: "#FFFFFF",
  fillOpacity: 1,
  minSize: 0,
  labelAlign: "right",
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
    type: null,
    activeOpacity: null,
    activeWidth: null,
    border: { type: Boolean },
    borderWidth: null,
    borderColor: null,
    fillOpacity: null,
    minSize: null,
    labelAlign: null,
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
            type: "funnel",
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
              extra: { funnel: { type: props2.type, activeOpacity: props2.activeOpacity, activeWidth: props2.activeWidth, border: props2.border, borderWidth: props2.borderWidth, borderColor: props2.borderColor, fillOpacity: props2.fillOpacity, minSize: props2.minSize, labelAlign: props2.labelAlign, linearType: props2.linearType, customColor: props2.customColor } }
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
