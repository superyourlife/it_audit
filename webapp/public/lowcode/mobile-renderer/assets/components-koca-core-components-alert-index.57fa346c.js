import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, j as createCommentVNode, n as normalizeStyle, z as normalizeClass, f as createTextVNode, t as toDisplayString, h as withModifiers, i as index$h, q as index$j } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 显示文字
  title: {
    type: String,
    default: _props.alert.title
  },
  // 主题，success/warning/info/error
  type: {
    type: String,
    default: _props.alert.type
  },
  // 辅助性文字
  description: {
    type: String,
    default: _props.alert.description
  },
  // 是否可关闭
  closable: {
    type: Boolean,
    default: _props.alert.closable
  },
  // 是否显示图标
  showIcon: {
    type: Boolean,
    default: _props.alert.showIcon
  },
  // 浅或深色调，light-浅色，dark-深色
  effect: {
    type: String,
    default: _props.alert.effect
  },
  // 文字是否居中
  center: {
    type: Boolean,
    default: _props.alert.center
  },
  // 字体大小
  fontSize: {
    type: [String, Number],
    default: _props.alert.fontSize
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-alert",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      show: true
    };
  },
  computed: {
    iconColor() {
      return this.effect === "light" ? this.type : "#fff";
    },
    // 不同主题对应不同的图标
    iconName() {
      switch (this.type) {
        case "success":
          return "checkmark-circle-fill";
        case "error":
          return "close-circle-fill";
        case "warning":
          return "error-circle-fill";
        case "info":
          return "info-circle-fill";
        case "primary":
          return "more-circle-fill";
        default:
          return "error-circle-fill";
      }
    }
  },
  methods: {
    // 点击内容
    clickHandler() {
      this.$emit("clicked");
    },
    // 点击关闭按钮
    closeHandler() {
      this.show = false;
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_view = index$h;
  const _component_v_uni_text = index$j;
  const _component_kui_transition = resolveComponent("kui-transition");
  return openBlock(), createBlock(_component_kui_transition, {
    mode: "fade",
    show: $data.show
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: normalizeClass(["u-alert", [`u-alert--${_ctx.type}--${_ctx.effect}`]]),
        onClick: withModifiers($options.clickHandler, ["stop"]),
        style: normalizeStyle([_ctx.$koca.addStyle(_ctx.customStyle)])
      }, {
        default: withCtx(() => [
          _ctx.showIcon ? (openBlock(), createBlock(_component_v_uni_view, {
            key: 0,
            class: "u-alert__icon"
          }, {
            default: withCtx(() => [
              createVNode(_component_kui_icon, {
                name: $options.iconName,
                size: "36",
                color: $options.iconColor
              }, null, 8, ["name", "color"])
            ]),
            _: 1
          })) : createCommentVNode("", true),
          createVNode(_component_v_uni_view, {
            class: "u-alert__content",
            style: normalizeStyle([
              {
                paddingRight: _ctx.closable ? "20px" : 0
              }
            ])
          }, {
            default: withCtx(() => [
              _ctx.title ? (openBlock(), createBlock(_component_v_uni_text, {
                key: 0,
                class: normalizeClass(["u-alert__content__title", [
                  _ctx.effect === "dark" ? "u-alert__text--dark" : `u-alert__text--${_ctx.type}--light`
                ]]),
                style: normalizeStyle([
                  {
                    fontSize: _ctx.$koca.addUnit(_ctx.fontSize),
                    textAlign: _ctx.center ? "center" : "left"
                  }
                ])
              }, {
                default: withCtx(() => [
                  createTextVNode(toDisplayString(_ctx.title), 1)
                ]),
                _: 1
              }, 8, ["style", "class"])) : createCommentVNode("", true),
              _ctx.description ? (openBlock(), createBlock(_component_v_uni_text, {
                key: 1,
                class: normalizeClass(["u-alert__content__desc", [
                  _ctx.effect === "dark" ? "u-alert__text--dark" : `u-alert__text--${_ctx.type}--light`
                ]]),
                style: normalizeStyle([
                  {
                    fontSize: _ctx.$koca.addUnit(_ctx.fontSize),
                    textAlign: _ctx.center ? "center" : "left"
                  }
                ])
              }, {
                default: withCtx(() => [
                  createTextVNode(toDisplayString(_ctx.description), 1)
                ]),
                _: 1
              }, 8, ["style", "class"])) : createCommentVNode("", true)
            ]),
            _: 1
          }, 8, ["style"]),
          _ctx.closable ? (openBlock(), createBlock(_component_v_uni_view, {
            key: 1,
            class: "u-alert__close",
            onClick: withModifiers($options.closeHandler, ["stop"])
          }, {
            default: withCtx(() => [
              createVNode(_component_kui_icon, {
                name: "close",
                color: $options.iconColor,
                size: "30"
              }, null, 8, ["color"])
            ]),
            _: 1
          }, 8, ["onClick"])) : createCommentVNode("", true)
        ]),
        _: 1
      }, 8, ["class", "onClick", "style"])
    ]),
    _: 1
  }, 8, ["show"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-07832dd0"]]);
export {
  index as default
};
