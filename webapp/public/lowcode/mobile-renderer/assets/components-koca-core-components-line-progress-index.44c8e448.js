import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, e as createVNode, n as normalizeStyle, k as renderSlot, f as createTextVNode, t as toDisplayString, j as createCommentVNode, i as index$h, q as index$j } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 激活部分的颜色
  activeColor: {
    type: String,
    default: _props.lineProgress.activeColor
  },
  inactiveColor: {
    type: String,
    default: _props.lineProgress.color
  },
  // 进度百分比，数值
  percentage: {
    type: [String, Number],
    default: _props.lineProgress.inactiveColor
  },
  // 是否在进度条内部显示百分比的值
  showText: {
    type: Boolean,
    default: _props.lineProgress.showText
  },
  // 进度条的高度，单位px
  height: {
    type: [String, Number],
    default: _props.lineProgress.height
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-line-progress",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      lineWidth: 0
    };
  },
  watch: {
    percentage(n) {
      this.resizeProgressWidth();
    }
  },
  computed: {
    progressStyle() {
      let style = {};
      style.width = this.lineWidth;
      style.backgroundColor = this.activeColor;
      style.height = uni.$koca.addUnit(this.height);
      return style;
    },
    innserPercentage() {
      return uni.$koca.range(0, 100, this.percentage);
    }
  },
  mounted() {
    this.init();
  },
  methods: {
    init() {
      uni.$koca.sleep(20).then(() => {
        this.resizeProgressWidth();
      });
    },
    getProgressWidth() {
      return this.$uGetRect(".u-line-progress__background");
    },
    resizeProgressWidth() {
      this.getProgressWidth().then((size) => {
        const { width } = size;
        this.lineWidth = width * this.innserPercentage / 100 + "px";
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  const _component_v_uni_text = index$j;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-line-progress",
    style: normalizeStyle([_ctx.$koca.addStyle(_ctx.customStyle)])
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: "u-line-progress__background",
        ref: "u-line-progress__background",
        style: normalizeStyle([
          {
            backgroundColor: _ctx.inactiveColor,
            height: _ctx.$koca.addUnit(_ctx.height)
          }
        ])
      }, null, 8, ["style"]),
      createVNode(_component_v_uni_view, {
        class: "u-line-progress__line",
        style: normalizeStyle([$options.progressStyle])
      }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "default", {}, () => [
            _ctx.showText && _ctx.percentage >= 10 ? (openBlock(), createBlock(_component_v_uni_text, {
              key: 0,
              class: "u-line-progress__text"
            }, {
              default: withCtx(() => [
                createTextVNode(toDisplayString($options.innserPercentage + "%"), 1)
              ]),
              _: 1
            })) : createCommentVNode("", true)
          ], true)
        ]),
        _: 3
      }, 8, ["style"])
    ]),
    _: 3
  }, 8, ["style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-707c9c36"]]);
export {
  index as default
};
