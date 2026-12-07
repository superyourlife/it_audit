import "./text.99ce2b32.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, l as createElementBlock, p as renderList, e as createVNode, f as createTextVNode, t as toDisplayString, n as normalizeStyle, F as Fragment, h as withModifiers, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 键盘的类型，number-数字键盘，card-身份证键盘
  mode: {
    type: String,
    default: _props.numberKeyboard.value
  },
  // 是否显示键盘的"."符号
  dotDisabled: {
    type: Boolean,
    default: _props.numberKeyboard.dotDisabled
  },
  // 是否打乱键盘按键的顺序
  random: {
    type: Boolean,
    default: _props.numberKeyboard.random
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      backspace: "backspace",
      // 退格键内容
      dot: ".",
      // 点
      timer: null,
      // 长按多次删除的事件监听
      cardX: "X"
      // 身份证的X符号
    };
  },
  computed: {
    // 键盘需要显示的内容
    numList() {
      if (this.dotDisabled && this.mode == "number") {
        if (!this.random) {
          return [1, 2, 3, 4, 5, 6, 7, 8, 9, 0];
        } else {
          return uni.$koca.randomArray([1, 2, 3, 4, 5, 6, 7, 8, 9, 0]);
        }
      } else if (!this.dotDisabled && this.mode == "number") {
        if (!this.random) {
          return [1, 2, 3, 4, 5, 6, 7, 8, 9, this.dot, 0];
        } else {
          return uni.$koca.randomArray([1, 2, 3, 4, 5, 6, 7, 8, 9, this.dot, 0]);
        }
      } else if (this.mode == "card") {
        if (!this.random) {
          return [1, 2, 3, 4, 5, 6, 7, 8, 9, this.cardX, 0];
        } else {
          return uni.$koca.randomArray([
            1,
            2,
            3,
            4,
            5,
            6,
            7,
            8,
            9,
            this.cardX,
            0
          ]);
        }
      }
    },
    // 按键的样式，在非乱序&&数字键盘&&不显示点按钮时，index为9时，按键占位两个空间
    itemStyle() {
      return (index2) => {
        let style = {};
        if (this.mode == "number" && this.dotDisabled && index2 == 9)
          style.width = "464rpx";
        return style;
      };
    },
    // 是否让按键显示灰色，只在非乱序&&数字键盘&&且允许点按键的时候
    btnBgGray() {
      return (index2) => {
        if (!this.random && index2 == 9 && (this.mode != "number" || this.mode == "number" && !this.dotDisabled))
          return true;
        else
          return false;
      };
    }
  },
  created() {
  },
  methods: {
    // 点击退格键
    backspaceClick() {
      this.$emit("backspace");
      clearInterval(this.timer);
      this.timer = null;
      this.timer = setInterval(() => {
        this.$emit("backspace");
      }, 250);
    },
    clearTimer() {
      clearInterval(this.timer);
      this.timer = null;
    },
    // 获取键盘显示的内容
    keyboardClick(val) {
      if (!this.dotDisabled && val != this.dot && val != this.cardX)
        val = Number(val);
      this.$emit("change", val);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  const _component_kui_icon = resolveComponent("kui-icon");
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-keyboard",
    onTouchmove: withModifiers(_ctx.noop, ["stop", "prevent"])
  }, {
    default: withCtx(() => [
      (openBlock(true), createElementBlock(Fragment, null, renderList($options.numList, (item, index2) => {
        return openBlock(), createBlock(_component_v_uni_view, {
          class: "u-keyboard__button-wrapper",
          key: index2
        }, {
          default: withCtx(() => [
            createVNode(_component_v_uni_view, {
              class: "u-keyboard__button-wrapper__button",
              style: normalizeStyle([$options.itemStyle(index2)]),
              onClick: ($event) => $options.keyboardClick(item),
              "hover-class": "u-hover-class",
              "hover-stay-time": 200
            }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_text, { class: "u-keyboard__button-wrapper__button__text" }, {
                  default: withCtx(() => [
                    createTextVNode(toDisplayString(item), 1)
                  ]),
                  _: 2
                }, 1024)
              ]),
              _: 2
            }, 1032, ["style", "onClick"])
          ]),
          _: 2
        }, 1024);
      }), 128)),
      createVNode(_component_v_uni_view, { class: "u-keyboard__button-wrapper" }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, {
            class: "u-keyboard__button-wrapper__button u-keyboard__button-wrapper__button--gray",
            "hover-class": "u-hover-class",
            "hover-stay-time": 200,
            onTouchstart: withModifiers($options.backspaceClick, ["stop"]),
            onTouchend: $options.clearTimer
          }, {
            default: withCtx(() => [
              createVNode(_component_kui_icon, {
                name: "backspace",
                color: "#303133",
                size: "56"
              })
            ]),
            _: 1
          }, 8, ["onTouchstart", "onTouchend"])
        ]),
        _: 1
      })
    ]),
    _: 1
  }, 8, ["onTouchmove"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-10cdb72f"]]);
export {
  index as default
};
