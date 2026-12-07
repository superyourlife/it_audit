import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, k as renderSlot, z as normalizeClass, h as withModifiers, n as normalizeStyle, f as createTextVNode, t as toDisplayString, i as index$h, q as index$j } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // checkbox的名称
  name: {
    type: [String, Number, Boolean],
    default: _props.checkbox.name
  },
  // 形状，square为方形，circle为圆型
  shape: {
    type: String,
    default: _props.checkbox.shape
  },
  // 整体的大小
  size: {
    type: [String, Number],
    default: _props.checkbox.size
  },
  // 是否默认选中
  checked: {
    type: Boolean,
    default: _props.checkbox.checked
  },
  // 是否禁用
  disabled: {
    type: [String, Boolean],
    default: _props.checkbox.disabled
  },
  // 选中状态下的颜色，如设置此值，将会覆盖parent的activeColor值
  activeColor: {
    type: String,
    default: _props.checkbox.activeColor
  },
  // 未选中的颜色
  inactiveColor: {
    type: String,
    default: _props.checkbox.inactiveColor
  },
  // 图标的大小，单位px
  iconSize: {
    type: [String, Number],
    default: _props.checkbox.iconSize
  },
  // 图标颜色
  iconColor: {
    type: String,
    default: _props.checkbox.iconColor
  },
  // label提示文字，因为nvue下，直接slot进来的文字，由于特殊的结构，无法修改样式
  label: {
    type: [String, Number],
    default: _props.checkbox.label
  },
  // label的字体大小，px单位
  labelSize: {
    type: [String, Number],
    default: _props.checkbox.labelSize
  },
  // label的颜色
  labelColor: {
    type: String,
    default: _props.checkbox.labelColor
  },
  // 是否禁止点击提示语选中复选框
  labelDisabled: {
    type: [String, Boolean],
    default: _props.checkbox.labelDisabled
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-checkbox",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      isChecked: false,
      // 父组件的默认值，因为头条小程序不支持在computed中使用this.parent.shape的形式
      // 故只能使用如此方法
      parentData: {
        iconSize: 24,
        labelDisabled: null,
        disabled: null,
        shape: "square",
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
      const iconColor = this.iconColor ? this.iconColor : this.parentData.iconColor ? this.parentData.iconColor : "#ffffff";
      if (this.elDisabled) {
        return this.isChecked ? this.elInactiveColor : "transparent";
      } else {
        return this.isChecked ? iconColor : "transparent";
      }
    },
    iconClasses() {
      let classes = [];
      classes.push("u-checkbox__icon-wrap--" + this.elShape);
      if (this.elDisabled) {
        classes.push("u-checkbox__icon-wrap--disabled");
      }
      if (this.isChecked && this.elDisabled) {
        classes.push("u-checkbox__icon-wrap--disabled--checked");
      }
      return classes;
    },
    iconWrapStyle() {
      const style = {};
      style.backgroundColor = this.isChecked && !this.elDisabled ? this.elActiveColor : "#ffffff";
      style.borderColor = this.isChecked && !this.elDisabled ? this.elActiveColor : this.elInactiveColor;
      style.width = uni.$koca.addUnit(this.elSize);
      style.height = uni.$koca.addUnit(this.elSize);
      if (this.parentData.iconPlacement === "right") {
        style.marginRight = 0;
      }
      return style;
    },
    checkboxStyle() {
      const style = {};
      if (this.parentData.borderBottom && this.parentData.placement === "row") {
        uni.$koca.error(
          "检测到您将borderBottom设置为true，需要同时将u-checkbox-group的placement设置为column才有效"
        );
      }
      if (this.parentData.borderBottom && this.parentData.placement === "column") {
        style.paddingBottom = "8px";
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
        uni.$koca.error("u-checkbox必须搭配u-checkbox-group组件使用");
      }
      if (this.checked) {
        this.isChecked = true;
      } else if (uni.$koca.test.array(this.parentData.modelValue)) {
        this.isChecked = this.parentData.modelValue.some((item) => {
          return item === this.name;
        });
      }
    },
    updateParentData() {
      this.getParentData("u-checkbox-group");
    },
    // 横向两端排列时，点击组件即可触发选中事件
    wrapperClickHandler(e) {
      this.parentData.iconPlacement === "right" && this.iconClickHandler(e);
    },
    // 点击图标
    iconClickHandler(e) {
      this.preventEvent(e);
      if (!this.elDisabled) {
        this.setRadioCheckedStatus();
      }
    },
    // 点击label
    labelClickHandler(e) {
      this.preventEvent(e);
      if (!this.elLabelDisabled && !this.elDisabled) {
        this.setRadioCheckedStatus();
      }
    },
    emitEvent() {
      this.$emit("change", this.isChecked);
      this.$nextTick(() => {
        uni.$koca.formValidate(this, "change");
      });
    },
    // 改变组件选中状态
    // 这里的改变的依据是，更改本组件的checked值为true，同时通过父组件遍历所有u-checkbox实例
    // 将本组件外的其他u-checkbox的checked都设置为false(都被取消选中状态)，因而只剩下一个为选中状态
    setRadioCheckedStatus() {
      this.isChecked = !this.isChecked;
      this.emitEvent();
      typeof this.parent.unCheckedOther === "function" && this.parent.unCheckedOther(this);
    }
  },
  watch: {
    checked() {
      this.isChecked = this.checked;
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_view = index$h;
  const _component_v_uni_text = index$j;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: normalizeClass(["u-checkbox", [
      `u-checkbox-label--${$data.parentData.iconPlacement}`,
      $data.parentData.borderBottom && $data.parentData.placement === "column" && "u-border-bottom"
    ]]),
    style: normalizeStyle([$options.checkboxStyle]),
    onClick: withModifiers($options.wrapperClickHandler, ["stop"])
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: normalizeClass(["u-checkbox__icon-wrap", $options.iconClasses]),
        onClick: withModifiers($options.iconClickHandler, ["stop"]),
        style: normalizeStyle([$options.iconWrapStyle])
      }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "icon", {}, () => [
            createVNode(_component_kui_icon, {
              class: "u-checkbox__icon-wrap__icon",
              name: "checkbox-mark",
              size: $options.elIconSize,
              color: $options.elIconColor
            }, null, 8, ["size", "color"])
          ], true)
        ]),
        _: 3
      }, 8, ["onClick", "class", "style"]),
      createVNode(_component_v_uni_text, {
        onClick: withModifiers($options.labelClickHandler, ["stop"]),
        style: normalizeStyle({
          color: $options.elDisabled ? $options.elInactiveColor : $options.elLabelColor,
          fontSize: $options.elLabelSize,
          lineHeight: _ctx.$koca.addLength($options.elLabelSize, 16)
        })
      }, {
        default: withCtx(() => [
          createTextVNode(toDisplayString(_ctx.label), 1)
        ]),
        _: 1
      }, 8, ["onClick", "style"])
    ]),
    _: 3
  }, 8, ["style", "onClick", "class"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-8ae8a180"]]);
export {
  index as default
};
