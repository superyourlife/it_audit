import "./view.d362bcbf.js";
import { g as mixin, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, z as normalizeClass, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-index-item",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      // 本组件到滚动条顶部的距离
      top: 0,
      height: 0,
      id: ""
    };
  },
  created() {
    this.anchor = {};
  },
  mounted() {
    this.init();
  },
  methods: {
    init() {
      this.getParentData("u-index-list");
      if (!this.parent) {
        return uni.$koca.error("u-index-item必须要搭配u-index-list组件使用");
      }
      uni.$koca.sleep().then(() => {
        this.getIndexItemRect().then((size) => {
          this.top = Math.ceil(size.top);
          this.height = Math.ceil(size.height);
        });
      });
    },
    getIndexItemRect() {
      return new Promise((resolve) => {
        this.$uGetRect(".u-index-item").then((size) => {
          resolve(size);
        });
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: normalizeClass(["u-index-item", [`u-index-item-${$data.id}`]]),
    id: `u-index-item-${$data.id}`
  }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default", {}, void 0, true)
    ]),
    _: 3
  }, 8, ["id", "class"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-391f1561"]]);
export {
  index as default
};
