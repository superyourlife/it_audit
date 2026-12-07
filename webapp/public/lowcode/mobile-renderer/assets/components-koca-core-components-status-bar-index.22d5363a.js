import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, n as normalizeStyle, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  bgColor: {
    type: String,
    default: _props.statusBar.bgColor
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-status-bar",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {};
  },
  computed: {
    style() {
      const style = {};
      style.height = uni.$koca.addUnit(uni.$koca.sys().statusBarHeight, "px");
      style.backgroundColor = this.bgColor;
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    style: normalizeStyle([$options.style]),
    class: "u-status-bar"
  }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default", {}, void 0, true)
    ]),
    _: 3
  }, 8, ["style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-6b986c57"]]);
export {
  index as default
};
