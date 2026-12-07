import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, a as openBlock, c as createBlock, b as withCtx, e as createVNode, i as index$h } from "./index.11e532eb.js";
import _sfc_main$1 from "./components-koca-core-components-charts-index.9fdfd52a.js";
import "./canvas.a9f63150.js";
import "./resize-sensor.e7233ed3.js";
import "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  type: "mount",
  widthRatio: 1,
  borderWidth: 1,
  barBorderCircle: false,
  linearType: "none",
  linearOpacity: 1,
  colorStop: 0,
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
    widthRatio: null,
    borderWidth: null,
    barBorderCircle: { type: Boolean },
    barBorderRadius: null,
    linearType: null,
    linearOpacity: null,
    customColor: null,
    colorStop: null,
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
            type: "mount",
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
              extra: {
                mount: {
                  type: props2.type,
                  widthRatio: props2.widthRatio,
                  borderWidth: props2.borderWidth,
                  barBorderCircle: props2.barBorderCircle,
                  barBorderRadius: props2.barBorderRadius,
                  linearType: props2.linearType,
                  linearOpacity: props2.linearOpacity,
                  customColor: props2.customColor,
                  colorStop: props2.colorStop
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
