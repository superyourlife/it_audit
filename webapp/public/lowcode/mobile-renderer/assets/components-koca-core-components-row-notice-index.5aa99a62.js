import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, e as createVNode, j as createCommentVNode, n as normalizeStyle, l as createElementBlock, p as renderList, f as createTextVNode, t as toDisplayString, F as Fragment, i as index$h, q as index$j } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 显示的内容，字符串
  text: {
    type: String,
    default: _props.rowNotice.text
  },
  // 是否显示左侧的音量图标
  icon: {
    type: String,
    default: _props.rowNotice.icon
  },
  // 通告模式，link-显示右箭头，closable-显示右侧关闭图标
  mode: {
    type: String,
    default: _props.rowNotice.mode
  },
  // 文字颜色，各图标也会使用文字颜色
  color: {
    type: String,
    default: _props.rowNotice.color
  },
  // 背景颜色
  bgColor: {
    type: String,
    default: _props.rowNotice.bgColor
  },
  // 字体大小，单位px
  fontSize: {
    type: [String, Number],
    default: _props.rowNotice.fontSize
  },
  // 水平滚动时的滚动速度，即每秒滚动多少px(rpx)，这有利于控制文字无论多少时，都能有一个恒定的速度
  speed: {
    type: [String, Number],
    default: _props.rowNotice.speed
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-row-notice",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      animationDuration: "0",
      // 动画执行时间
      animationPlayState: "paused",
      // 动画的开始和结束执行
      // nvue下，内容发生变化，导致滚动宽度也变化，需要标志为是否需要重新计算宽度
      // 不能在内容变化时直接重新计算，因为nvue的animation模块上一次的滚动不是刚好结束，会有影响
      nvueInit: true,
      show: true
    };
  },
  watch: {
    text: {
      immediate: true,
      handler(newValue, oldValue) {
        this.vue();
        if (!uni.$koca.test.string(newValue)) {
          uni.$koca.error(
            "noticebar组件direction为row时，要求text参数为字符串形式"
          );
        }
      }
    },
    fontSize() {
      this.vue();
    },
    speed() {
      this.vue();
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
    animationStyle() {
      let style = {};
      style.animationDuration = this.animationDuration;
      style.animationPlayState = this.animationPlayState;
      return style;
    },
    // 内部对用户传入的数据进一步分割，放到多个text标签循环，否则如果用户传入的字符串很长（100个字符以上）
    // 放在一个text标签中进行滚动，在低端安卓机上，动画可能会出现抖动现象，需要分割到多个text中可解决此问题
    innerText() {
      let result = [], len = 20;
      const textArr = this.text.split("");
      for (let i = 0; i < textArr.length; i += len) {
        result.push(textArr.slice(i, i + len).join(""));
      }
      return result;
    }
  },
  mounted() {
    this.init();
  },
  methods: {
    init() {
      this.vue();
      if (!uni.$koca.test.string(this.text)) {
        uni.$koca.error(
          "noticebar组件direction为row时，要求text参数为字符串形式"
        );
      }
    },
    // vue版处理
    async vue() {
      let textWidth = 0;
      await uni.$koca.sleep();
      textWidth = (await this.$uGetRect(".u-notice__content__text")).width;
      (await this.$uGetRect(".u-notice__content")).width;
      this.animationDuration = `${textWidth / uni.$koca.getPx(this.speed)}s`;
      this.animationPlayState = "paused";
      setTimeout(() => {
        this.animationPlayState = "running";
      }, 10);
    },
    // nvue版处理
    async nvue() {
    },
    loopAnimation(textWidth, boxWidth) {
    },
    getNvueRect(el) {
    },
    // 点击通告栏
    clickHandler(index2) {
      this.$emit("clicked");
    },
    // 点击右侧按钮，需要判断点击的是关闭图标还是箭头图标
    close() {
      this.$emit("close");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_view = index$h;
  const _component_v_uni_text = index$j;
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
      createVNode(_component_v_uni_view, {
        class: "u-notice__content",
        ref: "u-notice__content"
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, {
            ref: "u-notice__content__text",
            class: "u-notice__content__text",
            style: normalizeStyle([$options.animationStyle])
          }, {
            default: withCtx(() => [
              (openBlock(true), createElementBlock(Fragment, null, renderList($options.innerText, (item, index2) => {
                return openBlock(), createBlock(_component_v_uni_text, {
                  key: index2,
                  style: normalizeStyle([$options.textStyle])
                }, {
                  default: withCtx(() => [
                    createTextVNode(toDisplayString(item), 1)
                  ]),
                  _: 2
                }, 1032, ["style"]);
              }), 128))
            ]),
            _: 1
          }, 8, ["style"])
        ]),
        _: 1
      }, 512),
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
            onClick: $options.close,
            name: "close",
            size: 32,
            color: _ctx.color
          }, null, 8, ["onClick", "color"])) : createCommentVNode("", true)
        ]),
        _: 1
      })) : createCommentVNode("", true)
    ]),
    _: 3
  }, 8, ["onClick"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-890b11f6"]]);
export {
  index as default
};
