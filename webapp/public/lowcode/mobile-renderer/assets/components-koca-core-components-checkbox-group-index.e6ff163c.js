import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, z as normalizeClass, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 标识符
  name: {
    type: String,
    default: _props.checkboxGroup.name
  },
  // 绑定的值
  modelValue: {
    type: Array,
    default: _props.checkboxGroup.value
  },
  // 形状，circle-圆形，square-方形
  shape: {
    type: String,
    default: _props.checkboxGroup.shape
  },
  // 是否禁用全部checkbox
  disabled: {
    type: Boolean,
    default: _props.checkboxGroup.disabled
  },
  // 选中状态下的颜色，如设置此值，将会覆盖parent的activeColor值
  activeColor: {
    type: String,
    default: _props.checkboxGroup.activeColor
  },
  // 未选中的颜色
  inactiveColor: {
    type: String,
    default: _props.checkboxGroup.inactiveColor
  },
  // 整个组件的尺寸，默认px
  size: {
    type: [String, Number],
    default: _props.checkboxGroup.size
  },
  // 布局方式，row-横向，column-纵向
  placement: {
    type: String,
    default: _props.checkboxGroup.placement
  },
  // label的字体大小，px单位
  labelSize: {
    type: [String, Number],
    default: _props.checkboxGroup.labelSize
  },
  // label的字体颜色
  labelColor: {
    type: [String],
    default: _props.checkboxGroup.labelColor
  },
  // 是否禁止点击文本操作
  labelDisabled: {
    type: Boolean,
    default: _props.checkboxGroup.labelDisabled
  },
  // 图标颜色
  iconColor: {
    type: String,
    default: _props.checkboxGroup.iconColor
  },
  // 图标的大小，单位px
  iconSize: {
    type: [String, Number],
    default: _props.checkboxGroup.iconSize
  },
  // 勾选图标的对齐方式，left-左边，right-右边
  iconPlacement: {
    type: String,
    default: _props.checkboxGroup.iconPlacement
  },
  // 竖向配列时，是否显示下划线
  borderBottom: {
    type: Boolean,
    default: _props.checkboxGroup.borderBottom
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-checkbox-group",
  mixins: [mpMixin, mixin],
  props,
  computed: {
    // 这里computed的变量，都是子组件u-checkbox需要用到的，由于头条小程序的兼容性差异，子组件无法实时监听父组件参数的变化
    // 所以需要手动通知子组件，这里返回一个parentData变量，供watch监听，在其中去通知每一个子组件重新从父组件(u-checkbox-group)
    // 拉取父组件新的变化后的参数
    parentData() {
      return [
        this.modelValue,
        this.disabled,
        this.inactiveColor,
        this.activeColor,
        this.size,
        this.labelDisabled,
        this.shape,
        this.iconSize,
        this.borderBottom,
        this.placement
      ];
    },
    bemClass() {
      return this.bem("checkbox-group", ["placement"]);
    }
  },
  watch: {
    // 当父组件需要子组件需要共享的参数发生了变化，手动通知子组件
    parentData() {
      if (this.children.length) {
        this.children.map((child) => {
          typeof child.init === "function" && child.init();
        });
      }
    }
  },
  data() {
    return {};
  },
  created() {
    this.children = [];
  },
  methods: {
    // 将其他的checkbox设置为未选中的状态
    unCheckedOther(childInstance) {
      const values = [];
      this.children.map((child) => {
        if (child.isChecked) {
          values.push(child.name);
        }
      });
      this.$emit("change", values);
      this.$emit("update:modelValue", values);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: normalizeClass(["u-checkbox-group", $options.bemClass])
  }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default", {}, void 0, true)
    ]),
    _: 3
  }, 8, ["class"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-4ee03c12"]]);
export {
  index as default
};
