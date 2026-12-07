import "./text.99ce2b32.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, k as renderSlot, n as normalizeStyle, f as createTextVNode, j as createCommentVNode, t as toDisplayString, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // input的label提示语
  label: {
    type: String,
    default: _props.formItem.label
  },
  // input的sublabel提示语
  sublabel: {
    type: String,
    default: ""
  },
  // 绑定的值
  prop: {
    type: String,
    default: _props.formItem.prop
  },
  // 是否显示表单域的下划线边框
  borderBottom: {
    type: [String, Boolean],
    default: _props.formItem.borderBottom
  },
  // label的宽度，单位rpx
  labelWidth: {
    type: [String, Number],
    default: _props.formItem.labelWidth
  },
  alignItems: {
    type: String,
    default: _props.formItem.alignItems
  },
  // 右侧图标
  rightIcon: {
    type: String,
    default: _props.formItem.rightIcon
  },
  // 左侧图标
  leftIcon: {
    type: String,
    default: _props.formItem.leftIcon
  },
  // 是否显示左边的必填星号，只作显示用，具体校验必填的逻辑，请在rules中配置
  required: {
    type: Boolean,
    default: _props.formItem.required
  },
  leftIconStyle: {
    type: [String, Object],
    default: _props.formItem.leftIconStyle
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-form-item",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      // 错误提示语
      message: "",
      parentData: {
        // 提示文本的位置
        labelPosition: "left",
        // 提示文本对齐方式
        labelAlign: "left",
        // 提示文本的样式
        labelStyle: {},
        // 提示文本的宽度
        labelWidth: 90,
        // 错误提示方式
        errorType: "message"
      }
    };
  },
  // 组件创建完成时，将当前实例保存到u-form中
  computed: {
    propsLine() {
      return uni.$koca._props.line;
    }
  },
  mounted() {
    this.init();
  },
  methods: {
    init() {
      this.updateParentData();
      if (!this.parent) {
        uni.$koca.error("kui-form-item/kui-param-input需要结合kui-form组件使用");
      }
    },
    // 获取父组件的参数
    updateParentData() {
      this.getParentData("u-form");
    },
    // 移除u-form-item的校验结果
    clearValidate() {
      this.message = null;
    },
    // 清空当前的组件的校验结果，并重置为初始值
    resetField() {
      const value = uni.$koca.getProperty(this.parent.originalModel, this.prop);
      uni.$koca.setProperty(this.parent.model, this.prop, value);
      this.message = null;
    },
    // 点击组件
    clickHandler() {
      this.$emit("clicked");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_view = index$h;
  const _component_kui_line = resolveComponent("kui-line");
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-form-item" }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: "u-form-item__body",
        onClick: $options.clickHandler,
        style: normalizeStyle([
          _ctx.$koca.addStyle(_ctx.customStyle),
          {
            flexDirection: $data.parentData || $data.parentData.labelPosition === "left" ? "row" : "column"
          }
        ])
      }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "label", {}, () => [
            _ctx.required || _ctx.leftIcon || _ctx.label ? (openBlock(), createBlock(_component_v_uni_view, {
              key: 0,
              class: "u-form-item__body__left",
              style: normalizeStyle({
                width: _ctx.$koca.addUnit(_ctx.labelWidth || $data.parentData.labelWidth),
                marginBottom: $data.parentData.labelPosition === "left" ? 0 : "5px",
                // padding: parentData.labelPosition === 'left' ? '9px 0' : 0,
                alignItems: _ctx.alignItems
              })
            }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_view, { class: "u-form-item__body__left__content" }, {
                  default: withCtx(() => [
                    _ctx.required ? (openBlock(), createBlock(_component_v_uni_text, {
                      key: 0,
                      class: "u-form-item__body__left__content__required"
                    }, {
                      default: withCtx(() => [
                        createTextVNode("*")
                      ]),
                      _: 1
                    })) : createCommentVNode("", true),
                    _ctx.leftIcon ? (openBlock(), createBlock(_component_v_uni_view, {
                      key: 1,
                      class: "u-form-item__body__left__content__icon"
                    }, {
                      default: withCtx(() => [
                        createVNode(_component_kui_icon, {
                          name: _ctx.leftIcon,
                          "custom-style": _ctx.leftIconStyle
                        }, null, 8, ["name", "custom-style"])
                      ]),
                      _: 1
                    })) : createCommentVNode("", true),
                    createVNode(_component_v_uni_view, null, {
                      default: withCtx(() => [
                        createVNode(_component_v_uni_text, {
                          class: "u-form-item__body__left__content__label",
                          style: normalizeStyle([
                            $data.parentData.labelStyle,
                            {
                              justifyContent: $data.parentData.labelAlign === "left" ? "flex-start" : $data.parentData.labelAlign === "center" ? "center" : "flex-end"
                            }
                          ])
                        }, {
                          default: withCtx(() => [
                            createTextVNode(toDisplayString(_ctx.label), 1)
                          ]),
                          _: 1
                        }, 8, ["style"]),
                        createVNode(_component_v_uni_text, {
                          class: "u-form-item__body__left__content__sublabel",
                          style: normalizeStyle([
                            $data.parentData.sublabelStyle,
                            {
                              justifyContent: $data.parentData.labelAlign === "left" ? "flex-start" : $data.parentData.labelAlign === "center" ? "center" : "flex-end"
                            }
                          ])
                        }, {
                          default: withCtx(() => [
                            createTextVNode(toDisplayString(_ctx.sublabel), 1)
                          ]),
                          _: 1
                        }, 8, ["style"])
                      ]),
                      _: 1
                    })
                  ]),
                  _: 1
                })
              ]),
              _: 1
            }, 8, ["style"])) : createCommentVNode("", true)
          ], true),
          createVNode(_component_v_uni_view, { class: "u-form-item__body__right" }, {
            default: withCtx(() => [
              createVNode(_component_v_uni_view, {
                class: "u-form-item__body__right__content",
                style: normalizeStyle({ alignItems: _ctx.alignItems })
              }, {
                default: withCtx(() => [
                  createVNode(_component_v_uni_view, { class: "u-form-item__body__right__content__slot" }, {
                    default: withCtx(() => [
                      renderSlot(_ctx.$slots, "default", {}, void 0, true)
                    ]),
                    _: 3
                  }),
                  _ctx.$slots.right ? (openBlock(), createBlock(_component_v_uni_view, {
                    key: 0,
                    class: "item__body__right__content__icon"
                  }, {
                    default: withCtx(() => [
                      renderSlot(_ctx.$slots, "right", {}, void 0, true)
                    ]),
                    _: 3
                  })) : createCommentVNode("", true)
                ]),
                _: 3
              }, 8, ["style"])
            ]),
            _: 3
          })
        ]),
        _: 3
      }, 8, ["onClick", "style"]),
      renderSlot(_ctx.$slots, "error", {}, () => [
        !!$data.message && $data.parentData.errorType === "message" ? (openBlock(), createBlock(_component_v_uni_text, {
          key: 0,
          class: "u-form-item__body__right__message",
          style: normalizeStyle({
            marginLeft: _ctx.$koca.addUnit(
              $data.parentData.labelPosition === "top" ? 0 : _ctx.labelWidth || $data.parentData.labelWidth
            )
          })
        }, {
          default: withCtx(() => [
            createTextVNode(toDisplayString($data.message), 1)
          ]),
          _: 1
        }, 8, ["style"])) : createCommentVNode("", true)
      ], true),
      _ctx.borderBottom || $data.parentData.borderBottom ? (openBlock(), createBlock(_component_kui_line, {
        key: 0,
        color: $data.message && $data.parentData.errorType === "border-bottom" ? _ctx.$koca.theme.colorError : $options.propsLine.color,
        customStyle: `margin-top: ${$data.message && $data.parentData.errorType === "message" ? "5px" : 0}`
      }, null, 8, ["color", "customStyle"])) : createCommentVNode("", true)
    ]),
    _: 3
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-736c4c1e"]]);
export {
  index as default
};
