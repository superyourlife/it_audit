import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, a as openBlock, c as createBlock, b as withCtx, f as createTextVNode, t as toDisplayString, i as index$h } from "./index.11e532eb.js";
const props = {
  test: ""
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    test: null
  }, {
    ...props
  }),
  setup(__props) {
    const props2 = __props;
    return (_ctx, _cache) => {
      const _component_v_uni_view = index$h;
      return openBlock(), createBlock(_component_v_uni_view, null, {
        default: withCtx(() => [
          createTextVNode(toDisplayString(props2.test), 1)
        ]),
        _: 1
      });
    };
  }
});
export {
  _sfc_main as default
};
