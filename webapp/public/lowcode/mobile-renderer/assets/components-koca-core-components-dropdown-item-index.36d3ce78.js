import { g as mixin, aj as createAnimation$1, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, k as renderSlot, n as normalizeStyle, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 当前选中项的value值
  value: {
    type: [Number, String, Array],
    default: ""
  },
  // 菜单项标题
  title: {
    type: [String, Number],
    default: ""
  },
  // 选项数据，如果传入了默认slot，此参数无效
  options: {
    type: Array,
    default() {
      return [];
    }
  },
  // 是否禁用此菜单项
  disabled: {
    type: Boolean,
    default: false
  },
  // 下拉弹窗的高度
  height: {
    type: [Number, String],
    default: "auto"
  },
  // 点击遮罩是否可以收起弹窗
  closeOnClickOverlay: {
    type: Boolean,
    default: true
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-drawdown-item",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      show: false,
      top: "126px",
      // uni.createAnimation的导出数据
      animationData: {}
    };
  },
  mounted() {
    this.init();
  },
  watch: {
    // 发生变化时，需要去更新父组件对应的值
    dataChange(newValue, oldValue) {
      this.updateParentData();
    }
  },
  computed: {
    // 监听对应变量的变化
    dataChange() {
      return [this.title, this.disabled];
    },
    style() {
      const style = {
        zIndex: 10071,
        position: "fixed",
        display: "flex",
        left: 0,
        right: 0
      };
      style.top = uni.$koca.addUnit(this.top);
      return style;
    }
  },
  methods: {
    init() {
      this.updateParentData();
    },
    // 更新父组件所需的数据
    updateParentData() {
      this.getParentData("u-dropdown");
      if (!this.parent)
        uni.$koca.error("u-dropdown-item必须配合u-dropdown使用");
      const menuIndex = this.parent.menuList.findIndex(
        (item) => item.title === this.title
      );
      const menuContent = {
        title: this.title,
        disabled: this.disabled
      };
      if (menuIndex >= 0) {
        this.parent.menuList[menuIndex] = menuContent;
      } else {
        this.parent.menuList.push(menuContent);
      }
    },
    async setContentAnimate(height) {
      this.animating = true;
      const animation = createAnimation$1({
        timingFunction: "ease-in-out"
      });
      animation.height(height).step({
        duration: this.duration
      }).step();
      this.animationData = animation.export();
      uni.$koca.sleep(this.duration).then(() => {
        this.animating = false;
      });
    },
    overlayClick() {
      this.show = false;
      this.setContentAnimate(0);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_overlay = resolveComponent("kui-overlay");
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-drawdown-item" }, {
    default: withCtx(() => [
      createVNode(_component_kui_overlay, {
        customStyle: "top: 126px",
        show: $data.show,
        closeOnClickOverlay: _ctx.closeOnClickOverlay,
        onClick: $options.overlayClick
      }, null, 8, ["show", "closeOnClickOverlay", "onClick"]),
      createVNode(_component_v_uni_view, {
        class: "u-drawdown-item__content",
        style: normalizeStyle([$options.style]),
        animation: $data.animationData,
        ref: "animation"
      }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "default", {}, void 0, true)
        ]),
        _: 3
      }, 8, ["style", "animation"])
    ]),
    _: 3
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-be46ad80"]]);
export {
  index as default
};
