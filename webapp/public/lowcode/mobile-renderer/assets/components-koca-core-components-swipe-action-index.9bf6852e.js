import "./view.d362bcbf.js";
import { _ as _props, m as mixin, i as index$h } from "./index.27da5249.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { openBlock, createBlock, withCtx, renderSlot } from "vue";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 是否自动关闭其他swipe按钮组
  autoClose: {
    type: Boolean,
    default: _props.swipeAction.autoClose
  }
};
const _sfc_main = {
  name: "u-swipe-action",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {};
  },
  provide() {
    return {
      swipeAction: this
    };
  },
  computed: {
    // 这里computed的变量，都是子组件u-swipe-action-item需要用到的，由于头条小程序的兼容性差异，子组件无法实时监听父组件参数的变化
    // 所以需要手动通知子组件，这里返回一个parentData变量，供watch监听，在其中去通知每一个子组件重新从父组件(u-swipe-action-item)
    // 拉取父组件新的变化后的参数
    parentData() {
      return [this.autoClose];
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
  created() {
    this.children = [];
  },
  methods: {
    closeOther(child) {
      if (this.autoClose) {
        this.children.map((item, index2) => {
          if (child !== item) {
            item.closeHandler();
          }
        });
      }
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-swipe-action" }, {
    default: withCtx(() => [
      renderSlot(_ctx.$slots, "default")
    ]),
    _: 3
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render]]);
export {
  index as default
};
