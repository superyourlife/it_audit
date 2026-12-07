import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, k as renderSlot, j as createCommentVNode, n as normalizeStyle, l as createElementBlock, p as renderList, f as createTextVNode, t as toDisplayString, F as Fragment, h as withModifiers, z as normalizeClass, i as index$h, S as ScrollView, q as index$j } from "./index.11e532eb.js";
import "./scroll-view.29370e9b.js";
import "./text.99ce2b32.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 右边锚点非激活的颜色
  inactiveColor: {
    type: String,
    default: _props.indexList.inactiveColor
  },
  // 右边锚点激活的颜色
  activeColor: {
    type: String,
    default: _props.indexList.activeColor
  },
  // 索引字符列表，数组形式
  indexList: {
    type: Array,
    default: _props.indexList.indexList
  },
  // 是否开启锚点自动吸顶
  sticky: {
    type: Boolean,
    default: _props.indexList.sticky
  },
  // 自定义导航栏的高度
  customNavHeight: {
    type: [String, Number],
    default: _props.indexList.customNavHeight
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const indexList = () => {
  const indexList2 = [];
  const charCodeOfA = "A".charCodeAt(0);
  for (let i = 0; i < 26; i++) {
    indexList2.push(String.fromCharCode(charCodeOfA + i));
  }
  return indexList2;
};
const _sfc_main = {
  name: "u-index-list",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      // 当前正在被选中的字母索引
      activeIndex: -1,
      touchmoveIndex: 1,
      // 索引字母的信息
      letterInfo: {
        height: 0,
        itemHeight: 0,
        top: 0
      },
      // 设置字母指示器的高度，后面为了让指示器跟随字母，并将尖角部分指向字母的中部，需要依赖此值
      indicatorHeight: 50,
      // 字母放大指示器的top值，为了让其指向当前激活的字母
      // indicatorTop: 0
      // 当前是否正在被触摸状态
      touching: false,
      // 滚动条顶部top值
      scrollTop: 0,
      // scroll-view的高度
      scrollViewHeight: 0,
      // 系统信息
      sys: uni.$koca.sys(),
      scrolling: false,
      scrollIntoView: ""
    };
  },
  computed: {
    // 如果有传入外部的indexList锚点数组则使用，否则使用内部生成A-Z字母
    uIndexList() {
      return this.indexList.length ? this.indexList : indexList();
    },
    // 字母放大指示器的top值，为了让其指向当前激活的字母
    indicatorTop() {
      const { top, itemHeight } = this.letterInfo;
      return Math.floor(
        top + itemHeight * this.activeIndex + itemHeight / 2 - this.indicatorHeight / 2
      );
    }
  },
  watch: {
    // 监听字母索引的变化，重新设置尺寸
    uIndexList: {
      immediate: true,
      handler() {
        uni.$koca.sleep().then(() => {
          this.setIndexListLetterInfo();
        });
      }
    }
  },
  created() {
    this.children = [];
    this.anchors = [];
    this.init();
  },
  mounted() {
    this.setIndexListLetterInfo();
  },
  methods: {
    init() {
      this.scrollViewHeight = this.sys.windowHeight - this.customNavHeight;
    },
    // 索引列表被触摸
    touchStart(e) {
      const touchStart = e.changedTouches[0];
      if (!touchStart)
        return;
      this.touching = true;
      const { pageY } = touchStart;
      const currentIndex = this.getIndexListLetter(pageY);
      this.setValueForTouch(currentIndex);
    },
    // 索引字母列表被触摸滑动中
    touchMove(e) {
      let touchMove = e.changedTouches[0];
      if (!touchMove)
        return;
      if (!this.touching) {
        this.touching = true;
      }
      const { pageY } = touchMove;
      const currentIndex = this.getIndexListLetter(pageY);
      this.setValueForTouch(currentIndex);
    },
    // 触摸结束
    touchEnd(e) {
      uni.$koca.sleep(300).then(() => {
        this.touching = false;
      });
    },
    // 获取索引列表的尺寸以及单个字符的尺寸信息
    getIndexListLetterRect() {
      return new Promise((resolve) => {
        this.$uGetRect(".u-index-list__letter").then((size) => {
          resolve(size);
        });
      });
    },
    // 设置indexList索引的尺寸信息
    setIndexListLetterInfo() {
      this.getIndexListLetterRect().then((size) => {
        const { height } = size;
        const sys = uni.$koca.sys();
        const windowHeight = sys.windowHeight;
        let customNavHeight = 0;
        if (this.customNavHeight == 0) {
          customNavHeight = sys.windowTop;
        } else {
          customNavHeight = uni.$koca.getPx(this.customNavHeight);
        }
        this.letterInfo = {
          height,
          // 为了让字母列表对屏幕绝对居中，让其对导航栏进行修正，也即往上偏移导航栏的一半高度
          top: (windowHeight - height) / 2 + customNavHeight / 2,
          itemHeight: Math.floor(height / this.uIndexList.length)
        };
        console.log(this.letterInfo);
      });
    },
    // 获取当前被触摸的索引字母
    getIndexListLetter(pageY) {
      const { top, height, itemHeight } = this.letterInfo;
      pageY += uni.$koca.sys().windowTop;
      if (pageY < top) {
        return 0;
      } else if (pageY >= top + height) {
        return this.uIndexList.length - 1;
      } else {
        return Math.floor((pageY - top) / itemHeight);
      }
    },
    // 设置各项由触摸而导致变化的值
    setValueForTouch(currentIndex) {
      if (currentIndex === this.activeIndex)
        return;
      this.activeIndex = currentIndex;
      this.scrollIntoView = `u-index-item-${this.uIndexList[currentIndex].charCodeAt(0)}`;
    },
    getHeaderRect() {
      return new Promise((resolve) => {
        dom.getComponentRect(this.$refs.header, (res) => {
          resolve(res.size);
        });
      });
    },
    // scroll-view的滚动事件
    async scrollHandler(e) {
      if (this.touching || this.scrolling)
        return;
      this.scrolling = true;
      uni.$koca.sleep(10).then(() => {
        this.scrolling = false;
      });
      let scrollTop = 0;
      const len = this.children.length;
      let children = this.children;
      this.anchors;
      scrollTop = e.detail.scrollTop;
      for (let i = 0; i < len; i++) {
        const item = children[i], nextItem = children[i + 1];
        if (scrollTop <= children[0].top || scrollTop >= children[len - 1].top + children[len - 1].height) {
          this.activeIndex = -1;
          break;
        } else if (!nextItem) {
          this.activeIndex = len - 1;
          break;
        } else if (scrollTop > item.top && scrollTop < nextItem.top) {
          this.activeIndex = i;
          break;
        }
      }
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  const _component_v_uni_scroll_view = ScrollView;
  const _component_v_uni_text = index$j;
  const _component_kui_transition = resolveComponent("kui-transition");
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-index-list" }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_scroll_view, {
        scrollTop: $data.scrollTop,
        scrollIntoView: $data.scrollIntoView,
        "offset-accuracy": 1,
        style: normalizeStyle({
          maxHeight: _ctx.$koca.getPx($data.scrollViewHeight, true)
        }),
        "scroll-y": "",
        onScroll: $options.scrollHandler,
        ref: "uList"
      }, {
        default: withCtx(() => [
          _ctx.$slots.header ? (openBlock(), createBlock(_component_v_uni_view, { key: 0 }, {
            default: withCtx(() => [
              renderSlot(_ctx.$slots, "header", {}, void 0, true)
            ]),
            _: 3
          })) : createCommentVNode("", true),
          renderSlot(_ctx.$slots, "default", {}, void 0, true),
          _ctx.$slots.footer ? (openBlock(), createBlock(_component_v_uni_view, { key: 1 }, {
            default: withCtx(() => [
              renderSlot(_ctx.$slots, "footer", {}, void 0, true)
            ]),
            _: 3
          })) : createCommentVNode("", true)
        ]),
        _: 3
      }, 8, ["scrollTop", "scrollIntoView", "style", "onScroll"]),
      createVNode(_component_v_uni_view, {
        class: "u-index-list__letter",
        ref: "u-index-list__letter",
        style: normalizeStyle({ top: _ctx.$koca.getPx($data.letterInfo.top || 100, true) }),
        onTouchstart: $options.touchStart,
        onTouchmove: withModifiers($options.touchMove, ["stop", "prevent"]),
        onTouchend: withModifiers($options.touchEnd, ["stop", "prevent"]),
        onTouchcancel: withModifiers($options.touchEnd, ["stop", "prevent"])
      }, {
        default: withCtx(() => [
          (openBlock(true), createElementBlock(Fragment, null, renderList($options.uIndexList, (item, index2) => {
            return openBlock(), createBlock(_component_v_uni_view, {
              class: "u-index-list__letter__item",
              key: index2,
              style: normalizeStyle({
                backgroundColor: $data.activeIndex === index2 ? _ctx.activeColor : "transparent"
              })
            }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_text, {
                  class: "u-index-list__letter__item__index",
                  style: normalizeStyle({ color: $data.activeIndex === index2 ? "#fff" : _ctx.inactiveColor })
                }, {
                  default: withCtx(() => [
                    createTextVNode(toDisplayString(item), 1)
                  ]),
                  _: 2
                }, 1032, ["style"])
              ]),
              _: 2
            }, 1032, ["style"]);
          }), 128))
        ]),
        _: 1
      }, 8, ["style", "onTouchstart", "onTouchmove", "onTouchend", "onTouchcancel"]),
      createVNode(_component_kui_transition, {
        mode: "fade",
        show: $data.touching,
        customStyle: {
          position: "fixed",
          right: "50px",
          top: _ctx.$koca.getPx($options.indicatorTop, true),
          zIndex: 2
        }
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, {
            class: normalizeClass(["u-index-list__indicator", ["u-index-list__indicator--show"]]),
            style: normalizeStyle({
              height: _ctx.$koca.getPx($data.indicatorHeight, true),
              width: _ctx.$koca.getPx($data.indicatorHeight, true)
            })
          }, {
            default: withCtx(() => [
              createVNode(_component_v_uni_text, { class: "u-index-list__indicator__text" }, {
                default: withCtx(() => [
                  createTextVNode(toDisplayString($options.uIndexList[$data.activeIndex]), 1)
                ]),
                _: 1
              })
            ]),
            _: 1
          }, 8, ["style"])
        ]),
        _: 1
      }, 8, ["show", "customStyle"])
    ]),
    _: 3
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-8974de44"]]);
export {
  index as default
};
