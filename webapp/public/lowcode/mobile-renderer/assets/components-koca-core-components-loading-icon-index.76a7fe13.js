import { _ as _props, g as mixin, X as getCurrentPages$1, a as openBlock, c as createBlock, b as withCtx, z as normalizeClass, n as normalizeStyle, l as createElementBlock, p as renderList, F as Fragment, j as createCommentVNode, f as createTextVNode, t as toDisplayString, i as index$h, q as index$j } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import "./text.99ce2b32.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 是否显示组件
  show: {
    type: Boolean,
    default: _props.loadingIcon.show
  },
  // 颜色
  color: {
    type: String,
    default: _props.loadingIcon.color
  },
  // 提示文字颜色
  textColor: {
    type: String,
    default: _props.loadingIcon.textColor
  },
  // 文字和图标是否垂直排列
  vertical: {
    type: Boolean,
    default: _props.loadingIcon.vertical
  },
  // 模式选择，circle-圆形，spinner-花朵形，semicircle-半圆形
  mode: {
    type: String,
    default: _props.loadingIcon.mode
  },
  // 图标大小，单位默认px
  size: {
    type: [String, Number],
    default: _props.loadingIcon.size
  },
  // 文字大小
  textSize: {
    type: [String, Number],
    default: _props.loadingIcon.textSize
  },
  // 文字内容
  text: {
    type: [String, Number],
    default: _props.loadingIcon.text
  },
  // 动画模式
  timingFunction: {
    type: String,
    default: _props.loadingIcon.timingFunction
  },
  // 动画执行周期时间
  duration: {
    type: [String, Number],
    default: _props.loadingIcon.duration
  },
  // mode=circle时的暗边颜色
  inactiveColor: {
    type: String,
    default: _props.loadingIcon.inactiveColor
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-loading-icon",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      // Array.form可以通过一个伪数组对象创建指定长度的数组
      // https://developer.mozilla.org/zh-CN/docs/Web/JavaScript/Reference/Global_Objects/Array/from
      array12: Array.from({
        length: 12
      }),
      // 这里需要设置默认值为360，否则在安卓nvue上，会延迟一个duration周期后才执行
      // 在iOS nvue上，则会一开始默认执行两个周期的动画
      aniAngel: 360,
      // 动画旋转角度
      webviewHide: false,
      // 监听webview的状态，如果隐藏了页面，则停止动画，以免性能消耗
      loading: false
      // 是否运行中，针对nvue使用
    };
  },
  computed: {
    // 当为circle类型时，给其另外三边设置一个更轻一些的颜色
    // 之所以需要这么做的原因是，比如父组件传了color为红色，那么需要另外的三个边为浅红色
    // 而不能是固定的某一个其他颜色(因为这个固定的颜色可能浅蓝，导致效果没有那么细腻良好)
    otherBorderColor() {
      const lightColor = uni.$koca.colorGradient(this.color, "#ffffff", 100)[80];
      if (this.mode === "circle") {
        return this.inactiveColor ? this.inactiveColor : lightColor;
      } else {
        return "transparent";
      }
    }
  },
  watch: {
    show(n) {
    }
  },
  mounted() {
    this.init();
  },
  methods: {
    init() {
      setTimeout(() => {
      }, 20);
    },
    // 监听webview的显示与隐藏
    addEventListenerToWebview() {
      const pages = getCurrentPages$1();
      const page = pages[pages.length - 1];
      const currentWebview = page.$getAppWebview();
      currentWebview.addEventListener("hide", () => {
        this.webviewHide = true;
      });
      currentWebview.addEventListener("show", () => {
        this.webviewHide = false;
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  const _component_v_uni_text = index$j;
  return _ctx.show ? (openBlock(), createBlock(_component_v_uni_view, {
    key: 0,
    class: normalizeClass(["u-loading-icon", [_ctx.vertical && "u-loading-icon--vertical"]]),
    style: normalizeStyle([_ctx.$koca.addStyle(_ctx.customStyle)])
  }, {
    default: withCtx(() => [
      !$data.webviewHide ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 0,
        class: normalizeClass(["u-loading-icon__spinner", [`u-loading-icon__spinner--${_ctx.mode}`]]),
        ref: "ani",
        style: normalizeStyle({
          color: _ctx.color,
          width: _ctx.$koca.addUnit(_ctx.size),
          height: _ctx.$koca.addUnit(_ctx.size),
          borderTopColor: _ctx.color,
          borderBottomColor: $options.otherBorderColor,
          borderLeftColor: $options.otherBorderColor,
          borderRightColor: $options.otherBorderColor,
          "animation-duration": `${_ctx.duration}ms`,
          "animation-timing-function": _ctx.mode === "semicircle" || _ctx.mode === "circle" ? _ctx.timingFunction : ""
        })
      }, {
        default: withCtx(() => [
          _ctx.mode === "spinner" ? (openBlock(true), createElementBlock(Fragment, { key: 0 }, renderList($data.array12, (item, index2) => {
            return openBlock(), createBlock(_component_v_uni_view, {
              key: index2,
              class: "u-loading-icon__dot"
            });
          }), 128)) : createCommentVNode("", true)
        ]),
        _: 1
      }, 8, ["class", "style"])) : createCommentVNode("", true),
      _ctx.text ? (openBlock(), createBlock(_component_v_uni_text, {
        key: 1,
        class: "u-loading-icon__text",
        style: normalizeStyle({
          fontSize: _ctx.$koca.addUnit(_ctx.textSize),
          color: _ctx.textColor
        })
      }, {
        default: withCtx(() => [
          createTextVNode(toDisplayString(_ctx.text), 1)
        ]),
        _: 1
      }, 8, ["style"])) : createCommentVNode("", true)
    ]),
    _: 1
  }, 8, ["style", "class"])) : createCommentVNode("", true);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-d2a1f6a2"]]);
export {
  index as default
};
