import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, z as normalizeClass, n as normalizeStyle, j as createCommentVNode, e as createVNode, k as renderSlot, f as createTextVNode, t as toDisplayString, i as index$h, q as index$j } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 标题
  title: {
    type: [String, Number],
    default: _props.stepsItem.title
  },
  // 描述文本
  desc: {
    type: [String, Number],
    default: _props.stepsItem.desc
  },
  // 图标大小
  iconSize: {
    type: [String, Number],
    default: _props.stepsItem.iconSize
  },
  // 当前步骤是否处于失败状态
  error: {
    type: Boolean,
    default: _props.stepsItem.error
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-steps-item",
  mixins: [mpMixin, mixin],
  props,
  options: {
    virtualHost: true
  },
  data() {
    return {
      index: 0,
      childLength: 0,
      showLine: false,
      size: {
        height: 0,
        width: 0
      },
      parentData: {
        direction: "row",
        current: 0,
        activeColor: "",
        inactiveColor: "",
        activeIcon: "",
        inactiveIcon: "",
        dot: false
      }
    };
  },
  watch: {
    parentData(newValue, oldValue) {
    }
  },
  created() {
    this.init();
  },
  computed: {
    lineStyle() {
      var _a, _b;
      const style = {};
      if (this.parentData.direction === "row") {
        style.width = this.size.width + "px";
        style.left = this.size.width / 2 + "px";
      } else {
        style.height = this.size.height + "px";
      }
      style.backgroundColor = ((_b = (_a = this.parent.children) == null ? void 0 : _a[this.index + 1]) == null ? void 0 : _b.error) ? uni.$koca.theme.colorError : this.index < this.parentData.current ? this.parentData.activeColor : this.parentData.inactiveColor;
      return style;
    },
    statusClass() {
      const { index: index2, error } = this;
      const { current } = this.parentData;
      if (current == index2) {
        return error === true ? "error" : "process";
      } else if (error) {
        return "error";
      } else if (current > index2) {
        return "finish";
      } else {
        return "wait";
      }
    },
    statusColor() {
      let color = "";
      switch (this.statusClass) {
        case "finish":
          color = this.parentData.activeColor;
          break;
        case "error":
          color = uni.$koca.theme.colorError;
          break;
        case "process":
          color = this.parentData.dot ? this.parentData.activeColor : "transparent";
          break;
        default:
          color = this.parentData.inactiveColor;
          break;
      }
      return color;
    },
    contentStyle() {
      const style = {};
      if (this.parentData.direction === "column") {
        style.marginLeft = this.parentData.dot ? "2px" : "6px";
        style.marginTop = this.parentData.dot ? "0px" : "6px";
      } else {
        style.marginTop = this.parentData.dot ? "2px" : "6px";
        style.marginLeft = this.parentData.dot ? "2px" : "6px";
      }
      return style;
    }
  },
  mounted() {
    this.parent && this.parent.updateFromChild();
    uni.$koca.sleep().then(() => {
      this.getStepsItemRect();
    });
  },
  methods: {
    init() {
      this.updateParentData();
      if (!this.parent) {
        return uni.$koca.error("u-steps-item必须要搭配u-steps组件使用");
      }
      this.index = this.parent.children.indexOf(this);
      this.childLength = this.parent.children.length;
    },
    updateParentData() {
      this.getParentData("u-steps");
    },
    // 父组件数据发生变化
    updateFromParent() {
      this.init();
    },
    // 获取组件的尺寸，用于设置横线的位置
    getStepsItemRect() {
      this.$uGetRect(".u-steps-item").then((size) => {
        this.size = size;
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_text = index$j;
  const _component_kui_text = resolveComponent("kui-text");
  return openBlock(), createBlock(_component_v_uni_view, {
    class: normalizeClass(["u-steps-item", [`u-steps-item--${$data.parentData.direction}`]]),
    ref: "u-steps-item"
  }, {
    default: withCtx(() => [
      $data.index + 1 < $data.childLength ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 0,
        class: normalizeClass(["u-steps-item__line", [`u-steps-item__line--${$data.parentData.direction}`]]),
        style: normalizeStyle([$options.lineStyle])
      }, null, 8, ["class", "style"])) : createCommentVNode("", true),
      createVNode(_component_v_uni_view, {
        class: normalizeClass(["u-steps-item__wrapper", [
          `u-steps-item__wrapper--${$data.parentData.direction}`,
          $data.parentData.dot && `u-steps-item__wrapper--${$data.parentData.direction}--dot`
        ]])
      }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "icon", {}, () => [
            $data.parentData.dot ? (openBlock(), createBlock(_component_v_uni_view, {
              key: 0,
              class: "u-steps-item__wrapper__dot",
              style: normalizeStyle({
                backgroundColor: $options.statusColor
              })
            }, null, 8, ["style"])) : $data.parentData.activeIcon || $data.parentData.inactiveIcon ? (openBlock(), createBlock(_component_v_uni_view, {
              key: 1,
              class: "u-steps-item__wrapper__icon"
            }, {
              default: withCtx(() => [
                createVNode(_component_kui_icon, {
                  name: $data.index <= $data.parentData.current ? $data.parentData.activeIcon : $data.parentData.inactiveIcon,
                  size: _ctx.iconSize,
                  color: $data.index <= $data.parentData.current ? $data.parentData.activeColor : $data.parentData.inactiveColor
                }, null, 8, ["name", "size", "color"])
              ]),
              _: 1
            })) : (openBlock(), createBlock(_component_v_uni_view, {
              key: 2,
              style: normalizeStyle({
                backgroundColor: $options.statusClass === "process" ? $data.parentData.activeColor : "transparent",
                borderColor: $options.statusColor
              }),
              class: "u-steps-item__wrapper__circle"
            }, {
              default: withCtx(() => [
                $options.statusClass === "process" || $options.statusClass === "wait" ? (openBlock(), createBlock(_component_v_uni_text, {
                  key: 0,
                  class: "u-steps-item__wrapper__circle__text",
                  style: normalizeStyle({
                    color: $data.index == $data.parentData.current ? "#ffffff" : $data.parentData.inactiveColor
                  })
                }, {
                  default: withCtx(() => [
                    createTextVNode(toDisplayString($data.index + 1), 1)
                  ]),
                  _: 1
                }, 8, ["style"])) : (openBlock(), createBlock(_component_kui_icon, {
                  key: 1,
                  color: $options.statusClass === "error" ? "error" : $data.parentData.activeColor,
                  size: "24",
                  name: $options.statusClass === "error" ? "close" : "checkmark"
                }, null, 8, ["color", "name"]))
              ]),
              _: 1
            }, 8, ["style"]))
          ], true)
        ]),
        _: 3
      }, 8, ["class"]),
      createVNode(_component_v_uni_view, {
        class: normalizeClass(["u-steps-item__content", [`u-steps-item__content--${$data.parentData.direction}`]]),
        style: normalizeStyle([$options.contentStyle])
      }, {
        default: withCtx(() => [
          createVNode(_component_kui_text, {
            text: _ctx.title,
            type: $data.parentData.current == $data.index ? "main" : "content",
            lineHeight: "20px",
            size: $data.parentData.current == $data.index ? 28 : 26
          }, null, 8, ["text", "type", "size"]),
          renderSlot(_ctx.$slots, "desc", {}, () => [
            createVNode(_component_kui_text, {
              text: _ctx.desc,
              type: "tips",
              size: "24"
            }, null, 8, ["text"])
          ], true)
        ]),
        _: 3
      }, 8, ["class", "style"])
    ]),
    _: 3
  }, 8, ["class"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-b78012fc"]]);
export {
  index as default
};
