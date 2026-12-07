import "./image.37801764.js";
import "./resize-sensor.e7233ed3.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, n as normalizeStyle, j as createCommentVNode, k as renderSlot, y as index$r, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import KuiTransition from "./components-koca-core-components-transition-index.08899de6.js";
import KuiIcon from "./components-koca-core-components-icon-index.1cab6afc.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
import "./text.99ce2b32.js";
const props = {
  // 图片地址
  src: {
    type: String,
    default: _props.image.src
  },
  // 裁剪模式
  mode: {
    type: String,
    default: _props.image.mode
  },
  // 宽度，单位任意
  width: {
    type: [String, Number],
    default: _props.image.width
  },
  // 高度，单位任意
  height: {
    type: [String, Number],
    default: _props.image.height
  },
  // 图片形状，circle-圆形，square-方形
  shape: {
    type: String,
    default: _props.image.shape
  },
  // 圆角，单位任意
  radius: {
    type: [String, Number],
    default: _props.image.radius
  },
  // 是否懒加载，微信小程序、App、百度小程序、字节跳动小程序
  lazyLoad: {
    type: Boolean,
    default: _props.image.lazyLoad
  },
  // 开启长按图片显示识别微信小程序码菜单
  showMenuByLongpress: {
    type: Boolean,
    default: _props.image.showMenuByLongpress
  },
  // 加载中的图标，或者小图片
  loadingIcon: {
    type: String,
    default: _props.image.loadingIcon
  },
  // 加载失败的图标，或者小图片
  errorIcon: {
    type: String,
    default: _props.image.errorIcon
  },
  // 是否显示加载中的图标或者自定义的slot
  showLoading: {
    type: Boolean,
    default: _props.image.showLoading
  },
  // 是否显示加载错误的图标或者自定义的slot
  showError: {
    type: Boolean,
    default: _props.image.showError
  },
  // 是否需要淡入效果
  fade: {
    type: Boolean,
    default: _props.image.fade
  },
  // 只支持网络资源，只对微信小程序有效
  webp: {
    type: Boolean,
    default: _props.image.webp
  },
  // 过渡时间，单位ms
  duration: {
    type: [String, Number],
    default: _props.image.duration
  },
  // 背景颜色，用于深色页面加载图片时，为了和背景色融合
  bgColor: {
    type: String,
    default: _props.image.bgColor
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-image",
  components: { KuiTransition, KuiIcon, KuiIcon },
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      // 图片是否加载错误，如果是，则显示错误占位图
      isError: false,
      // 初始化组件时，默认为加载中状态
      loading: true,
      // 不透明度，为了实现淡入淡出的效果
      opacity: 1,
      // 过渡时间，因为props的值无法修改，故需要一个中间值
      durationTime: this.duration,
      // 图片加载完成时，去掉背景颜色，因为如果是png图片，就会显示灰色的背景
      backgroundStyle: {},
      // 用于fade模式的控制组件显示与否
      show: false
    };
  },
  watch: {
    src: {
      immediate: true,
      handler(n) {
        if (!n) {
          this.isError = true;
        } else {
          this.isError = false;
          this.loading = true;
        }
      }
    }
  },
  computed: {
    wrapStyle() {
      let style = {};
      style.width = this.$koca.addUnit(this.width);
      if (this.mode !== "widthFix")
        style.height = this.$koca.addUnit(this.height);
      style.borderRadius = this.shape == "circle" ? "10000px" : uni.$koca.addUnit(this.radius);
      style.overflow = this.shape == "circle" || this.radius > 0 ? "hidden" : "visible";
      const ws = uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
      return ws;
    }
  },
  mounted() {
    this.show = true;
  },
  methods: {
    // 点击图片
    onClick() {
      this.$emit("clicked");
    },
    // 图片加载失败
    onErrorHandler(err) {
      this.loading = false;
      this.isError = true;
      this.$emit("error", err);
    },
    // 图片加载完成，标记loading结束
    onLoadHandler(event) {
      this.loading = false;
      this.isError = false;
      this.$emit("load", event);
      this.removeBgColor();
    },
    // 移除图片的背景色
    removeBgColor() {
      this.backgroundStyle = {
        backgroundColor: "transparent"
      };
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_image = index$r;
  const _component_KuiIcon = resolveComponent("KuiIcon");
  const _component_v_uni_view = index$h;
  const _component_KuiTransition = resolveComponent("KuiTransition");
  return openBlock(), createBlock(_component_KuiTransition, {
    mode: "fade",
    show: $data.show,
    duration: _ctx.fade ? 1e3 : 0
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: "u-image",
        onClick: $options.onClick,
        style: normalizeStyle([$options.wrapStyle, $data.backgroundStyle])
      }, {
        default: withCtx(() => [
          !$data.isError ? (openBlock(), createBlock(_component_v_uni_image, {
            key: 0,
            src: _ctx.src,
            mode: _ctx.mode,
            onError: $options.onErrorHandler,
            onLoad: $options.onLoadHandler,
            "show-menu-by-longpress": _ctx.showMenuByLongpress,
            "lazy-load": _ctx.lazyLoad,
            class: "u-image__image",
            style: normalizeStyle($options.wrapStyle)
          }, null, 8, ["src", "mode", "onError", "onLoad", "show-menu-by-longpress", "lazy-load", "style"])) : createCommentVNode("", true),
          _ctx.showLoading && $data.loading ? (openBlock(), createBlock(_component_v_uni_view, {
            key: 1,
            class: "u-image__loading",
            style: normalizeStyle({
              borderRadius: _ctx.shape == "circle" ? "50%" : _ctx.$koca.addUnit(_ctx.radius),
              backgroundColor: this.bgColor,
              width: _ctx.$koca.addUnit(_ctx.width),
              height: _ctx.$koca.addUnit(_ctx.height)
            })
          }, {
            default: withCtx(() => [
              renderSlot(_ctx.$slots, "loading", {}, () => [
                createVNode(_component_KuiIcon, {
                  name: _ctx.loadingIcon,
                  width: _ctx.width,
                  height: _ctx.height
                }, null, 8, ["name", "width", "height"])
              ], true)
            ]),
            _: 3
          }, 8, ["style"])) : createCommentVNode("", true),
          _ctx.showError && $data.isError && !$data.loading ? (openBlock(), createBlock(_component_v_uni_view, {
            key: 2,
            class: "u-image__error",
            style: normalizeStyle({
              borderRadius: _ctx.shape == "circle" ? "50%" : _ctx.$koca.addUnit(_ctx.radius),
              width: _ctx.$koca.addUnit(_ctx.width),
              height: _ctx.$koca.addUnit(_ctx.height)
            })
          }, {
            default: withCtx(() => [
              renderSlot(_ctx.$slots, "error", {}, () => [
                createVNode(_component_KuiIcon, {
                  name: _ctx.errorIcon,
                  width: _ctx.width,
                  height: _ctx.height
                }, null, 8, ["name", "width", "height"])
              ], true)
            ]),
            _: 3
          }, 8, ["style"])) : createCommentVNode("", true)
        ]),
        _: 3
      }, 8, ["onClick", "style"])
    ]),
    _: 3
  }, 8, ["show", "duration"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-010bf314"]]);
export {
  index as default
};
