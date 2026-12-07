import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, o as onMounted, w as watch, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, f as createTextVNode, t as toDisplayString, i as index$h } from "./index.11e532eb.js";
const props = {
  kuiMeta: {}
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    kuiMeta: null
  }, {
    ...props
  }),
  emits: [
    "kuiOutput"
  ],
  setup(__props, { expose, emit }) {
    const props2 = __props;
    onMounted(() => {
    });
    watch(() => props2.kuiMeta, () => {
    });
    expose({
      // TODO: 需要暴露的方法，如需要刷新方法等
    });
    return (_ctx, _cache) => {
      const _component_v_uni_view = index$h;
      const _component_kui_view = resolveComponent("kui-view");
      return openBlock(), createBlock(_component_kui_view, null, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, { class: "" }, {
            default: withCtx(() => [
              createTextVNode(toDisplayString(props2.kuiMeta), 1)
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
