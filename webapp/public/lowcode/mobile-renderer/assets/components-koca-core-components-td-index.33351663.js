import "./view.d362bcbf.js";
import { g as mixin, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, n as normalizeStyle, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  width: {
    type: [Number, String],
    default: "auto"
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-td",
  mixins: [mpMixin, mixin],
  props,
  options: {
    virtualHost: true
  },
  data() {
    return {
      tdStyle: {}
    };
  },
  created() {
    this.parent = false;
  },
  mounted() {
    this.parent = this.$koca.$parent.call(this, "u-table");
    if (this.parent) {
      let style = {};
      if (this.width != "auto")
        style.flex = `0 0 ${this.width}`;
      style.textAlign = this.parent.align;
      style.fontSize = this.parent.fontSize + "rpx";
      style.padding = this.parent.padding;
      style.borderBottom = `solid 1px ${this.parent.borderColor}`;
      style.borderRight = `solid 1px ${this.parent.borderColor}`;
      style.color = this.parent.color;
      this.tdStyle = style;
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-td",
    style: normalizeStyle([$data.tdStyle])
  }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default", {}, void 0, true)
    ]),
    _: 3
  }, 8, ["style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-4dac4598"]]);
export {
  index as default
};
