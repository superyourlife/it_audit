import "./text.99ce2b32.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, e as createVNode, f as createTextVNode, t as toDisplayString, j as createCommentVNode, n as normalizeStyle, z as normalizeClass, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 分组标题
  title: {
    type: String,
    default: _props.cellGroup.title
  },
  // 是否显示外边框
  border: {
    type: Boolean,
    default: _props.cellGroup.border
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-cell-group",
  mixins: [mpMixin, mixin],
  props
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  const _component_kui_line = resolveComponent("kui-line");
  return openBlock(), createBlock(_component_v_uni_view, {
    style: normalizeStyle([_ctx.$koca.addStyle(_ctx.customStyle)]),
    class: normalizeClass([[_ctx.customClass], "u-cell-group"])
  }, {
    default: withCtx(() => [
      _ctx.title ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 0,
        class: "u-cell-group__title"
      }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "title", {}, () => [
            createVNode(_component_v_uni_text, { class: "u-cell-group__title__text" }, {
              default: withCtx(() => [
                createTextVNode(toDisplayString(_ctx.title), 1)
              ]),
              _: 1
            })
          ], true)
        ]),
        _: 3
      })) : createCommentVNode("", true),
      createVNode(_component_v_uni_view, { class: "u-cell-group__wrapper" }, {
        default: withCtx(() => [
          _ctx.border ? (openBlock(), createBlock(_component_kui_line, { key: 0 })) : createCommentVNode("", true),
          renderSlot(_ctx.$slots, "default", {}, void 0, true)
        ]),
        _: 3
      })
    ]),
    _: 3
  }, 8, ["style", "class"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-2b138d95"]]);
export {
  index as default
};
