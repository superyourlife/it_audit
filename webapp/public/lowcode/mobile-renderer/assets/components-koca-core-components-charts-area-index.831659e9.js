import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, a as openBlock, c as createBlock, b as withCtx, e as createVNode, i as index$h } from "./index.11e532eb.js";
import _sfc_main$1 from "./components-koca-core-components-charts-index.9fdfd52a.js";
import "./canvas.a9f63150.js";
import "./resize-sensor.e7233ed3.js";
import "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  type: "straight",
  chartData: {},
  opacity: 0.2,
  addLine: true,
  width: 2,
  gradient: false,
  activeType: "none",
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
    type: null,
    color: null,
    chartData: null,
    opacity: null,
    addLine: { type: Boolean },
    width: null,
    gradient: { type: Boolean },
    activeType: null,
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
                type: "area",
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
                    area: {
                      type: props2.type,
                      width: props2.width,
                      opacity: props2.opacity,
                      addLine: props2.addLine,
                      gradient: props2.gradient,
                      activeType: props2.activeType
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
