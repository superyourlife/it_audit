import "./view.d362bcbf.js";
import { m as mixin, i as index$h } from "./index.6a2b692a.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { openBlock, createBlock, withCtx, renderSlot } from "vue";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-tr",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {};
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-tr" }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default", {}, void 0, true)
    ]),
    _: 3
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-53c6ccfc"]]);
export {
  index as default
};
