import "./resize-sensor.e7233ed3.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, e as createVNode, z as normalizeClass, n as normalizeStyle, f as createTextVNode, t as toDisplayString, j as createCommentVNode, aD as index$i, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const textarea = "";
const props = {
  // 输入框的内容
  modelValue: {
    type: [String, Number],
    default: _props.textarea.value
  },
  // 输入框为空时占位符
  placeholder: {
    type: [String, Number],
    default: _props.textarea.placeholder
  },
  // 指定placeholder的样式类，注意页面或组件的style中写了scoped时，需要在类名前写/deep/
  placeholderClass: {
    type: String,
    default: _props.input.placeholderClass
  },
  // 指定placeholder的样式
  placeholderStyle: {
    type: [String, Object],
    default: _props.input.placeholderStyle
  },
  // 输入框高度
  height: {
    type: [String, Number],
    default: _props.textarea.height
  },
  // 设置键盘右下角按钮的文字，仅微信小程序，App-vue和H5有效
  confirmType: {
    type: String,
    default: _props.textarea.confirmType
  },
  // 是否禁用
  disabled: {
    type: Boolean,
    default: _props.textarea.disabled
  },
  // 是否显示统计字数
  count: {
    type: Boolean,
    default: _props.textarea.count
  },
  // 是否自动获取焦点，nvue不支持，H5取决于浏览器的实现
  focus: {
    type: Boolean,
    default: _props.textarea.focus
  },
  // 是否自动增加高度
  autoHeight: {
    type: Boolean,
    default: _props.textarea.autoHeight
  },
  // 如果textarea是在一个position:fixed的区域，需要显示指定属性fixed为true
  fixed: {
    type: Boolean,
    default: _props.textarea.fixed
  },
  // 指定光标与键盘的距离
  cursorSpacing: {
    type: Number,
    default: _props.textarea.cursorSpacing
  },
  // 指定focus时的光标位置
  cursor: {
    type: [String, Number],
    default: _props.textarea.cursor
  },
  // 是否显示键盘上方带有”完成“按钮那一栏，
  showConfirmBar: {
    type: Boolean,
    default: _props.textarea.showConfirmBar
  },
  // 光标起始位置，自动聚焦时有效，需与selection-end搭配使用
  selectionStart: {
    type: Number,
    default: _props.textarea.selectionStart
  },
  // 光标结束位置，自动聚焦时有效，需与selection-start搭配使用
  selectionEnd: {
    type: Number,
    default: _props.textarea.selectionEnd
  },
  // 键盘弹起时，是否自动上推页面
  adjustPosition: {
    type: Boolean,
    default: _props.textarea.adjustPosition
  },
  // 是否去掉 iOS 下的默认内边距，只微信小程序有效
  disableDefaultPadding: {
    type: Boolean,
    default: _props.textarea.disableDefaultPadding
  },
  // focus时，点击页面的时候不收起键盘，只微信小程序有效
  holdKeyboard: {
    type: Boolean,
    default: _props.textarea.holdKeyboard
  },
  // 最大输入长度，设置为 -1 的时候不限制最大长度
  maxlength: {
    type: [String, Number],
    default: _props.textarea.maxlength
  },
  // 边框类型，surround-四周边框，bottom-底部边框
  border: {
    type: String,
    default: _props.textarea.border
  },
  // 用于处理或者过滤输入框内容的方法
  formatter: {
    type: [Function, null],
    default: _props.textarea.formatter
  },
  // 是否忽略组件内对文本合成系统事件的处理
  ignoreCompositionEvent: {
    type: Boolean,
    default: true
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-textarea",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      // 输入框的值
      innerValue: "",
      // 是否处于获得焦点状态
      focused: false,
      // value是否第一次变化，在watch中，由于加入immediate属性，会在第一次触发，此时不应该认为value发生了变化
      firstChange: true,
      // value绑定值的变化是由内部还是外部引起的
      changeFromInner: false,
      // 过滤处理方法
      innerFormatter: (value) => value
    };
  },
  watch: {
    modelValue: {
      immediate: true,
      handler(newVal, oldVal) {
        this.innerValue = newVal;
        if (this.firstChange === false && this.changeFromInner === false) {
          this.valueChange();
        }
        this.firstChange = false;
        this.changeFromInner = false;
      }
    }
  },
  computed: {
    // 组件的类名
    textareaClass() {
      let classes = [], { border, disabled } = this;
      border === "surround" && (classes = classes.concat(["u-border", "u-textarea--radius"]));
      border === "bottom" && (classes = classes.concat(["u-border-bottom", "u-textarea--no-radius"]));
      disabled && classes.push("u-textarea--disabled");
      return classes.join(" ");
    },
    // 组件的样式
    textareaStyle() {
      const style = {};
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    }
  },
  methods: {
    // 在微信小程序中，不支持将函数当做props参数，故只能通过ref形式调用
    setFormatter(e) {
      this.innerFormatter = e;
    },
    onFocus(e) {
      this.$emit("focus", e);
    },
    onBlur(e) {
      this.$emit("blur", e);
      uni.$koca.formValidate(this, "blur");
    },
    onLinechange(e) {
      this.$emit("linechange", e);
    },
    onInput(e) {
      let { value = "" } = e.detail || {};
      const formatter = this.formatter || this.innerFormatter;
      const formatValue = formatter(value);
      this.innerValue = value;
      this.$nextTick(() => {
        this.innerValue = formatValue;
        this.valueChange();
      });
    },
    // 内容发生变化，进行处理
    valueChange() {
      const value = this.innerValue;
      this.$nextTick(() => {
        this.$emit("input", value);
        this.$emit("update:modelValue", value);
        this.changeFromInner = true;
        this.$emit("change", value);
        uni.$koca.formValidate(this, "change");
      });
    },
    onConfirm(e) {
      this.$emit("confirm", e);
    },
    onKeyboardheightchange(e) {
      this.$emit("keyboardheightchange", e);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_textarea = index$i;
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: normalizeClass(["u-textarea", $options.textareaClass]),
    style: normalizeStyle([$options.textareaStyle])
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_textarea, {
        class: normalizeClass(["u-textarea__field", [!_ctx.autoHeight ? "text-height" : ""]]),
        value: $data.innerValue,
        style: normalizeStyle({ "--height": _ctx.$koca.addUnit(_ctx.height) }),
        placeholder: _ctx.placeholder,
        "placeholder-style": _ctx.$koca.addStyle(_ctx.placeholderStyle, "string"),
        "placeholder-class": _ctx.placeholderClass,
        disabled: _ctx.disabled,
        focus: _ctx.focus,
        autoHeight: _ctx.autoHeight,
        fixed: _ctx.fixed,
        cursorSpacing: _ctx.cursorSpacing,
        cursor: _ctx.cursor,
        showConfirmBar: _ctx.showConfirmBar,
        selectionStart: _ctx.selectionStart,
        selectionEnd: _ctx.selectionEnd,
        adjustPosition: _ctx.adjustPosition,
        disableDefaultPadding: _ctx.disableDefaultPadding,
        holdKeyboard: _ctx.holdKeyboard,
        maxlength: _ctx.maxlength,
        confirmType: _ctx.confirmType,
        ignoreCompositionEvent: _ctx.ignoreCompositionEvent,
        onFocus: $options.onFocus,
        onBlur: $options.onBlur,
        onLinechange: $options.onLinechange,
        onInput: $options.onInput,
        onConfirm: $options.onConfirm,
        onKeyboardheightchange: $options.onKeyboardheightchange
      }, null, 8, ["value", "style", "class", "placeholder", "placeholder-style", "placeholder-class", "disabled", "focus", "autoHeight", "fixed", "cursorSpacing", "cursor", "showConfirmBar", "selectionStart", "selectionEnd", "adjustPosition", "disableDefaultPadding", "holdKeyboard", "maxlength", "confirmType", "ignoreCompositionEvent", "onFocus", "onBlur", "onLinechange", "onInput", "onConfirm", "onKeyboardheightchange"]),
      _ctx.count ? (openBlock(), createBlock(_component_v_uni_text, {
        key: 0,
        class: "u-textarea__count",
        style: normalizeStyle({
          "background-color": _ctx.disabled ? "transparent" : "#fff"
        })
      }, {
        default: withCtx(() => [
          createTextVNode(toDisplayString($data.innerValue.length) + "/" + toDisplayString(_ctx.maxlength), 1)
        ]),
        _: 1
      }, 8, ["style"])) : createCommentVNode("", true)
    ]),
    _: 1
  }, 8, ["class", "style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-241263a0"]]);
export {
  index as default
};
