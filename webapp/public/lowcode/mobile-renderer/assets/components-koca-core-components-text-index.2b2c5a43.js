import { _ as _props, g as mixin, aC as makePhoneCall, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, z as normalizeClass, n as normalizeStyle, f as createTextVNode, j as createCommentVNode, e as createVNode, t as toDisplayString, q as index$j, i as index$h, I as index$y } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import "./view.d362bcbf.js";
import "./button.fdf0e29d.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const value = {
  computed: {
    // 经处理后需要显示的值
    value() {
      const { text, mode, format, href } = this;
      if (mode === "price") {
        if (!/^\d+(\.\d+)?$/.test(text)) {
          uni.$koca.error("金额模式下，text参数需要为金额格式");
        }
        if (uni.$koca.test.func(format)) {
          return format(text);
        }
        return uni.$koca.priceFormat(text, 2);
      }
      if (mode === "date") {
        !uni.$koca.test.date(text) && uni.$koca.error("日期模式下，text参数需要为日期或时间戳格式");
        if (uni.$koca.test.func(format)) {
          return format(text);
        }
        if (format) {
          return uni.$koca.timeFormat(text, format);
        }
        return uni.$koca.timeFormat(text, "YYYY-MM-DD");
      }
      if (mode === "phone") {
        if (uni.$koca.test.func(format)) {
          return format(text);
        }
        if (format === "encrypt") {
          return `${text.substr(0, 3)}****${text.substr(7)}`;
        }
        return text;
      }
      if (mode === "name") {
        !(typeof text === "string") && uni.$koca.error("姓名模式下，text参数需要为字符串格式");
        if (uni.$koca.test.func(format)) {
          return format(text);
        }
        if (format === "encrypt") {
          return this.formatName(text);
        }
        return text;
      }
      if (mode === "link") {
        !uni.$koca.test.url(href) && uni.$koca.error("超链接模式下，href参数需要为URL格式");
        return text;
      }
      return text;
    }
  },
  methods: {
    // 默认的姓名脱敏规则
    formatName(name) {
      let value2 = "";
      if (name.length === 2) {
        value2 = name.substr(0, 1) + "*";
      } else if (name.length > 2) {
        let char = "";
        for (let i = 0, len = name.length - 2; i < len; i++) {
          char += "*";
        }
        value2 = name.substr(0, 1) + char + name.substr(-1, 1);
      } else {
        value2 = name;
      }
      return value2;
    }
  }
};
const props = {
  // 主题颜色
  type: {
    type: String,
    default: _props.text.type
  },
  // 是否显示
  show: {
    type: Boolean,
    default: _props.text.show
  },
  // 显示的值
  text: {
    type: [String, Number],
    default: _props.text.text
  },
  // 前置图标
  prefixIcon: {
    type: String,
    default: _props.text.prefixIcon
  },
  // 后置图标
  suffixIcon: {
    type: String,
    default: _props.text.suffixIcon
  },
  // 文本处理的匹配模式
  // text-普通文本，price-价格，phone-手机号，name-姓名，date-日期，link-超链接
  mode: {
    type: String,
    default: _props.text.mode
  },
  // mode=link下，配置的链接
  href: {
    type: String,
    default: _props.text.href
  },
  // 格式化规则
  format: {
    type: [String, Function],
    default: _props.text.format
  },
  // mode=phone时，点击文本是否拨打电话
  call: {
    type: Boolean,
    default: _props.text.call
  },
  // 小程序的打开方式
  openType: {
    type: String,
    default: _props.text.openType
  },
  // 是否粗体，默认normal
  bold: {
    type: Boolean,
    default: _props.text.bold
  },
  // 是否块状
  block: {
    type: Boolean,
    default: _props.text.block
  },
  // 文本显示的行数，如果设置，超出此行数，将会显示省略号
  lines: {
    type: [String, Number],
    default: _props.text.lines
  },
  // 文本颜色
  color: {
    type: String,
    default: _props.text.color
  },
  // 字体大小
  size: {
    type: [String, Number],
    default: _props.text.size
  },
  // 图标的样式
  iconStyle: {
    type: [Object, String],
    default: _props.text.iconStyle
  },
  // 文字装饰，下划线，中划线等，可选值 none|underline|line-through
  decoration: {
    tepe: String,
    default: _props.text.decoration
  },
  // 外边距，对象、字符串，数值形式均可
  margin: {
    type: [Object, String, Number],
    default: _props.text.margin
  },
  // 文本行高
  lineHeight: {
    type: [String, Number],
    default: _props.text.lineHeight
  },
  // 文本对齐方式，可选值left|center|right
  align: {
    type: String,
    default: _props.text.align
  },
  // 文字换行，可选值break-word|normal|anywhere
  wordWrap: {
    type: String,
    default: _props.text.wordWrap
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u--text",
  mixins: [mpMixin, mixin, value],
  props,
  computed: {
    valueStyle() {
      const style = {
        textDecoration: this.decoration,
        fontWeight: this.bold ? "bold" : "normal",
        wordWrap: this.wordWrap,
        fontSize: uni.$koca.addUnit(this.size)
      };
      !this.type && (style.color = this.color);
      this.isNvue && this.lines && (style.lines = this.lines);
      this.lineHeight && (style.lineHeight = uni.$koca.addUnit(this.lineHeight));
      !this.isNvue && this.block && (style.display = "block");
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    },
    isNvue() {
      let nvue = false;
      return nvue;
    },
    isMp() {
      let mp = false;
      return mp;
    }
  },
  data() {
    return {};
  },
  methods: {
    clickHandler() {
      if (this.call && this.mode === "phone") {
        makePhoneCall({
          phoneNumber: this.text
        });
      }
      this.$emit("clicked");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_view = index$h;
  const _component_kui_link = resolveComponent("kui-link");
  const _component_v_uni_button = index$y;
  return _ctx.show ? (openBlock(), createBlock(_component_v_uni_view, {
    key: 0,
    class: normalizeClass(["u-text", []]),
    style: normalizeStyle({
      margin: _ctx.margin,
      justifyContent: _ctx.align === "left" ? "flex-start" : _ctx.align === "center" ? "center" : "flex-end"
    }),
    onClick: $options.clickHandler
  }, {
    default: withCtx(() => [
      _ctx.mode === "price" ? (openBlock(), createBlock(_component_v_uni_text, {
        key: 0,
        class: normalizeClass(["u-text__price", _ctx.type && `u-text__value--${_ctx.type}`]),
        style: normalizeStyle([$options.valueStyle])
      }, {
        default: withCtx(() => [
          createTextVNode("￥")
        ]),
        _: 1
      }, 8, ["class", "style"])) : createCommentVNode("", true),
      _ctx.prefixIcon ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 1,
        class: "u-text__prefix-icon"
      }, {
        default: withCtx(() => [
          createVNode(_component_kui_icon, {
            name: _ctx.prefixIcon,
            customStyle: _ctx.$koca.addStyle(_ctx.iconStyle)
          }, null, 8, ["name", "customStyle"])
        ]),
        _: 1
      })) : createCommentVNode("", true),
      _ctx.mode === "link" ? (openBlock(), createBlock(_component_kui_link, {
        key: 2,
        text: _ctx.value,
        href: _ctx.href,
        underLine: ""
      }, null, 8, ["text", "href"])) : _ctx.openType && $options.isMp ? (openBlock(), createBlock(_component_v_uni_button, {
        key: 3,
        class: "u-reset-button u-text__value",
        style: normalizeStyle([$options.valueStyle]),
        "data-index": _ctx.index,
        openType: _ctx.openType,
        onGetuserinfo: _ctx.onGetUserInfo,
        onContact: _ctx.onContact,
        onGetphonenumber: _ctx.onGetPhoneNumber,
        onError: _ctx.onError,
        onLaunchapp: _ctx.onLaunchApp,
        onOpensetting: _ctx.onOpenSetting,
        lang: _ctx.lang,
        "session-from": _ctx.sessionFrom,
        "send-message-title": _ctx.sendMessageTitle,
        "send-message-path": _ctx.sendMessagePath,
        "send-message-img": _ctx.sendMessageImg,
        "show-message-card": _ctx.showMessageCard,
        "app-parameter": _ctx.appParameter
      }, {
        default: withCtx(() => [
          createTextVNode(toDisplayString(_ctx.value), 1)
        ]),
        _: 1
      }, 8, ["style", "data-index", "openType", "onGetuserinfo", "onContact", "onGetphonenumber", "onError", "onLaunchapp", "onOpensetting", "lang", "session-from", "send-message-title", "send-message-path", "send-message-img", "show-message-card", "app-parameter"])) : (openBlock(), createBlock(_component_v_uni_text, {
        key: 4,
        class: normalizeClass(["u-text__value", [_ctx.type && `u-text__value--${_ctx.type}`, _ctx.lines && `u-line-${_ctx.lines}`]]),
        style: normalizeStyle([$options.valueStyle])
      }, {
        default: withCtx(() => [
          createTextVNode(toDisplayString(_ctx.value), 1)
        ]),
        _: 1
      }, 8, ["style", "class"])),
      _ctx.suffixIcon ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 5,
        class: "u-text__suffix-icon"
      }, {
        default: withCtx(() => [
          createVNode(_component_kui_icon, {
            name: _ctx.suffixIcon,
            customStyle: _ctx.$koca.addStyle(_ctx.iconStyle)
          }, null, 8, ["name", "customStyle"])
        ]),
        _: 1
      })) : createCommentVNode("", true)
    ]),
    _: 1
  }, 8, ["style", "onClick"])) : createCommentVNode("", true);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-23793c0d"]]);
export {
  index as default
};
