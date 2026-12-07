import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, j as createCommentVNode, e as createVNode, z as normalizeClass, n as normalizeStyle, f as createTextVNode, t as toDisplayString, i as index$h, q as index$j } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 组件状态，loadmore-加载前的状态，loading-加载中的状态，nomore-没有更多的状态
  status: {
    type: String,
    default: _props.loadmore.status
  },
  // 组件背景色
  bgColor: {
    type: String,
    default: _props.loadmore.bgColor
  },
  // 是否显示加载中的图标
  icon: {
    type: Boolean,
    default: _props.loadmore.icon
  },
  // 字体大小
  fontSize: {
    type: [String, Number],
    default: _props.loadmore.fontSize
  },
  // 图标大小
  iconSize: {
    type: [String, Number],
    default: _props.loadmore.iconSize
  },
  // 字体颜色
  color: {
    type: String,
    default: _props.loadmore.color
  },
  // 加载中状态的图标，spinner-花朵状图标，circle-圆圈状，semicircle-半圆
  loadingIcon: {
    type: String,
    default: _props.loadmore.loadingIcon
  },
  // 加载前的提示语
  loadmoreText: {
    type: String,
    default: _props.loadmore.loadmoreText
  },
  // 加载中提示语
  loadingText: {
    type: String,
    default: _props.loadmore.loadingText
  },
  // 没有更多的提示语
  nomoreText: {
    type: String,
    default: _props.loadmore.nomoreText
  },
  // 在“没有更多”状态下，是否显示粗点
  isDot: {
    type: Boolean,
    default: _props.loadmore.isDot
  },
  // 加载中图标的颜色
  iconColor: {
    type: String,
    default: _props.loadmore.iconColor
  },
  // 上边距
  marginTop: {
    type: [String, Number],
    default: _props.loadmore.marginTop
  },
  // 下边距
  marginBottom: {
    type: [String, Number],
    default: _props.loadmore.marginBottom
  },
  // 高度，单位px
  height: {
    type: [String, Number],
    default: _props.loadmore.height
  },
  // 是否显示左边分割线
  line: {
    type: Boolean,
    default: _props.loadmore.line
  },
  // 线条颜色
  lineColor: {
    type: String,
    default: _props.loadmore.lineColor
  },
  // 是否虚线，true-虚线，false-实线
  dashed: {
    type: Boolean,
    default: _props.loadmore.dashed
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-loadmore",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      // 粗点
      dotText: "●"
    };
  },
  computed: {
    // 加载的文字显示的样式
    loadTextStyle() {
      return {
        color: this.color,
        fontSize: uni.$koca.addUnit(this.fontSize),
        lineHeight: uni.$koca.addUnit(this.fontSize),
        backgroundColor: this.bgColor
      };
    },
    // 显示的提示文字
    showText() {
      let text = "";
      if (this.status == "loadmore")
        text = this.loadmoreText;
      else if (this.status == "loading")
        text = this.loadingText;
      else if (this.status == "nomore" && this.isDot)
        text = this.dotText;
      else
        text = this.nomoreText;
      return text;
    }
  },
  methods: {
    loadMore() {
      if (this.status == "loadmore")
        this.$emit("loadmore");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_line = resolveComponent("kui-line");
  const _component_kui_loading_icon = resolveComponent("kui-loading-icon");
  const _component_v_uni_view = index$h;
  const _component_v_uni_text = index$j;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-loadmore",
    style: normalizeStyle([
      _ctx.$koca.addStyle(_ctx.customStyle),
      {
        backgroundColor: _ctx.bgColor,
        marginBottom: _ctx.$koca.addUnit(_ctx.marginBottom),
        marginTop: _ctx.$koca.addUnit(_ctx.marginTop),
        height: _ctx.$koca.addUnit(_ctx.height)
      }
    ])
  }, {
    default: withCtx(() => [
      _ctx.line ? (openBlock(), createBlock(_component_kui_line, {
        key: 0,
        length: "140rpx",
        color: _ctx.lineColor,
        hairline: false,
        dashed: _ctx.dashed
      }, null, 8, ["color", "dashed"])) : createCommentVNode("", true),
      createVNode(_component_v_uni_view, {
        class: normalizeClass([_ctx.status == "loadmore" || _ctx.status == "nomore" ? "u-more" : "", "u-loadmore__content"])
      }, {
        default: withCtx(() => [
          _ctx.status === "loading" && _ctx.icon ? (openBlock(), createBlock(_component_v_uni_view, {
            key: 0,
            class: "u-loadmore__content__icon-wrap"
          }, {
            default: withCtx(() => [
              createVNode(_component_kui_loading_icon, {
                color: _ctx.iconColor,
                size: _ctx.iconSize,
                mode: _ctx.loadingIcon
              }, null, 8, ["color", "size", "mode"])
            ]),
            _: 1
          })) : createCommentVNode("", true),
          createVNode(_component_v_uni_text, {
            class: normalizeClass(["u-line-1", [
              _ctx.status == "nomore" && _ctx.isDot == true ? "u-loadmore__content__dot-text" : "u-loadmore__content__text"
            ]]),
            style: normalizeStyle([$options.loadTextStyle]),
            onClick: $options.loadMore
          }, {
            default: withCtx(() => [
              createTextVNode(toDisplayString($options.showText), 1)
            ]),
            _: 1
          }, 8, ["style", "class", "onClick"])
        ]),
        _: 1
      }, 8, ["class"]),
      _ctx.line ? (openBlock(), createBlock(_component_kui_line, {
        key: 1,
        length: "140rpx",
        color: _ctx.lineColor,
        hairline: false,
        dashed: _ctx.dashed
      }, null, 8, ["color", "dashed"])) : createCommentVNode("", true)
    ]),
    _: 1
  }, 8, ["style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-163df215"]]);
export {
  index as default
};
