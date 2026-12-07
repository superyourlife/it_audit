import "./text.99ce2b32.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, j as createCommentVNode, k as renderSlot, n as normalizeStyle, f as createTextVNode, t as toDisplayString, z as normalizeClass, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 到顶部的距离
  top: {
    type: [String, Number],
    default: _props.notify.top
  },
  // 是否展示组件
  // show: {
  // 	type: Boolean,
  // 	default: _props.notify.show
  // },
  // type主题，primary，success，warning，error
  type: {
    type: String,
    default: _props.notify.type
  },
  // 字体颜色
  color: {
    type: String,
    default: _props.notify.color
  },
  // 背景颜色
  bgColor: {
    type: String,
    default: _props.notify.bgColor
  },
  // 展示的文字内容
  message: {
    type: String,
    default: _props.notify.message
  },
  // 展示时长，为0时不消失，单位ms
  duration: {
    type: [String, Number],
    default: _props.notify.duration
  },
  // 字体大小
  fontSize: {
    type: [String, Number],
    default: _props.notify.fontSize
  },
  // 是否留出顶部安全距离（状态栏高度）
  safeAreaInsetTop: {
    type: Boolean,
    default: _props.notify.safeAreaInsetTop
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-notify",
  mixins: [mpMixin, mixin, props],
  data() {
    return {
      // 是否展示组件
      open: false,
      timer: null,
      config: {
        // 到顶部的距离
        top: uni.$koca._props.notify.top,
        // type主题，primary，success，warning，error
        type: uni.$koca._props.notify.type,
        // 字体颜色
        color: uni.$koca._props.notify.color,
        // 背景颜色
        bgColor: uni.$koca._props.notify.bgColor,
        // 展示的文字内容
        message: uni.$koca._props.notify.message,
        // 展示时长，为0时不消失，单位ms
        duration: uni.$koca._props.notify.duration,
        // 字体大小
        fontSize: uni.$koca._props.notify.fontSize,
        // 是否留出顶部安全距离（状态栏高度）
        safeAreaInsetTop: uni.$koca._props.notify.safeAreaInsetTop
      },
      // 合并后的配置，避免多次调用组件后，可能会复用之前使用的配置参数
      tmpConfig: {}
    };
  },
  computed: {
    containerStyle() {
      let top = 0;
      if (this.tmpConfig.top === 0) {
        top = 88;
      }
      const style = {
        top: uni.$koca.addUnit(
          this.tmpConfig.top === 0 ? top : this.tmpConfig.top
        ),
        // 因为组件底层为u-transition组件，必须将其设置为fixed定位
        // 让其出现在导航栏底部
        position: "fixed",
        left: 0,
        right: 0,
        zIndex: 10076
      };
      return style;
    },
    // 组件背景颜色
    backgroundColor() {
      const style = {};
      if (this.tmpConfig.bgColor) {
        style.backgroundColor = this.tmpConfig.bgColor;
      }
      return style;
    },
    // 默认主题下的图标
    icon() {
      let icon;
      if (this.tmpConfig.type === "success") {
        icon = "checkmark-circle";
      } else if (this.tmpConfig.type === "error") {
        icon = "close-circle";
      } else if (this.tmpConfig.type === "warning") {
        icon = "error-circle";
      }
      return icon;
    }
  },
  created() {
    ["primary", "success", "error", "warning"].map((item) => {
      this[item] = (message) => this.show({
        type: item,
        message
      });
    });
  },
  methods: {
    show(options) {
      this.tmpConfig = uni.$koca.deepMerge(this.config, options);
      this.clearTimer();
      this.open = true;
      if (this.tmpConfig.duration > 0) {
        this.timer = setTimeout(() => {
          this.open = false;
          this.clearTimer();
          typeof this.tmpConfig.complete === "function" && this.tmpConfig.complete();
        }, this.tmpConfig.duration);
      }
    },
    // 关闭notify
    close() {
      this.clearTimer();
    },
    clearTimer() {
      this.open = false;
      clearTimeout(this.timer);
      this.timer = null;
    }
  },
  beforeDestroy() {
    this.clearTimer();
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_status_bar = resolveComponent("kui-status-bar");
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  const _component_kui_transition = resolveComponent("kui-transition");
  return openBlock(), createBlock(_component_kui_transition, {
    mode: "slide-down",
    customStyle: $options.containerStyle,
    show: $data.open
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: normalizeClass(["u-notify", [`u-notify--${$data.tmpConfig.type}`]]),
        style: normalizeStyle([$options.backgroundColor, _ctx.$koca.addStyle(_ctx.customStyle)])
      }, {
        default: withCtx(() => [
          $data.tmpConfig.safeAreaInsetTop ? (openBlock(), createBlock(_component_kui_status_bar, { key: 0 })) : createCommentVNode("", true),
          createVNode(_component_v_uni_view, { class: "u-notify__warpper" }, {
            default: withCtx(() => [
              renderSlot(_ctx.$slots, "icon", {}, () => [
                ["success", "warning", "error"].includes($data.tmpConfig.type) ? (openBlock(), createBlock(_component_kui_icon, {
                  key: 0,
                  name: $data.tmpConfig.icon,
                  color: $data.tmpConfig.color,
                  size: 1.3 * $data.tmpConfig.fontSize,
                  customStyle: { marginRight: "4px" }
                }, null, 8, ["name", "color", "size"])) : createCommentVNode("", true)
              ], true),
              createVNode(_component_v_uni_text, {
                class: "u-notify__warpper__text",
                style: normalizeStyle({
                  fontSize: _ctx.$koca.addUnit($data.tmpConfig.fontSize),
                  color: $data.tmpConfig.color
                })
              }, {
                default: withCtx(() => [
                  createTextVNode(toDisplayString($data.tmpConfig.message), 1)
                ]),
                _: 1
              }, 8, ["style"])
            ]),
            _: 3
          })
        ]),
        _: 3
      }, 8, ["class", "style"])
    ]),
    _: 3
  }, 8, ["customStyle", "show"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-b7ab25a4"]]);
export {
  index as default
};
