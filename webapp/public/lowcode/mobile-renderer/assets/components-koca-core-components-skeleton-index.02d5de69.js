import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, z as normalizeClass, n as normalizeStyle, j as createCommentVNode, e as createVNode, l as createElementBlock, p as renderList, F as Fragment, k as renderSlot, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 是否展示骨架组件
  loading: {
    type: Boolean,
    default: _props.skeleton.loading
  },
  // 是否开启动画效果
  animate: {
    type: Boolean,
    default: _props.skeleton.animate
  },
  // 段落占位图行数
  rows: {
    type: [String, Number],
    default: _props.skeleton.rows
  },
  // 段落占位图的宽度
  rowsWidth: {
    type: [String, Number, Array],
    default: _props.skeleton.rowsWidth
  },
  // 段落占位图的高度
  rowsHeight: {
    type: [String, Number, Array],
    default: _props.skeleton.rowsHeight
  },
  // 是否展示标题占位图
  title: {
    type: Boolean,
    default: _props.skeleton.title
  },
  // 段落标题的宽度
  titleWidth: {
    type: [String, Number],
    default: _props.skeleton.titleWidth
  },
  // 段落标题的高度
  titleHeight: {
    type: [String, Number],
    default: _props.skeleton.titleHeight
  },
  // 是否展示头像占位图
  avatar: {
    type: Boolean,
    default: _props.skeleton.avatar
  },
  // 头像占位图大小
  avatarSize: {
    type: [String, Number],
    default: _props.skeleton.avatarSize
  },
  // 头像占位图的形状，circle-圆形，square-方形
  avatarShape: {
    type: String,
    default: _props.skeleton.avatarShape
  },
  // 距离头部的距离，单位rpx
  titleMarginTop: {
    type: Number,
    default: _props.skeleton.titleMarginTop
  },
  // 每项距离上一项的距离，单位rpx
  itemMarginTop: {
    type: Number,
    default: _props.skeleton.itemMarginTop
  },
  // 模式，default/grid; 默认为整行从上到下排列
  mode: {
    type: String,
    default: _props.skeleton.mode
  },
  // 段落占位图列数，只在mode===grid时生效
  cols: {
    type: [String, Number],
    default: _props.skeleton.cols
  },
  // 每列中行数，只在mode===grid时生效
  subRows: {
    type: [String, Number],
    default: _props.skeleton.subRows
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-skeleton",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      width: 0
    };
  },
  watch: {
    loading() {
      this.getComponentWidth();
    }
  },
  computed: {
    rowsArray() {
      if (/%$/.test(this.rowsHeight)) {
        uni.$koca.error("rowsHeight参数不支持百分比单位");
      }
      const rows = [];
      for (let i = 0; i < this.rows; i++) {
        let item = {}, rowWidth = uni.$koca.test.array(this.rowsWidth) ? this.rowsWidth[i] || (i === this.row - 1 ? "70%" : "100%") : i === this.rows - 1 ? "70%" : this.rowsWidth, rowHeight = uni.$koca.test.array(this.rowsHeight) ? this.rowsHeight[i] || "18px" : this.rowsHeight;
        item.marginTop = !this.title && i === 0 ? 0 : this.title && i === 0 ? uni.$koca.addUnit(this.titleMarginTop) : uni.$koca.addUnit(this.itemMarginTop);
        item.width = uni.$koca.addUnit(rowWidth);
        item.height = uni.$koca.addUnit(rowHeight);
        rows.push(item);
      }
      return rows;
    },
    subRowsArray() {
      if (/%$/.test(this.rowsHeight)) {
        uni.$koca.error("rowsHeight参数不支持百分比单位");
      }
      const rows = [];
      for (let i = 0; i < this.subRows; i++) {
        let item = {}, rowWidth = uni.$koca.test.array(this.rowsWidth) ? this.rowsWidth[i] || (i === this.row - 1 ? "70%" : "100%") : i === this.rows - 1 ? "70%" : this.rowsWidth, rowHeight = uni.$koca.test.array(this.rowsHeight) ? this.rowsHeight[i] || "18px" : this.rowsHeight;
        item.marginTop = uni.$koca.addUnit(this.itemMarginTop);
        item.width = uni.$koca.addUnit(rowWidth);
        item.height = uni.$koca.addUnit(rowHeight);
        rows.push(item);
      }
      return rows;
    },
    uTitleWidth() {
      return uni.$koca.addUnit(this.titleWidth);
    }
  },
  mounted() {
    this.init();
  },
  methods: {
    init() {
      this.getComponentWidth();
    },
    async setNvueAnimation() {
    },
    // 获取组件的宽度
    async getComponentWidth() {
      await uni.$koca.sleep(20);
      const size = await this.$uGetRect(".u-skeleton__wrapper__content");
      this.width = size.width;
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-skeleton" }, {
    default: withCtx(() => [
      _ctx.loading ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 0,
        class: "u-skeleton__wrapper",
        ref: "u-skeleton__wrapper",
        style: { "display": "flex", "flex-direction": "row" }
      }, {
        default: withCtx(() => [
          _ctx.avatar ? (openBlock(), createBlock(_component_v_uni_view, {
            key: 0,
            class: normalizeClass(["u-skeleton__wrapper__avatar", [
              `u-skeleton__wrapper__avatar--${_ctx.avatarShape}`,
              _ctx.animate && "animate"
            ]]),
            style: normalizeStyle({
              height: _ctx.$koca.addUnit(_ctx.avatarSize),
              width: _ctx.$koca.addUnit(_ctx.avatarSize)
            })
          }, null, 8, ["class", "style"])) : createCommentVNode("", true),
          createVNode(_component_v_uni_view, {
            class: "u-skeleton__wrapper__content",
            ref: "u-skeleton__wrapper__content",
            style: { "flex": "1" }
          }, {
            default: withCtx(() => [
              _ctx.title ? (openBlock(), createBlock(_component_v_uni_view, {
                key: 0,
                class: normalizeClass(["u-skeleton__wrapper__content__title", [_ctx.animate && "animate"]]),
                style: normalizeStyle({
                  width: $options.uTitleWidth,
                  height: _ctx.$koca.addUnit(_ctx.titleHeight)
                })
              }, null, 8, ["style", "class"])) : createCommentVNode("", true),
              _ctx.mode === "default" ? (openBlock(true), createElementBlock(Fragment, { key: 1 }, renderList($options.rowsArray, (item, index2) => {
                return openBlock(), createBlock(_component_v_uni_view, {
                  class: normalizeClass(["u-skeleton__wrapper__content__rows", [_ctx.animate && "animate"]]),
                  key: index2,
                  style: normalizeStyle({
                    width: item.width,
                    height: item.height,
                    marginTop: item.marginTop
                  })
                }, null, 8, ["class", "style"]);
              }), 128)) : createCommentVNode("", true),
              _ctx.mode === "grid" ? (openBlock(), createBlock(_component_v_uni_view, { key: 2 }, {
                default: withCtx(() => [
                  (openBlock(true), createElementBlock(Fragment, null, renderList($options.rowsArray, (item, index2) => {
                    return openBlock(), createBlock(_component_v_uni_view, {
                      class: "flex",
                      key: index2,
                      style: normalizeStyle({ marginTop: item.marginTop })
                    }, {
                      default: withCtx(() => [
                        (openBlock(true), createElementBlock(Fragment, null, renderList(_ctx.cols, (col, i) => {
                          return openBlock(), createBlock(_component_v_uni_view, { key: i }, {
                            default: withCtx(() => [
                              createVNode(_component_v_uni_view, {
                                class: normalizeClass(["u-skeleton__wrapper__content__rows", [_ctx.animate && "animate"]]),
                                style: normalizeStyle({
                                  width: `${($data.width - (_ctx.cols - 1) * Number(_ctx.$koca.getPx(_ctx.$koca.addUnit(_ctx.itemMarginTop)))) / _ctx.cols}px`,
                                  height: `${($data.width - (_ctx.cols - 1) * Number(_ctx.$koca.getPx(_ctx.$koca.addUnit(_ctx.itemMarginTop)))) / _ctx.cols}px`,
                                  marginRight: i == _ctx.cols - 1 ? 0 : _ctx.$koca.addUnit(_ctx.itemMarginTop)
                                })
                              }, null, 8, ["class", "style"]),
                              createVNode(_component_v_uni_view, {
                                style: normalizeStyle({
                                  marginRight: i == _ctx.cols - 1 ? 0 : _ctx.$koca.addUnit(_ctx.itemMarginTop)
                                })
                              }, {
                                default: withCtx(() => [
                                  (openBlock(true), createElementBlock(Fragment, null, renderList($options.subRowsArray, (item2, index3) => {
                                    return openBlock(), createBlock(_component_v_uni_view, {
                                      class: normalizeClass(["u-skeleton__wrapper__content__rows", [_ctx.animate && "animate"]]),
                                      key: index3,
                                      style: normalizeStyle({
                                        width: item2.width,
                                        height: item2.height,
                                        marginTop: item2.marginTop
                                      })
                                    }, null, 8, ["class", "style"]);
                                  }), 128))
                                ]),
                                _: 2
                              }, 1032, ["style"])
                            ]),
                            _: 2
                          }, 1024);
                        }), 128))
                      ]),
                      _: 2
                    }, 1032, ["style"]);
                  }), 128))
                ]),
                _: 1
              })) : createCommentVNode("", true)
            ]),
            _: 1
          }, 512)
        ]),
        _: 1
      }, 512)) : renderSlot(_ctx.$slots, "default", { key: 1 }, void 0, true)
    ]),
    _: 3
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-11e88210"]]);
export {
  index as default
};
