import "./view.d362bcbf.js";
import { i as index$h } from "./index.27da5249.js";
import { defineComponent, mergeDefaults, resolveComponent, openBlock, createBlock, normalizeProps, guardReactiveProps, withCtx, createVNode, renderSlot, withDirectives, createTextVNode, toDisplayString, vShow, normalizeStyle } from "vue";
const props = {};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    kuiMeta: null,
    modelValue: { type: Boolean },
    title: null
  }, {
    ...props
  }),
  setup(__props) {
    const props2 = __props;
    return (_ctx, _cache) => {
      const _component_v_uni_view = index$h;
      const _component_kui_popup = resolveComponent("kui-popup");
      return openBlock(), createBlock(_component_kui_popup, normalizeProps(guardReactiveProps(_ctx.$attrs)), {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, null, {
            default: withCtx(() => [
              renderSlot(_ctx.$slots, "title", {}, () => [
                createVNode(_component_v_uni_view, { class: "padding-lr-large" }, {
                  default: withCtx(() => [
                    withDirectives(createVNode(_component_v_uni_view, { class: "border-b text-center font-large font-w-500 padding-large" }, {
                      default: withCtx(() => [
                        createTextVNode(toDisplayString(props2.title), 1)
                      ]),
                      _: 1
                    }, 512), [
                      [vShow, props2.title]
                    ])
                  ]),
                  _: 1
                })
              ]),
              createVNode(_component_v_uni_view, {
                style: normalizeStyle([{ maxHeight: "60vh" }, { "overflow-y": "scroll" }])
              }, {
                default: withCtx(() => [
                  renderSlot(_ctx.$slots, "default")
                ]),
                _: 3
              })
            ]),
            _: 3
          })
        ]),
        _: 3
      }, 16);
    };
  }
});
export {
  _sfc_main as default
};
