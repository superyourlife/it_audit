import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, l as createElementBlock, k as renderSlot, F as Fragment, f as createTextVNode, t as toDisplayString, n as normalizeStyle, i as index$h, q as index$j } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // item标签的名称，作为与u-tabbar的value参数匹配的标识符
  name: {
    type: [String, Number, null],
    default: _props.tabbarItem.name
  },
  // uView内置图标或者绝对路径的图片
  icon: {
    icon: String,
    default: _props.tabbarItem.icon
  },
  // 右上角的角标提示信息
  badge: {
    type: [String, Number, null],
    default: _props.tabbarItem.badge
  },
  // 是否显示圆点，将会覆盖badge参数
  dot: {
    type: Boolean,
    default: _props.tabbarItem.dot
  },
  // 描述文本
  text: {
    type: String,
    default: _props.tabbarItem.text
  },
  // 控制徽标的位置，对象或者字符串形式，可以设置top和right属性
  badgeStyle: {
    type: [Object, String],
    default: _props.tabbarItem.badgeStyle
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-tabbar-item",
  mixins: [mpMixin, mixin],
  props,
  options: {
    virtualHost: true
  },
  data() {
    return {
      isActive: false,
      // 是否处于激活状态
      parentData: {
        value: null,
        activeColor: "",
        inactiveColor: ""
      }
    };
  },
  created() {
    this.init();
  },
  methods: {
    init() {
      this.updateParentData();
      if (!this.parent) {
        uni.$koca.error("u-tabbar-item必须搭配u-tabbar组件使用");
      }
      const index2 = this.parent.children.indexOf(this);
      this.isActive = (this.name || index2) === this.parentData.value;
    },
    updateParentData() {
      this.getParentData("u-tabbar");
    },
    // 此方法将会被父组件u-tabbar调用
    updateFromParent() {
      this.init();
    },
    clickHandler() {
      this.$nextTick(() => {
        const index2 = this.parent.children.indexOf(this);
        const name = this.name || index2;
        if (name !== this.parent.value) {
          this.parent.$emit("change", name);
        }
        this.$emit("clicked", name);
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_kui_badge = resolveComponent("kui-badge");
  const _component_v_uni_view = index$h;
  const _component_v_uni_text = index$j;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: "u-tabbar-item",
    style: normalizeStyle([_ctx.$koca.addStyle(_ctx.customStyle)]),
    onClick: $options.clickHandler
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, { class: "u-tabbar-item__icon" }, {
        default: withCtx(() => [
          _ctx.icon ? (openBlock(), createBlock(_component_kui_icon, {
            key: 0,
            name: _ctx.icon,
            color: $data.isActive ? $data.parentData.activeColor : $data.parentData.inactiveColor,
            size: 40
          }, null, 8, ["name", "color"])) : (openBlock(), createElementBlock(Fragment, { key: 1 }, [
            $data.isActive ? renderSlot(_ctx.$slots, "activeicon", { key: 0 }, void 0, true) : renderSlot(_ctx.$slots, "inactiveicon", { key: 1 }, void 0, true)
          ], 64)),
          createVNode(_component_kui_badge, {
            absolute: "",
            offset: [0, _ctx.dot ? "34rpx" : _ctx.badge > 9 ? "14rpx" : "20rpx"],
            customStyle: _ctx.badgeStyle,
            isDot: _ctx.dot,
            value: _ctx.badge || (_ctx.dot ? 1 : null),
            show: _ctx.dot || _ctx.badge > 0
          }, null, 8, ["offset", "customStyle", "isDot", "value", "show"])
        ]),
        _: 3
      }),
      renderSlot(_ctx.$slots, "text", {}, () => [
        createVNode(_component_v_uni_text, {
          class: "u-tabbar-item__text",
          style: normalizeStyle({
            color: $data.isActive ? $data.parentData.activeColor : $data.parentData.inactiveColor
          })
        }, {
          default: withCtx(() => [
            createTextVNode(toDisplayString(_ctx.text), 1)
          ]),
          _: 1
        }, 8, ["style"])
      ], true)
    ]),
    _: 3
  }, 8, ["style", "onClick"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-452d2d4a"]]);
export {
  index as default
};
