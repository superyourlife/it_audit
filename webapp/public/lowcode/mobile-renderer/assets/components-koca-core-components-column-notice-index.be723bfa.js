import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, e as createVNode, j as createCommentVNode, l as createElementBlock, p as renderList, n as normalizeStyle, f as createTextVNode, t as toDisplayString, F as Fragment, i as index$h, q as index$j, al as SwiperItem, am as Swiper } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import "./swiper-item.83fd0f5a.js";
import "./swiper.c12304a9.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 显示的内容，字符串
  text: {
    type: [Array],
    default: _props.columnNotice.text
  },
  // 是否显示左侧的音量图标
  icon: {
    type: String,
    default: _props.columnNotice.icon
  },
  // 通告模式，link-显示右箭头，closable-显示右侧关闭图标
  mode: {
    type: String,
    default: _props.columnNotice.mode
  },
  // 文字颜色，各图标也会使用文字颜色
  color: {
    type: String,
    default: _props.columnNotice.color
  },
  // 背景颜色
  bgColor: {
    type: String,
    default: _props.columnNotice.bgColor
  },
  // 字体大小，单位px
  fontSize: {
    type: [String, Number],
    default: _props.columnNotice.fontSize
  },
  // 水平滚动时的滚动速度，即每秒滚动多少px(px)，这有利于控制文字无论多少时，都能有一个恒定的速度
  speed: {
    type: [String, Number],
    default: _props.columnNotice.speed
  },
  // direction = row时，是否使用步进形式滚动
  step: {
    type: Boolean,
    default: _props.columnNotice.step
  },
  // 滚动一个周期的时间长，单位ms
  duration: {
    type: [String, Number],
    default: _props.columnNotice.duration
  },
  // 是否禁止用手滑动切换
  // 目前HX2.6.11，只支持App 2.5.5+、H5 2.5.5+、支付宝小程序、字节跳动小程序
  disableTouch: {
    type: Boolean,
    default: _props.columnNotice.disableTouch
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  mixins: [mpMixin, mixin],
  props,
  watch: {
    text: {
      immediate: true,
      handler(newValue, oldValue) {
        if (!uni.$koca.test.array(newValue)) {
          uni.$koca.error(
            "noticebar组件direction为column时，要求text参数为数组形式"
          );
        }
      }
    }
  },
  computed: {
    // 文字内容的样式
    textStyle() {
      let style = {};
      style.color = this.color;
      style.fontSize = uni.$koca.addUnit(this.fontSize);
      return style;
    },
    // 垂直或者水平滚动
    vertical() {
      if (this.mode == "horizontal")
        return false;
      else
        return true;
    }
  },
  data() {
    return {
      index: 0
    };
  },
  methods: {
    noticeChange(e) {
      this.index = e.detail.current;
    },
    // 点击通告栏
    clickHandler() {
      this.$emit("clicked", this.index);
    },
    // 点击关闭按钮
    close() {
      this.$emit("close");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_view = index$h;
  const _component_v_uni_text = index$j;
  const _component_v_uni_swiper_item = SwiperItem;
  const _component_v_uni_swiper = Swiper;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-notice",
    onClick: $options.clickHandler
  }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "icon", {}, () => [
        _ctx.icon ? (openBlock(), createBlock(_component_v_uni_view, {
          key: 0,
          class: "u-notice__left-icon"
        }, {
          default: withCtx(() => [
            createVNode(_component_kui_icon, {
              name: _ctx.icon,
              color: _ctx.color,
              size: "38"
            }, null, 8, ["name", "color"])
          ]),
          _: 1
        })) : createCommentVNode("", true)
      ], true),
      createVNode(_component_v_uni_swiper, {
        "disable-touch": _ctx.disableTouch,
        vertical: _ctx.step ? false : true,
        circular: "",
        interval: _ctx.duration,
        autoplay: true,
        class: "u-notice__swiper",
        onChange: $options.noticeChange
      }, {
        default: withCtx(() => [
          (openBlock(true), createElementBlock(Fragment, null, renderList(_ctx.text, (item, index2) => {
            return openBlock(), createBlock(_component_v_uni_swiper_item, {
              key: index2,
              class: "u-notice__swiper__item"
            }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_text, {
                  class: "u-notice__swiper__item__text u-line-1",
                  style: normalizeStyle([$options.textStyle])
                }, {
                  default: withCtx(() => [
                    createTextVNode(toDisplayString(item), 1)
                  ]),
                  _: 2
                }, 1032, ["style"])
              ]),
              _: 2
            }, 1024);
          }), 128))
        ]),
        _: 1
      }, 8, ["disable-touch", "vertical", "interval", "onChange"]),
      ["link", "closable"].includes(_ctx.mode) ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 0,
        class: "u-notice__right-icon"
      }, {
        default: withCtx(() => [
          _ctx.mode === "link" ? (openBlock(), createBlock(_component_kui_icon, {
            key: 0,
            name: "arrow-right",
            size: 34,
            color: _ctx.color
          }, null, 8, ["color"])) : createCommentVNode("", true),
          _ctx.mode === "closable" ? (openBlock(), createBlock(_component_kui_icon, {
            key: 1,
            name: "close",
            size: 32,
            color: _ctx.color,
            onClick: $options.close
          }, null, 8, ["color", "onClick"])) : createCommentVNode("", true)
        ]),
        _: 1
      })) : createCommentVNode("", true)
    ]),
    _: 3
  }, 8, ["onClick"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-4aae7e3a"]]);
export {
  index as default
};
