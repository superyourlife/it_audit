import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, k as renderSlot } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 是否显示遮罩
  show: {
    type: Boolean,
    default: _props.overlay.show
  },
  // 层级z-index
  zIndex: {
    type: [String, Number],
    default: _props.overlay.zIndex
  },
  // 遮罩的过渡时间，单位为ms
  duration: {
    type: [String, Number],
    default: _props.overlay.duration
  },
  // 不透明度值，当做rgba的第四个参数
  opacity: {
    type: [String, Number],
    default: _props.overlay.opacity
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-overlay",
  mixins: [mpMixin, mixin],
  props,
  computed: {
    overlayStyle() {
      const style = {
        position: "fixed",
        top: 0,
        left: 0,
        right: 0,
        zIndex: this.zIndex,
        bottom: 0,
        "background-color": `rgba(0, 0, 0, ${this.opacity})`
      };
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    }
  },
  methods: {
    clickHandler() {
      this.$emit("clicked");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_transition = resolveComponent("kui-transition");
  return openBlock(), createBlock(_component_kui_transition, {
    show: _ctx.show,
    "custom-class": "u-overlay",
    duration: _ctx.duration,
    "custom-style": $options.overlayStyle,
    onTransitionClicked: $options.clickHandler
  }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default", {}, void 0, true)
    ]),
    _: 3
  }, 8, ["show", "duration", "custom-style", "onTransitionClicked"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-6d86fe7b"]]);
export {
  index as default
};
