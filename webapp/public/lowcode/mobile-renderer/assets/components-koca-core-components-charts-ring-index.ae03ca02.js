import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, a as openBlock, c as createBlock, b as withCtx, e as createVNode, i as index$h } from "./index.11e532eb.js";
import _sfc_main$1 from "./components-koca-core-components-charts-index.9fdfd52a.js";
import "./canvas.a9f63150.js";
import "./resize-sensor.e7233ed3.js";
import "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  ringWidth: 30,
  centerColor: "#FFFFFF",
  titleName: "收益率",
  titleFontSize: 15,
  titleColor: "#7cb5ec",
  subtitleName: "70%",
  subtitleFontSize: 25,
  subtitleColor: "#7cb5ec",
  activeOpacity: 0.5,
  activeRadius: 10,
  offsetAngle: 0,
  customRadius: 0,
  labelWidth: 15,
  border: true,
  borderWidth: 2,
  borderColor: "#FFFFFF",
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
    ringWidth: null,
    centerColor: null,
    titleName: null,
    titleFontSize: null,
    titleColor: null,
    subtitleName: null,
    subtitleFontSize: null,
    subtitleColor: null,
    activeOpacity: null,
    activeRadius: null,
    offsetAngle: null,
    customRadius: null,
    labelWidth: null,
    border: { type: Boolean },
    borderWidth: null,
    borderColor: null,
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
            type: "ring",
            options: {
              color: props2.color,
              padding: [15, 15, 0, 5],
              enableScroll: props2.enableScroll,
              legend: {},
              title: {
                name: props2.titleName,
                fontSize: props2.titleFontSize,
                color: props2.titleColor
              },
              subtitle: {
                name: props2.subtitleName,
                fontSize: props2.subtitleFontSize,
                color: props2.subtitleColor
              },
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
                ring: {
                  ringWidth: props2.ringWidth,
                  centerColor: props2.centerColor,
                  activeOpacity: props2.activeOpacity,
                  activeRadius: props2.activeRadius,
                  offsetAngle: props2.offsetAngle,
                  customRadius: props2.customRadius,
                  labelWidth: props2.labelWidth,
                  border: props2.border,
                  borderWidth: props2.borderWidth,
                  borderColor: props2.borderColor,
                  linearType: props2.linearType,
                  customColor: props2.customColor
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
