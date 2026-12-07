import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, k as renderSlot, z as normalizeClass, h as withModifiers, n as normalizeStyle, f as createTextVNode, t as toDisplayString, i as index$h, q as index$j } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // radio的名称
  name: {
    type: [String, Number, Boolean],
    default: _props.radio.name
  },
  // 形状，square为方形，circle为圆型
  shape: {
    type: String,
    default: _props.radio.shape
  },
  // 是否禁用
  disabled: {
    type: [String, Boolean],
    default: _props.radio.disabled
  },
  // 是否禁止点击提示语选中单选框
  labelDisabled: {
    type: [String, Boolean],
    default: _props.radio.labelDisabled
  },
  // 选中状态下的颜色，如设置此值，将会覆盖parent的activeColor值
  activeColor: {
    type: String,
    default: _props.radio.activeColor
  },
  // 未选中的颜色
  inactiveColor: {
    type: String,
    default: _props.radio.inactiveColor
  },
  // 图标的大小，单位px
  iconSize: {
    type: [String, Number],
    default: _props.radio.iconSize
  },
  // label的字体大小，px单位
  labelSize: {
    type: [String, Number],
    default: _props.radio.labelSize
  },
  // label提示文字，因为nvue下，直接slot进来的文字，由于特殊的结构，无法修改样式
  label: {
    type: [String, Number],
    default: _props.radio.label
  },
  // 整体的大小
  size: {
    type: [String, Number],
    default: _props.radio.size
  },
  // 图标颜色
  color: {
    type: String,
    default: _props.radio.color
  },
  // label的颜色
  labelColor: {
    type: String,
    default: _props.radio.labelColor
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-radio",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      checked: false,
      // 当你看到这段代码的时候，
      // 父组件的默认值，因为头条小程序不支持在computed中使用this.parent.shape的形式
      // 故只能使用如此方法
      parentData: {
        iconSize: 24,
        labelDisabled: null,
        disabled: null,
        shape: null,
        activeColor: null,
        inactiveColor: null,
        size: 36,
        modelValue: null,
        iconColor: null,
        placement: "row",
        borderBottom: false,
        iconPlacement: "left"
      }
    };
  },
  computed: {
    // 是否禁用，如果父组件u-raios-group禁用的话，将会忽略子组件的配置
    elDisabled() {
      return this.disabled !== "" ? this.disabled : this.parentData.disabled !== null ? this.parentData.disabled : false;
    },
    // 是否禁用label点击
    elLabelDisabled() {
      return this.labelDisabled !== "" ? this.labelDisabled : this.parentData.labelDisabled !== null ? this.parentData.labelDisabled : false;
    },
    // 组件尺寸，对应size的值，默认值为21px
    elSize() {
      return this.size ? this.size : this.parentData.size ? this.parentData.size : 21;
    },
    // 组件的勾选图标的尺寸，默认12px
    elIconSize() {
      return this.iconSize ? this.iconSize : this.parentData.iconSize ? this.parentData.iconSize : 12;
    },
    // 组件选中激活时的颜色
    elActiveColor() {
      return this.activeColor ? this.activeColor : this.parentData.activeColor ? this.parentData.activeColor : "#2979ff";
    },
    // 组件选未中激活时的颜色
    elInactiveColor() {
      return this.inactiveColor ? this.inactiveColor : this.parentData.inactiveColor ? this.parentData.inactiveColor : "#c8c9cc";
    },
    // label的颜色
    elLabelColor() {
      return this.labelColor ? this.labelColor : this.parentData.labelColor ? this.parentData.labelColor : "#606266";
    },
    // 组件的形状
    elShape() {
      return this.shape ? this.shape : this.parentData.shape ? this.parentData.shape : "circle";
    },
    // label大小
    elLabelSize() {
      return uni.$koca.addUnit(
        this.labelSize ? this.labelSize : this.parentData.labelSize ? this.parentData.labelSize : "30"
      );
    },
    elIconColor() {
      const iconColor = this.parentData.iconColor ? this.parentData.iconColor : "#ffffff";
      if (this.elDisabled) {
        return this.checked ? this.elInactiveColor : "transparent";
      } else {
        return this.checked ? iconColor : "transparent";
      }
    },
    iconClasses() {
      let classes = [];
      classes.push("u-radio__icon-wrap--" + this.elShape);
      if (this.elDisabled) {
        classes.push("u-radio__icon-wrap--disabled");
      }
      if (this.checked && this.elDisabled) {
        classes.push("u-radio__icon-wrap--disabled--checked");
      }
      return classes;
    },
    iconWrapStyle() {
      const style = {};
      style.backgroundColor = this.checked && !this.elDisabled ? this.elActiveColor : "#ffffff";
      style.borderColor = this.checked && !this.elDisabled ? this.elActiveColor : this.elInactiveColor;
      style.width = uni.$koca.addUnit(this.elSize);
      style.height = uni.$koca.addUnit(this.elSize);
      if (this.parentData.iconPlacement === "right") {
        style.marginRight = 0;
      }
      return style;
    },
    radioStyle() {
      const style = {};
      if (this.parentData.borderBottom && this.parentData.placement === "row") {
        uni.$koca.error(
          "检测到您将borderBottom设置为true，需要同时将u-radio-group的placement设置为column才有效"
        );
      }
      if (this.parentData.borderBottom && this.parentData.placement === "column") {
        style.paddingBottom = uni.$koca.os() === "ios" ? "12px" : "8px";
      }
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    }
  },
  mounted() {
    this.init();
  },
  methods: {
    init() {
      this.updateParentData();
      if (!this.parent) {
        uni.$koca.error("u-radio必须搭配u-radio-group组件使用");
      }
      this.checked = this.name === this.parentData.modelValue;
    },
    updateParentData() {
      this.getParentData("u-radio-group");
    },
    // 点击图标
    iconClickHandler(e) {
      this.preventEvent(e);
      if (!this.elDisabled) {
        this.setRadioCheckedStatus();
      }
    },
    // 横向两端排列时，点击组件即可触发选中事件
    wrapperClickHandler(e) {
      this.parentData.iconPlacement === "right" && this.iconClickHandler(e);
    },
    // 点击label
    labelClickHandler(e) {
      this.preventEvent(e);
      if (!this.elLabelDisabled && !this.elDisabled) {
        this.setRadioCheckedStatus();
      }
    },
    emitEvent() {
      if (!this.checked) {
        this.$emit("change", this.name);
        this.$nextTick(() => {
          uni.$koca.formValidate(this, "change");
        });
      }
    },
    // 改变组件选中状态
    // 这里的改变的依据是，更改本组件的checked值为true，同时通过父组件遍历所有u-radio实例
    // 将本组件外的其他u-radio的checked都设置为false(都被取消选中状态)，因而只剩下一个为选中状态
    setRadioCheckedStatus() {
      this.emitEvent();
      this.checked = true;
      typeof this.parent.unCheckedOther === "function" && this.parent.unCheckedOther(this);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_view = index$h;
  const _component_v_uni_text = index$j;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: normalizeClass(["u-radio", [
      `u-radio-label--${$data.parentData.iconPlacement}`,
      $data.parentData.borderBottom && $data.parentData.placement === "column" && "u-border-bottom"
    ]]),
    onClick: withModifiers($options.wrapperClickHandler, ["stop"]),
    style: normalizeStyle([$options.radioStyle])
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: normalizeClass(["u-radio__icon-wrap", $options.iconClasses]),
        onClick: withModifiers($options.iconClickHandler, ["stop"]),
        style: normalizeStyle([$options.iconWrapStyle])
      }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "icon", {}, () => [
            createVNode(_component_kui_icon, {
              class: "u-radio__icon-wrap__icon",
              name: "checkbox-mark",
              size: $options.elIconSize,
              color: $options.elIconColor
            }, null, 8, ["size", "color"])
          ], true)
        ]),
        _: 3
      }, 8, ["onClick", "class", "style"]),
      createVNode(_component_v_uni_text, {
        class: "u-radio__text",
        onClick: withModifiers($options.labelClickHandler, ["stop"]),
        style: normalizeStyle({
          color: $options.elDisabled ? $options.elInactiveColor : $options.elLabelColor,
          fontSize: $options.elLabelSize,
          lineHeight: $options.elLabelSize
        })
      }, {
        default: withCtx(() => [
          createTextVNode(toDisplayString(_ctx.label), 1)
        ]),
        _: 1
      }, 8, ["onClick", "style"])
    ]),
    _: 3
  }, 8, ["onClick", "style", "class"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-0b81651f"]]);
export {
  index as default
};
