import "./view.d362bcbf.js";
import { g as mixin, a as openBlock, c as createBlock, b as withCtx, e as createVNode, i as index$h, aw as PickerViewColumn } from "./index.11e532eb.js";
import "./picker-view-column.ff7403e1.js";
import "./resize-sensor.e7233ed3.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-picker-column",
  mixins: [mpMixin, mixin, props]
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  const _component_v_uni_picker_view_column = PickerViewColumn;
  return openBlock(), createBlock(_component_v_uni_picker_view_column, null, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "u-picker-column" })
    ]),
    _: 1
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-a8e4f7ac"]]);
export {
  index as default
};
