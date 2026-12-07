import "./swiper-item.83fd0f5a.js";
import { g as mixin, a as openBlock, c as createBlock, b as withCtx, k as renderSlot, al as SwiperItem } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {};
const _sfc_main = {
  name: "u-tabs-item",
  mixins: [mpMixin, mixin, props],
  data() {
    return {};
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_swiper_item = SwiperItem;
  return openBlock(), createBlock(_component_v_uni_swiper_item, null, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default")
    ]),
    _: 3
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render]]);
export {
  index as default
};
