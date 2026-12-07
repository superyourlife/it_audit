import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, z as normalizeClass, n as normalizeStyle, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 占父容器宽度的多少等分，总分为12份
  span: {
    type: [String, Number],
    default: _props.col.span
  },
  // 指定栅格左侧的间隔数(总12栏)
  offset: {
    type: [String, Number],
    default: _props.col.offset
  },
  // 水平排列方式，可选值为`start`(或`flex-start`)、`end`(或`flex-end`)、`center`、`around`(或`space-around`)、`between`(或`space-between`)
  justify: {
    type: String,
    default: _props.col.justify
  },
  // 垂直对齐方式，可选值为top、center、bottom、stretch
  align: {
    type: String,
    default: _props.col.align
  },
  // 文字对齐方式
  textAlign: {
    type: String,
    default: _props.col.textAlign
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-col",
  mixins: [mpMixin, mixin],
  props,
  options: {
    virtualHost: true
  },
  data() {
    return {
      width: 0,
      parentData: {
        gutter: 0
      },
      gridNum: 12
    };
  },
  computed: {
    uJustify() {
      if (this.justify == "end" || this.justify == "start")
        return "flex-" + this.justify;
      else if (this.justify == "around" || this.justify == "between")
        return "space-" + this.justify;
      else
        return this.justify;
    },
    uAlignItem() {
      if (this.align == "top")
        return "flex-start";
      if (this.align == "bottom")
        return "flex-end";
      else
        return this.align;
    },
    colStyle() {
      this.updateParentData();
      const style = {
        // 这里写成"padding: 0 10px"的形式是因为nvue的需要
        paddingLeft: uni.$koca.addUnit(uni.$koca.getPx(this.parentData.gutter) / 2),
        paddingRight: uni.$koca.addUnit(uni.$koca.getPx(this.parentData.gutter) / 2),
        alignItems: this.uAlignItem,
        justifyContent: this.uJustify,
        textAlign: this.textAlign,
        // 在非nvue上，使用百分比形式
        flex: `0 0 ${100 / this.gridNum * this.span}%`,
        marginLeft: 100 / 12 * this.offset + "%"
      };
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    }
  },
  mounted() {
    this.init();
  },
  methods: {
    async init() {
      this.updateParentData();
      this.width = await this.parent.getComponentWidth();
    },
    updateParentData() {
      this.getParentData("u-row");
    },
    clickHandler(e) {
      this.$emit("clicked");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: normalizeClass(["u-col", ["u-col-" + _ctx.span]]),
    ref: "u-col",
    style: normalizeStyle([$options.colStyle]),
    onClick: $options.clickHandler
  }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default", {}, void 0, true)
    ]),
    _: 3
  }, 8, ["class", "style", "onClick"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-40496e9e"]]);
export {
  index as default
};
