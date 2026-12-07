import "./text.99ce2b32.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, f as createTextVNode, t as toDisplayString, j as createCommentVNode, n as normalizeStyle, k as renderSlot, l as createElementBlock, z as normalizeClass, F as Fragment, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 是否展示modal
  show: {
    type: Boolean,
    default: _props.modal.show
  },
  // 标题
  title: {
    type: [String],
    default: _props.modal.title
  },
  // 弹窗内容
  content: {
    type: String,
    default: _props.modal.content
  },
  // 确认文案
  confirmText: {
    type: String,
    default: _props.modal.confirmText
  },
  // 取消文案
  cancelText: {
    type: String,
    default: _props.modal.cancelText
  },
  // 是否显示确认按钮
  showConfirmButton: {
    type: Boolean,
    default: _props.modal.showConfirmButton
  },
  // 是否显示取消按钮
  showCancelButton: {
    type: Boolean,
    default: _props.modal.showCancelButton
  },
  // 确认按钮颜色
  confirmColor: {
    type: String,
    default: _props.modal.confirmColor
  },
  // 取消文字颜色
  cancelColor: {
    type: String,
    default: _props.modal.cancelColor
  },
  // 对调确认和取消的位置
  buttonReverse: {
    type: Boolean,
    default: _props.modal.buttonReverse
  },
  // 是否开启缩放效果
  zoom: {
    type: Boolean,
    default: _props.modal.zoom
  },
  // 是否异步关闭，只对确定按钮有效
  asyncClose: {
    type: Boolean,
    default: _props.modal.asyncClose
  },
  // 是否允许点击遮罩关闭modal
  closeOnClickOverlay: {
    type: Boolean,
    default: _props.modal.closeOnClickOverlay
  },
  // 给一个负的margin-top，往上偏移，避免和键盘重合的情况
  negativeTop: {
    type: [String, Number],
    default: _props.modal.negativeTop
  },
  // modal宽度，不支持百分比，可以数值，px，rpx单位
  width: {
    type: [String, Number],
    default: _props.modal.width
  },
  // 确认按钮的样式，circle-圆形，square-方形，如设置，将不会显示取消按钮
  confirmButtonShape: {
    type: String,
    default: _props.modal.confirmButtonShape
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-modal",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      loading: false
    };
  },
  watch: {
    show(n) {
      if (n && this.loading)
        this.loading = false;
    }
  },
  methods: {
    // 点击确定按钮
    confirmHandler() {
      if (this.asyncClose) {
        this.loading = true;
      }
      this.$emit("confirm");
    },
    // 点击取消按钮
    cancelHandler() {
      this.$emit("cancel");
    },
    // 点击遮罩
    // 从原理上来说，modal的遮罩点击，并不是真的点击到了遮罩
    // 因为modal依赖于popup的中部弹窗类型，中部弹窗比较特殊，虽有然遮罩，但是为了让弹窗内容能flex居中
    // 多了一个透明的遮罩，此透明的遮罩会覆盖在灰色的遮罩上，所以实际上是点击不到灰色遮罩的，popup内部在
    // 透明遮罩的子元素做了.stop处理，所以点击内容区，也不会导致误触发
    clickHandler() {
      if (this.closeOnClickOverlay) {
        this.$emit("close");
      }
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  const _component_kui_line = resolveComponent("kui-line");
  const _component_kui_loading_icon = resolveComponent("kui-loading-icon");
  const _component_kui_popup = resolveComponent("kui-popup");
  return openBlock(), createBlock(_component_kui_popup, {
    mode: "center",
    zoom: _ctx.zoom,
    show: _ctx.show,
    customStyle: {
      borderRadius: "6px",
      overflow: "hidden",
      marginTop: `-${_ctx.$koca.addUnit(_ctx.negativeTop)}`
    },
    closeOnClickOverlay: _ctx.closeOnClickOverlay,
    safeAreaInsetBottom: false,
    duration: 400,
    onClick: $options.clickHandler
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: "u-modal",
        style: normalizeStyle({
          width: _ctx.$koca.addUnit(_ctx.width)
        })
      }, {
        default: withCtx(() => [
          _ctx.title ? (openBlock(), createBlock(_component_v_uni_text, {
            key: 0,
            class: "u-modal__title"
          }, {
            default: withCtx(() => [
              createTextVNode(toDisplayString(_ctx.title), 1)
            ]),
            _: 1
          })) : createCommentVNode("", true),
          createVNode(_component_v_uni_view, {
            class: "u-modal__content",
            style: normalizeStyle({
              paddingTop: `${_ctx.title ? 12 : 25}px`
            })
          }, {
            default: withCtx(() => [
              renderSlot(_ctx.$slots, "default", {}, () => [
                createVNode(_component_v_uni_text, { class: "u-modal__content__text" }, {
                  default: withCtx(() => [
                    createTextVNode(toDisplayString(_ctx.content), 1)
                  ]),
                  _: 1
                })
              ], true)
            ]),
            _: 3
          }, 8, ["style"]),
          _ctx.$slots.confirmButton ? (openBlock(), createBlock(_component_v_uni_view, {
            key: 1,
            class: "u-modal__button-group--confirm-button"
          }, {
            default: withCtx(() => [
              renderSlot(_ctx.$slots, "confirmButton", {}, void 0, true)
            ]),
            _: 3
          })) : (openBlock(), createElementBlock(Fragment, { key: 2 }, [
            createVNode(_component_kui_line),
            createVNode(_component_v_uni_view, {
              class: "u-modal__button-group",
              style: normalizeStyle({
                flexDirection: _ctx.buttonReverse ? "row-reverse" : "row"
              })
            }, {
              default: withCtx(() => [
                _ctx.showCancelButton ? (openBlock(), createBlock(_component_v_uni_view, {
                  key: 0,
                  class: normalizeClass(["u-modal__button-group__wrapper u-modal__button-group__wrapper--cancel", [
                    _ctx.showCancelButton && !_ctx.showConfirmButton && "u-modal__button-group__wrapper--only-cancel"
                  ]]),
                  "hover-stay-time": 150,
                  "hover-class": "u-modal__button-group__wrapper--hover",
                  onClick: $options.cancelHandler
                }, {
                  default: withCtx(() => [
                    createVNode(_component_v_uni_text, {
                      class: "u-modal__button-group__wrapper__text",
                      style: normalizeStyle({
                        color: _ctx.cancelColor
                      })
                    }, {
                      default: withCtx(() => [
                        createTextVNode(toDisplayString(_ctx.cancelText), 1)
                      ]),
                      _: 1
                    }, 8, ["style"])
                  ]),
                  _: 1
                }, 8, ["class", "onClick"])) : createCommentVNode("", true),
                _ctx.showConfirmButton && _ctx.showCancelButton ? (openBlock(), createBlock(_component_kui_line, {
                  key: 1,
                  direction: "column"
                })) : createCommentVNode("", true),
                _ctx.showConfirmButton ? (openBlock(), createBlock(_component_v_uni_view, {
                  key: 2,
                  class: normalizeClass(["u-modal__button-group__wrapper u-modal__button-group__wrapper--confirm", [
                    !_ctx.showCancelButton && _ctx.showConfirmButton && "u-modal__button-group__wrapper--only-confirm"
                  ]]),
                  "hover-stay-time": 150,
                  "hover-class": "u-modal__button-group__wrapper--hover",
                  onClick: $options.confirmHandler
                }, {
                  default: withCtx(() => [
                    $data.loading ? (openBlock(), createBlock(_component_kui_loading_icon, { key: 0 })) : (openBlock(), createBlock(_component_v_uni_text, {
                      key: 1,
                      class: "u-modal__button-group__wrapper__text",
                      style: normalizeStyle({
                        color: _ctx.confirmColor
                      })
                    }, {
                      default: withCtx(() => [
                        createTextVNode(toDisplayString(_ctx.confirmText), 1)
                      ]),
                      _: 1
                    }, 8, ["style"]))
                  ]),
                  _: 1
                }, 8, ["class", "onClick"])) : createCommentVNode("", true)
              ]),
              _: 1
            }, 8, ["style"])
          ], 64))
        ]),
        _: 3
      }, 8, ["style"])
    ]),
    _: 3
  }, 8, ["zoom", "show", "customStyle", "closeOnClickOverlay", "onClick"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-427885ac"]]);
export {
  index as default
};
