import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, z as normalizeClass, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 用于滚动到指定item
  anchor: {
    type: [String, Number],
    default: _props.listItem.anchor
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-list-item",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      // 节点信息
      rect: {},
      index: 0,
      show: true,
      sys: uni.$koca.sys()
    };
  },
  computed: {},
  inject: ["uList"],
  watch: {
    "uList.innerScrollTop"(n) {
      const preLoadScreen = this.uList.preLoadScreen;
      const windowHeight = this.sys.windowHeight;
      if (n <= windowHeight * preLoadScreen) {
        this.parent.updateOffsetFromChild(0);
      } else if (this.rect.top <= n - windowHeight * preLoadScreen) {
        this.parent.updateOffsetFromChild(this.rect.top);
      }
    }
  },
  created() {
    this.parent = {};
  },
  mounted() {
    this.init();
  },
  methods: {
    init() {
      this.updateParentData();
      this.index = this.parent.children.indexOf(this);
      this.resize();
    },
    updateParentData() {
      this.getParentData("u-list");
    },
    resize() {
      this.queryRect(`u-list-item-${this.anchor}`).then((size) => {
        const lastChild = this.parent.children[this.index - 1];
        this.rect = size;
        const preLoadScreen = this.uList.preLoadScreen;
        const windowHeight = this.sys.windowHeight;
        if (lastChild) {
          this.rect.top = lastChild.rect.top + lastChild.rect.height;
        }
        if (size.top >= this.uList.innerScrollTop + (1 + preLoadScreen) * windowHeight)
          this.show = false;
      });
    },
    // 查询元素尺寸
    queryRect(el) {
      return new Promise((resolve) => {
        this.$uGetRect(`.${el}`).then((size) => {
          resolve(size);
        });
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: normalizeClass(["u-list-item", [`u-list-item-${_ctx.anchor}`]]),
    ref: `u-list-item-${_ctx.anchor}`,
    anchor: `u-list-item-${_ctx.anchor}`
  }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default", {}, void 0, true)
    ]),
    _: 3
  }, 8, ["anchor", "class"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-e7f4e44e"]]);
export {
  index as default
};
