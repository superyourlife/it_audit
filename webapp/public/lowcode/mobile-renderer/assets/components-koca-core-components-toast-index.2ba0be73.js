import "./text.99ce2b32.js";
import { g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, z as normalizeClass, n as normalizeStyle, j as createCommentVNode, f as createTextVNode, t as toDisplayString, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-toast",
  mixins: [mpMixin, mixin],
  data() {
    return {
      isShow: false,
      timer: null,
      // 定时器
      config: {
        message: "",
        // 显示文本
        type: "",
        // 主题类型，primary，success，error，warning，black
        duration: 2e3,
        // 显示的时间，毫秒
        icon: true,
        // 显示的图标
        position: "center",
        // toast出现的位置
        complete: null,
        // 执行完后的回调函数
        overlay: false,
        // 是否防止触摸穿透
        loading: false
        // 是否加载中状态
      },
      tmpConfig: {}
      // 将用户配置和内置配置合并后的临时配置变量
    };
  },
  computed: {
    iconName() {
      if (!this.tmpConfig.icon || this.tmpConfig.icon == "none") {
        return "";
      }
      if (["error", "warning", "success", "primary"].includes(this.tmpConfig.type)) {
        return uni.$koca.type2icon(this.tmpConfig.type);
      } else {
        return "";
      }
    },
    overlayStyle() {
      const style = {
        justifyContent: "center",
        alignItems: "center",
        display: "flex"
      };
      style.backgroundColor = "rgba(0, 0, 0, 0)";
      return style;
    },
    iconStyle() {
      const style = {};
      style.marginRight = "4px";
      return style;
    },
    loadingIconColor() {
      let color = "rgb(255, 255, 255)";
      if (["error", "warning", "success", "primary"].includes(this.tmpConfig.type)) {
        color = uni.$koca.hexToRgb(uni.$koca.color[this.tmpConfig.type]);
      }
      return color;
    },
    // 内容盒子的样式
    contentStyle() {
      const windowHeight = uni.$koca.sys().windowHeight, style = {};
      let value = 0;
      if (this.tmpConfig.position === "top") {
        value = -windowHeight * 0.25;
      } else if (this.tmpConfig.position === "bottom") {
        value = windowHeight * 0.25;
      }
      style.transform = `translateY(${value}px)`;
      return style;
    }
  },
  created() {
    ["primary", "success", "error", "warning", "default", "loading"].map(
      (item) => {
        this[item] = (message) => this.show({
          type: item,
          message
        });
      }
    );
  },
  methods: {
    // 显示toast组件，由父组件通过this.$refs.xxx.show(options)形式调用
    show(options) {
      this.tmpConfig = uni.$koca.deepMerge(this.config, options);
      this.clearTimer();
      this.isShow = true;
      this.timer = setTimeout(() => {
        this.clearTimer();
        typeof this.tmpConfig.complete === "function" && this.tmpConfig.complete();
      }, this.tmpConfig.duration);
    },
    // 隐藏toast组件，由父组件通过this.$refs.xxx.hide()形式调用
    hide() {
      this.clearTimer();
    },
    clearTimer() {
      this.isShow = false;
      clearTimeout(this.timer);
      this.timer = null;
    }
  },
  beforeDestroy() {
    this.clearTimer();
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_loading_icon = resolveComponent("kui-loading-icon");
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_kui_gap = resolveComponent("kui-gap");
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  const _component_kui_overlay = resolveComponent("kui-overlay");
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-toast" }, {
    default: withCtx(() => [
      createVNode(_component_kui_overlay, {
        show: $data.isShow,
        "custom-style": $options.overlayStyle
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, {
            class: normalizeClass(["u-toast__content", [
              "u-type-" + $data.tmpConfig.type,
              $data.tmpConfig.type === "loading" || $data.tmpConfig.loading ? "u-toast__content--loading" : ""
            ]]),
            style: normalizeStyle([$options.contentStyle])
          }, {
            default: withCtx(() => [
              $data.tmpConfig.type === "loading" ? (openBlock(), createBlock(_component_kui_loading_icon, {
                key: 0,
                mode: "circle",
                color: "rgb(255, 255, 255)",
                inactiveColor: "rgb(120, 120, 120)",
                size: "50"
              })) : $data.tmpConfig.type !== "defalut" && $options.iconName ? (openBlock(), createBlock(_component_kui_icon, {
                key: 1,
                name: $options.iconName,
                size: "34",
                color: $data.tmpConfig.type,
                customStyle: $options.iconStyle
              }, null, 8, ["name", "color", "customStyle"])) : createCommentVNode("", true),
              $data.tmpConfig.type === "loading" || $data.tmpConfig.loading ? (openBlock(), createBlock(_component_kui_gap, {
                key: 2,
                height: "24",
                bgColor: "transparent"
              })) : createCommentVNode("", true),
              createVNode(_component_v_uni_text, {
                class: normalizeClass(["u-toast__content__text", ["u-toast__content__text--" + $data.tmpConfig.type]]),
                style: { "max-width": "400rpx" }
              }, {
                default: withCtx(() => [
                  createTextVNode(toDisplayString($data.tmpConfig.message), 1)
                ]),
                _: 1
              }, 8, ["class"])
            ]),
            _: 1
          }, 8, ["style", "class"])
        ]),
        _: 1
      }, 8, ["show", "custom-style"])
    ]),
    _: 1
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-60f5e538"]]);
export {
  index as default
};
