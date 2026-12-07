import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, e as createVNode, k as renderSlot, n as normalizeStyle, i as index$h, S as ScrollView } from "./index.11e532eb.js";
import "./scroll-view.29370e9b.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 控制是否出现滚动条，仅nvue有效
  showScrollbar: {
    type: Boolean,
    default: _props.list.showScrollbar
  },
  // 距底部多少时触发scrolltolower事件
  lowerThreshold: {
    type: [String, Number],
    default: _props.list.lowerThreshold
  },
  // 距顶部多少时触发scrolltoupper事件，非nvue有效
  upperThreshold: {
    type: [String, Number],
    default: _props.list.upperThreshold
  },
  // 设置竖向滚动条位置
  scrollTop: {
    type: [String, Number],
    default: _props.list.scrollTop
  },
  // 控制 onscroll 事件触发的频率，仅nvue有效
  offsetAccuracy: {
    type: [String, Number],
    default: _props.list.offsetAccuracy
  },
  // 启用 flexbox 布局。开启后，当前节点声明了display: flex就会成为flex container，并作用于其孩子节点，仅微信小程序有效
  enableFlex: {
    type: Boolean,
    default: _props.list.enableFlex
  },
  // 是否按分页模式显示List，默认值false
  pagingEnabled: {
    type: Boolean,
    default: _props.list.pagingEnabled
  },
  // 是否允许List滚动
  scrollable: {
    type: Boolean,
    default: _props.list.scrollable
  },
  // 值应为某子元素id（id不能以数字开头）
  scrollIntoView: {
    type: String,
    default: _props.list.scrollIntoView
  },
  // 在设置滚动条位置时使用动画过渡
  scrollWithAnimation: {
    type: Boolean,
    default: _props.list.scrollWithAnimation
  },
  // iOS点击顶部状态栏、安卓双击标题栏时，滚动条返回顶部，只对微信小程序有效
  enableBackToTop: {
    type: Boolean,
    default: _props.list.enableBackToTop
  },
  // 列表的高度
  height: {
    type: [String, Number],
    default: _props.list.height
  },
  // 列表宽度
  width: {
    type: [String, Number],
    default: _props.list.width
  },
  // 列表前后预渲染的屏数，1代表一个屏幕的高度，1.5代表1个半屏幕高度
  preLoadScreen: {
    type: [String, Number],
    default: _props.list.preLoadScreen
  }
  // vue下，是否开启虚拟列表
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-list",
  mixins: [mpMixin, mixin],
  props,
  watch: {
    scrollIntoView(n) {
      this.scrollIntoViewById(n);
    }
  },
  data() {
    return {
      // 记录内部滚动的距离
      innerScrollTop: 0,
      // vue下，scroll-view在上拉加载时的偏移值
      offset: 0,
      sys: uni.$koca.sys()
    };
  },
  computed: {
    listStyle() {
      const style = {}, addUnit = uni.$koca.addUnit;
      if (this.width != 0)
        style.width = addUnit(this.width);
      if (this.height != 0)
        style.height = addUnit(this.height);
      if (!style.height)
        style.height = addUnit(this.sys.windowHeight, "px");
      return uni.$koca.deepMerge(style, uni.$koca.addStyle(this.customStyle));
    }
  },
  provide() {
    return {
      uList: this
    };
  },
  created() {
    this.refs = [];
    this.children = [];
    this.anchors = [];
  },
  mounted() {
  },
  methods: {
    updateOffsetFromChild(top) {
      this.offset = top;
    },
    onScroll(e) {
      let scrollTop = 0;
      scrollTop = e.detail.scrollTop;
      this.innerScrollTop = scrollTop;
      this.$emit("scroll", Math.abs(scrollTop));
    },
    scrollIntoViewById(id) {
    },
    // 滚动到底部触发事件
    scrolltolower(e) {
      uni.$koca.sleep(30).then(() => {
        this.$emit("scrolltolower");
      });
    },
    // 滚动到底部时触发，非nvue有效
    scrolltoupper(e) {
      uni.$koca.sleep(30).then(() => {
        this.$emit("scrolltoupper");
        this.offset = 0;
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  const _component_v_uni_scroll_view = ScrollView;
  return openBlock(), createBlock(_component_v_uni_scroll_view, {
    class: "u-list",
    "scroll-into-view": _ctx.scrollIntoView,
    style: normalizeStyle([$options.listStyle]),
    "scroll-y": "",
    "scroll-top": Number(_ctx.scrollTop),
    "lower-threshold": Number(_ctx.lowerThreshold),
    "upper-threshold": Number(_ctx.upperThreshold),
    "show-scrollbar": _ctx.showScrollbar,
    "enable-back-to-top": _ctx.enableBackToTop,
    "scroll-with-animation": _ctx.scrollWithAnimation,
    onScroll: $options.onScroll,
    onScrolltolower: $options.scrolltolower,
    onScrolltoupper: $options.scrolltoupper
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, null, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "default", {}, void 0, true)
        ]),
        _: 3
      })
    ]),
    _: 3
  }, 8, ["scroll-into-view", "style", "scroll-top", "lower-threshold", "upper-threshold", "show-scrollbar", "enable-back-to-top", "scroll-with-animation", "onScroll", "onScrolltolower", "onScrolltoupper"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-535cdd8c"]]);
export {
  index as default
};
