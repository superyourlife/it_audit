import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, k as renderSlot, j as createCommentVNode, z as normalizeClass, h as withModifiers, n as normalizeStyle, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 当前匹配项的name
  value: {
    type: [String, Number, null],
    default: _props.tabbar.value
  },
  // 是否为iPhoneX留出底部安全距离
  safeAreaInsetBottom: {
    type: Boolean,
    default: _props.tabbar.safeAreaInsetBottom
  },
  // 是否显示上方边框
  border: {
    type: Boolean,
    default: _props.tabbar.border
  },
  // 元素层级z-index
  zIndex: {
    type: [String, Number],
    default: _props.tabbar.zIndex
  },
  // 选中标签的颜色
  activeColor: {
    type: String,
    default: _props.tabbar.activeColor
  },
  // 未选中标签的颜色
  inactiveColor: {
    type: String,
    default: _props.tabbar.inactiveColor
  },
  // 是否固定在底部
  fixed: {
    type: Boolean,
    default: _props.tabbar.fixed
  },
  // fixed定位固定在底部时，是否生成一个等高元素防止塌陷
  placeholder: {
    type: Boolean,
    default: _props.tabbar.placeholder
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-tabbar",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      placeholderHeight: 0
    };
  },
  computed: {
    tabbarStyle() {
      const style = {
        zIndex: this.zIndex
      };
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    },
    // 监听多个参数的变化，通过在computed执行对应的操作
    updateChild() {
      return [this.value, this.activeColor, this.inactiveColor];
    },
    updatePlaceholder() {
      return [this.fixed, this.placeholder];
    }
  },
  watch: {
    updateChild() {
      this.updateChildren();
    },
    updatePlaceholder() {
      this.setPlaceholderHeight();
    }
  },
  created() {
    this.children = [];
  },
  mounted() {
    this.setPlaceholderHeight();
  },
  methods: {
    updateChildren() {
      this.children.length && this.children.map((child) => child.updateFromParent());
    },
    // 设置用于防止塌陷元素的高度
    async setPlaceholderHeight() {
      if (!this.fixed || !this.placeholder)
        return;
      await uni.$koca.sleep(20);
      this.$uGetRect(".u-tabbar__content").then(({ height = 50 }) => {
        this.placeholderHeight = height;
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  const _component_kui_safe_bottom = resolveComponent("kui-safe-bottom");
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-tabbar" }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: normalizeClass(["u-tabbar__content", [_ctx.border && "u-border-top", _ctx.fixed && "u-tabbar--fixed"]]),
        ref: "u-tabbar__content",
        onTouchmove: withModifiers(_ctx.noop, ["stop", "prevent"]),
        style: normalizeStyle([$options.tabbarStyle])
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, { class: "u-tabbar__content__item-wrapper" }, {
            default: withCtx(() => [
              renderSlot(_ctx.$slots, "default", {}, void 0, true)
            ]),
            _: 3
          }),
          _ctx.safeAreaInsetBottom ? (openBlock(), createBlock(_component_kui_safe_bottom, { key: 0 })) : createCommentVNode("", true)
        ]),
        _: 3
      }, 8, ["onTouchmove", "class", "style"]),
      _ctx.placeholder ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 0,
        class: "u-tabbar__placeholder",
        style: normalizeStyle({
          height: $data.placeholderHeight + "px"
        })
      }, null, 8, ["style"])) : createCommentVNode("", true)
    ]),
    _: 3
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-b6b94000"]]);
export {
  index as default
};
