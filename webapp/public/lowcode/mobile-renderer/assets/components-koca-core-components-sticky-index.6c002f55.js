import { _ as _props, g as mixin, ar as createIntersectionObserver, a as openBlock, c as createBlock, b as withCtx, e as createVNode, k as renderSlot, n as normalizeStyle, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 吸顶容器到顶部某个距离的时候，进行吸顶，在H5平台，NavigationBar为44px
  offsetTop: {
    type: [String, Number],
    default: _props.sticky.offsetTop
  },
  // 自定义导航栏的高度
  customNavHeight: {
    type: [String, Number],
    // H5端的导航栏属于“自定义”导航栏的范畴，因为它是非原生的，与普通元素一致
    default: 88
  },
  // 是否开启吸顶功能
  disabled: {
    type: Boolean,
    default: _props.sticky.disabled
  },
  // 吸顶区域的背景颜色
  bgColor: {
    type: String,
    default: _props.sticky.bgColor
  },
  // z-index值
  zIndex: {
    type: [String, Number],
    default: _props.sticky.zIndex
  },
  // 列表中的索引值
  index: {
    type: [String, Number],
    default: _props.sticky.index
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-sticky",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      cssSticky: false,
      // 是否使用css的sticky实现
      stickyTop: 0,
      // 吸顶的top值，因为可能受自定义导航栏影响，最终的吸顶值非offsetTop值
      elId: uni.$koca.guid(),
      left: 0,
      // js模式时，吸顶的内容因为处于postition: fixed模式，为了和原来保持一致的样式，需要记录并重新设置它的left，height，width属性
      width: "auto",
      height: "auto",
      fixed: false
      // js模式时，是否处于吸顶模式
    };
  },
  computed: {
    style() {
      const style = {};
      if (!this.disabled) {
        if (this.cssSticky) {
          style.position = "sticky";
          style.zIndex = this.uZindex;
          style.top = uni.$koca.addUnit(this.stickyTop);
        } else {
          style.height = this.fixed ? this.height + "px" : "auto";
        }
      } else {
        style.position = "static";
      }
      style.backgroundColor = this.bgColor;
      return uni.$koca.deepMerge(uni.$koca.addStyle(this.customStyle), style);
    },
    // 吸顶内容的样式
    stickyContent() {
      const style = {};
      if (!this.cssSticky) {
        style.position = this.fixed ? "fixed" : "static";
        style.top = this.stickyTop + "px";
        style.left = this.left + "px";
        style.width = this.width == "auto" ? "auto" : this.width + "px";
        style.zIndex = this.uZindex;
      }
      return style;
    },
    uZindex() {
      return this.zIndex ? this.zIndex : uni.$koca.zIndex.sticky;
    }
  },
  mounted() {
    this.init();
  },
  methods: {
    init() {
      this.getStickyTop();
      this.checkSupportCssSticky();
      if (!this.cssSticky) {
        !this.disabled && this.initObserveContent();
      }
    },
    initObserveContent() {
      this.$uGetRect("#" + this.elId).then((res) => {
        this.height = res.height;
        this.left = res.left;
        this.width = res.width;
        this.$nextTick(() => {
          this.observeContent();
        });
      });
    },
    observeContent() {
      this.disconnectObserver("contentObserver");
      const contentObserver = createIntersectionObserver({
        // 检测的区间范围
        thresholds: [0.95, 0.98, 1]
      });
      contentObserver.relativeToViewport({
        top: -this.stickyTop
      });
      contentObserver.observe(`#${this.elId}`, (res) => {
        this.setFixed(res.boundingClientRect.top);
      });
      this.contentObserver = contentObserver;
    },
    setFixed(top) {
      const fixed = top <= this.stickyTop;
      this.fixed = fixed;
    },
    disconnectObserver(observerName) {
      const observer = this[observerName];
      observer && observer.disconnect();
    },
    getStickyTop() {
      this.stickyTop = uni.$koca.getPx(this.offsetTop) + uni.$koca.getPx(this.customNavHeight);
    },
    async checkSupportCssSticky() {
      if (this.checkCssStickyForH5()) {
        this.cssSticky = true;
      }
      if (uni.$koca.os() === "android" && Number(uni.$koca.sys().system) > 8) {
        this.cssSticky = true;
      }
      if (uni.$koca.os() === "ios") {
        this.cssSticky = true;
      }
    },
    // 在APP和微信小程序上，通过uni.createSelectorQuery可以判断是否支持css sticky
    checkComputedStyle() {
    },
    // H5通过创建元素的形式嗅探是否支持css sticky
    // 判断浏览器是否支持sticky属性
    checkCssStickyForH5() {
      const vendorList = ["", "-webkit-", "-ms-", "-moz-", "-o-"], vendorListLength = vendorList.length, stickyElement = document.createElement("div");
      for (let i = 0; i < vendorListLength; i++) {
        stickyElement.style.position = vendorList[i] + "sticky";
        if (stickyElement.style.position !== "") {
          return true;
        }
      }
      return false;
    }
  },
  beforeDestroy() {
    this.disconnectObserver("contentObserver");
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-sticky",
    id: $data.elId,
    style: normalizeStyle([$options.style])
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        style: normalizeStyle([$options.stickyContent]),
        class: "u-sticky__content"
      }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "default", {}, void 0, true)
        ]),
        _: 3
      }, 8, ["style"])
    ]),
    _: 3
  }, 8, ["id", "style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-51f85488"]]);
export {
  index as default
};
