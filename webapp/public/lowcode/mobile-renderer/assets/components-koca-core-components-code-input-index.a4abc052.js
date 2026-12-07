import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, l as createElementBlock, p as renderList, n as normalizeStyle, f as createTextVNode, t as toDisplayString, j as createCommentVNode, F as Fragment, e as createVNode, i as index$h, q as index$j, ag as Input } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import "./input.18765527.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 键盘弹起时，是否自动上推页面
  adjustPosition: {
    type: Boolean,
    default: _props.codeInput.adjustPosition
  },
  // 最大输入长度
  maxlength: {
    type: [String, Number],
    default: _props.codeInput.maxlength
  },
  // 是否用圆点填充
  dot: {
    type: Boolean,
    default: _props.codeInput.dot
  },
  // 显示模式，box-盒子模式，line-底部横线模式
  mode: {
    type: String,
    default: _props.codeInput.mode
  },
  // 是否细边框
  hairline: {
    type: Boolean,
    default: _props.codeInput.hairline
  },
  // 字符间的距离
  space: {
    type: [String, Number],
    default: _props.codeInput.space
  },
  // 预置值
  value: {
    type: [String, Number],
    default: _props.codeInput.value
  },
  // 是否自动获取焦点
  focus: {
    type: Boolean,
    default: _props.codeInput.focus
  },
  // 字体是否加粗
  bold: {
    type: Boolean,
    default: _props.codeInput.bold
  },
  // 字体颜色
  color: {
    type: String,
    default: _props.codeInput.color
  },
  // 字体大小
  fontSize: {
    type: [String, Number],
    default: _props.codeInput.fontSize
  },
  // 输入框的大小，宽等于高
  size: {
    type: [String, Number],
    default: _props.codeInput.size
  },
  // 是否隐藏原生键盘，如果想用自定义键盘的话，需设置此参数为true
  disabledKeyboard: {
    type: Boolean,
    default: _props.codeInput.disabledKeyboard
  },
  // 边框和线条颜色
  borderColor: {
    type: String,
    default: _props.codeInput.borderColor
  },
  // 是否禁止输入"."符号
  disabledDot: {
    type: Boolean,
    default: _props.codeInput.disabledDot
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-code-input",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      inputValue: "",
      isFocus: this.focus
    };
  },
  watch: {
    value: {
      immediate: true,
      handler(val) {
        this.inputValue = String(val).substring(0, this.maxlength);
      }
    }
  },
  computed: {
    // 根据长度，循环输入框的个数，因为头条小程序数值不能用于v-for
    codeLength() {
      return new Array(Number(this.maxlength));
    },
    // 循环item的样式
    itemStyle() {
      return (index2) => {
        const addUnit = uni.$koca.addUnit;
        const style = {
          width: addUnit(this.size),
          height: addUnit(this.size)
        };
        if (this.mode === "box") {
          style.border = `${this.hairline ? 0.5 : 1}px solid ${this.borderColor}`;
          if (uni.$koca.getPx(this.space) === 0) {
            if (index2 === 0) {
              style.borderTopLeftRadius = "3px";
              style.borderBottomLeftRadius = "3px";
            }
            if (index2 === this.codeLength.length - 1) {
              style.borderTopRightRadius = "3px";
              style.borderBottomRightRadius = "3px";
            }
            if (index2 !== this.codeLength.length - 1) {
              style.borderRight = "none";
            }
          }
        }
        if (index2 !== this.codeLength.length - 1) {
          style.marginRight = addUnit(this.space);
        } else {
          style.marginRight = 0;
        }
        return style;
      };
    },
    // 将输入的值，转为数组，给item历遍时，根据当前的索引显示数组的元素
    codeArray() {
      return String(this.inputValue).split("");
    },
    // 下划线模式下，横线的样式
    lineStyle() {
      const style = {};
      style.height = this.hairline ? "2px" : "4px";
      style.width = uni.$koca.addUnit(this.size);
      style.backgroundColor = this.borderColor;
      return style;
    }
  },
  methods: {
    // 监听输入框的值发生变化
    inputHandler(e) {
      const value = e.detail.value;
      this.inputValue = value;
      if (this.disabledDot) {
        this.$nextTick(() => {
          this.inputValue = value.replace(".", "");
        });
      }
      this.$emit("change", value);
      this.$emit("update:modelValue", value);
      if (String(value).length >= Number(this.maxlength)) {
        this.$emit("finish", value);
      }
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  const _component_v_uni_text = index$j;
  const _component_v_uni_input = Input;
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-code-input" }, {
    default: withCtx(() => [
      (openBlock(true), createElementBlock(Fragment, null, renderList($options.codeLength, (item, index2) => {
        return openBlock(), createBlock(_component_v_uni_view, {
          class: "u-code-input__item",
          style: normalizeStyle([$options.itemStyle(index2)]),
          key: index2
        }, {
          default: withCtx(() => [
            _ctx.dot && $options.codeArray.length > index2 ? (openBlock(), createBlock(_component_v_uni_view, {
              key: 0,
              class: "u-code-input__item__dot"
            })) : (openBlock(), createBlock(_component_v_uni_text, {
              key: 1,
              style: normalizeStyle({
                fontSize: _ctx.$koca.addUnit(_ctx.fontSize),
                fontWeight: _ctx.bold ? "bold" : "normal",
                color: _ctx.color
              })
            }, {
              default: withCtx(() => [
                createTextVNode(toDisplayString($options.codeArray[index2]), 1)
              ]),
              _: 2
            }, 1032, ["style"])),
            _ctx.mode === "line" ? (openBlock(), createBlock(_component_v_uni_view, {
              key: 2,
              class: "u-code-input__item__line",
              style: normalizeStyle([$options.lineStyle])
            }, null, 8, ["style"])) : createCommentVNode("", true),
            $data.isFocus && $options.codeArray.length === index2 ? (openBlock(), createBlock(_component_v_uni_view, {
              key: 3,
              style: normalizeStyle({ backgroundColor: _ctx.color }),
              class: "u-code-input__item__cursor"
            }, null, 8, ["style"])) : createCommentVNode("", true)
          ]),
          _: 2
        }, 1032, ["style"]);
      }), 128)),
      createVNode(_component_v_uni_input, {
        disabled: _ctx.disabledKeyboard,
        type: "number",
        focus: _ctx.focus,
        value: $data.inputValue,
        maxlength: _ctx.maxlength,
        adjustPosition: _ctx.adjustPosition,
        class: "u-code-input__input",
        onInput: $options.inputHandler,
        style: normalizeStyle({
          height: _ctx.$koca.addUnit(_ctx.size)
        }),
        onFocus: _cache[0] || (_cache[0] = ($event) => $data.isFocus = true),
        onBlur: _cache[1] || (_cache[1] = ($event) => $data.isFocus = false)
      }, null, 8, ["disabled", "focus", "value", "maxlength", "adjustPosition", "onInput", "style"])
    ]),
    _: 1
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-7e7b8ad9"]]);
export {
  index as default
};
