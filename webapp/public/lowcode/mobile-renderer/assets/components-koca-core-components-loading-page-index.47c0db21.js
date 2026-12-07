import "./image.37801764.js";
import "./resize-sensor.e7233ed3.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, n as normalizeStyle, k as renderSlot, f as createTextVNode, t as toDisplayString, y as index$r, i as index$h, q as index$j } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import "./text.99ce2b32.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 提示内容
  loadingText: {
    type: [String, Number],
    default: _props.loadingPage.loadingText
  },
  // 文字上方用于替换loading动画的图片
  image: {
    type: String,
    default: _props.loadingPage.image
  },
  // 加载动画的模式，circle-圆形，spinner-花朵形，semicircle-半圆形
  loadingMode: {
    type: String,
    default: _props.loadingPage.loadingMode
  },
  // 是否加载中
  loading: {
    type: Boolean,
    default: _props.loadingPage.loading
  },
  // 背景色
  bgColor: {
    type: String,
    default: _props.loadingPage.bgColor
  },
  // 文字颜色
  color: {
    type: String,
    default: _props.loadingPage.color
  },
  // 文字大小
  fontSize: {
    type: [String, Number],
    default: _props.loadingPage.fontSize
  },
  // 图标大小
  iconSize: {
    type: [String, Number],
    default: _props.loadingPage.fontSize
  },
  // 加载中图标的颜色，只能rgb或者十六进制颜色值
  loadingColor: {
    type: String,
    default: _props.loadingPage.loadingColor
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-loading-page",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {};
  },
  methods: {}
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_image = index$r;
  const _component_kui_loading_icon = resolveComponent("kui-loading-icon");
  const _component_v_uni_view = index$h;
  const _component_v_uni_text = index$j;
  const _component_kui_transition = resolveComponent("kui-transition");
  return openBlock(), createBlock(_component_kui_transition, {
    show: _ctx.loading,
    "custom-style": {
      position: "fixed",
      top: 0,
      left: 0,
      right: 0,
      bottom: 0,
      backgroundColor: _ctx.bgColor,
      display: "flex"
    }
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "u-loading-page" }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, { class: "u-loading-page__warpper" }, {
            default: withCtx(() => [
              createVNode(_component_v_uni_view, { class: "u-loading-page__warpper__loading-icon" }, {
                default: withCtx(() => [
                  _ctx.image ? (openBlock(), createBlock(_component_v_uni_image, {
                    key: 0,
                    src: _ctx.image,
                    class: "u-loading-page__warpper__loading-icon__img",
                    mode: "widthFit",
                    style: normalizeStyle({
                      width: _ctx.$koca.addUnit(_ctx.iconSize),
                      height: _ctx.$koca.addUnit(_ctx.iconSize)
                    })
                  }, null, 8, ["src", "style"])) : (openBlock(), createBlock(_component_kui_loading_icon, {
                    key: 1,
                    mode: _ctx.loadingMode,
                    size: _ctx.$koca.addUnit(_ctx.iconSize),
                    color: _ctx.loadingColor
                  }, null, 8, ["mode", "size", "color"]))
                ]),
                _: 1
              }),
              renderSlot(_ctx.$slots, "default", {}, () => [
                createVNode(_component_v_uni_text, {
                  class: "u-loading-page__warpper__text",
                  style: normalizeStyle({
                    fontSize: _ctx.$koca.addUnit(_ctx.fontSize),
                    color: _ctx.color
                  })
                }, {
                  default: withCtx(() => [
                    createTextVNode(toDisplayString(_ctx.loadingText), 1)
                  ]),
                  _: 1
                }, 8, ["style"])
              ], true)
            ]),
            _: 3
          })
        ]),
        _: 3
      })
    ]),
    _: 3
  }, 8, ["show", "custom-style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-573a5b46"]]);
export {
  index as default
};
