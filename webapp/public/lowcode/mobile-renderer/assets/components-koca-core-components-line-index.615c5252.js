import "./view.d362bcbf.js";
import { _ as _props, m as mixin, i as index$h } from "./index.6a2b692a.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { openBlock, createBlock, normalizeStyle } from "vue";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  color: {
    type: String,
    default: _props.line.color
  },
  // 长度，竖向时表现为高度，横向时表现为长度，可以为百分比，带px单位的值等
  length: {
    type: [String, Number],
    default: _props.line.length
  },
  // 线条方向，col-竖向，row-横向
  direction: {
    type: String,
    default: _props.line.direction
  },
  // 是否显示细边框
  hairline: {
    type: Boolean,
    default: _props.line.hairline
  },
  // 线条与上下左右元素的间距，字符串形式，如"30px"、"20px 30px"
  margin: {
    type: [String, Number],
    default: _props.line.margin
  },
  // 是否虚线，true-虚线，false-实线
  dashed: {
    type: Boolean,
    default: _props.line.dashed
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-line",
  mixins: [mpMixin, mixin],
  props,
  options: {
    virtualHost: true
  },
  computed: {
    lineStyle() {
      const style = {};
      style.margin = uni.$koca.addUnit(this.margin);
      if (this.direction === "row") {
        style.borderBottomWidth = "1px";
        style.borderBottomStyle = this.dashed ? "dashed" : "solid";
        style.width = uni.$koca.addUnit(this.length);
        if (this.hairline)
          style.transform = "scaleY(0.5)";
      } else {
        style.borderLeftWidth = "1px";
        style.borderLeftStyle = this.dashed ? "dashed" : "solid";
        style.height = uni.$koca.addUnit(this.length);
        if (this.hairline)
          style.transform = "scaleX(0.5)";
      }
      style.borderColor = this.color;
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-line",
    style: normalizeStyle([$options.lineStyle])
  }, null, 8, ["style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-34d88f83"]]);
export {
  index as default
};
