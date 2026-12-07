import "./view.d362bcbf.js";
import { _ as _props, m as mixin, i as index$h } from "./index.8cf96db8.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { openBlock, createBlock, normalizeStyle } from "vue";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 背景颜色（默认transparent）
  bgColor: {
    type: String,
    default: _props.gap.bgColor
  },
  // 分割槽高度，单位px（默认30）
  height: {
    type: [String, Number],
    default: _props.gap.height
  },
  // 与上一个组件的距离
  marginTop: {
    type: [String, Number],
    default: _props.gap.marginTop
  },
  // 与下一个组件的距离
  marginBottom: {
    type: [String, Number],
    default: _props.gap.marginBottom
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-gap",
  mixins: [mpMixin, mixin],
  props,
  computed: {
    gapStyle() {
      const style = {
        backgroundColor: this.bgColor,
        height: uni.$koca.addUnit(this.height),
        marginTop: uni.$koca.addUnit(this.marginTop),
        marginBottom: uni.$koca.addUnit(this.marginBottom)
      };
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-gap",
    style: normalizeStyle([$options.gapStyle])
  }, null, 8, ["style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-1782ad20"]]);
export {
  index as default
};
