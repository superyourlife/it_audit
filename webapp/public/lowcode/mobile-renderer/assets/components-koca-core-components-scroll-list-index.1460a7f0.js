import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, e as createVNode, k as renderSlot, A as withDirectives, B as vShow, n as normalizeStyle, i as index$h, S as ScrollView } from "./index.11e532eb.js";
import "./scroll-view.29370e9b.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 指示器的整体宽度
  indicatorWidth: {
    type: [String, Number],
    default: _props.scrollList.indicatorWidth
  },
  // 滑块的宽度
  indicatorBarWidth: {
    type: [String, Number],
    default: _props.scrollList.indicatorBarWidth
  },
  // 是否显示面板指示器
  indicator: {
    type: Boolean,
    default: _props.scrollList.indicator
  },
  // 指示器非激活颜色
  indicatorColor: {
    type: String,
    default: _props.scrollList.indicatorColor
  },
  // 指示器的激活颜色
  indicatorActiveColor: {
    type: String,
    default: _props.scrollList.indicatorActiveColor
  },
  // 指示器样式，可通过bottom，left，right进行定位
  indicatorStyle: {
    type: [String, Object],
    default: _props.scrollList.indicatorStyle
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
function scroll(event, ownerInstance) {
  var detail = event.detail;
  var scrollWidth = detail.scrollWidth;
  var scrollLeft = detail.scrollLeft;
  var dataset = event.currentTarget.dataset;
  var scrollComponentWidth = dataset.scrollWidth || dataset.scrollwidth || 0;
  var indicatorWidth = dataset.indicatorWidth || dataset.indicatorwidth || 0;
  var barWidth = dataset.barWidth || dataset.barwidth || 0;
  var x = scrollLeft / (scrollWidth - scrollComponentWidth) * (indicatorWidth - barWidth);
  setBarStyle(ownerInstance, x);
}
function scrolltolower(event, ownerInstance) {
  ownerInstance.callMethod("scrollEvent", "right");
  var dataset = event.currentTarget.dataset;
  var indicatorWidth = dataset.indicatorWidth || dataset.indicatorwidth || 0;
  var barWidth = dataset.barWidth || dataset.barwidth || 0;
  setBarStyle(ownerInstance, indicatorWidth - barWidth);
}
function scrolltoupper(event, ownerInstance) {
  ownerInstance.callMethod("scrollEvent", "left");
  setBarStyle(ownerInstance, 0);
}
function setBarStyle(ownerInstance, x) {
  ownerInstance.selectComponent(".u-scroll-list__indicator__line__bar") && ownerInstance.selectComponent(".u-scroll-list__indicator__line__bar").setStyle({
    transform: "translateX(" + x + "px)"
  });
}
const _sfc_wxs = {
  scroll,
  scrolltolower,
  scrolltoupper
};
const block0 = (Comp) => {
  if (!Comp.$wxs) {
    Comp.$wxs = [];
  }
  Comp.$wxs.push("wxs");
  if (!Comp.mixins) {
    Comp.mixins = [];
  }
  Comp.mixins.push({ beforeCreate() {
    this["wxs"] = _sfc_wxs;
  } });
};
const _sfc_main = {
  name: "u-scroll-list",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      scrollInfo: {
        scrollLeft: 0,
        scrollWidth: 0
      },
      scrollWidth: 0
    };
  },
  computed: {
    // 指示器为线型的样式
    barStyle() {
      const style = {};
      style.width = uni.$koca.addUnit(this.indicatorBarWidth);
      style.backgroundColor = this.indicatorActiveColor;
      return style;
    },
    lineStyle() {
      const style = {};
      style.width = uni.$koca.addUnit(this.indicatorWidth);
      style.backgroundColor = this.indicatorColor;
      return style;
    }
  },
  mounted() {
    this.init();
  },
  methods: {
    init() {
      this.getComponentWidth();
    },
    //
    scrollEvent(status) {
      this.$emit(status);
    },
    // 获取组件的宽度
    async getComponentWidth() {
      await uni.$koca.sleep(30);
      this.$uGetRect(".u-scroll-list").then((size) => {
        this.scrollWidth = size.width;
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  const _component_v_uni_scroll_view = ScrollView;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-scroll-list",
    ref: "u-scroll-list"
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_scroll_view, {
        class: "u-scroll-list__scroll-view",
        "scroll-x": "",
        onScroll: _ctx.wxs.scroll,
        onScrolltoupper: _ctx.wxs.scrolltoupper,
        onScrolltolower: _ctx.wxs.scrolltolower,
        "data-scrollWidth": $data.scrollWidth,
        "data-barWidth": _ctx.$koca.getPx(_ctx.indicatorBarWidth),
        "data-indicatorWidth": _ctx.$koca.getPx(_ctx.indicatorWidth),
        "show-scrollbar": false,
        "upper-threshold": 0,
        "lower-threshold": 0
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, { class: "u-scroll-list__scroll-view__content" }, {
            default: withCtx(() => [
              renderSlot(_ctx.$slots, "default", {}, void 0, true)
            ]),
            _: 3
          })
        ]),
        _: 3
      }, 8, ["onScroll", "onScrolltoupper", "onScrolltolower", "data-scrollWidth", "data-barWidth", "data-indicatorWidth"]),
      withDirectives(createVNode(_component_v_uni_view, {
        class: "u-scroll-list__indicator",
        style: normalizeStyle([_ctx.$koca.addStyle(_ctx.indicatorStyle)])
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, {
            class: "u-scroll-list__indicator__line",
            style: normalizeStyle([$options.lineStyle])
          }, {
            default: withCtx(() => [
              createVNode(_component_v_uni_view, {
                class: "u-scroll-list__indicator__line__bar",
                style: normalizeStyle([$options.barStyle]),
                ref: "u-scroll-list__indicator__line__bar"
              }, null, 8, ["style"])
            ]),
            _: 1
          }, 8, ["style"])
        ]),
        _: 1
      }, 8, ["style"]), [
        [vShow, _ctx.indicator]
      ])
    ]),
    _: 3
  }, 512);
}
if (typeof block0 === "function")
  block0(_sfc_main);
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-c18514be"]]);
export {
  index as default
};
