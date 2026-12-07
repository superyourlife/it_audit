import { _ as _props, g as mixin, K as navigateTo, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, k as renderSlot, j as createCommentVNode, z as normalizeClass, n as normalizeStyle, f as createTextVNode, t as toDisplayString, i as index$h, q as index$j } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import "./text.99ce2b32.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 标题
  title: {
    type: [String, Number],
    default: _props.cell.title
  },
  // 标题下方的描述信息
  label: {
    type: [String, Number],
    default: _props.cell.label
  },
  // 右侧的内容
  value: {
    type: [String, Number],
    default: _props.cell.value
  },
  // 左侧图标名称，或者图片链接(本地文件建议使用绝对地址)
  icon: {
    type: String,
    default: _props.cell.icon
  },
  // 是否禁用cell
  disabled: {
    type: Boolean,
    default: _props.cell.disabled
  },
  // 是否显示下边框
  border: {
    type: Boolean,
    default: _props.cell.border
  },
  // 内容是否垂直居中(主要是针对右侧的value部分)
  center: {
    type: Boolean,
    default: _props.cell.center
  },
  // 点击后跳转的URL地址
  url: {
    type: String,
    default: _props.cell.url
  },
  // 链接跳转的方式，内部使用的是uView封装的route方法，可能会进行拦截操作
  linkType: {
    type: String,
    default: _props.cell.linkType
  },
  // 是否开启点击反馈(表现为点击时加上灰色背景)
  clickable: {
    type: Boolean,
    default: _props.cell.clickable
  },
  // 是否展示右侧箭头并开启点击反馈
  isLink: {
    type: Boolean,
    default: _props.cell.isLink
  },
  // 是否显示表单状态下的必填星号(此组件可能会内嵌入input组件)
  required: {
    type: Boolean,
    default: _props.cell.required
  },
  // 右侧的图标箭头
  rightIcon: {
    type: String,
    default: _props.cell.rightIcon
  },
  // 右侧箭头的方向，可选值为：left，up，down
  arrowDirection: {
    type: String,
    default: _props.cell.arrowDirection
  },
  // 左侧图标样式
  iconStyle: {
    type: [Object, String],
    default: () => {
      return _props.cell.iconStyle;
    }
  },
  // 右侧箭头图标的样式
  rightIconStyle: {
    type: [Object, String],
    default: () => {
      return _props.cell.rightIconStyle;
    }
  },
  // 标题的样式
  titleStyle: {
    type: [Object, String],
    default: () => {
      return _props.cell.titleStyle;
    }
  },
  // 单位元的大小，可选值为large
  size: {
    type: String,
    default: _props.cell.size
  },
  // 点击cell是否阻止事件传播
  stop: {
    type: Boolean,
    default: _props.cell.stop
  },
  // 标识符，cell被点击时返回
  name: {
    type: [Number, String],
    default: _props.cell.name
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-cell",
  data() {
    return {};
  },
  mixins: [mpMixin, mixin],
  props,
  computed: {
    titleTextStyle() {
      return uni.$koca.addStyle(this.titleStyle);
    }
  },
  methods: {
    // 点击cell
    clickHandler(e) {
      if (this.disabled)
        return;
      this.$emit("clicked", {
        name: this.name
      });
      if (this.url) {
        navigateTo({ url: this.url });
      }
      this.stop && this.preventEvent(e);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_view = index$h;
  const _component_v_uni_text = index$j;
  const _component_kui_line = resolveComponent("kui-line");
  return openBlock(), createBlock(_component_v_uni_view, {
    class: normalizeClass(["u-cell", [_ctx.customClass]]),
    style: normalizeStyle([_ctx.$koca.addStyle(_ctx.customStyle)]),
    "hover-class": !_ctx.disabled && (_ctx.clickable || _ctx.isLink) ? "u-cell--clickable" : "",
    "hover-stay-time": 250,
    onClick: $options.clickHandler
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: normalizeClass(["u-cell__body", [
          _ctx.center && "u-cell--center",
          _ctx.size === "large" && "u-cell__body--large"
        ]])
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, { class: "u-cell__body__content" }, {
            default: withCtx(() => [
              _ctx.$slots.icon || _ctx.icon ? (openBlock(), createBlock(_component_v_uni_view, {
                key: 0,
                class: "u-cell__left-icon-wrap"
              }, {
                default: withCtx(() => [
                  _ctx.$slots.icon ? renderSlot(_ctx.$slots, "icon", { key: 0 }, void 0, true) : (openBlock(), createBlock(_component_kui_icon, {
                    key: 1,
                    name: _ctx.icon,
                    "custom-style": _ctx.iconStyle,
                    size: _ctx.size === "large" ? 44 : 36
                  }, null, 8, ["name", "custom-style", "size"]))
                ]),
                _: 3
              })) : createCommentVNode("", true),
              createVNode(_component_v_uni_view, { class: "u-cell__title" }, {
                default: withCtx(() => [
                  renderSlot(_ctx.$slots, "title", {}, () => [
                    _ctx.title ? (openBlock(), createBlock(_component_v_uni_text, {
                      key: 0,
                      class: normalizeClass(["u-cell__title-text", [
                        _ctx.disabled && "u-cell--disabled",
                        _ctx.size === "large" && "u-cell__title-text--large"
                      ]]),
                      style: normalizeStyle([$options.titleTextStyle])
                    }, {
                      default: withCtx(() => [
                        createTextVNode(toDisplayString(_ctx.title), 1)
                      ]),
                      _: 1
                    }, 8, ["style", "class"])) : createCommentVNode("", true)
                  ], true),
                  renderSlot(_ctx.$slots, "label", {}, () => [
                    _ctx.label ? (openBlock(), createBlock(_component_v_uni_text, {
                      key: 0,
                      class: normalizeClass(["u-cell__label", [
                        _ctx.disabled && "u-cell--disabled",
                        _ctx.size === "large" && "u-cell__label--large"
                      ]])
                    }, {
                      default: withCtx(() => [
                        createTextVNode(toDisplayString(_ctx.label), 1)
                      ]),
                      _: 1
                    }, 8, ["class"])) : createCommentVNode("", true)
                  ], true)
                ]),
                _: 3
              })
            ]),
            _: 3
          }),
          renderSlot(_ctx.$slots, "value", {}, () => [
            !_ctx.$koca.test.empty(_ctx.value) ? (openBlock(), createBlock(_component_v_uni_text, {
              key: 0,
              class: normalizeClass(["u-cell__value", [
                _ctx.disabled && "u-cell--disabled",
                _ctx.size === "large" && "u-cell__value--large"
              ]])
            }, {
              default: withCtx(() => [
                createTextVNode(toDisplayString(_ctx.value), 1)
              ]),
              _: 1
            }, 8, ["class"])) : createCommentVNode("", true)
          ], true),
          _ctx.$slots["right-icon"] || _ctx.isLink ? (openBlock(), createBlock(_component_v_uni_view, {
            key: 0,
            class: normalizeClass(["u-cell__right-icon-wrap", [`u-cell__right-icon-wrap--${_ctx.arrowDirection}`]])
          }, {
            default: withCtx(() => [
              _ctx.$slots["right-icon"] ? renderSlot(_ctx.$slots, "right-icon", { key: 0 }, void 0, true) : (openBlock(), createBlock(_component_kui_icon, {
                key: 1,
                name: _ctx.rightIcon,
                "custom-style": _ctx.rightIconStyle,
                color: _ctx.disabled ? "#c8c9cc" : "info",
                size: _ctx.size === "large" ? 36 : 32
              }, null, 8, ["name", "custom-style", "color", "size"]))
            ]),
            _: 3
          }, 8, ["class"])) : createCommentVNode("", true)
        ]),
        _: 3
      }, 8, ["class"]),
      _ctx.border ? (openBlock(), createBlock(_component_kui_line, { key: 0 })) : createCommentVNode("", true)
    ]),
    _: 3
  }, 8, ["class", "style", "hover-class", "onClick"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-a4a2b5f2"]]);
export {
  index as default
};
