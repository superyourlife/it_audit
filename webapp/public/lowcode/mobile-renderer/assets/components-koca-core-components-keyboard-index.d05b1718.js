import "./text.99ce2b32.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, k as renderSlot, f as createTextVNode, t as toDisplayString, j as createCommentVNode, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 键盘的类型，number-数字键盘，card-身份证键盘，car-车牌号键盘
  mode: {
    type: String,
    default: _props.keyboard.mode
  },
  // 是否显示键盘的"."符号
  dotDisabled: {
    type: Boolean,
    default: _props.keyboard.dotDisabled
  },
  // 是否显示顶部工具条
  tooltip: {
    type: Boolean,
    default: _props.keyboard.tooltip
  },
  // 是否显示工具条中间的提示
  showTips: {
    type: Boolean,
    default: _props.keyboard.showTips
  },
  // 工具条中间的提示文字
  tips: {
    type: String,
    default: _props.keyboard.tips
  },
  // 是否显示工具条左边的"取消"按钮
  showCancel: {
    type: Boolean,
    default: _props.keyboard.showCancel
  },
  // 是否显示工具条右边的"完成"按钮
  showConfirm: {
    type: Boolean,
    default: _props.keyboard.showConfirm
  },
  // 是否打乱键盘按键的顺序
  random: {
    type: Boolean,
    default: _props.keyboard.random
  },
  // 是否开启底部安全区适配，开启的话，会在iPhoneX机型底部添加一定的内边距
  safeAreaInsetBottom: {
    type: Boolean,
    default: _props.keyboard.safeAreaInsetBottom
  },
  // 是否允许通过点击遮罩关闭键盘
  closeOnClickOverlay: {
    type: Boolean,
    default: _props.keyboard.closeOnClickOverlay
  },
  // 控制键盘的弹出与收起
  show: {
    type: Boolean,
    default: _props.keyboard.show
  },
  // 是否显示遮罩，某些时候数字键盘时，用户希望看到自己的数值，所以可能不想要遮罩
  overlay: {
    type: Boolean,
    default: _props.keyboard.overlay
  },
  overlayOpacity: {
    type: Number,
    default: 0.5
  },
  // z-index值
  zIndex: {
    type: [String, Number],
    default: _props.keyboard.zIndex
  },
  // 取消按钮的文字
  cancelText: {
    type: String,
    default: _props.keyboard.cancelText
  },
  // 确认按钮的文字
  confirmText: {
    type: String,
    default: _props.keyboard.confirmText
  },
  // 输入一个中文后，是否自动切换到英文
  autoChange: {
    type: Boolean,
    default: _props.keyboard.autoChange
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-keyboard",
  data() {
    return {};
  },
  mixins: [mpMixin, mixin],
  props,
  watch: {
    show(n) {
      if (n) {
        setTimeout(() => {
          this.detectContentHeight();
        }, 1e3);
      }
    }
  },
  methods: {
    change(e) {
      this.$emit("change", e);
    },
    // 键盘关闭
    popupClose() {
      this.$emit("close");
    },
    // 输入完成
    onConfirm() {
      this.$emit("confirm");
    },
    // 取消输入
    onCancel() {
      this.$emit("cancel");
    },
    // 退格键
    backspace() {
      this.$emit("backspace");
    },
    async detectContentHeight() {
      return uni.$koca.measureViewById("u_keyboard", this);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  const _component_kui_number_keyboard = resolveComponent("kui-number-keyboard");
  const _component_kui_car_keyboard = resolveComponent("kui-car-keyboard");
  const _component_kui_popup = resolveComponent("kui-popup");
  return openBlock(), createBlock(_component_kui_popup, {
    overlay: _ctx.overlay,
    closeOnClickOverlay: _ctx.closeOnClickOverlay,
    mode: "bottom",
    show: _ctx.show,
    safeAreaInsetBottom: _ctx.safeAreaInsetBottom,
    onClose: $options.popupClose,
    zIndex: _ctx.zIndex,
    customStyle: {
      backgroundColor: "rgb(214, 218, 220)"
    },
    overlayOpacity: _ctx.overlayOpacity
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        id: "u_keyboard",
        class: "u-keyboard"
      }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "default", {}, void 0, true),
          _ctx.tooltip ? (openBlock(), createBlock(_component_v_uni_view, {
            key: 0,
            class: "u-keyboard__tooltip"
          }, {
            default: withCtx(() => [
              createVNode(_component_v_uni_view, {
                "hover-class": "u-hover-class",
                "hover-stay-time": 100
              }, {
                default: withCtx(() => [
                  _ctx.showCancel ? (openBlock(), createBlock(_component_v_uni_text, {
                    key: 0,
                    class: "u-keyboard__tooltip__item u-keyboard__tooltip__cancel",
                    onClick: $options.onCancel
                  }, {
                    default: withCtx(() => [
                      createTextVNode(toDisplayString(_ctx.showCancel && _ctx.cancelText), 1)
                    ]),
                    _: 1
                  }, 8, ["onClick"])) : createCommentVNode("", true)
                ]),
                _: 1
              }),
              createVNode(_component_v_uni_view, null, {
                default: withCtx(() => [
                  _ctx.showTips ? (openBlock(), createBlock(_component_v_uni_text, {
                    key: 0,
                    class: "u-keyboard__tooltip__item u-keyboard__tooltip__tips"
                  }, {
                    default: withCtx(() => [
                      createTextVNode(toDisplayString(_ctx.tips ? _ctx.tips : _ctx.mode == "number" ? "数字键盘" : _ctx.mode == "card" ? "身份证键盘" : "车牌号键盘"), 1)
                    ]),
                    _: 1
                  })) : createCommentVNode("", true)
                ]),
                _: 1
              }),
              createVNode(_component_v_uni_view, {
                "hover-class": "u-hover-class",
                "hover-stay-time": 100
              }, {
                default: withCtx(() => [
                  _ctx.showConfirm ? (openBlock(), createBlock(_component_v_uni_text, {
                    key: 0,
                    onClick: $options.onConfirm,
                    class: "u-keyboard__tooltip__item u-keyboard__tooltip__submit",
                    "hover-class": "u-hover-class"
                  }, {
                    default: withCtx(() => [
                      createTextVNode(toDisplayString(_ctx.showConfirm && _ctx.confirmText), 1)
                    ]),
                    _: 1
                  }, 8, ["onClick"])) : createCommentVNode("", true)
                ]),
                _: 1
              })
            ]),
            _: 1
          })) : createCommentVNode("", true),
          _ctx.mode == "number" || _ctx.mode == "card" ? (openBlock(), createBlock(_component_kui_number_keyboard, {
            key: 1,
            random: _ctx.random,
            onBackspace: $options.backspace,
            onChange: $options.change,
            mode: _ctx.mode,
            dotDisabled: _ctx.dotDisabled
          }, null, 8, ["random", "onBackspace", "onChange", "mode", "dotDisabled"])) : (openBlock(), createBlock(_component_kui_car_keyboard, {
            key: 2,
            random: _ctx.random,
            autoChange: _ctx.autoChange,
            onBackspace: $options.backspace,
            onChange: $options.change
          }, null, 8, ["random", "autoChange", "onBackspace", "onChange"]))
        ]),
        _: 3
      })
    ]),
    _: 3
  }, 8, ["overlay", "closeOnClickOverlay", "show", "safeAreaInsetBottom", "onClose", "zIndex", "customStyle", "overlayOpacity"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-33923b9c"]]);
export {
  index as default
};
