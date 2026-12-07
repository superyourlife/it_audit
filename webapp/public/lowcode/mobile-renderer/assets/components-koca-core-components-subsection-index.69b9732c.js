import "./view.d362bcbf.js";
import { _ as _props, g as mixin, a as openBlock, c as createBlock, b as withCtx, e as createVNode, z as normalizeClass, n as normalizeStyle, l as createElementBlock, p as renderList, f as createTextVNode, t as toDisplayString, F as Fragment, i as index$h, q as index$j } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // tab的数据
  list: {
    type: Array,
    default: _props.subsection.list
  },
  // 当前活动的tab的index
  current: {
    type: [String, Number],
    default: _props.subsection.current
  },
  // 激活的颜色
  activeColor: {
    type: String,
    default: _props.subsection.activeColor
  },
  // 未激活的颜色
  inactiveColor: {
    type: String,
    default: _props.subsection.inactiveColor
  },
  // 模式选择，mode=button为按钮形式，mode=subsection时为分段模式
  mode: {
    type: String,
    default: _props.subsection.mode
  },
  // 外观形状，mode=subsection时生效，square/circle
  shape: {
    type: String,
    default: _props.subsection.shape
  },
  // 字体大小
  fontSize: {
    type: [String, Number],
    default: _props.subsection.fontSize
  },
  // 激活tab的字体是否加粗
  bold: {
    type: Boolean,
    default: _props.subsection.bold
  },
  // mode = button时，组件背景颜色
  bgColor: {
    type: String,
    default: _props.subsection.bgColor
  },
  // 从list元素对象中读取的键名
  keyName: {
    type: String,
    default: _props.subsection.keyName
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-subsection",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      // 组件尺寸
      itemRect: {
        width: 0,
        height: 0
      }
    };
  },
  watch: {
    list(newValue, oldValue) {
      this.init();
    },
    current: {
      immediate: true,
      handler(n) {
      }
    }
  },
  computed: {
    wrapperStyle() {
      const style = {};
      if (this.mode === "button") {
        style.backgroundColor = this.bgColor;
      }
      return style;
    },
    // 滑块的样式
    barStyle() {
      const style = {};
      style.width = `${this.itemRect.width}px`;
      style.height = `${this.itemRect.height}px`;
      style.transform = `translateX(${this.current * this.itemRect.width}px)`;
      if (this.mode === "subsection") {
        style.backgroundColor = this.activeColor;
      }
      return style;
    },
    // 分段器item的样式
    itemStyle(index2) {
      return (index3) => {
        const style = {};
        if (this.mode === "subsection") {
          style.borderColor = this.activeColor;
          style.borderWidth = "1px";
          style.borderStyle = "solid";
        }
        return style;
      };
    },
    // 分段器文字颜色
    textStyle(index2) {
      return (index3) => {
        const style = {};
        style.fontWeight = this.bold && this.current === index3 ? "bold" : "normal";
        style.fontSize = uni.$koca.addUnit(this.fontSize);
        if (this.mode === "subsection") {
          style.color = this.current === index3 ? "#fff" : this.inactiveColor;
        } else {
          style.color = this.current === index3 ? this.activeColor : this.inactiveColor;
        }
        return style;
      };
    }
  },
  mounted() {
    this.init();
  },
  methods: {
    init() {
      uni.$koca.sleep().then(() => this.getRect());
    },
    // 判断展示文本
    getText(item) {
      return typeof item === "object" ? item[this.keyName] : item;
    },
    // 获取组件的尺寸
    getRect() {
      this.$uGetRect(".u-subsection__item--0").then((size) => {
        this.itemRect = size;
      });
    },
    clickHandler(index2) {
      this.$emit("change", index2);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  const _component_v_uni_text = index$j;
  return openBlock(), createBlock(_component_v_uni_view, {
    class: normalizeClass(["u-subsection", [`u-subsection--${_ctx.mode}`]]),
    ref: "u-subsection",
    style: normalizeStyle([
      _ctx.$koca.addStyle(_ctx.customStyle),
      $options.wrapperStyle,
      { borderRadius: _ctx.shape == "circle" ? "500px" : "" }
    ])
  }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: normalizeClass(["u-subsection__bar", [
          _ctx.mode === "button" && "u-subsection--button__bar",
          _ctx.current === 0 && _ctx.mode === "subsection" && "u-subsection__bar--first",
          _ctx.current > 0 && _ctx.current < _ctx.list.length - 1 && _ctx.mode === "subsection" && "u-subsection__bar--center",
          _ctx.current === _ctx.list.length - 1 && _ctx.mode === "subsection" && "u-subsection__bar--last"
        ]]),
        ref: "u-subsection__bar",
        style: normalizeStyle([$options.barStyle])
      }, null, 8, ["style", "class"]),
      (openBlock(true), createElementBlock(Fragment, null, renderList(_ctx.list, (item, index2) => {
        return openBlock(), createBlock(_component_v_uni_view, {
          class: normalizeClass(["u-subsection__item", [
            `u-subsection__item--${index2}`,
            index2 < _ctx.list.length - 1 && "u-subsection__item--no-border-right",
            index2 === 0 && "u-subsection__item--first",
            index2 === _ctx.list.length - 1 && "u-subsection__item--last"
          ]]),
          ref_for: true,
          ref: `u-subsection__item--${index2}`,
          style: normalizeStyle([
            $options.itemStyle(index2),
            {
              borderTopLeftRadius: _ctx.shape == "circle" && _ctx.mode == "subsection" && index2 === 0 ? "500px" : "",
              borderBottomLeftRadius: _ctx.shape == "circle" && _ctx.mode == "subsection" && index2 === 0 ? "500px" : "",
              borderTopRightRadius: _ctx.shape == "circle" && _ctx.mode == "subsection" && index2 === _ctx.list.length - 1 ? "500px" : "",
              borderBottomRightRadius: _ctx.shape == "circle" && _ctx.mode == "subsection" && index2 === _ctx.list.length - 1 ? "500px" : ""
            }
          ]),
          onClick: ($event) => $options.clickHandler(index2),
          key: index2
        }, {
          default: withCtx(() => [
            createVNode(_component_v_uni_text, {
              class: "u-subsection__item__text",
              style: normalizeStyle([$options.textStyle(index2)])
            }, {
              default: withCtx(() => [
                createTextVNode(toDisplayString($options.getText(item)), 1)
              ]),
              _: 2
            }, 1032, ["style"])
          ]),
          _: 2
        }, 1032, ["class", "style", "onClick"]);
      }), 128))
    ]),
    _: 1
  }, 8, ["class", "style"]);
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-416c70a7"]]);
export {
  index as default
};
