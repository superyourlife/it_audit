import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, a as openBlock, c as createBlock, b as withCtx, e as createVNode, i as index$h } from "./index.11e532eb.js";
import _sfc_main$1 from "./components-koca-core-components-charts-index.9fdfd52a.js";
import "./canvas.a9f63150.js";
import "./resize-sensor.e7233ed3.js";
import "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  type: "group",
  width: 30,
  seriesGap: 0,
  categoryGap: 6,
  barBorderCircle: false,
  // barBorderRadius: [],
  linearType: "none",
  linearOpacity: 1,
  // customColor: [],
  // colorStop: 0,
  meterBorder: 1,
  meterFillColor: "#ffffff",
  activeBgColor: "#000000",
  activeBgOpacity: 0.08,
  labelPosition: "outside",
  enableScroll: false,
  disableXAxisGrid: true,
  disableYAxisGrid: false,
  yAxisGridType: "solid",
  yAxisGridColor: "#cccccc",
  yAxisDashLength: 8,
  yAxisMinValue: 0,
  chartData: {}
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    color: null,
    type: null,
    chartData: null,
    width: null,
    seriesGap: null,
    categoryGap: null,
    barBorderCircle: { type: Boolean },
    barBorderRadius: null,
    linearType: null,
    linearOpacity: null,
    customColor: null,
    colorStop: null,
    meterBorder: null,
    meterFillColor: null,
    activeBgColor: null,
    activeBgOpacity: null,
    labelPosition: null,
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
          createVNode(_component_v_uni_view, { class: "charts-box" }, {
            default: withCtx(() => [
              createVNode(_sfc_main$1, {
                type: "column",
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
                    column: {
                      type: props2.type,
                      width: props2.width,
                      seriesGap: props2.seriesGap,
                      categoryGap: props2.categoryGap,
                      barBorderCircle: props2.barBorderCircle,
                      barBorderRadius: props2.barBorderRadius,
                      linearType: props2.linearType,
                      linearOpacity: props2.linearOpacity,
                      customColor: props2.customColor,
                      colorStop: props2.colorStop,
                      meterBorder: props2.meterBorder,
                      meterFillColor: props2.meterFillColor,
                      activeBgColor: props2.activeBgColor,
                      activeBgOpacity: props2.activeBgOpacity,
                      labelPosition: props2.labelPosition
                    }
                  }
                },
                chartData: props2.chartData
              }, null, 8, ["options", "chartData"])
            ]),
            _: 1
          })
        ]),
        _: 1
      });
    };
  }
});
export {
  _sfc_main as default
};
