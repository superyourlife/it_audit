import "./text.99ce2b32.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, l as createElementBlock, e as createVNode, f as createTextVNode, t as toDisplayString, n as normalizeStyle, F as Fragment, j as createCommentVNode, k as renderSlot, z as normalizeClass, q as index$j, I as index$y } from "./index.11e532eb.js";
import "./button.fdf0e29d.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 是否细边框
  hairline: {
    type: Boolean,
    default: _props.button.hairline
  },
  // 按钮的预置样式，info，primary，error，warning，success
  type: {
    type: String,
    default: _props.button.type
  },
  // 按钮尺寸，large，normal，small，mini
  size: {
    type: String,
    default: _props.button.size
  },
  // label: 按钮文本尺寸 tips: 如不存在则根据size的值配置适当的尺寸，单位px
  fontSize: {
    type: Number,
    default: _props.button.fontSize
  },
  // 按钮形状，circle（两边为半圆），square（带圆角）
  shape: {
    type: String,
    default: _props.button.shape
  },
  // 按钮是否镂空
  plain: {
    type: Boolean,
    default: _props.button.plain
  },
  // 是否禁止状态
  disabled: {
    type: Boolean,
    default: _props.button.disabled
  },
  // 是否加载中
  loading: {
    type: Boolean,
    default: _props.button.loading
  },
  // 加载中提示文字
  loadingText: {
    type: [String, Number],
    default: _props.button.loadingText
  },
  // 加载状态图标类型
  loadingMode: {
    type: String,
    default: _props.button.loadingMode
  },
  // 加载图标大小
  loadingSize: {
    type: [String, Number],
    default: _props.button.loadingSize
  },
  // 开放能力，具体请看uniapp稳定关于button组件部分说明
  // https://uniapp.dcloud.io/component/button
  openType: {
    type: String,
    default: _props.button.openType
  },
  // 用于 <form> 组件，点击分别会触发 <form> 组件的 submit/reset 事件
  // 取值为submit（提交表单），reset（重置表单）
  formType: {
    type: String,
    default: _props.button.formType
  },
  // 打开 APP 时，向 APP 传递的参数，open-type=launchApp时有效
  // 只微信小程序、QQ小程序有效
  appParameter: {
    type: String,
    default: _props.button.appParameter
  },
  // 指定是否阻止本节点的祖先节点出现点击态，微信小程序有效
  hoverStopPropagation: {
    type: Boolean,
    default: _props.button.hoverStopPropagation
  },
  // 指定返回用户信息的语言，zh_CN 简体中文，zh_TW 繁体中文，en 英文。只微信小程序有效
  lang: {
    type: String,
    default: _props.button.lang
  },
  // 会话来源，open-type="contact"时有效。只微信小程序有效
  sessionFrom: {
    type: String,
    default: _props.button.sessionFrom
  },
  // 会话内消息卡片标题，open-type="contact"时有效
  // 默认当前标题，只微信小程序有效
  sendMessageTitle: {
    type: String,
    default: _props.button.sendMessageTitle
  },
  // 会话内消息卡片点击跳转小程序路径，open-type="contact"时有效
  // 默认当前分享路径，只微信小程序有效
  sendMessagePath: {
    type: String,
    default: _props.button.sendMessagePath
  },
  // 会话内消息卡片图片，open-type="contact"时有效
  // 默认当前页面截图，只微信小程序有效
  sendMessageImg: {
    type: String,
    default: _props.button.sendMessageImg
  },
  // 是否显示会话内消息卡片，设置此参数为 true，用户进入客服会话会在右下角显示"可能要发送的小程序"提示，
  // 用户点击后可以快速发送小程序消息，open-type="contact"时有效
  showMessageCard: {
    type: Boolean,
    default: _props.button.showMessageCard
  },
  // 额外传参参数，用于小程序的data-xxx属性，通过target.dataset.name获取
  dataName: {
    type: String,
    default: _props.button.dataName
  },
  // 节流，一定时间内只能触发一次
  throttleTime: {
    type: [String, Number],
    default: _props.button.throttleTime
  },
  // 按住后多久出现点击态，单位毫秒
  hoverStartTime: {
    type: [String, Number],
    default: _props.button.hoverStartTime
  },
  // 手指松开后点击态保留时间，单位毫秒
  hoverStayTime: {
    type: [String, Number],
    default: _props.button.hoverStayTime
  },
  // 按钮文字，之所以通过props传入，是因为slot传入的话
  // nvue中无法控制文字的样式
  text: {
    type: [String, Number],
    default: _props.button.text
  },
  // 按钮图标
  icon: {
    type: String,
    default: _props.button.icon
  },
  // 按钮图标
  iconSize: {
    type: String,
    default: _props.button.iconSize
  },
  // 按钮图标
  iconColor: {
    type: String,
    default: _props.button.icon
  },
  // 按钮颜色，支持传入linear-gradient渐变色
  color: {
    type: String,
    default: _props.button.color
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-button",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {};
  },
  computed: {
    // 生成bem风格的类名
    bemClass() {
      if (!this.color) {
        return this.bem(
          "button",
          ["type", "shape", "size"],
          ["disabled", "plain", "hairline"]
        );
      } else {
        return this.bem(
          "button",
          ["shape", "size"],
          ["disabled", "plain", "hairline"]
        );
      }
    },
    loadingColor() {
      if (this.plain) {
        return this.color ? this.color : uni.$koca.config.color[`u-${this.type}`];
      }
      if (this.type === "info") {
        return "#c9c9c9";
      }
      return "rgb(200, 200, 200)";
    },
    iconColorCom() {
      if (this.iconColor)
        return this.iconColor;
      if (this.plain) {
        return this.color ? this.color : this.type;
      } else {
        return this.type === "info" ? "#000000" : "#ffffff";
      }
    },
    baseColor() {
      let style = {};
      if (this.color) {
        style.color = this.plain ? this.color : "white";
        if (!this.plain) {
          style["background-color"] = this.color;
        }
        if (this.color.indexOf("gradient") !== -1) {
          style.borderTopWidth = 0;
          style.borderRightWidth = 0;
          style.borderBottomWidth = 0;
          style.borderLeftWidth = 0;
          if (!this.plain) {
            style.backgroundImage = this.color;
          }
        } else {
          style.borderColor = this.color;
          style.borderWidth = "1px";
          style.borderStyle = "solid";
        }
      }
      return style;
    },
    // nvue版本按钮的字体不会继承父组件的颜色，需要对每一个text组件进行单独的设置
    nvueTextStyle() {
      let style = {};
      if (this.type === "info") {
        style.color = "#323233";
      }
      if (this.color) {
        style.color = this.plain ? this.color : "white";
      }
      style.fontSize = this.textSize + "px";
      return style;
    },
    // 字体大小
    textSize() {
      if (this.fontSize)
        return this.fontSize;
      let fontSize = 28, { size } = this;
      if (size === "large")
        fontSize = 32;
      if (size === "normal")
        fontSize = 28;
      if (size === "small")
        fontSize = 24;
      if (size === "mini")
        fontSize = 20;
      return fontSize;
    }
  },
  methods: {
    clickHandler() {
      if (!this.disabled && !this.loading) {
        uni.$koca.throttle(() => {
          this.$emit("clicked");
        }, this.throttleTime);
      }
    },
    // 下面为对接uniapp官方按钮开放能力事件回调的对接
    getphonenumber(res) {
      this.$emit("getphonenumber", res);
    },
    getuserinfo(res) {
      this.$emit("getuserinfo", res);
    },
    error(res) {
      this.$emit("error", res);
    },
    opensetting(res) {
      this.$emit("opensetting", res);
    },
    launchapp(res) {
      this.$emit("launchapp", res);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_loading_icon = resolveComponent("kui-loading-icon");
  const _component_v_uni_text = index$j;
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_button = index$y;
  return openBlock(), createBlock(_component_v_uni_button, {
    "hover-start-time": Number(_ctx.hoverStartTime),
    "hover-stay-time": Number(_ctx.hoverStayTime),
    "form-type": _ctx.formType,
    "open-type": _ctx.openType,
    "app-parameter": _ctx.appParameter,
    "hover-stop-propagation": _ctx.hoverStopPropagation,
    "send-message-title": _ctx.sendMessageTitle,
    "send-message-path": _ctx.sendMessagePath,
    lang: _ctx.lang,
    "data-name": _ctx.dataName,
    "session-from": _ctx.sessionFrom,
    "send-message-img": _ctx.sendMessageImg,
    "show-message-card": _ctx.showMessageCard,
    onGetphonenumber: $options.getphonenumber,
    onGetuserinfo: $options.getuserinfo,
    onError: $options.error,
    onOpensetting: $options.opensetting,
    onLaunchapp: $options.launchapp,
    "hover-class": !_ctx.disabled && !_ctx.loading ? "u-button--active" : "",
    class: normalizeClass(["u-button u-reset-button", $options.bemClass]),
    style: normalizeStyle([$options.baseColor, _ctx.$koca.addStyle(_ctx.customStyle)]),
    onClick: $options.clickHandler
  }, {
    default: withCtx(() => [
      _ctx.loading ? (openBlock(), createElementBlock(Fragment, { key: 0 }, [
        createVNode(_component_kui_loading_icon, {
          mode: _ctx.loadingMode,
          size: _ctx.loadingSize * 1.15,
          color: $options.loadingColor
        }, null, 8, ["mode", "size", "color"]),
        createVNode(_component_v_uni_text, {
          class: "u-button__loading-text",
          style: normalizeStyle([{ fontSize: _ctx.$koca.addUnit($options.textSize) }])
        }, {
          default: withCtx(() => [
            createTextVNode(toDisplayString(_ctx.loadingText || _ctx.text), 1)
          ]),
          _: 1
        }, 8, ["style"])
      ], 64)) : (openBlock(), createElementBlock(Fragment, { key: 1 }, [
        _ctx.icon ? (openBlock(), createBlock(_component_kui_icon, {
          key: 0,
          name: _ctx.icon,
          color: $options.iconColorCom,
          size: $options.textSize * 1.35,
          customStyle: { marginRight: "2px" }
        }, null, 8, ["name", "color", "size"])) : createCommentVNode("", true),
        renderSlot(_ctx.$slots, "default", {}, () => [
          createVNode(_component_v_uni_text, {
            class: "u-button__text",
            style: normalizeStyle([{ fontSize: _ctx.$koca.addUnit($options.textSize) }])
          }, {
            default: withCtx(() => [
              createTextVNode(toDisplayString(_ctx.text), 1)
            ]),
            _: 1
          }, 8, ["style"])
        ], true)
      ], 64))
    ]),
    _: 3
  }, 8, ["hover-start-time", "hover-stay-time", "form-type", "open-type", "app-parameter", "hover-stop-propagation", "send-message-title", "send-message-path", "lang", "data-name", "session-from", "send-message-img", "show-message-card", "onGetphonenumber", "onGetuserinfo", "onError", "onOpensetting", "onLaunchapp", "hover-class", "style", "onClick", "class"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-3a9b5f95"]]);
export {
  index as default
};
