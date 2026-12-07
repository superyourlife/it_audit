import "./scroll-view.29370e9b.js";
import { g as mixin, a as openBlock, c as createBlock, b as withCtx, e as createVNode, k as renderSlot, n as normalizeStyle, S as ScrollView, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  borderColor: {
    type: String,
    default: "#e4e7ed"
  },
  align: {
    type: String,
    default: "center"
  },
  // td的内边距
  padding: {
    type: String,
    default: "10rpx 6rpx"
  },
  // 字体大小
  fontSize: {
    type: [String, Number],
    default: 28
  },
  // 字体颜色
  color: {
    type: String,
    default: "#606266"
  },
  // th的自定义样式
  thStyle: {
    type: Object,
    default() {
      return {};
    }
  },
  // table的背景颜色
  bgColor: {
    type: String,
    default: "#ffffff"
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-table",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {};
  },
  computed: {
    tableStyle() {
      let style = {};
      style.borderLeft = `solid 1px ${this.borderColor}`;
      style.borderTop = `solid 1px ${this.borderColor}`;
      style.backgroundColor = this.bgColor;
      return style;
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_scroll_view = ScrollView;
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-table",
    style: normalizeStyle([$options.tableStyle])
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_scroll_view, { "scroll-x": "" }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "default", {}, void 0, true)
        ]),
        _: 3
      })
    ]),
    _: 3
  }, 8, ["style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-066abfe1"]]);
export {
  index as default
};
