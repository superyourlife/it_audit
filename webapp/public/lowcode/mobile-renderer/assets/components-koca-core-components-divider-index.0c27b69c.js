import "./text.99ce2b32.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, f as createTextVNode, n as normalizeStyle, t as toDisplayString, j as createCommentVNode, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 是否虚线
  dashed: {
    type: Boolean,
    default: _props.divider.dashed
  },
  // 是否细线
  hairline: {
    type: Boolean,
    default: _props.divider.hairline
  },
  // 是否以点替代文字，优先于text字段起作用
  dot: {
    type: Boolean,
    default: _props.divider.dot
  },
  // 内容文本的位置，left-左边，center-中间，right-右边
  textPosition: {
    type: String,
    default: _props.divider.textPosition
  },
  // 文本内容
  text: {
    type: [String, Number],
    default: _props.divider.text
  },
  // 文本大小
  textSize: {
    type: [String, Number],
    default: _props.divider.textSize
  },
  // 文本颜色
  textColor: {
    type: String,
    default: _props.divider.textColor
  },
  // 线条颜色
  lineColor: {
    type: String,
    default: _props.divider.lineColor
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-divider",
  mixins: [mpMixin, mixin],
  props,
  computed: {
    textStyle() {
      const style = {};
      style.fontSize = uni.$koca.addUnit(this.textSize);
      style.color = this.textColor;
      return style;
    },
    // 左边线条的的样式
    leftLineStyle() {
      const style = {};
      if (this.textPosition === "left") {
        style.width = uni.$koca.addUnit("80rpx");
      } else {
        style.flex = 1;
      }
      return style;
    },
    // 右边线条的的样式
    rightLineStyle() {
      const style = {};
      if (this.textPosition === "right") {
        style.width = uni.$koca.addUnit("80rpx");
      } else {
        style.flex = 1;
      }
      return style;
    }
  },
  methods: {
    // divider组件被点击时触发
    click() {
      this.$emit("clicked");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_line = resolveComponent("kui-line");
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-divider",
    style: normalizeStyle([_ctx.$koca.addStyle(_ctx.customStyle)]),
    onClick: $options.click
  }, {
    default: withCtx(() => [
      createVNode(_component_kui_line, {
        color: _ctx.lineColor,
        customStyle: $options.leftLineStyle,
        hairline: _ctx.hairline,
        dashed: _ctx.dashed
      }, null, 8, ["color", "customStyle", "hairline", "dashed"]),
      _ctx.dot ? (openBlock(), createBlock(_component_v_uni_text, {
        key: 0,
        class: "u-divider__dot"
      }, {
        default: withCtx(() => [
          createTextVNode("●")
        ]),
        _: 1
      })) : _ctx.text ? (openBlock(), createBlock(_component_v_uni_text, {
        key: 1,
        class: "u-divider__text",
        style: normalizeStyle([$options.textStyle])
      }, {
        default: withCtx(() => [
          createTextVNode(toDisplayString(_ctx.text), 1)
        ]),
        _: 1
      }, 8, ["style"])) : createCommentVNode("", true),
      createVNode(_component_kui_line, {
        color: _ctx.lineColor,
        customStyle: $options.rightLineStyle,
        hairline: _ctx.hairline,
        dashed: _ctx.dashed
      }, null, 8, ["color", "customStyle", "hairline", "dashed"])
    ]),
    _: 1
  }, 8, ["style", "onClick"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-0c5d7432"]]);
export {
  index as default
};
