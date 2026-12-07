import { _ as _props, g as mixin, aE as setClipboardData, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, h as withModifiers, n as normalizeStyle, f as createTextVNode, t as toDisplayString, j as createCommentVNode, l as createElementBlock, p as renderList, F as Fragment, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 需要显示的提示文字
  text: {
    type: [String, Number],
    default: _props.tooltip.text
  },
  // 点击复制按钮时，复制的文本，为空则使用text值
  copyText: {
    type: [String, Number],
    default: _props.tooltip.copyText
  },
  // 文本大小
  size: {
    type: [String, Number],
    default: _props.tooltip.size
  },
  // 字体颜色
  color: {
    type: String,
    default: _props.tooltip.color
  },
  // 弹出提示框时，文本的背景色
  bgColor: {
    type: String,
    default: _props.tooltip.bgColor
  },
  // 弹出提示的方向，top-上方，bottom-下方
  direction: {
    type: String,
    default: _props.tooltip.direction
  },
  // 弹出提示的z-index，nvue无效
  zIndex: {
    type: [String, Number],
    default: _props.tooltip.zIndex
  },
  // 是否显示复制按钮
  showCopy: {
    type: Boolean,
    default: _props.tooltip.showCopy
  },
  // 扩展的按钮组
  buttons: {
    type: Array,
    default: _props.tooltip.buttons
  },
  // 是否显示透明遮罩以防止触摸穿透
  overlay: {
    type: Boolean,
    default: _props.tooltip.overlay
  },
  // 是否显示复制成功或者失败的toast
  showToast: {
    type: Boolean,
    default: _props.tooltip.showToast
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-tooltip",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      // 是否展示气泡
      showTooltip: true,
      // 生成唯一id，防止一个页面多个组件，造成干扰
      textId: uni.$koca.guid(),
      tooltipId: uni.$koca.guid(),
      // 初始时甚至为很大的值，让其移到屏幕外面，为了计算元素的尺寸
      tooltipTop: -1e4,
      // 气泡的位置信息
      tooltipInfo: {
        width: 0,
        left: 0
      },
      // 文本的位置信息
      textInfo: {
        width: 0,
        left: 0
      },
      // 三角形指示器的样式
      indicatorStyle: {},
      // 气泡在可能超出屏幕边沿范围时，重新定位后，距离屏幕边沿的距离
      screenGap: 12,
      // 三角形指示器的宽高，由于对元素进行了角度旋转，精确计算指示器位置时，需要用到其尺寸信息
      indicatorWidth: 14,
      emit: ""
    };
  },
  watch: {
    propsChange() {
      this.getElRect();
    }
  },
  computed: {
    // 特别处理H5的复制，因为H5浏览器是自带系统复制功能的，在H5环境
    // 当一些依赖参数变化时，需要重新计算气泡和指示器的位置信息
    propsChange() {
      return [this.text, this.buttons];
    },
    // 计算气泡和指示器的位置信息
    tooltipStyle() {
      const style = {
        transform: `translateY(${this.direction === "top" ? "-100%" : "100%"})`
      }, sys = uni.$koca.sys(), getPx = uni.$koca.getPx, addUnit = uni.$koca.addUnit;
      if (this.tooltipInfo.width / 2 > this.textInfo.left + this.textInfo.width / 2 - this.screenGap) {
        this.indicatorStyle = {};
        style.left = `-${addUnit(this.textInfo.left - this.screenGap)}`;
        this.indicatorStyle.left = addUnit(
          this.textInfo.width / 2 - getPx(style.left) - this.indicatorWidth / 2
        );
      } else if (this.tooltipInfo.width / 2 > sys.windowWidth - this.textInfo.right + this.textInfo.width / 2 - this.screenGap) {
        this.indicatorStyle = {};
        style.right = `-${addUnit(sys.windowWidth - this.textInfo.right - this.screenGap)}`;
        this.indicatorStyle.right = addUnit(
          this.textInfo.width / 2 - getPx(style.right) - this.indicatorWidth / 2
        );
      } else {
        const left = Math.abs(this.textInfo.width / 2 - this.tooltipInfo.width / 2);
        style.left = this.textInfo.width > this.tooltipInfo.width ? addUnit(left) : -addUnit(left);
        this.indicatorStyle = {};
      }
      if (this.direction === "top") {
        style.marginTop = "-10px";
        this.indicatorStyle.bottom = "-4px";
      } else {
        style.marginBottom = "-10px";
        this.indicatorStyle.top = "-4px";
      }
      return style;
    }
  },
  mounted() {
    this.init();
  },
  methods: {
    init() {
      this.getElRect();
    },
    // 长按触发事件
    async longpressHandler() {
      this.tooltipTop = 0;
      this.showTooltip = true;
    },
    // 点击透明遮罩
    overlayClickHandler() {
      this.showTooltip = false;
    },
    // 点击弹出按钮
    btnClickHandler(index2) {
      this.showTooltip = false;
      this.$emit("clicked", this.showCopy ? index2 + 1 : index2);
    },
    // 查询内容高度
    queryRect(ref) {
      return new Promise((resolve) => {
        this.$uGetRect(`#${ref}`).then((size) => {
          resolve(size);
        });
      });
    },
    // 元素尺寸
    getElRect() {
      this.showTooltip = true;
      this.tooltipTop = -1e4;
      uni.$koca.sleep(500).then(() => {
        this.queryRect(this.tooltipId).then((size) => {
          this.tooltipInfo = size;
          this.showTooltip = false;
        });
        this.queryRect(this.textId).then((size) => {
          this.textInfo = size;
        });
      });
    },
    // 复制文本到粘贴板
    setClipboardData() {
      this.showTooltip = false;
      this.$emit("clicked", 0);
      setClipboardData({
        // 优先使用copyText字段，如果没有，则默认使用text字段当做复制的内容
        data: this.copyText || this.text,
        success: () => {
          this.showToast && uni.$koca.toast("复制成功");
        },
        fail: () => {
          this.showToast && uni.$koca.toast("复制失败");
        },
        complete: () => {
          this.showTooltip = false;
        }
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_overlay = resolveComponent("kui-overlay");
  const _component_v_uni_text = index$j;
  const _component_v_uni_view = index$h;
  const _component_kui_line = resolveComponent("kui-line");
  const _component_kui_transition = resolveComponent("kui-transition");
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-tooltip",
    style: normalizeStyle([_ctx.$koca.addStyle(_ctx.customStyle)])
  }, {
    default: withCtx(() => [
      createVNode(_component_kui_overlay, {
        show: $data.showTooltip && $data.tooltipTop !== -1e4 && _ctx.overlay,
        customStyle: "backgroundColor: rgba(0, 0, 0, 0)",
        onClicked: $options.overlayClickHandler
      }, null, 8, ["show", "onClicked"]),
      createVNode(_component_v_uni_view, { class: "u-tooltip__wrapper" }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_text, {
            class: "u-tooltip__wrapper__text",
            id: $data.textId,
            ref: $data.textId,
            userSelect: false,
            selectable: false,
            onLongpress: withModifiers($options.longpressHandler, ["stop"]),
            style: normalizeStyle({
              color: _ctx.color,
              fontSize: _ctx.$koca.addUnit(_ctx.size),
              backgroundColor: _ctx.bgColor && $data.showTooltip && $data.tooltipTop !== -1e4 ? _ctx.bgColor : "transparent"
            })
          }, {
            default: withCtx(() => [
              createTextVNode(toDisplayString(_ctx.text), 1)
            ]),
            _: 1
          }, 8, ["id", "onLongpress", "style"]),
          createVNode(_component_kui_transition, {
            mode: "fade",
            show: $data.showTooltip,
            duration: "300",
            customStyle: {
              position: "absolute",
              top: _ctx.$koca.addUnit($data.tooltipTop),
              zIndex: _ctx.zIndex,
              ...$options.tooltipStyle
            }
          }, {
            default: withCtx(() => [
              createVNode(_component_v_uni_view, {
                class: "u-tooltip__wrapper__popup",
                id: $data.tooltipId,
                ref: $data.tooltipId
              }, {
                default: withCtx(() => [
                  _ctx.showCopy || _ctx.buttons.length ? (openBlock(), createBlock(_component_v_uni_view, {
                    key: 0,
                    class: "u-tooltip__wrapper__popup__indicator",
                    "hover-class": "u-tooltip__wrapper__popup__indicator--hover",
                    style: normalizeStyle([
                      $data.indicatorStyle,
                      {
                        width: _ctx.$koca.addUnit($data.indicatorWidth),
                        height: _ctx.$koca.addUnit($data.indicatorWidth)
                      }
                    ])
                  }, null, 8, ["style"])) : createCommentVNode("", true),
                  createVNode(_component_v_uni_view, { class: "u-tooltip__wrapper__popup__list" }, {
                    default: withCtx(() => [
                      _ctx.showCopy ? (openBlock(), createBlock(_component_v_uni_view, {
                        key: 0,
                        class: "u-tooltip__wrapper__popup__list__btn",
                        "hover-class": "u-tooltip__wrapper__popup__list__btn--hover",
                        onClick: $options.setClipboardData
                      }, {
                        default: withCtx(() => [
                          createVNode(_component_v_uni_text, { class: "u-tooltip__wrapper__popup__list__btn__text" }, {
                            default: withCtx(() => [
                              createTextVNode("复制")
                            ]),
                            _: 1
                          })
                        ]),
                        _: 1
                      }, 8, ["onClick"])) : createCommentVNode("", true),
                      _ctx.showCopy && _ctx.buttons.length > 0 ? (openBlock(), createBlock(_component_kui_line, {
                        key: 1,
                        direction: "column",
                        color: "#8d8e90",
                        length: "18"
                      })) : createCommentVNode("", true),
                      (openBlock(true), createElementBlock(Fragment, null, renderList(_ctx.buttons, (item, index2) => {
                        return openBlock(), createElementBlock(Fragment, { key: index2 }, [
                          createVNode(_component_v_uni_view, {
                            class: "u-tooltip__wrapper__popup__list__btn",
                            "hover-class": "u-tooltip__wrapper__popup__list__btn--hover"
                          }, {
                            default: withCtx(() => [
                              createVNode(_component_v_uni_text, {
                                class: "u-tooltip__wrapper__popup__list__btn__text",
                                onClick: ($event) => $options.btnClickHandler(index2)
                              }, {
                                default: withCtx(() => [
                                  createTextVNode(toDisplayString(item), 1)
                                ]),
                                _: 2
                              }, 1032, ["onClick"])
                            ]),
                            _: 2
                          }, 1024),
                          index2 < _ctx.buttons.length - 1 ? (openBlock(), createBlock(_component_kui_line, {
                            key: 0,
                            direction: "column",
                            color: "#8d8e90",
                            length: "18"
                          })) : createCommentVNode("", true)
                        ], 64);
                      }), 128))
                    ]),
                    _: 1
                  })
                ]),
                _: 1
              }, 8, ["id"])
            ]),
            _: 1
          }, 8, ["show", "customStyle"])
        ]),
        _: 1
      })
    ]),
    _: 1
  }, 8, ["style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-7bf2cf89"]]);
export {
  index as default
};
