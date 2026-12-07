import "./text.99ce2b32.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, e as createVNode, n as normalizeStyle, f as createTextVNode, t as toDisplayString, j as createCommentVNode, h as withModifiers, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 是否展示工具条
  show: {
    type: Boolean,
    default: _props.toolbar.show
  },
  // 取消按钮的文字
  cancelText: {
    type: String,
    default: _props.toolbar.cancelText
  },
  // 确认按钮的文字
  confirmText: {
    type: String,
    default: _props.toolbar.confirmText
  },
  // 取消按钮的颜色
  cancelColor: {
    type: String,
    default: _props.toolbar.cancelColor
  },
  // 确认按钮的颜色
  confirmColor: {
    type: String,
    default: _props.toolbar.confirmColor
  },
  // 标题文字
  title: {
    type: String,
    default: _props.toolbar.title
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-toolbar",
  mixins: [mpMixin, mixin],
  props,
  methods: {
    // 点击取消按钮
    cancel() {
      this.$emit("cancel");
    },
    // 点击确定按钮
    confirm() {
      this.$emit("confirm");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  return _ctx.show ? (openBlock(), createBlock(_component_v_uni_view, {
    key: 0,
    class: "u-toolbar",
    onTouchmove: withModifiers(_ctx.noop, ["stop", "prevent"])
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: "u-toolbar__cancel__wrapper",
        "hover-class": "u-hover-class"
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_text, {
            class: "u-toolbar__wrapper__cancel",
            onClick: $options.cancel,
            style: normalizeStyle({
              color: _ctx.cancelColor
            })
          }, {
            default: withCtx(() => [
              createTextVNode(toDisplayString(_ctx.cancelText), 1)
            ]),
            _: 1
          }, 8, ["onClick", "style"])
        ]),
        _: 1
      }),
      _ctx.title ? (openBlock(), createBlock(_component_v_uni_text, {
        key: 0,
        class: "u-toolbar__title u-line-1"
      }, {
        default: withCtx(() => [
          createTextVNode(toDisplayString(_ctx.title), 1)
        ]),
        _: 1
      })) : createCommentVNode("", true),
      createVNode(_component_v_uni_view, {
        class: "u-toolbar__confirm__wrapper",
        "hover-class": "u-hover-class"
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_text, {
            class: "u-toolbar__wrapper__confirm",
            onClick: $options.confirm,
            style: normalizeStyle({
              color: _ctx.confirmColor
            })
          }, {
            default: withCtx(() => [
              createTextVNode(toDisplayString(_ctx.confirmText), 1)
            ]),
            _: 1
          }, 8, ["onClick", "style"])
        ]),
        _: 1
      })
    ]),
    _: 1
  }, 8, ["onTouchmove"])) : createCommentVNode("", true);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-08b6b71b"]]);
export {
  index as default
};
