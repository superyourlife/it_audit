import { d as defineComponent, m as mergeDefaults, a as openBlock, l as createElementBlock, k as renderSlot, n as normalizeStyle } from "./index.11e532eb.js";
const props = {
  customStyle: {}
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    customStyle: null
  }, {
    ...props
  }),
  setup(__props) {
    const props2 = __props;
    return (_ctx, _cache) => {
      return openBlock(), createElementBlock("div", {
        class: "kui-uni-page",
        style: normalizeStyle([_ctx.$koca.addStyle(props2.customStyle)])
      }, [
        renderSlot(_ctx.$slots, "default")
      ], 4);
    };
  }
});
export {
  _sfc_main as default
};
