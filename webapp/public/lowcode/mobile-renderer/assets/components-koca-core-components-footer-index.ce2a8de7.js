import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, C as getCurrentInstance, s as ref, o as onMounted, w as watch, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, n as normalizeStyle, k as renderSlot, D as nextTick, i as index$h } from "./index.11e532eb.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  kuiMeta: {},
  background: "#ffffff"
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    kuiMeta: null,
    background: null
  }, {
    ...props
  }),
  emits: [
    "kuiOutput"
  ],
  setup(__props, { expose, emit }) {
    const props2 = __props;
    const instance = getCurrentInstance();
    const { $koca } = getCurrentInstance().proxy;
    const contentHeight = ref(1);
    let retryCount = 0;
    const maxRetry = 3;
    const detectContentHeight = () => {
      nextTick(async () => {
        const footer = await $koca.view.measureViewById("footer_content", instance);
        if ((!footer || footer.height == 0) && retryCount < maxRetry) {
          retryCount += 1;
          setTimeout(detectContentHeight, 300);
        } else {
          contentHeight.value = footer.height;
        }
      });
    };
    onMounted(async () => {
      detectContentHeight();
    });
    watch(() => props2.kuiMeta, () => {
    });
    expose({
      detectContentHeight
    });
    return (_ctx, _cache) => {
      const _component_v_uni_view = index$h;
      const _component_kui_view = resolveComponent("kui-view");
      return openBlock(), createBlock(_component_kui_view, null, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, { class: "footer-container" }, {
            default: withCtx(() => [
              createVNode(_component_v_uni_view, {
                id: "page-footer",
                class: "page-footer"
              }, {
                default: withCtx(() => [
                  createVNode(_component_v_uni_view, {
                    class: "page-footer-content padding-safe-b",
                    style: normalizeStyle({ background: props2.background }),
                    id: "footer_content"
                  }, {
                    default: withCtx(() => [
                      renderSlot(_ctx.$slots, "default", {}, void 0, true)
                    ]),
                    _: 3
                  }, 8, ["style"]),
                  createVNode(_component_v_uni_view, { class: "padding-safe-b" }, {
                    default: withCtx(() => [
                      createVNode(_component_v_uni_view, {
                        style: normalizeStyle({
                          height: contentHeight.value + "px"
                        })
                      }, null, 8, ["style"])
                    ]),
                    _: 1
                  })
                ]),
                _: 3
              })
            ]),
            _: 3
          })
        ]),
        _: 3
      });
    };
  }
});
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["__scopeId", "data-v-5699f609"]]);
export {
  index as default
};
