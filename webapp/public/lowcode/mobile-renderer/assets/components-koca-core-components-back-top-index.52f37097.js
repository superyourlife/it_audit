import { _ as _props, g as mixin, E as pageScrollTo, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, n as normalizeStyle, e as createVNode, f as createTextVNode, t as toDisplayString, j as createCommentVNode, k as renderSlot, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 返回顶部的形状，circle-圆形，square-方形
  mode: {
    type: String,
    default: _props.backtop.mode
  },
  // 自定义图标
  icon: {
    type: String,
    default: _props.backtop.icon
  },
  // 提示文字
  text: {
    type: String,
    default: _props.backtop.text
  },
  // 返回顶部滚动时间
  duration: {
    type: [String, Number],
    default: _props.backtop.duration
  },
  // 滚动距离
  scrollTop: {
    type: [String, Number],
    default: _props.backtop.scrollTop
  },
  // 距离顶部多少距离显示，单位px
  top: {
    type: [String, Number],
    default: _props.backtop.top
  },
  // 返回顶部按钮到底部的距离，单位px
  bottom: {
    type: [String, Number],
    default: _props.backtop.bottom
  },
  // 返回顶部按钮到右边的距离，单位px
  right: {
    type: [String, Number],
    default: _props.backtop.right
  },
  // 层级
  zIndex: {
    type: [String, Number],
    default: _props.backtop.zIndex
  },
  // 图标的样式，对象形式
  iconStyle: {
    type: Object,
    default: _props.backtop.iconStyle
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-back-top",
  mixins: [mpMixin, mixin],
  props,
  computed: {
    backTopStyle() {
      const style = {
        bottom: uni.$koca.addUnit(this.bottom),
        right: uni.$koca.addUnit(this.right),
        width: "40px",
        height: "40px",
        position: "fixed",
        zIndex: 10
      };
      return style;
    },
    show() {
      return uni.$koca.getPx(this.scrollTop) > uni.$koca.getPx(this.top);
    },
    contentStyle() {
      const style = {};
      let radius = 0;
      if (this.mode === "circle") {
        radius = "100px";
      } else {
        radius = "4px";
      }
      style.borderTopLeftRadius = radius;
      style.borderTopRightRadius = radius;
      style.borderBottomLeftRadius = radius;
      style.borderBottomRightRadius = radius;
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    }
  },
  methods: {
    backToTop() {
      pageScrollTo({
        scrollTop: 0,
        duration: this.duration
      });
      this.$emit("clicked");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  const _component_kui_transition = resolveComponent("kui-transition");
  return openBlock(), createBlock(_component_kui_transition, {
    mode: "fade",
    customStyle: $options.backTopStyle,
    show: $options.show
  }, {
    default: withCtx(() => [
      !_ctx.$slots.default && !_ctx.$slots.$default ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 0,
        class: "u-back-top",
        style: normalizeStyle([$options.contentStyle]),
        onClick: $options.backToTop
      }, {
        default: withCtx(() => [
          createVNode(_component_kui_icon, {
            name: _ctx.icon,
            "custom-style": _ctx.iconStyle
          }, null, 8, ["name", "custom-style"]),
          _ctx.text ? (openBlock(), createBlock(_component_v_uni_text, {
            key: 0,
            class: "u-back-top__text"
          }, {
            default: withCtx(() => [
              createTextVNode(toDisplayString(_ctx.text), 1)
            ]),
            _: 1
          })) : createCommentVNode("", true)
        ]),
        _: 1
      }, 8, ["style", "onClick"])) : renderSlot(_ctx.$slots, "default", { key: 1 }, void 0, true)
    ]),
    _: 3
  }, 8, ["customStyle", "show"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-41122b00"]]);
export {
  index as default
};
