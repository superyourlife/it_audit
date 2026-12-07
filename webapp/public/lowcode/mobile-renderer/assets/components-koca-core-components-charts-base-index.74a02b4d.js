import "./view.d362bcbf.js";
import { i as index$h } from "./index.6a2b692a.js";
import { defineComponent, mergeDefaults, useAttrs, openBlock, createBlock, withCtx, createVNode } from "vue";
import _sfc_main$1 from "./components-koca-core-components-charts-index.99bd9edb.js";
import "./canvas.a9f63150.js";
import "./resize-sensor.e7233ed3.js";
import "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  type: "column",
  options: null,
  opts: null,
  chartData: null
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    type: null,
    options: null,
    opts: null,
    chartData: null
  }, {
    ...props
  }),
  emits: [
    "getIndex",
    "getImage",
    "complete",
    "error",
    "getTouchStart",
    "getTouchMove",
    "getTouchEnd",
    "scrollLeft",
    "scrollRight",
    "getHighlight"
  ],
  setup(__props, { emit }) {
    useAttrs();
    function getIndex(e) {
      emit("getIndex", e);
    }
    function getImage(e) {
      emit("getImage", e);
    }
    function complete(e) {
      emit("complete", e);
    }
    function error(e) {
      emit("error", e);
    }
    function getTouchStart(e) {
      emit("getTouchStart", e);
    }
    function getTouchMove(e) {
      emit("getTouchMove", e);
    }
    function getTouchEnd(e) {
      emit("getTouchEnd", e);
    }
    function scrollLeft(e) {
      emit("scrollLeft", e);
    }
    function scrollRight(e) {
      emit("scrollRight", e);
    }
    function getHighlight(e) {
      emit("getHighlight", e);
    }
    return (_ctx, _cache) => {
      const _component_v_uni_view = index$h;
      return openBlock(), createBlock(_component_v_uni_view, null, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, { class: "charts-box" }, {
            default: withCtx(() => [
              createVNode(_sfc_main$1, {
                type: __props.type,
                opts: __props.options || __props.opts,
                chartData: __props.chartData,
                onGetIndex: getIndex,
                onGetImage: getImage,
                onComplete: complete,
                onError: error,
                onGetTouchStart: getTouchStart,
                onGetTouchEnd: getTouchEnd,
                onGetTouchMove: getTouchMove,
                onGetHighlight: getHighlight,
                onScrollLeft: scrollLeft,
                onScrollRight: scrollRight
              }, null, 8, ["type", "opts", "chartData"])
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
