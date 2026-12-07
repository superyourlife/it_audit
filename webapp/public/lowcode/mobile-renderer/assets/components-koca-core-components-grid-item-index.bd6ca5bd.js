import { _ as _props, g as mixin, $ as $on, an as $emit, T as $off, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, z as normalizeClass, n as normalizeStyle, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 宫格的name
  name: {
    type: [String, Number, null],
    default: _props.gridItem.name
  },
  // 背景颜色
  bgColor: {
    type: String,
    default: _props.gridItem.bgColor
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-grid-item",
  mixins: [mpMixin, mixin],
  props,
  options: {
    virtualHost: true
  },
  data() {
    return {
      parentData: {
        col: 3,
        // 父组件划分的宫格数
        border: true
        // 是否显示边框，根据父组件决定
      },
      classes: []
      // 类名集合，用于判断是否显示右边和下边框
    };
  },
  mounted() {
    this.init();
  },
  computed: {
    // vue下放到computed中，否则会因为延时造成闪烁
    width() {
      return 100 / Number(this.parentData.col) + "%";
    },
    itemStyle() {
      const style = {
        background: this.bgColor,
        width: this.width
      };
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    }
  },
  methods: {
    init() {
      $on("$uGridItem", () => {
        this.gridItemClasses();
      });
      this.updateParentData();
      $emit("$uGridItem");
      this.gridItemClasses();
    },
    // 获取父组件的参数
    updateParentData() {
      this.getParentData("u-grid");
    },
    clickHandler() {
      var _a;
      let name = this.name;
      const children = (_a = this.parent) == null ? void 0 : _a.children;
      if (children && this.name === null) {
        name = children.findIndex((child) => child === this);
      }
      this.parent && this.parent.childClick(name);
      this.$emit("clicked", name);
    },
    async getItemWidth() {
      let width = 0;
      if (this.parent) {
        const parentWidth = await this.getParentWidth();
        width = parentWidth / Number(this.parentData.col) + "px";
      }
      this.width = width;
    },
    // 获取父元素的尺寸
    getParentWidth() {
    },
    gridItemClasses() {
      if (this.parentData.border) {
        const classes = [];
        this.parent.children.map((child, index2) => {
          if (this === child) {
            const len = this.parent.children.length;
            if ((index2 + 1) % this.parentData.col !== 0 && index2 + 1 !== len) {
              classes.push("u-border-right");
            }
            const lessNum = len % this.parentData.col === 0 ? this.parentData.col : len % this.parentData.col;
            if (index2 < len - lessNum) {
              classes.push("u-border-bottom");
            }
          }
        });
        this.classes = classes;
      }
    }
  },
  beforeDestroy() {
    $off("$uGridItem");
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: normalizeClass(["u-grid-item", $data.classes]),
    "hover-class": "u-grid-item--hover-class",
    "hover-stay-time": 200,
    onClick: $options.clickHandler,
    style: normalizeStyle([$options.itemStyle])
  }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default", {}, void 0, true)
    ]),
    _: 3
  }, 8, ["onClick", "class", "style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-02553826"]]);
export {
  index as default
};
