import "./image.37801764.js";
import "./resize-sensor.e7233ed3.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, n as normalizeStyle, e as createVNode, f as createTextVNode, t as toDisplayString, k as renderSlot, j as createCommentVNode, y as index$r, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 内置图标名称，或图片路径，建议绝对路径
  icon: {
    type: String,
    default: _props.empty.icon
  },
  // 提示文字
  text: {
    type: String,
    default: _props.empty.text
  },
  // 文字颜色
  textColor: {
    type: String,
    default: _props.empty.textColor
  },
  // 文字距离上一个元素的距离
  textMarginTop: {
    type: [String, Number],
    default: _props.empty.textMarginTop
  },
  // 文字大小
  textSize: {
    type: [String, Number],
    default: _props.empty.textSize
  },
  // 图标的颜色
  iconColor: {
    type: String,
    default: _props.empty.iconColor
  },
  // 图标的大小
  iconSize: {
    type: [String, Number],
    default: _props.empty.iconSize
  },
  // 选择预置的图标类型
  mode: {
    type: String,
    default: _props.empty.mode
  },
  // 图标宽度，单位px
  width: {
    type: [String, Number],
    default: _props.empty.width
  },
  // 图标高度，单位px
  height: {
    type: [String, Number],
    default: _props.empty.height
  },
  // label: 按钮文本 tips: 为空时不显示按钮
  btnText: {
    type: String,
    default: _props.empty.btnText
  },
  // label: 按钮距离上一元素的距离 tips: 默认rpx单位
  btnMarginTop: {
    type: [String, Number],
    default: _props.empty.btnMarginTop
  },
  // label: 按钮文本字体大小 tips: 按钮文字大小默认单位为px
  btnFontSize: {
    type: Number,
    default: _props.empty.btnFontSize
  },
  // label: 按钮形状
  btnShape: {
    type: String,
    default: _props.empty.btnShape
  },
  btnStyle: {
    type: Object,
    default: function() {
      return { width: "320rpx", height: "80rpx" };
    }
  },
  // 是否显示组件
  show: {
    type: Boolean,
    default: _props.empty.show
  },
  // 组件距离上一个元素之间的距离，默认rpx单位
  marginTop: {
    type: [String, Number],
    default: _props.empty.marginTop
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-empty",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      icons: {
        default: "暂无内容",
        car: "购物车为空",
        page: "页面不存在",
        search: "没有搜索结果",
        address: "没有收货地址",
        wifi: "没有WiFi",
        order: "订单为空",
        coupon: "没有优惠券",
        favor: "暂无收藏",
        permission: "无权限",
        history: "无历史记录",
        news: "无新闻列表",
        message: "消息列表为空",
        list: "列表为空",
        data: "数据为空",
        comment: "暂无评论"
      }
    };
  },
  computed: {
    // 组件样式
    emptyStyle() {
      const style = {};
      style.marginTop = uni.$koca.addUnit(this.marginTop);
      return uni.$koca.deepMerge(uni.$koca.addStyle(this.customStyle), style);
    },
    // 文本样式
    textStyle() {
      const style = {};
      style.color = this.textColor;
      style.fontSize = uni.$koca.addUnit(this.textSize);
      style.marginTop = uni.$koca.addUnit(this.textMarginTop);
      return style;
    },
    // 判断icon是否图片路径
    isSrc() {
      return this.icon.indexOf("/") >= 0;
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_image = index$r;
  const _component_v_uni_text = index$j;
  const _component_kui_button = resolveComponent("kui-button");
  const _component_v_uni_view = index$h;
  return _ctx.show ? (openBlock(), createBlock(_component_v_uni_view, {
    key: 0,
    class: "u-empty",
    style: normalizeStyle([$options.emptyStyle])
  }, {
    default: withCtx(() => [
      !$options.isSrc ? (openBlock(), createBlock(_component_kui_icon, {
        key: 0,
        name: _ctx.mode === "message" ? "chat" : `empty-${_ctx.mode}`,
        size: _ctx.iconSize,
        color: _ctx.iconColor,
        "margin-top": "14",
        onClicked: _cache[0] || (_cache[0] = ($event) => _ctx.$emit("iconClick"))
      }, null, 8, ["name", "size", "color"])) : (openBlock(), createBlock(_component_v_uni_image, {
        key: 1,
        style: normalizeStyle({
          width: _ctx.$koca.addUnit(_ctx.width),
          height: _ctx.$koca.addUnit(_ctx.height)
        }),
        src: _ctx.icon,
        mode: "widthFix",
        onClick: _cache[1] || (_cache[1] = ($event) => _ctx.$emit("iconClick"))
      }, null, 8, ["style", "src"])),
      createVNode(_component_v_uni_text, {
        class: "u-empty__text",
        style: normalizeStyle([$options.textStyle])
      }, {
        default: withCtx(() => [
          createTextVNode(toDisplayString(_ctx.text ? _ctx.text : $data.icons[_ctx.mode]), 1)
        ]),
        _: 1
      }, 8, ["style"]),
      createVNode(_component_v_uni_view, { class: "u-empty__wrap" }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "default", {}, () => [
            !!_ctx.btnText ? (openBlock(), createBlock(_component_kui_button, {
              key: 0,
              size: "small",
              type: "primary",
              plain: "",
              fontSize: _ctx.btnFontSize,
              style: normalizeStyle({ marginTop: _ctx.$koca.addUnit(_ctx.btnMarginTop) }),
              customStyle: _ctx.btnStyle,
              text: _ctx.btnText,
              shape: _ctx.btnShape,
              onClicked: _cache[2] || (_cache[2] = ($event) => _ctx.$emit("btnClick"))
            }, null, 8, ["fontSize", "style", "customStyle", "text", "shape"])) : createCommentVNode("", true)
          ], true)
        ]),
        _: 3
      })
    ]),
    _: 3
  }, 8, ["style"])) : createCommentVNode("", true);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-b21e74b4"]]);
export {
  index as default
};
