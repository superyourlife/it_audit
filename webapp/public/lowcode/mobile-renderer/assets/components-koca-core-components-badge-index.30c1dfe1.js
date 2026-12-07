import "./text.99ce2b32.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, z as normalizeClass, n as normalizeStyle, f as createTextVNode, t as toDisplayString, j as createCommentVNode, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 是否显示圆点
  isDot: {
    type: Boolean,
    default: _props.badge.isDot
  },
  // 显示的内容
  value: {
    type: [Number, String],
    default: _props.badge.value
  },
  // 是否显示
  show: {
    type: Boolean,
    default: _props.badge.show
  },
  // 最大值，超过最大值会显示 '{max}+'
  max: {
    type: [Number, String],
    default: _props.badge.max
  },
  // 主题类型，error|warning|success|primary
  type: {
    type: String,
    default: _props.badge.type
  },
  // 当数值为 0 时，是否展示 Badge
  showZero: {
    type: Boolean,
    default: _props.badge.showZero
  },
  // 背景颜色，优先级比type高，如设置，type参数会失效
  bgColor: {
    type: [String, null],
    default: _props.badge.bgColor
  },
  // 字体颜色
  color: {
    type: [String, null],
    default: _props.badge.color
  },
  // 徽标形状，circle-四角均为圆角，horn-左下角为直角
  shape: {
    type: String,
    default: _props.badge.shape
  },
  // 设置数字的显示方式，overflow|ellipsis|limit
  // overflow会根据max字段判断，超出显示`${max}+`
  // ellipsis会根据max判断，超出显示`${max}...`
  // limit会依据1000作为判断条件，超出1000，显示`${value/1000}K`，比如2.2k、3.34w，最多保留2位小数
  numberType: {
    type: String,
    default: _props.badge.numberType
  },
  // 设置badge的位置偏移，格式为 [x, y]，也即设置的为top和right的值，absolute为true时有效
  offset: {
    type: Array,
    default: _props.badge.offset
  },
  // 是否反转背景和字体颜色
  inverted: {
    type: Boolean,
    default: _props.badge.inverted
  },
  // 是否绝对定位
  absolute: {
    type: Boolean,
    default: _props.badge.absolute
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-badge",
  mixins: [mpMixin, mixin],
  props,
  computed: {
    // 是否将 badge 中心与父组件右上角重合
    boxStyle() {
      let style = {};
      return style;
    },
    // 整个组件的样式
    badgeStyle() {
      const style = {};
      if (this.color) {
        style.color = this.color;
      }
      if (this.bgColor && !this.inverted) {
        style.backgroundColor = this.bgColor;
      }
      if (this.absolute) {
        style.position = "absolute";
        if (this.offset.length) {
          const top = this.offset[0];
          const right = this.offset[1] || top;
          style.top = uni.$koca.addUnit(top);
          style.right = uni.$koca.addUnit(right);
        }
      }
      return style;
    },
    showValue() {
      switch (this.numberType) {
        case "overflow":
          return Number(this.value) > Number(this.max) ? this.max + "+" : this.value;
        case "ellipsis":
          return Number(this.value) > Number(this.max) ? "..." : this.value;
        case "limit":
          return Number(this.value) > 999 ? Number(this.value) >= 9999 ? Math.floor(this.value / 1e4 * 100) / 100 + "w" : Math.floor(this.value / 1e3 * 100) / 100 + "k" : this.value;
        default:
          return Number(this.value);
      }
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "badge-container" }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default", {}, void 0, true),
      _ctx.show && ((Number(_ctx.value) === 0 ? _ctx.showZero : true) || _ctx.isDot) ? (openBlock(), createBlock(_component_v_uni_text, {
        key: 0,
        class: normalizeClass([[
          _ctx.isDot ? "u-badge--dot" : "u-badge--not-dot",
          _ctx.inverted && "u-badge--inverted",
          _ctx.shape === "horn" && "u-badge--horn",
          `u-badge--${_ctx.type}${_ctx.inverted ? "--inverted" : ""}`
        ], "u-badge"]),
        style: normalizeStyle([_ctx.$koca.addStyle(_ctx.customStyle), $options.badgeStyle])
      }, {
        default: withCtx(() => [
          createTextVNode(toDisplayString(_ctx.isDot ? "" : $options.showValue), 1)
        ]),
        _: 1
      }, 8, ["class", "style"])) : createCommentVNode("", true)
    ]),
    _: 3
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-1e289b14"]]);
export {
  index as default
};
