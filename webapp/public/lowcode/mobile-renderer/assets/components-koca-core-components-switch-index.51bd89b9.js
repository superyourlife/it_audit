import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, n as normalizeStyle, z as normalizeClass, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 是否为加载中状态
  loading: {
    type: Boolean,
    default: _props.switch.loading
  },
  // 是否为禁用装填
  disabled: {
    type: Boolean,
    default: _props.switch.disabled
  },
  // 开关尺寸，单位px
  size: {
    type: [String, Number],
    default: _props.switch.size
  },
  // 打开时的背景颜色
  activeColor: {
    type: String,
    default: _props.switch.activeColor
  },
  // 关闭时的背景颜色
  inactiveColor: {
    type: String,
    default: _props.switch.inactiveColor
  },
  // 通过v-model双向绑定的值
  modelValue: {
    type: [Boolean, String, Number],
    default: _props.switch.value
  },
  // switch打开时的值
  activeValue: {
    type: [String, Number, Boolean],
    default: _props.switch.activeValue
  },
  // switch关闭时的值
  inactiveValue: {
    type: [String, Number, Boolean],
    default: _props.switch.inactiveValue
  },
  // 是否开启异步变更，开启后需要手动控制输入值
  asyncChange: {
    type: Boolean,
    default: _props.switch.asyncChange
  },
  // 圆点与外边框的距离
  space: {
    type: [String, Number],
    default: _props.switch.space
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-switch",
  mixins: [mpMixin, mixin],
  props,
  watch: {
    modelValue: {
      immediate: true,
      handler(n) {
        if (n !== this.inactiveValue && n !== this.activeValue) {
          uni.$koca.error(
            "v-model绑定的值必须为inactiveValue、activeValue二者之一"
          );
        }
      }
    }
  },
  data() {
    return {
      bgColor: "#ffffff"
    };
  },
  computed: {
    isActive() {
      return this.modelValue === this.activeValue;
    },
    switchStyle() {
      let style = {};
      style.width = uni.$koca.addUnit(this.size * 2 + 2);
      style.height = uni.$koca.addUnit(Number(this.size) + 2);
      if (this.customInactiveColor) {
        style.borderColor = "rgba(0, 0, 0, 0)";
      }
      style.backgroundColor = this.isActive ? this.activeColor : this.inactiveColor;
      return style;
    },
    nodeStyle() {
      let style = {};
      style.width = uni.$koca.addUnit(this.size - this.space);
      style.height = uni.$koca.addUnit(this.size - this.space);
      const translateX = this.isActive ? uni.$koca.addUnit(this.space) : uni.$koca.addUnit(this.size);
      style.transform = `translateX(-${translateX})`;
      return style;
    },
    bgStyle() {
      let style = {};
      style.width = uni.$koca.addUnit(Number(this.size) * 2 - this.size / 2);
      style.height = uni.$koca.addUnit(this.size);
      style.backgroundColor = this.inactiveColor;
      style.transform = `scale(${this.isActive ? 0 : 1})`;
      return style;
    },
    customInactiveColor() {
      return this.inactiveColor !== "#fff" && this.inactiveColor !== "#ffffff";
    }
  },
  methods: {
    clickHandler() {
      if (!this.disabled && !this.loading) {
        const oldValue = this.isActive ? this.inactiveValue : this.activeValue;
        if (!this.asyncChange) {
          this.$emit("input", oldValue);
          this.$emit("update:modelValue", oldValue);
        }
        this.$nextTick(() => {
          this.$emit("change", oldValue);
        });
      }
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  const _component_kui_loading_icon = resolveComponent("kui-loading-icon");
  return openBlock(), createBlock(_component_v_uni_view, {
    class: normalizeClass(["u-switch", [_ctx.disabled && "u-switch--disabled"]]),
    style: normalizeStyle([$options.switchStyle, _ctx.$koca.addStyle(_ctx.customStyle)]),
    onClick: $options.clickHandler
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: "u-switch__bg",
        style: normalizeStyle([$options.bgStyle])
      }, null, 8, ["style"]),
      createVNode(_component_v_uni_view, {
        class: normalizeClass(["u-switch__node", [_ctx.modelValue && "u-switch__node--on"]]),
        style: normalizeStyle([$options.nodeStyle]),
        ref: "u-switch__node"
      }, {
        default: withCtx(() => [
          createVNode(_component_kui_loading_icon, {
            show: _ctx.loading,
            mode: "circle",
            timingFunction: "linear",
            color: _ctx.modelValue ? _ctx.activeColor : "#AAABAD",
            size: _ctx.size * 0.6
          }, null, 8, ["show", "color", "size"])
        ]),
        _: 1
      }, 8, ["class", "style"])
    ]),
    _: 1
  }, 8, ["class", "style", "onClick"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-5de593da"]]);
export {
  index as default
};
