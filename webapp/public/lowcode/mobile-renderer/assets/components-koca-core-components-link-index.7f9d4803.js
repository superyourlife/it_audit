import "./text.99ce2b32.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, f as createTextVNode, t as toDisplayString, h as withModifiers, n as normalizeStyle, q as index$j } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 文字颜色
  color: {
    type: String,
    default: _props.link.color
  },
  // 字体大小，单位px
  fontSize: {
    type: [String, Number],
    default: _props.link.fontSize
  },
  // 是否显示下划线
  underLine: {
    type: Boolean,
    default: _props.link.underLine
  },
  // 要跳转的链接
  href: {
    type: String,
    default: _props.link.href
  },
  // 小程序中复制到粘贴板的提示语
  mpTips: {
    type: String,
    default: _props.link.mpTips
  },
  // 下划线颜色
  lineColor: {
    type: String,
    default: _props.link.lineColor
  },
  // 超链接的问题，不使用slot形式传入，是因为nvue下无法修改颜色
  text: {
    type: String,
    default: _props.link.text
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-link",
  mixins: [mpMixin, mixin],
  props,
  computed: {
    linkStyle() {
      const style = {
        color: this.color,
        fontSize: uni.$koca.addUnit(this.fontSize),
        // line-height设置为比字体大小多2px
        lineHeight: uni.$koca.addUnit(uni.$koca.getPx(this.fontSize) + 2),
        textDecoration: this.underLine ? "underline" : "none"
      };
      return style;
    }
  },
  methods: {
    openLink() {
      window.open(this.href);
      this.$emit("clicked");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  return openBlock(), createBlock(_component_v_uni_text, {
    class: "u-link",
    onClick: withModifiers($options.openLink, ["stop"]),
    style: normalizeStyle([$options.linkStyle, _ctx.$koca.addStyle(_ctx.customStyle)])
  }, {
    default: withCtx(() => [
      createTextVNode(toDisplayString(_ctx.text), 1)
    ]),
    _: 1
  }, 8, ["onClick", "style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-18f7f7dc"]]);
export {
  index as default
};
