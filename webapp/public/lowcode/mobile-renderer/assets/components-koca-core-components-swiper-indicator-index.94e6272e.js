import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, z as normalizeClass, n as normalizeStyle, e as createVNode, j as createCommentVNode, l as createElementBlock, p as renderList, F as Fragment, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 轮播的长度
  length: {
    type: [String, Number],
    default: _props.swiperIndicator.length
  },
  // 当前处于活动状态的轮播的索引
  current: {
    type: [String, Number],
    default: _props.swiperIndicator.current
  },
  // 指示器非激活颜色
  indicatorActiveColor: {
    type: String,
    default: _props.swiperIndicator.indicatorActiveColor
  },
  // 指示器的激活颜色
  indicatorInactiveColor: {
    type: String,
    default: _props.swiperIndicator.indicatorInactiveColor
  },
  // 指示器模式，line-线型，dot-点型
  indicatorMode: {
    type: String,
    default: _props.swiperIndicator.indicatorMode
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-swiper-indicator",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      lineWidth: 22
    };
  },
  computed: {
    // 指示器为线型的样式
    lineStyle() {
      let style = {};
      style.width = uni.$koca.addUnit(this.lineWidth);
      style.transform = `translateX(${uni.$koca.addUnit(
        this.current * this.lineWidth
      )})`;
      style.backgroundColor = this.indicatorActiveColor;
      return style;
    },
    // 指示器为点型的样式
    dotStyle() {
      return (index2) => {
        let style = {};
        style.backgroundColor = index2 === this.current ? this.indicatorActiveColor : this.indicatorInactiveColor;
        return style;
      };
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-swiper-indicator" }, {
    default: withCtx(() => [
      _ctx.indicatorMode === "line" ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 0,
        class: normalizeClass(["u-swiper-indicator__wrapper", [`u-swiper-indicator__wrapper--${_ctx.indicatorMode}`]]),
        style: normalizeStyle({
          width: _ctx.$koca.addUnit($data.lineWidth * _ctx.length),
          backgroundColor: _ctx.indicatorInactiveColor
        })
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, {
            class: "u-swiper-indicator__wrapper--line__bar",
            style: normalizeStyle([$options.lineStyle])
          }, null, 8, ["style"])
        ]),
        _: 1
      }, 8, ["class", "style"])) : createCommentVNode("", true),
      _ctx.indicatorMode === "dot" ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 1,
        class: "u-swiper-indicator__wrapper"
      }, {
        default: withCtx(() => [
          (openBlock(true), createElementBlock(Fragment, null, renderList(_ctx.length, (item, index2) => {
            return openBlock(), createBlock(_component_v_uni_view, {
              class: normalizeClass(["u-swiper-indicator__wrapper__dot", [
                index2 === _ctx.current && "u-swiper-indicator__wrapper__dot--active"
              ]]),
              key: index2,
              style: normalizeStyle([$options.dotStyle(index2)])
            }, null, 8, ["class", "style"]);
          }), 128))
        ]),
        _: 1
      })) : createCommentVNode("", true)
    ]),
    _: 1
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-30f77689"]]);
export {
  index as default
};
