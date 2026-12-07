import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, n as normalizeStyle, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 给col添加间距，左右边距各占一半
  gutter: {
    type: [String, Number],
    default: _props.row.gutter
  },
  // 水平排列方式，可选值为`start`(或`flex-start`)、`end`(或`flex-end`)、`center`、`around`(或`space-around`)、`between`(或`space-between`)
  justify: {
    type: String,
    default: _props.row.justify
  },
  // 垂直对齐方式，可选值为top、center、bottom
  align: {
    type: String,
    default: _props.row.align
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-row",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {};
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
    rowStyle() {
      const style = {
        alignItems: this.uAlignItem,
        justifyContent: this.uJustify
      };
      if (this.gutter) {
        style.marginLeft = uni.$koca.addUnit(-Number(this.gutter) / 2);
        style.marginRight = uni.$koca.addUnit(-Number(this.gutter) / 2);
      }
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    }
  },
  methods: {
    clickHandler(e) {
      this.$emit("clicked");
    },
    async getComponentWidth() {
      await uni.$koca.sleep();
      return new Promise((resolve) => {
        this.$uGetRect(".u-row").then((res) => {
          resolve(res.width);
        });
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-row",
    ref: "u-row",
    style: normalizeStyle([$options.rowStyle]),
    onClick: $options.clickHandler
  }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default", {}, void 0, true)
    ]),
    _: 3
  }, 8, ["style", "onClick"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-c6cddeaa"]]);
export {
  index as default
};
