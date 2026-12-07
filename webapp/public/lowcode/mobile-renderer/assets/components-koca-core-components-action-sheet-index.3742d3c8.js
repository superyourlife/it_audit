import "./text.99ce2b32.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, f as createTextVNode, t as toDisplayString, h as withModifiers, j as createCommentVNode, n as normalizeStyle, k as renderSlot, l as createElementBlock, p as renderList, F as Fragment, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const openType = {
  props: {
    openType: String
  },
  methods: {
    onGetUserInfo(event) {
      this.$emit("getuserinfo", event.detail);
    },
    onContact(event) {
      this.$emit("contact", event.detail);
    },
    onGetPhoneNumber(event) {
      this.$emit("getphonenumber", event.detail);
    },
    onError(event) {
      this.$emit("error", event.detail);
    },
    onLaunchApp(event) {
      this.$emit("launchapp", event.detail);
    },
    onOpenSetting(event) {
      this.$emit("opensetting", event.detail);
    }
  }
};
const button = {
  props: {
    lang: String,
    sessionFrom: String,
    sendMessageTitle: String,
    sendMessagePath: String,
    sendMessageImg: String,
    showMessageCard: Boolean,
    appParameter: String,
    formType: String,
    openType: String
  }
};
const props = {
  // 操作菜单是否展示 （默认false）
  show: {
    type: Boolean,
    default: _props.actionSheet.show
  },
  // 标题
  title: {
    type: String,
    default: _props.actionSheet.title
  },
  // 选项上方的描述信息
  description: {
    type: String,
    default: _props.actionSheet.description
  },
  // 数据
  actions: {
    type: Array,
    default: _props.actionSheet.actions
  },
  // 取消按钮的文字，不为空时显示按钮
  cancelText: {
    type: String,
    default: _props.actionSheet.cancelText
  },
  // 点击某个菜单项时是否关闭弹窗
  closeOnClickAction: {
    type: Boolean,
    default: _props.actionSheet.closeOnClickAction
  },
  // 处理底部安全区（默认true）
  safeAreaInsetBottom: {
    type: Boolean,
    default: _props.actionSheet.safeAreaInsetBottom
  },
  // 小程序的打开方式
  openType: {
    type: String,
    default: _props.actionSheet.openType
  },
  // 点击遮罩是否允许关闭 (默认true)
  closeOnClickOverlay: {
    type: Boolean,
    default: _props.actionSheet.closeOnClickOverlay
  },
  // 圆角值
  round: {
    type: [Boolean, String, Number],
    default: _props.actionSheet.round
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-action-sheet",
  // 一些props参数和methods方法，通过mixin混入，因为其他文件也会用到
  mixins: [openType, button, mixin],
  props,
  data() {
    return {};
  },
  computed: {
    // 操作项目的样式
    itemStyle() {
      return (index2) => {
        let style = {};
        if (this.actions[index2].color)
          style.color = this.actions[index2].color;
        if (this.actions[index2].fontSize)
          style.fontSize = uni.$koca.addUnit(this.actions[index2].fontSize);
        if (this.actions[index2].disabled)
          style.color = "#c0c4cc";
        return style;
      };
    }
  },
  methods: {
    closeHandler() {
      if (this.closeOnClickOverlay) {
        this.$emit("close");
      }
    },
    // 点击取消按钮
    cancel() {
      this.$emit("close");
    },
    selectHandler(index2) {
      const item = this.actions[index2];
      if (item && !item.disabled && !item.loading) {
        this.$emit("select", item);
        if (this.closeOnClickAction) {
          this.$emit("close");
        }
      }
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_view = index$h;
  const _component_kui_line = resolveComponent("kui-line");
  const _component_kui_loading_icon = resolveComponent("kui-loading-icon");
  const _component_kui_gap = resolveComponent("kui-gap");
  const _component_kui_popup = resolveComponent("kui-popup");
  return openBlock(), createBlock(_component_kui_popup, {
    show: _ctx.show,
    mode: "bottom",
    onClose: $options.closeHandler,
    closeOnClickOverlay: _ctx.closeOnClickOverlay,
    safeAreaInsetBottom: _ctx.safeAreaInsetBottom,
    round: _ctx.round
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "u-action-sheet" }, {
        default: withCtx(() => [
          _ctx.title ? (openBlock(), createBlock(_component_v_uni_view, {
            key: 0,
            class: "u-action-sheet__header"
          }, {
            default: withCtx(() => [
              createVNode(_component_v_uni_text, { class: "u-action-sheet__header__title u-line-1" }, {
                default: withCtx(() => [
                  createTextVNode(toDisplayString(_ctx.title), 1)
                ]),
                _: 1
              }),
              createVNode(_component_v_uni_view, {
                class: "u-action-sheet__header__icon-wrap",
                onClick: withModifiers($options.cancel, ["stop"])
              }, {
                default: withCtx(() => [
                  createVNode(_component_kui_icon, {
                    name: "close",
                    size: "34",
                    color: "#c8c9cc",
                    bold: ""
                  })
                ]),
                _: 1
              }, 8, ["onClick"])
            ]),
            _: 1
          })) : createCommentVNode("", true),
          _ctx.description ? (openBlock(), createBlock(_component_v_uni_text, {
            key: 1,
            class: "u-action-sheet__description",
            style: normalizeStyle([
              {
                marginTop: `${_ctx.title && _ctx.description ? 0 : "18px"}`
              }
            ])
          }, {
            default: withCtx(() => [
              createTextVNode(toDisplayString(_ctx.description), 1)
            ]),
            _: 1
          }, 8, ["style"])) : createCommentVNode("", true),
          renderSlot(_ctx.$slots, "default", {}, () => [
            _ctx.description ? (openBlock(), createBlock(_component_kui_line, { key: 0 })) : createCommentVNode("", true),
            createVNode(_component_v_uni_view, { class: "u-action-sheet__item-wrap" }, {
              default: withCtx(() => [
                (openBlock(true), createElementBlock(Fragment, null, renderList(_ctx.actions, (item, index2) => {
                  return openBlock(), createElementBlock(Fragment, { key: index2 }, [
                    createVNode(_component_v_uni_view, {
                      class: "u-action-sheet__item-wrap__item",
                      onClick: withModifiers(($event) => $options.selectHandler(index2), ["stop"]),
                      "hover-class": !item.disabled && !item.loading ? "u-action-sheet--hover" : "",
                      "hover-stay-time": 150
                    }, {
                      default: withCtx(() => [
                        !item.loading ? (openBlock(), createElementBlock(Fragment, { key: 0 }, [
                          createVNode(_component_v_uni_text, {
                            class: "u-action-sheet__item-wrap__item__name",
                            style: normalizeStyle([$options.itemStyle(index2)])
                          }, {
                            default: withCtx(() => [
                              createTextVNode(toDisplayString(item.name), 1)
                            ]),
                            _: 2
                          }, 1032, ["style"]),
                          item.subname ? (openBlock(), createBlock(_component_v_uni_text, {
                            key: 0,
                            class: "u-action-sheet__item-wrap__item__subname"
                          }, {
                            default: withCtx(() => [
                              createTextVNode(toDisplayString(item.subname), 1)
                            ]),
                            _: 2
                          }, 1024)) : createCommentVNode("", true)
                        ], 64)) : (openBlock(), createBlock(_component_kui_loading_icon, {
                          key: 1,
                          "custom-class": "van-action-sheet__loading",
                          size: "36",
                          mode: "circle"
                        }))
                      ]),
                      _: 2
                    }, 1032, ["onClick", "hover-class"]),
                    index2 !== _ctx.actions.length - 1 ? (openBlock(), createBlock(_component_kui_line, { key: 0 })) : createCommentVNode("", true)
                  ], 64);
                }), 128))
              ]),
              _: 1
            })
          ], true),
          _ctx.cancelText ? (openBlock(), createBlock(_component_kui_gap, {
            key: 2,
            bgColor: "#eaeaec",
            height: "6"
          })) : createCommentVNode("", true),
          createVNode(_component_v_uni_view, { "hover-class": "u-action-sheet--hover" }, {
            default: withCtx(() => [
              _ctx.cancelText ? (openBlock(), createBlock(_component_v_uni_text, {
                key: 0,
                onTouchmove: _cache[0] || (_cache[0] = withModifiers(() => {
                }, ["stop", "prevent"])),
                "hover-stay-time": 150,
                class: "u-action-sheet__cancel-text",
                onClick: $options.cancel
              }, {
                default: withCtx(() => [
                  createTextVNode(toDisplayString(_ctx.cancelText), 1)
                ]),
                _: 1
              }, 8, ["onClick"])) : createCommentVNode("", true)
            ]),
            _: 1
          })
        ]),
        _: 3
      })
    ]),
    _: 3
  }, 8, ["show", "onClose", "closeOnClickOverlay", "safeAreaInsetBottom", "round"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-361ee632"]]);
export {
  index as default
};
