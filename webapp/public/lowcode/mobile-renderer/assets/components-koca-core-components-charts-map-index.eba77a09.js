import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, a as openBlock, c as createBlock, b as withCtx, e as createVNode, i as index$h } from "./index.11e532eb.js";
import _sfc_main$1 from "./components-koca-core-components-charts-index.9fdfd52a.js";
import "./canvas.a9f63150.js";
import "./resize-sensor.e7233ed3.js";
import "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  border: true,
  mercator: false,
  borderWidth: 1,
  borderColor: "#666666",
  fillOpacity: 0.3,
  active: true,
  activeTextColor: "#FFFFFF",
  activeBorderColor: "#F04864",
  activeFillColor: "#FACC14",
  activeFillOpacity: 1
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    color: null,
    chartData: null,
    border: { type: Boolean },
    mercator: { type: Boolean },
    borderWidth: null,
    borderColor: null,
    fillOpacity: null,
    active: { type: Boolean },
    activeTextColor: null,
    activeBorderColor: null,
    activeFillColor: null,
    activeFillOpacity: null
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
            type: "map",
            options: {
              color: props2.color,
              padding: [15, 15, 0, 5],
              legend: {},
              title: { fontSize: 6 },
              extra: {
                map: {
                  border: props2.border,
                  mercator: props2.mercator,
                  borderWidth: props2.borderWidth,
                  borderColor: props2.borderColor,
                  fillOpacity: props2.fillOpacity,
                  active: props2.active,
                  activeTextColor: props2.activeTextColor,
                  activeBorderColor: props2.activeBorderColor,
                  activeFillColor: props2.activeFillColor,
                  activeFillOpacity: props2.activeFillOpacity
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
