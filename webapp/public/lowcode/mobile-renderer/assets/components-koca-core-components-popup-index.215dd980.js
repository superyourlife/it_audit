import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, j as createCommentVNode, e as createVNode, n as normalizeStyle, h as withModifiers, k as renderSlot, z as normalizeClass, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 是否展示弹窗
  show: {
    type: Boolean,
    default: _props.popup.show
  },
  // 是否显示遮罩
  overlay: {
    type: Boolean,
    default: _props.popup.overlay
  },
  // 弹出的方向，可选值为 top bottom right left center
  mode: {
    type: String,
    default: _props.popup.mode
  },
  // 动画时长，单位ms
  duration: {
    type: [String, Number],
    default: _props.popup.duration
  },
  // 是否显示关闭图标
  closeable: {
    type: Boolean,
    default: _props.popup.closeable
  },
  // 自定义遮罩的样式
  overlayStyle: {
    type: [Object, String],
    default: _props.popup.overlayStyle
  },
  // 点击遮罩是否关闭弹窗
  closeOnClickOverlay: {
    type: Boolean,
    default: _props.popup.closeOnClickOverlay
  },
  // 层级
  zIndex: {
    type: [String, Number],
    default: _props.popup.zIndex
  },
  // 是否为iPhoneX留出底部安全距离
  safeAreaInsetBottom: {
    type: Boolean,
    default: _props.popup.safeAreaInsetBottom
  },
  // 是否留出顶部安全距离（状态栏高度）
  safeAreaInsetTop: {
    type: Boolean,
    default: _props.popup.safeAreaInsetTop
  },
  // 自定义关闭图标位置，top-left为左上角，top-right为右上角，bottom-left为左下角，bottom-right为右下角
  closeIconPos: {
    type: String,
    default: _props.popup.closeIconPos
  },
  // 是否显示圆角
  round: {
    type: [Boolean, String, Number],
    default: _props.popup.round
  },
  // mode=center，也即中部弹出时，是否使用缩放模式
  zoom: {
    type: Boolean,
    default: _props.popup.zoom
  },
  // 弹窗背景色，设置为transparent可去除白色背景
  bgColor: {
    type: String,
    default: _props.popup.bgColor
  },
  // 遮罩的透明度，0-1之间
  overlayOpacity: {
    type: [Number, String],
    default: _props.popup.overlayOpacity
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-popup",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      overlayDuration: this.duration + 50
    };
  },
  watch: {
    show(newValue, oldValue) {
    }
  },
  computed: {
    transitionStyle() {
      const style = {
        zIndex: this.zIndex,
        position: "fixed",
        display: "flex"
      };
      style[this.mode] = 0;
      if (this.mode === "left") {
        return uni.$koca.deepMerge(style, {
          bottom: 0,
          top: 0
        });
      } else if (this.mode === "right") {
        return uni.$koca.deepMerge(style, {
          bottom: 0,
          top: 0
        });
      } else if (this.mode === "top") {
        return uni.$koca.deepMerge(style, {
          left: 0,
          right: 0
        });
      } else if (this.mode === "bottom") {
        return uni.$koca.deepMerge(style, {
          left: 0,
          right: 0
        });
      } else if (this.mode === "center") {
        return uni.$koca.deepMerge(style, {
          alignItems: "center",
          "justify-content": "center",
          top: 0,
          left: 0,
          right: 0,
          bottom: 0
        });
      }
    },
    contentStyle() {
      const style = {};
      uni.$koca.sys();
      if (this.mode !== "center") {
        style.flex = 1;
      }
      if (this.bgColor) {
        style.backgroundColor = this.bgColor;
      }
      if (this.round) {
        const value = uni.$koca.addUnit(this.round);
        if (this.mode === "top") {
          style.borderBottomLeftRadius = value;
          style.borderBottomRightRadius = value;
        } else if (this.mode === "bottom") {
          style.borderTopLeftRadius = value;
          style.borderTopRightRadius = value;
        } else if (this.mode === "center") {
          style.borderRadius = value;
        }
      }
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    },
    position() {
      if (this.mode === "center") {
        return this.zoom ? "fade-zoom" : "fade";
      }
      if (this.mode === "left") {
        return "slide-left";
      }
      if (this.mode === "right") {
        return "slide-right";
      }
      if (this.mode === "bottom") {
        return "slide-up";
      }
      if (this.mode === "top") {
        return "slide-down";
      }
    }
  },
  methods: {
    // 点击遮罩
    overlayClick() {
      if (this.closeOnClickOverlay) {
        this.$emit("close");
      }
    },
    close(e) {
      this.$emit("close");
    },
    afterEnter() {
      this.$emit("open");
    },
    clickHandler() {
      if (this.mode === "center") {
        this.overlayClick();
      }
      this.$emit("clicked");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_overlay = resolveComponent("kui-overlay");
  const _component_kui_status_bar = resolveComponent("kui-status-bar");
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_view = index$h;
  const _component_kui_safe_bottom = resolveComponent("kui-safe-bottom");
  const _component_kui_transition = resolveComponent("kui-transition");
  return openBlock(), createBlock(_component_v_uni_view, {
    class: normalizeClass(["u-popup", [_ctx.show ? "lcp-fullscreen" : ""]])
  }, {
    default: withCtx(() => [
      _ctx.overlay ? (openBlock(), createBlock(_component_kui_overlay, {
        key: 0,
        show: _ctx.show,
        onClicked: $options.overlayClick,
        duration: $data.overlayDuration,
        customStyle: _ctx.overlayStyle,
        opacity: _ctx.overlayOpacity
      }, null, 8, ["show", "onClicked", "duration", "customStyle", "opacity"])) : createCommentVNode("", true),
      createVNode(_component_kui_transition, {
        show: _ctx.show,
        customStyle: $options.transitionStyle,
        mode: $options.position,
        duration: _ctx.duration,
        onAfterEnter: $options.afterEnter,
        onTransitionClicked: $options.clickHandler
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, {
            class: "u-popup__content",
            style: normalizeStyle([$options.contentStyle]),
            onClick: withModifiers(_ctx.noop, ["stop"])
          }, {
            default: withCtx(() => [
              _ctx.safeAreaInsetTop ? (openBlock(), createBlock(_component_kui_status_bar, { key: 0 })) : createCommentVNode("", true),
              renderSlot(_ctx.$slots, "default", {}, void 0, true),
              _ctx.closeable ? (openBlock(), createBlock(_component_v_uni_view, {
                key: 1,
                onClick: withModifiers($options.close, ["stop"]),
                class: normalizeClass(["u-popup__content__close", ["u-popup__content__close--" + _ctx.closeIconPos]]),
                "hover-class": "u-popup__content__close--hover",
                "hover-stay-time": "150"
              }, {
                default: withCtx(() => [
                  createVNode(_component_kui_icon, {
                    name: "close",
                    color: "#909399",
                    size: "36",
                    bold: ""
                  })
                ]),
                _: 1
              }, 8, ["onClick", "class"])) : createCommentVNode("", true),
              _ctx.safeAreaInsetBottom ? (openBlock(), createBlock(_component_kui_safe_bottom, { key: 2 })) : createCommentVNode("", true)
            ]),
            _: 3
          }, 8, ["style", "onClick"])
        ]),
        _: 3
      }, 8, ["show", "customStyle", "mode", "duration", "onAfterEnter", "onTransitionClicked"])
    ]),
    _: 3
  }, 8, ["class"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-1506a565"]]);
export {
  index as default
};
