import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, n as normalizeStyle, j as createCommentVNode, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 显示的内容，数组
  text: {
    type: [Array, String],
    default: _props.noticeBar.text
  },
  // 通告滚动模式，row-横向滚动，column-竖向滚动
  direction: {
    type: String,
    default: _props.noticeBar.direction
  },
  // direction = row时，是否使用步进形式滚动
  step: {
    type: Boolean,
    default: _props.noticeBar.step
  },
  // 是否显示左侧的音量图标
  icon: {
    type: String,
    default: _props.noticeBar.icon
  },
  // 通告模式，link-显示右箭头，closable-显示右侧关闭图标
  mode: {
    type: String,
    default: _props.noticeBar.mode
  },
  // 文字颜色，各图标也会使用文字颜色
  color: {
    type: String,
    default: _props.noticeBar.color
  },
  // 背景颜色
  bgColor: {
    type: String,
    default: _props.noticeBar.bgColor
  },
  // 水平滚动时的滚动速度，即每秒滚动多少px(px)，这有利于控制文字无论多少时，都能有一个恒定的速度
  speed: {
    type: [String, Number],
    default: _props.noticeBar.speed
  },
  // 字体大小
  fontSize: {
    type: [String, Number],
    default: _props.noticeBar.fontSize
  },
  // 滚动一个周期的时间长，单位ms
  duration: {
    type: [String, Number],
    default: _props.noticeBar.duration
  },
  // 是否禁止用手滑动切换
  // 目前HX2.6.11，只支持App 2.5.5+、H5 2.5.5+、支付宝小程序、字节跳动小程序
  disableTouch: {
    type: Boolean,
    default: _props.noticeBar.disableTouch
  },
  // 跳转的页面路径
  url: {
    type: String,
    default: _props.noticeBar.url
  },
  // 页面跳转的类型
  linkType: {
    type: String,
    default: _props.noticeBar.linkType
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-notice-bar",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      show: true
    };
  },
  methods: {
    // 点击通告栏
    click(index2) {
      this.$emit("clicked", index2);
      if (this.url && this.linkType) {
        this.openPage();
      }
    },
    // 点击关闭按钮
    close() {
      this.show = false;
      this.$emit("close");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_column_notice = resolveComponent("kui-column-notice");
  const _component_kui_row_notice = resolveComponent("kui-row-notice");
  const _component_v_uni_view = index$h;
  return $data.show ? (openBlock(), createBlock(_component_v_uni_view, {
    key: 0,
    class: "u-notice-bar",
    style: normalizeStyle([
      {
        backgroundColor: _ctx.bgColor
      },
      _ctx.$koca.addStyle(_ctx.customStyle)
    ])
  }, {
    default: withCtx(() => [
      _ctx.direction === "column" || _ctx.direction === "row" && _ctx.step ? (openBlock(), createBlock(_component_kui_column_notice, {
        key: 0,
        color: _ctx.color,
        bgColor: _ctx.bgColor,
        text: _ctx.text,
        mode: _ctx.mode,
        step: _ctx.step,
        icon: _ctx.icon,
        "disable-touch": _ctx.disableTouch,
        fontSize: _ctx.fontSize,
        duration: _ctx.duration,
        onClose: $options.close,
        onClicked: $options.click
      }, null, 8, ["color", "bgColor", "text", "mode", "step", "icon", "disable-touch", "fontSize", "duration", "onClose", "onClicked"])) : (openBlock(), createBlock(_component_kui_row_notice, {
        key: 1,
        color: _ctx.color,
        bgColor: _ctx.bgColor,
        text: _ctx.text,
        mode: _ctx.mode,
        fontSize: _ctx.fontSize,
        speed: _ctx.speed,
        url: _ctx.url,
        linkType: _ctx.linkType,
        icon: _ctx.icon,
        onClose: $options.close,
        onClicked: $options.click
      }, null, 8, ["color", "bgColor", "text", "mode", "fontSize", "speed", "url", "linkType", "icon", "onClose", "onClicked"]))
    ]),
    _: 1
  }, 8, ["style"])) : createCommentVNode("", true);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-d96bd1cc"]]);
export {
  index as default
};
