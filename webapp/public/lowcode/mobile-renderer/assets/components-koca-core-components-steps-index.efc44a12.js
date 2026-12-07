import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, z as normalizeClass, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 排列方向
  direction: {
    type: String,
    default: _props.steps.direction
  },
  // 设置第几个步骤
  current: {
    type: [String, Number],
    default: _props.steps.current
  },
  // 激活状态颜色
  activeColor: {
    type: String,
    default: _props.steps.activeColor
  },
  // 未激活状态颜色
  inactiveColor: {
    type: String,
    default: _props.steps.inactiveColor
  },
  // 激活状态的图标
  activeIcon: {
    type: String,
    default: _props.steps.activeIcon
  },
  // 未激活状态图标
  inactiveIcon: {
    type: String,
    default: _props.steps.inactiveIcon
  },
  // 是否显示点类型
  dot: {
    type: Boolean,
    default: _props.steps.dot
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-steps",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {};
  },
  watch: {
    children() {
      this.updateChildData();
    },
    parentData() {
      this.updateChildData();
    }
  },
  computed: {
    // 监听参数的变化，通过watch中，手动去更新子组件的数据，否则子组件不会自动变化
    parentData() {
      return [
        this.current,
        this.direction,
        this.activeColor,
        this.inactiveColor,
        this.activeIcon,
        this.inactiveIcon,
        this.dot
      ];
    }
  },
  methods: {
    // 更新子组件的数据
    updateChildData() {
      this.children.map((child) => {
        uni.$koca.test.func((child || {}).updateFromParent()) && child.updateFromParent();
      });
    },
    // 接受子组件的通知，去修改其他子组件的数据
    updateFromChild() {
      this.updateChildData();
    }
  },
  created() {
    this.children = [];
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: normalizeClass(["u-steps", [`u-steps--${_ctx.direction}`]])
  }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default", {}, void 0, true)
    ]),
    _: 3
  }, 8, ["class"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-1cf5ef32"]]);
export {
  index as default
};
