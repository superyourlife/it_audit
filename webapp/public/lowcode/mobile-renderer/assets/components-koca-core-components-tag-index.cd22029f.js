import "./image.37801764.js";
import "./resize-sensor.e7233ed3.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, z as normalizeClass, h as withModifiers, n as normalizeStyle, k as renderSlot, j as createCommentVNode, f as createTextVNode, t as toDisplayString, y as index$r, i as index$h, q as index$j } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import "./text.99ce2b32.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 标签类型info、primary、success、warning、error
  type: {
    type: String,
    default: _props.tag.type
  },
  // 不可用
  disabled: {
    type: [Boolean, String],
    default: _props.tag.disabled
  },
  // 标签的大小，large，medium，mini
  size: {
    type: String,
    default: _props.tag.size
  },
  // tag的形状，circle（两边半圆形）, square（方形，带圆角）
  shape: {
    type: String,
    default: _props.tag.shape
  },
  // 标签文字
  text: {
    type: [String, Number],
    default: _props.tag.text
  },
  // 背景颜色，默认为空字符串，即不处理
  bgColor: {
    type: String,
    default: _props.tag.bgColor
  },
  // 标签字体颜色，默认为空字符串，即不处理
  color: {
    type: String,
    default: _props.tag.color
  },
  // 图标颜色，默认为空字符串，即不处理
  iconColor: {
    type: String,
    default: _props.tag.color
  },
  // 标签的边框颜色
  borderColor: {
    type: String,
    default: _props.tag.borderColor
  },
  // 关闭按钮图标的颜色
  closeColor: {
    type: String,
    default: _props.tag.closeColor
  },
  // 点击时返回的索引值，用于区分例遍的数组哪个元素被点击了
  name: {
    type: [String, Number],
    default: _props.tag.name
  },
  // // 模式选择，dark|light|plain
  // mode: {
  // 	type: String,
  // 	default: 'light'
  // },
  // 镂空时是否填充背景色
  plainFill: {
    type: Boolean,
    default: _props.tag.plainFill
  },
  // 是否镂空
  plain: {
    type: Boolean,
    default: _props.tag.plain
  },
  // 是否可关闭
  closable: {
    type: Boolean,
    default: _props.tag.closable
  },
  // 是否显示
  show: {
    type: Boolean,
    default: _props.tag.show
  },
  // 内置图标，或绝对路径的图片
  icon: {
    type: String,
    default: _props.tag.icon
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-tag",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {};
  },
  computed: {
    style() {
      const style = {};
      if (this.bgColor) {
        style.backgroundColor = this.bgColor;
      }
      if (this.color) {
        style.color = this.color;
      }
      if (this.borderColor) {
        style.borderColor = this.borderColor;
      }
      return style;
    },
    // nvue下，文本颜色无法继承父元素
    textColor() {
      const style = {};
      if (this.color) {
        style.color = this.color;
      }
      return style;
    },
    imgStyle() {
      const width = this.size === "large" ? "17px" : this.size === "medium" ? "15px" : "13px";
      return {
        width,
        height: width
      };
    },
    // 文本的样式
    closeSize() {
      const size = this.size === "large" ? 15 : this.size === "medium" ? 13 : 12;
      return size;
    },
    // 图标大小
    iconSize() {
      const size = this.size === "large" ? 21 : this.size === "medium" ? 19 : 16;
      return size;
    },
    // 图标颜色
    elIconColor() {
      return this.iconColor ? this.iconColor : this.plain ? this.type : "#ffffff";
    }
  },
  methods: {
    // 点击关闭按钮
    closeHandler() {
      this.$emit("close", this.name);
    },
    // 点击标签
    clickHandler() {
      this.$emit("clicked", this.name);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_image = index$r;
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_view = index$h;
  const _component_v_uni_text = index$j;
  const _component_kui_transition = resolveComponent("kui-transition");
  return openBlock(), createBlock(_component_kui_transition, {
    mode: "fade",
    show: _ctx.show
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "u-tag-wrapper" }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, {
            class: normalizeClass(["u-tag", [
              `u-tag--${_ctx.shape}`,
              !_ctx.plain && `u-tag--${_ctx.type}`,
              _ctx.plain && `u-tag--${_ctx.type}--plain`,
              `u-tag--${_ctx.size}`,
              _ctx.plain && _ctx.plainFill && `u-tag--${_ctx.type}--plain--fill`
            ]]),
            onClick: withModifiers($options.clickHandler, ["stop"]),
            style: normalizeStyle([
              {
                marginRight: _ctx.closable ? "10px" : 0,
                marginTop: _ctx.closable ? "10px" : 0
              },
              $options.style
            ])
          }, {
            default: withCtx(() => [
              renderSlot(_ctx.$slots, "icon", {}, () => [
                _ctx.icon ? (openBlock(), createBlock(_component_v_uni_view, {
                  key: 0,
                  class: "u-tag__icon"
                }, {
                  default: withCtx(() => [
                    _ctx.$koca.test.image(_ctx.icon) ? (openBlock(), createBlock(_component_v_uni_image, {
                      key: 0,
                      src: _ctx.icon,
                      style: normalizeStyle([$options.imgStyle])
                    }, null, 8, ["src", "style"])) : (openBlock(), createBlock(_component_kui_icon, {
                      key: 1,
                      color: $options.elIconColor,
                      name: _ctx.icon,
                      size: $options.iconSize
                    }, null, 8, ["color", "name", "size"]))
                  ]),
                  _: 1
                })) : createCommentVNode("", true)
              ], true),
              createVNode(_component_v_uni_text, {
                class: normalizeClass(["u-tag__text", [
                  `u-tag__text--${_ctx.type}`,
                  _ctx.plain && `u-tag__text--${_ctx.type}--plain`,
                  `u-tag__text--${_ctx.size}`
                ]]),
                style: normalizeStyle([$options.textColor])
              }, {
                default: withCtx(() => [
                  createTextVNode(toDisplayString(_ctx.text), 1)
                ]),
                _: 1
              }, 8, ["style", "class"])
            ]),
            _: 3
          }, 8, ["class", "onClick", "style"]),
          _ctx.closable ? (openBlock(), createBlock(_component_v_uni_view, {
            key: 0,
            class: normalizeClass(["u-tag__close", [`u-tag__close--${_ctx.size}`]]),
            onClick: withModifiers($options.closeHandler, ["stop"]),
            style: normalizeStyle({ backgroundColor: _ctx.closeColor })
          }, {
            default: withCtx(() => [
              createVNode(_component_kui_icon, {
                name: "close",
                size: $options.closeSize,
                color: "#ffffff"
              }, null, 8, ["size"])
            ]),
            _: 1
          }, 8, ["class", "onClick", "style"])) : createCommentVNode("", true)
        ]),
        _: 3
      })
    ]),
    _: 3
  }, 8, ["show"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-1cc733da"]]);
export {
  index as default
};
