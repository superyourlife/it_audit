import { _ as _props, g as mixin, ay as hideKeyboard, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, k as renderSlot, f as createTextVNode, t as toDisplayString, j as createCommentVNode, n as normalizeStyle, z as normalizeClass, h as withModifiers, q as index$j, i as index$h, ag as Input } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import "./view.d362bcbf.js";
import "./input.18765527.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 搜索框形状，round-圆形，square-方形
  shape: {
    type: String,
    default: _props.search.shape
  },
  // 搜索框背景色，默认值#f2f2f2
  bgColor: {
    type: String,
    default: _props.search.bgColor
  },
  // 占位提示文字
  placeholder: {
    type: String,
    default: _props.search.placeholder
  },
  // 是否启用清除控件
  clearabled: {
    type: Boolean,
    default: _props.search.clearabled
  },
  // 是否自动聚焦
  focus: {
    type: Boolean,
    default: _props.search.focus
  },
  // 是否在搜索框右侧显示取消按钮
  showAction: {
    type: Boolean,
    default: _props.search.showAction
  },
  // 右边控件的样式
  actionStyle: {
    type: Object,
    default: _props.search.actionStyle
  },
  // 取消按钮文字
  actionText: {
    type: String,
    default: _props.search.actionText
  },
  // 输入框内容对齐方式，可选值为 left|center|right
  inputAlign: {
    type: String,
    default: _props.search.inputAlign
  },
  // input输入框的样式，可以定义文字颜色，大小等，对象形式
  inputStyle: {
    type: Object,
    default: _props.search.inputStyle
  },
  // 是否启用输入框
  disabled: {
    type: Boolean,
    default: _props.search.disabled
  },
  // 边框颜色
  borderColor: {
    type: String,
    default: _props.search.borderColor
  },
  // 搜索图标的颜色，默认同输入框字体颜色
  searchIconColor: {
    type: String,
    default: _props.search.searchIconColor
  },
  // 输入框字体颜色
  color: {
    type: String,
    default: _props.search.color
  },
  // placeholder的颜色
  placeholderColor: {
    type: String,
    default: _props.search.placeholderColor
  },
  // 左边输入框的图标，可以为uView图标名称或图片路径
  searchIcon: {
    type: String,
    default: _props.search.searchIcon
  },
  searchIconSize: {
    type: [Number, String],
    default: _props.search.searchIconSize
  },
  // 组件与其他上下左右元素之间的距离，带单位的字符串形式，如"30px"、"30px 20px"等写法
  margin: {
    type: String,
    default: _props.search.margin
  },
  // 开启showAction时，是否在input获取焦点时才显示
  animation: {
    type: Boolean,
    default: _props.search.animation
  },
  // 输入框的初始化内容
  modelValue: {
    type: String,
    default: _props.search.value
  },
  // 输入框最大能输入的长度，-1为不限制长度(来自uniapp文档)
  maxlength: {
    type: [String, Number],
    default: _props.search.maxlength
  },
  // 搜索框高度，单位px
  height: {
    type: [String, Number],
    default: _props.search.height
  },
  // 搜索框左侧文本
  label: {
    type: [String, Number, null],
    default: _props.search.label
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-search",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      keyword: "",
      showClear: false,
      // 是否显示右边的清除图标
      show: false,
      // 标记input当前状态是否处于聚焦中，如果是，才会显示右侧的清除控件
      focused: this.focus
      // 绑定输入框的值
      // inputValue: this.value
    };
  },
  watch: {
    keyword(nVal) {
      this.$emit("update:modelValue", nVal);
      this.$emit("change", nVal);
    },
    modelValue: {
      immediate: true,
      handler(nVal) {
        this.keyword = nVal;
      }
    }
  },
  computed: {
    showActionBtn() {
      return !this.animation && this.showAction;
    }
  },
  methods: {
    // 目前HX2.6.9 v-model双向绑定无效，故监听input事件获取输入框内容的变化
    inputChange(e) {
      this.keyword = e.detail.value;
    },
    // 清空输入
    // 也可以作为用户通过this.$refs形式调用清空输入框内容
    clear() {
      this.keyword = "";
      this.$nextTick(() => {
        this.$emit("clear");
      });
    },
    // 确定搜索
    search(e) {
      this.$emit("search", e.detail.value);
      try {
        hideKeyboard();
      } catch (e2) {
      }
    },
    // 点击右边自定义按钮的事件
    custom() {
      this.$emit("custom", this.keyword);
      try {
        hideKeyboard();
      } catch (e) {
      }
    },
    // 获取焦点
    getFocus() {
      this.focused = true;
      if (this.animation && this.showAction)
        this.show = true;
      this.$emit("focus", this.keyword);
    },
    // 失去焦点
    blur() {
      setTimeout(() => {
        this.focused = false;
      }, 100);
      this.show = false;
      this.$emit("blur", this.keyword);
    },
    // 点击搜索框，只有disabled=true时才发出事件，因为禁止了输入，意味着是想跳转真正的搜索页
    clickHandler() {
      if (this.disabled)
        this.$emit("clicked");
    },
    // 点击左边图标
    clickIcon() {
      this.$emit("clickIcon");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_view = index$h;
  const _component_v_uni_input = Input;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-search",
    onClick: $options.clickHandler,
    style: normalizeStyle([
      {
        margin: _ctx.margin
      },
      _ctx.$koca.addStyle(_ctx.customStyle)
    ])
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: "u-search__content",
        style: normalizeStyle({
          backgroundColor: _ctx.bgColor,
          borderRadius: _ctx.shape == "round" ? "100px" : "4px",
          borderColor: _ctx.borderColor
        })
      }, {
        default: withCtx(() => [
          _ctx.$slots.label || _ctx.label !== null ? renderSlot(_ctx.$slots, "label", { key: 0 }, () => [
            createVNode(_component_v_uni_text, { class: "u-search__content__label" }, {
              default: withCtx(() => [
                createTextVNode(toDisplayString(_ctx.label), 1)
              ]),
              _: 1
            })
          ], true) : createCommentVNode("", true),
          createVNode(_component_v_uni_view, { class: "u-search__content__icon" }, {
            default: withCtx(() => [
              createVNode(_component_kui_icon, {
                onClick: $options.clickIcon,
                size: _ctx.searchIconSize,
                name: _ctx.searchIcon,
                color: _ctx.searchIconColor ? _ctx.searchIconColor : _ctx.color
              }, null, 8, ["onClick", "size", "name", "color"])
            ]),
            _: 1
          }),
          createVNode(_component_v_uni_input, {
            "confirm-type": "search",
            onBlur: $options.blur,
            value: _ctx.modelValue,
            onConfirm: $options.search,
            onInput: $options.inputChange,
            disabled: _ctx.disabled,
            onFocus: $options.getFocus,
            focus: _ctx.focus,
            maxlength: _ctx.maxlength,
            "placeholder-class": "u-search__content__input--placeholder",
            placeholder: _ctx.placeholder,
            "placeholder-style": `color: ${_ctx.placeholderColor}`,
            class: "u-search__content__input",
            type: "text",
            style: normalizeStyle([
              {
                textAlign: _ctx.inputAlign,
                color: _ctx.color,
                backgroundColor: "none",
                height: _ctx.$koca.addUnit(_ctx.height)
              },
              _ctx.inputStyle
            ])
          }, null, 8, ["onBlur", "value", "onConfirm", "onInput", "disabled", "onFocus", "focus", "maxlength", "placeholder", "placeholder-style", "style"]),
          $data.keyword && _ctx.clearabled && $data.focused ? (openBlock(), createBlock(_component_v_uni_view, {
            key: 1,
            class: "u-search__content__icon u-search__content__close",
            onClick: $options.clear
          }, {
            default: withCtx(() => [
              createVNode(_component_kui_icon, {
                name: "close",
                size: _ctx.$koca.addUnit(22),
                color: "#ffffff",
                customStyle: "line-height: 12px"
              }, null, 8, ["size"])
            ]),
            _: 1
          }, 8, ["onClick"])) : createCommentVNode("", true)
        ]),
        _: 3
      }, 8, ["style"]),
      createVNode(_component_v_uni_text, {
        style: normalizeStyle([_ctx.actionStyle]),
        class: normalizeClass(["u-search__action", [($options.showActionBtn || $data.show) && "u-search__action--active"]]),
        onClick: withModifiers($options.custom, ["stop", "prevent"])
      }, {
        default: withCtx(() => [
          createTextVNode(toDisplayString(_ctx.actionText), 1)
        ]),
        _: 1
      }, 8, ["style", "class", "onClick"])
    ]),
    _: 3
  }, 8, ["onClick", "style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-eb3984c4"]]);
export {
  index as default
};
