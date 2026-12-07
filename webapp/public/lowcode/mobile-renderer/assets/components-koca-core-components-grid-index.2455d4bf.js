import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, n as normalizeStyle, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 分成几列
  col: {
    type: [String, Number],
    default: _props.grid.col
  },
  // 是否显示边框
  border: {
    type: Boolean,
    default: _props.grid.border
  },
  // 宫格对齐方式，表现为数量少的时候，靠左，居中，还是靠右
  align: {
    type: String,
    default: _props.grid.align
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-grid",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      index: 0,
      width: 0
    };
  },
  watch: {
    // 当父组件需要子组件需要共享的参数发生了变化，手动通知子组件
    parentData() {
      if (this.children.length) {
        this.children.map((child) => {
          typeof child.updateParentData == "function" && child.updateParentData();
        });
      }
    }
  },
  created() {
    this.children = [];
  },
  computed: {
    // 计算父组件的值是否发生变化
    parentData() {
      return [this.hoverClass, this.col, this.size, this.border];
    },
    // 宫格对齐方式
    gridStyle() {
      let style = {};
      switch (this.align) {
        case "left":
          style.justifyContent = "flex-start";
          break;
        case "center":
          style.justifyContent = "center";
          break;
        case "right":
          style.justifyContent = "flex-end";
          break;
        default:
          style.justifyContent = "flex-start";
      }
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    }
  },
  methods: {
    // 此方法由u-grid-item触发，用于在u-grid发出事件
    childClick(name) {
      this.$emit("clicked", name);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-grid",
    ref: "u-grid",
    style: normalizeStyle([$options.gridStyle]),
    col: _ctx.col
  }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default", {}, void 0, true)
    ]),
    _: 3
  }, 8, ["style", "col"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-5789ab20"]]);
export {
  index as default
};
