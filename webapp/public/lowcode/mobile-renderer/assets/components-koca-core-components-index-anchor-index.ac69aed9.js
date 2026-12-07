import "./text.99ce2b32.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, e as createVNode, f as createTextVNode, t as toDisplayString, n as normalizeStyle, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 列表锚点文本内容
  text: {
    type: [String, Number],
    default: _props.indexAnchor.text
  },
  // 列表锚点文字颜色
  color: {
    type: String,
    default: _props.indexAnchor.color
  },
  // 列表锚点文字大小，单位默认px
  size: {
    type: [String, Number],
    default: _props.indexAnchor.size
  },
  // 列表锚点背景颜色
  bgColor: {
    type: String,
    default: _props.indexAnchor.bgColor
  },
  // 列表锚点高度，单位默认px
  height: {
    type: [String, Number],
    default: _props.indexAnchor.height
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-index-anchor",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {};
  },
  mounted() {
    this.init();
  },
  methods: {
    init() {
      const indexList = uni.$koca.$parent.call(this, "u-index-list");
      if (!indexList) {
        return uni.$koca.error("u-index-anchor必须要搭配u-index-list组件使用");
      }
      indexList.anchors.push(this);
      const indexListItem = uni.$koca.$parent.call(this, "u-index-item");
      if (!indexListItem) {
        return uni.$koca.error("u-index-anchor必须要搭配u-index-item组件使用");
      }
      indexListItem.id = this.text.charCodeAt(0);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-index-anchor u-border-bottom",
    ref: `u-index-anchor-${_ctx.text}`,
    style: normalizeStyle({
      height: _ctx.$koca.addUnit(_ctx.height),
      backgroundColor: _ctx.bgColor
    })
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_text, {
        class: "u-index-anchor__text",
        style: normalizeStyle({
          fontSize: _ctx.$koca.addUnit(_ctx.size),
          color: _ctx.color
        })
      }, {
        default: withCtx(() => [
          createTextVNode(toDisplayString(_ctx.text), 1)
        ]),
        _: 1
      }, 8, ["style"])
    ]),
    _: 1
  }, 8, ["style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-66ecbf78"]]);
export {
  index as default
};
