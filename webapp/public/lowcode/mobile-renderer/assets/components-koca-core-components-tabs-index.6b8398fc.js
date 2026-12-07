import "./text.99ce2b32.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, k as renderSlot, l as createElementBlock, p as renderList, z as normalizeClass, n as normalizeStyle, f as createTextVNode, t as toDisplayString, F as Fragment, q as index$j, i as index$h, S as ScrollView } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import "./scroll-view.29370e9b.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 滑块的移动过渡时间，单位ms
  duration: {
    type: Number,
    default: _props.tabs.duration
  },
  // tabs标签数组
  list: {
    type: Array,
    default: _props.tabs.list
  },
  // 滑块颜色
  lineColor: {
    type: String,
    default: _props.tabs.lineColor
  },
  // 菜单选择中时的样式
  activeStyle: {
    type: [String, Object],
    default: _props.tabs.activeStyle
  },
  // 菜单非选中时的样式
  inactiveStyle: {
    type: [String, Object],
    default: _props.tabs.inactiveStyle
  },
  // 滑块长度
  lineWidth: {
    type: [String, Number],
    default: _props.tabs.lineWidth
  },
  // 滑块高度
  lineHeight: {
    type: [String, Number],
    default: _props.tabs.lineHeight
  },
  // 滑块背景显示大小，当滑块背景设置为图片时使用
  lineBgSize: {
    type: String,
    default: _props.tabs.lineBgSize
  },
  // item 对齐方式. left/center/right
  itemAlign: {
    type: String,
    default: _props.tabs.itemAlign
  },
  // 菜单item的样式
  itemStyle: {
    type: [String, Object],
    default: _props.tabs.itemStyle
  },
  // 菜单是否可滚动
  scrollable: {
    type: Boolean,
    default: _props.tabs.scrollable
  },
  // 当前选中标签的索引
  current: {
    type: [Number, String],
    default: _props.tabs.current
  },
  // 默认读取的键名
  keyName: {
    type: String,
    default: _props.tabs.keyName
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-tabs",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      firstTime: true,
      scrollLeft: 0,
      scrollViewWidth: 0,
      lineOffsetLeft: 0,
      tabsRect: {
        left: 0
      },
      innerCurrent: 0,
      moving: false
    };
  },
  watch: {
    current: {
      immediate: true,
      handler(newValue, oldValue) {
        if (newValue !== this.innerCurrent) {
          this.innerCurrent = newValue;
          this.$nextTick(() => {
            this.resize();
          });
        }
      }
    },
    // list变化时，重新渲染list各项信息
    list() {
      this.$nextTick(() => {
        this.resize();
      });
    }
  },
  computed: {
    textStyle() {
      return (index2) => {
        const style = {};
        const customeStyle = index2 === this.innerCurrent ? uni.$koca.addStyle(this.activeStyle) : uni.$koca.addStyle(
          this.inactiveStyle
        );
        if (this.list[index2].disabled) {
          style.color = "#c8c9cc";
        }
        return uni.$koca.deepMerge(customeStyle, style);
      };
    },
    propsBadge() {
      return uni.$koca._props.badge;
    }
  },
  async mounted() {
    this.init();
  },
  methods: {
    setLineLeft() {
      const tabItem = this.list[this.innerCurrent];
      if (!tabItem) {
        return;
      }
      let lineOffsetLeft = this.list.slice(0, this.innerCurrent).reduce((total, curr) => total + curr.rect.width, 0);
      const lineWidth = uni.$koca.getPx(uni.$koca.addUnit(this.lineWidth));
      const padding = uni.$koca.getPx(uni.$koca.addUnit(11));
      if (this.itemAlign == "left") {
        this.lineOffsetLeft = lineOffsetLeft + (tabItem.rect.width - lineWidth) / 2 - padding;
      } else if (this.itemAlign == "right") {
        this.lineOffsetLeft = lineOffsetLeft + (tabItem.rect.width - lineWidth) / 2 + padding;
      } else {
        this.lineOffsetLeft = lineOffsetLeft + (tabItem.rect.width - lineWidth) / 2;
      }
      if (this.firstTime) {
        setTimeout(() => {
          this.firstTime = false;
        }, 10);
      }
    },
    // nvue下设置滑块的位置
    animation(x, duration = 0) {
    },
    // 点击某一个标签
    clickHandler(item, index2) {
      this.$emit("clicked", {
        ...item,
        index: index2
      });
      if (item.disabled)
        return;
      this.innerCurrent = index2;
      this.resize();
      this.$emit("change", {
        ...item,
        index: index2
      });
    },
    init() {
      uni.$koca.sleep().then(() => {
        this.resize();
      });
    },
    setScrollLeft() {
      const tabRect = this.list[this.innerCurrent];
      const offsetLeft = this.list.slice(0, this.innerCurrent).reduce((total, curr) => {
        return total + curr.rect.width;
      }, 0);
      const windowWidth = uni.$koca.sys().windowWidth;
      let scrollLeft = offsetLeft - (this.tabsRect.width - tabRect.rect.width) / 2 - (windowWidth - this.tabsRect.right) / 2 + this.tabsRect.left / 2;
      scrollLeft = Math.min(scrollLeft, this.scrollViewWidth - this.tabsRect.width);
      this.scrollLeft = Math.max(0, scrollLeft);
    },
    // 获取所有标签的尺寸
    resize() {
      if (this.list.length === 0) {
        return;
      }
      Promise.all([this.getTabsRect(), this.getAllItemRect()]).then(([tabsRect, itemRect = []]) => {
        this.tabsRect = tabsRect;
        this.scrollViewWidth = 0;
        itemRect.map((item, index2) => {
          this.scrollViewWidth += item.width;
          this.list[index2].rect = item;
        });
        this.setLineLeft();
        this.setScrollLeft();
      });
    },
    // 获取导航菜单的尺寸
    getTabsRect() {
      return new Promise((resolve) => {
        this.queryRect("u-tabs__wrapper__scroll-view").then((size) => resolve(size));
      });
    },
    // 获取所有标签的尺寸
    getAllItemRect() {
      return new Promise((resolve) => {
        const promiseAllArr = this.list.map((item, index2) => this.queryRect(
          `u-tabs__wrapper__nav__item-${index2}`,
          true
        ));
        Promise.all(promiseAllArr).then((sizes) => resolve(sizes));
      });
    },
    // 获取各个标签的尺寸
    queryRect(el, item) {
      return new Promise((resolve) => {
        this.$uGetRect(`.${el}`).then((size) => {
          resolve(size);
        });
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  const _component_kui_badge = resolveComponent("kui-badge");
  const _component_v_uni_view = index$h;
  const _component_v_uni_scroll_view = ScrollView;
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-tabs" }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "u-tabs__wrapper" }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "left", {}, void 0, true),
          createVNode(_component_v_uni_view, { class: "u-tabs__wrapper__scroll-view-wrapper" }, {
            default: withCtx(() => [
              createVNode(_component_v_uni_scroll_view, {
                "scroll-x": _ctx.scrollable,
                "scroll-left": $data.scrollLeft,
                "scroll-with-animation": "",
                class: "u-tabs__wrapper__scroll-view",
                "show-scrollbar": false,
                ref: "u-tabs__wrapper__scroll-view"
              }, {
                default: withCtx(() => [
                  createVNode(_component_v_uni_view, {
                    class: "u-tabs__wrapper__nav",
                    ref: "u-tabs__wrapper__nav"
                  }, {
                    default: withCtx(() => [
                      (openBlock(true), createElementBlock(Fragment, null, renderList(_ctx.list, (item, index2) => {
                        return openBlock(), createBlock(_component_v_uni_view, {
                          class: normalizeClass(["u-tabs__wrapper__nav__item", [`u-tabs__wrapper__nav__item-${index2}`, item.disabled && "u-tabs__wrapper__nav__item--disabled"]]),
                          key: index2,
                          onClick: ($event) => $options.clickHandler(item, index2),
                          ref_for: true,
                          ref: `u-tabs__wrapper__nav__item-${index2}`,
                          style: normalizeStyle([_ctx.$koca.addStyle(_ctx.itemStyle), { flex: _ctx.scrollable ? "" : 1, padding: `0 ${_ctx.itemAlign == "right" ? "0" : "11px"} 0 ${_ctx.itemAlign == "left" ? "0" : "11px"}` }])
                        }, {
                          default: withCtx(() => [
                            createVNode(_component_v_uni_text, {
                              class: normalizeClass([[item.disabled && "u-tabs__wrapper__nav__item__text--disabled"], "u-tabs__wrapper__nav__item__text"]),
                              style: normalizeStyle([$options.textStyle(index2)])
                            }, {
                              default: withCtx(() => [
                                createTextVNode(toDisplayString(item[_ctx.keyName]), 1)
                              ]),
                              _: 2
                            }, 1032, ["class", "style"]),
                            createVNode(_component_kui_badge, {
                              show: !!(item.badge && (item.badge.show || item.badge.isDot || item.badge.value)),
                              isDot: item.badge && item.badge.isDot || $options.propsBadge.isDot,
                              value: item.badge && item.badge.value || $options.propsBadge.value,
                              max: item.badge && item.badge.max || $options.propsBadge.max,
                              type: item.badge && item.badge.type || $options.propsBadge.type,
                              showZero: item.badge && item.badge.showZero || $options.propsBadge.showZero,
                              bgColor: item.badge && item.badge.bgColor || $options.propsBadge.bgColor,
                              color: item.badge && item.badge.color || $options.propsBadge.color,
                              shape: item.badge && item.badge.shape || $options.propsBadge.shape,
                              numberType: item.badge && item.badge.numberType || $options.propsBadge.numberType,
                              inverted: item.badge && item.badge.inverted || $options.propsBadge.inverted,
                              customStyle: "margin-left: 4px;"
                            }, null, 8, ["show", "isDot", "value", "max", "type", "showZero", "bgColor", "color", "shape", "numberType", "inverted"])
                          ]),
                          _: 2
                        }, 1032, ["onClick", "style", "class"]);
                      }), 128)),
                      createVNode(_component_v_uni_view, {
                        class: "u-tabs__wrapper__nav__line",
                        ref: "u-tabs__wrapper__nav__line",
                        style: normalizeStyle([{
                          width: _ctx.$koca.addUnit(_ctx.lineWidth),
                          transform: `translate(${$data.lineOffsetLeft}px)`,
                          transitionDuration: `${$data.firstTime ? 0 : _ctx.duration}ms`,
                          height: _ctx.$koca.addUnit(_ctx.lineHeight),
                          background: _ctx.lineColor,
                          backgroundSize: _ctx.lineBgSize
                        }])
                      }, null, 8, ["style"])
                    ]),
                    _: 1
                  }, 512)
                ]),
                _: 1
              }, 8, ["scroll-x", "scroll-left"])
            ]),
            _: 1
          }),
          renderSlot(_ctx.$slots, "right", {}, void 0, true)
        ]),
        _: 3
      })
    ]),
    _: 3
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-1ccfdb2d"]]);
export {
  index as default
};
