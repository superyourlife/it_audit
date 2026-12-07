import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, e as createVNode, n as normalizeStyle, aB as index$l, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const slider = "";
const props = {
  // 最小可选值
  min: {
    type: [Number, String],
    default: _props.slider.min
  },
  // 最大可选值
  max: {
    type: [Number, String],
    default: _props.slider.max
  },
  // 步长，取值必须大于 0，并且可被(max - min)整除
  step: {
    type: [Number, String],
    default: _props.slider.step
  },
  // 当前取值
  value: {
    type: [Number, String],
    default: _props.slider.value
  },
  // 滑块右侧已选择部分的背景色
  activeColor: {
    type: String,
    default: _props.slider.activeColor
  },
  // 滑块左侧未选择部分的背景色
  inactiveColor: {
    type: String,
    default: _props.slider.inactiveColor
  },
  // 滑块的大小，取值范围为 12 - 28
  blockSize: {
    type: [Number, String],
    default: _props.slider.blockSize
  },
  // 滑块的颜色
  blockColor: {
    type: String,
    default: _props.slider.blockColor
  },
  // 禁用状态
  disabled: {
    type: Boolean,
    default: _props.slider.disabled
  },
  // 是否显示当前的选择值
  showValue: {
    type: Boolean,
    default: _props.slider.showValue
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u--slider",
  mixins: [mpMixin, mixin],
  props,
  methods: {
    // 拖动过程中触发
    changingHandler(e) {
      const { value } = e.detail;
      this.$emit("input", value);
      this.$emit("changing", value);
    },
    // 滑动结束时触发
    changeHandler(e) {
      const { value } = e.detail;
      this.$emit("input", value);
      this.$emit("change", value);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_slider = index$l;
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-slider",
    style: normalizeStyle([_ctx.$koca.addStyle(_ctx.customStyle)])
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_slider, {
        min: _ctx.min,
        max: _ctx.max,
        step: _ctx.step,
        value: _ctx.value,
        activeColor: _ctx.activeColor,
        backgroundColor: _ctx.inactiveColor,
        blockSize: _ctx.$koca.getPx(_ctx.blockSize),
        blockColor: _ctx.blockColor,
        showValue: _ctx.showValue,
        disabled: _ctx.disabled,
        onChanging: $options.changingHandler,
        onChange: $options.changeHandler
      }, null, 8, ["min", "max", "step", "value", "activeColor", "backgroundColor", "blockSize", "blockColor", "showValue", "disabled", "onChanging", "onChange"])
    ]),
    _: 1
  }, 8, ["style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-4cd89169"]]);
export {
  index as default
};
