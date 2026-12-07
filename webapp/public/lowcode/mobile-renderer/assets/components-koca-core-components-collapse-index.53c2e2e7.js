import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, j as createCommentVNode, k as renderSlot, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 当前展开面板的name，非手风琴模式：[<string | number>]，手风琴模式：string | number
  value: {
    type: [String, Number, Array, null],
    default: _props.collapse.value
  },
  // 是否手风琴模式
  accordion: {
    type: Boolean,
    default: _props.collapse.accordion
  },
  // 是否显示外边框
  border: {
    type: Boolean,
    default: _props.collapse.border
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-collapse",
  mixins: [mpMixin, mixin],
  props,
  watch: {
    needInit() {
      this.init();
    }
  },
  created() {
    this.children = [];
  },
  computed: {
    needInit() {
      return [this.accordion, this.value];
    }
  },
  watch: {
    // 当父组件需要子组件需要共享的参数发生了变化，手动通知子组件
    parentData() {
      if (this.children.length) {
        this.children.map((child) => {
          typeof child.updateParentData === "function" && child.updateParentData();
        });
      }
    }
  },
  methods: {
    // 重新初始化一次内部的所有子元素
    init() {
      this.children.map((child) => {
        child.init();
      });
    },
    /**
     * collapse-item被点击时触发，由collapse统一处理各子组件的状态
     * @param {Object} target 被操作的面板的实例
     */
    onChange(target) {
      let changeArr = [];
      this.children.map((child, index2) => {
        if (this.accordion) {
          child.expanded = child === target ? !target.expanded : false;
          child.setContentAnimate();
        } else {
          if (child === target) {
            child.expanded = !child.expanded;
            child.setContentAnimate();
          }
        }
        changeArr.push({
          // 如果没有定义name属性，则默认返回组件的index索引
          name: child.name || index2,
          status: child.expanded ? "open" : "close"
        });
      });
      this.$emit("change", changeArr);
      this.$emit(target.expanded ? "open" : "close", target.name);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_line = resolveComponent("kui-line");
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-collapse" }, {
    default: withCtx(() => [
      _ctx.border ? (openBlock(), createBlock(_component_kui_line, { key: 0 })) : createCommentVNode("", true),
      renderSlot(_ctx.$slots, "default", {}, void 0, true)
    ]),
    _: 3
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-83bdef20"]]);
export {
  index as default
};
