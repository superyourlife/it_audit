import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, l as createElementBlock, p as renderList, z as normalizeClass, h as withModifiers, n as normalizeStyle, j as createCommentVNode, F as Fragment, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 用于v-model双向绑定选中的星星数量
  value: {
    type: [String, Number],
    default: _props.rate.value
  },
  // 要显示的星星数量
  count: {
    type: [String, Number],
    default: _props.rate.count
  },
  // 是否不可选中
  disabled: {
    type: Boolean,
    default: _props.rate.disabled
  },
  // 是否只读
  readonly: {
    type: Boolean,
    default: _props.rate.readonly
  },
  // 星星的大小，单位px
  size: {
    type: [String, Number],
    default: _props.rate.size
  },
  // 未选中时的颜色
  inactiveColor: {
    type: String,
    default: _props.rate.inactiveColor
  },
  // 选中的颜色
  activeColor: {
    type: String,
    default: _props.rate.activeColor
  },
  // 星星之间的间距，单位px
  gutter: {
    type: [String, Number],
    default: _props.rate.gutter
  },
  // 最少能选择的星星个数
  minCount: {
    type: [String, Number],
    default: _props.rate.minCount
  },
  // 是否允许半星
  allowHalf: {
    type: Boolean,
    default: _props.rate.allowHalf
  },
  // 选中时的图标(星星)
  activeIcon: {
    type: String,
    default: _props.rate.activeIcon
  },
  // 未选中时的图标(星星)
  inactiveIcon: {
    type: String,
    default: _props.rate.inactiveIcon
  },
  // 是否可以通过滑动手势选择评分
  touchable: {
    type: Boolean,
    default: _props.rate.touchable
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-rate",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      // 生成一个唯一id，否则一个页面多个评分组件，会造成冲突
      elId: uni.$koca.guid(),
      elClass: uni.$koca.guid(),
      rateBoxLeft: 0,
      // 评分盒子左边到屏幕左边的距离，用于滑动选择时计算距离
      activeIndex: this.value,
      rateWidth: 0,
      // 每个星星的宽度
      // 标识是否正在滑动，由于iOS事件上touch比click先触发，导致快速滑动结束后，接着触发click，导致事件混乱而出错
      moving: false
    };
  },
  watch: {
    value(val) {
      this.activeIndex = val;
    },
    activeIndex: "emitEvent"
  },
  methods: {
    init() {
      uni.$koca.sleep().then(() => {
        this.getRateItemRect();
        this.getRateIconWrapRect();
      });
    },
    // 获取评分组件盒子的布局信息
    async getRateItemRect() {
      await uni.$koca.sleep();
      this.$uGetRect("#" + this.elId).then((res) => {
        this.rateBoxLeft = res.left;
      });
    },
    // 获取单个星星的尺寸
    getRateIconWrapRect() {
      this.$uGetRect("." + this.elClass).then((res) => {
        this.rateWidth = res.width;
      });
    },
    // 手指滑动
    touchMove(e) {
      if (!this.touchable) {
        return;
      }
      this.preventEvent(e);
      const x = e.changedTouches[0].pageX;
      this.getActiveIndex(x);
    },
    // 停止滑动
    touchEnd(e) {
      if (!this.touchable) {
        return;
      }
      this.preventEvent(e);
      const x = e.changedTouches[0].pageX;
      this.getActiveIndex(x);
    },
    // 通过点击，直接选中
    clickHandler(e, index2) {
      if (uni.$koca.os() === "ios" && this.moving) {
        return;
      }
      this.preventEvent(e);
      let x = 0;
      x = e.changedTouches[0].pageX;
      this.getActiveIndex(x, true);
    },
    // 发出事件
    emitEvent() {
      this.$emit("change", this.activeIndex);
      this.$emit("input", this.activeIndex);
    },
    // 获取当前激活的评分图标
    getActiveIndex(x, isClick = false) {
      if (this.disabled || this.readonly) {
        return;
      }
      const allRateWidth = this.rateWidth * this.count + this.rateBoxLeft;
      x = uni.$koca.range(this.rateBoxLeft, allRateWidth, x) - this.rateBoxLeft;
      const distance = x;
      let index2;
      if (this.allowHalf) {
        index2 = Math.floor(distance / this.rateWidth);
        const decimal = distance % this.rateWidth;
        if (decimal <= this.rateWidth / 2 && decimal > 0) {
          index2 += 0.5;
        } else if (decimal > this.rateWidth / 2) {
          index2++;
        }
      } else {
        index2 = Math.floor(distance / this.rateWidth);
        const decimal = distance % this.rateWidth;
        if (isClick) {
          if (decimal > 0)
            index2++;
        } else {
          if (decimal > this.rateWidth / 2)
            index2++;
        }
      }
      this.activeIndex = Math.min(index2, this.count);
      if (this.activeIndex < this.minCount) {
        this.activeIndex = this.minCount;
      }
      setTimeout(() => {
        this.moving = true;
      }, 10);
      setTimeout(() => {
        this.moving = false;
      }, 10);
    }
  },
  mounted() {
    this.init();
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-rate",
    id: $data.elId,
    ref: "u-rate",
    style: normalizeStyle([_ctx.$koca.addStyle(_ctx.customStyle)])
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: "u-rate__content",
        onTouchmove: withModifiers($options.touchMove, ["stop"]),
        onTouchend: withModifiers($options.touchEnd, ["stop"])
      }, {
        default: withCtx(() => [
          (openBlock(true), createElementBlock(Fragment, null, renderList(Number(_ctx.count), (item, index2) => {
            return openBlock(), createBlock(_component_v_uni_view, {
              class: normalizeClass(["u-rate__content__item", [$data.elClass]]),
              key: index2
            }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_view, {
                  class: "u-rate__content__item__icon-wrap",
                  ref_for: true,
                  ref: "u-rate__content__item__icon-wrap",
                  onClick: withModifiers(($event) => $options.clickHandler($event, index2 + 1), ["stop"])
                }, {
                  default: withCtx(() => [
                    createVNode(_component_kui_icon, {
                      name: Math.floor($data.activeIndex) > index2 ? _ctx.activeIcon : _ctx.inactiveIcon,
                      color: _ctx.disabled ? "#c8c9cc" : Math.floor($data.activeIndex) > index2 ? _ctx.activeColor : _ctx.inactiveColor,
                      "custom-style": {
                        padding: `0 ${_ctx.$koca.addUnit(_ctx.gutter / 2)}`
                      },
                      size: _ctx.size
                    }, null, 8, ["name", "color", "custom-style", "size"])
                  ]),
                  _: 2
                }, 1032, ["onClick"]),
                _ctx.allowHalf ? (openBlock(), createBlock(_component_v_uni_view, {
                  key: 0,
                  onClick: withModifiers(($event) => $options.clickHandler($event, index2 + 1), ["stop"]),
                  class: "u-rate__content__item__icon-wrap u-rate__content__item__icon-wrap--half",
                  style: normalizeStyle([
                    {
                      width: _ctx.$koca.addUnit($data.rateWidth / 2)
                    }
                  ]),
                  ref_for: true,
                  ref: "u-rate__content__item__icon-wrap"
                }, {
                  default: withCtx(() => [
                    createVNode(_component_kui_icon, {
                      name: Math.ceil($data.activeIndex) > index2 ? _ctx.activeIcon : _ctx.inactiveIcon,
                      color: _ctx.disabled ? "#c8c9cc" : Math.ceil($data.activeIndex) > index2 ? _ctx.activeColor : _ctx.inactiveColor,
                      "custom-style": {
                        padding: `0 ${_ctx.$koca.addUnit(_ctx.gutter / 2)}`
                      },
                      size: _ctx.size
                    }, null, 8, ["name", "color", "custom-style", "size"])
                  ]),
                  _: 2
                }, 1032, ["onClick", "style"])) : createCommentVNode("", true)
              ]),
              _: 2
            }, 1032, ["class"]);
          }), 128))
        ]),
        _: 1
      }, 8, ["onTouchmove", "onTouchend"])
    ]),
    _: 1
  }, 8, ["id", "style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-5c6546d2"]]);
export {
  index as default
};
