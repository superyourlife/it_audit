import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, e as createVNode, n as normalizeStyle, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  percentage: {
    type: [String, Number],
    default: _props.circleProgress.percentage
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-circle-progress",
  mixins: [mpMixin, mixin, props],
  data() {
    return {
      leftBorderColor: "rgb(200, 200, 200)",
      rightBorderColor: "rgb(200, 200, 200)"
    };
  },
  computed: {
    leftSyle() {
      const style = {};
      style.borderTopColor = this.leftBorderColor;
      style.borderRightColor = this.leftBorderColor;
      return style;
    },
    rightSyle() {
      const style = {};
      style.borderLeftColor = this.rightBorderColor;
      style.borderBottomColor = this.rightBorderColor;
      return style;
    }
  },
  mounted() {
    uni.$koca.sleep().then(() => {
      this.rightBorderColor = "rgb(66, 185, 131)";
    });
  },
  methods: {
    init() {
      animation.transition(
        this.$refs["right-circle"].ref,
        {
          styles: {
            transform: "rotate(45deg)",
            transformOrigin: "center center"
          }
        },
        () => {
          this.rightBorderColor = "rgb(66, 185, 131)";
        }
      );
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-circle-progress" }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "u-circle-progress__left" }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, {
            class: "u-circle-progress__left__circle",
            style: normalizeStyle([$options.leftSyle]),
            ref: "left-circle"
          }, null, 8, ["style"])
        ]),
        _: 1
      }),
      createVNode(_component_v_uni_view, { class: "u-circle-progress__right" }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, {
            class: "u-circle-progress__right__circle",
            ref: "right-circle",
            style: normalizeStyle([$options.rightSyle])
          }, null, 8, ["style"])
        ]),
        _: 1
      }),
      createVNode(_component_v_uni_view, { class: "u-circle-progress__circle" })
    ]),
    _: 1
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-52a6e019"]]);
export {
  index as default
};
