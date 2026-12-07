import { _ as _props, g as mixin, aj as createAnimation$1, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, ak as createSlots, k as renderSlot, j as createCommentVNode, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 标题
  title: {
    type: String,
    default: _props.collapseItem.title
  },
  // 标题右侧内容
  value: {
    type: String,
    default: _props.collapseItem.value
  },
  // 标题下方的描述信息
  label: {
    type: String,
    default: _props.collapseItem.label
  },
  // 是否禁用折叠面板
  disabled: {
    type: Boolean,
    default: _props.collapseItem.disabled
  },
  // 是否展示右侧箭头并开启点击反馈
  isLink: {
    type: Boolean,
    default: _props.collapseItem.isLink
  },
  // 是否开启点击反馈
  clickable: {
    type: Boolean,
    default: _props.collapseItem.clickable
  },
  // 是否显示内边框
  border: {
    type: Boolean,
    default: _props.collapseItem.border
  },
  // 标题的对齐方式
  align: {
    type: String,
    default: _props.collapseItem.align
  },
  // 唯一标识符
  name: {
    type: [String, Number],
    default: _props.collapseItem.name
  },
  // 标题左侧图片，可为绝对路径的图片或内置图标
  icon: {
    type: String,
    default: _props.collapseItem.icon
  },
  // 面板展开收起的过渡时间，单位ms
  duration: {
    type: Number,
    default: _props.collapseItem.duration
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-collapse-item",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      elId: uni.$koca.guid(),
      // uni.createAnimation的导出数据
      animationData: {},
      // 是否展开状态
      expanded: false,
      // 根据expanded确定是否显示border，为了控制展开时，cell的下划线更好的显示效果，进行一定时间的延时
      showBorder: false,
      // 是否动画中，如果是则不允许继续触发点击
      animating: false,
      // 父组件u-collapse的参数
      parentData: {
        accordion: false,
        border: false
      }
    };
  },
  watch: {
    expanded(n) {
      clearTimeout(this.timer);
      this.timer = null;
      this.timer = setTimeout(
        () => {
          this.showBorder = n;
        },
        n ? 10 : 290
      );
    }
  },
  mounted() {
    this.init();
  },
  methods: {
    // 异步获取内容，或者动态修改了内容时，需要重新初始化
    init() {
      this.updateParentData();
      if (!this.parent) {
        return uni.$koca.error("u-collapse-item必须要搭配u-collapse组件使用");
      }
      const { value, accordion, children = [] } = this.parent;
      if (accordion) {
        if (uni.$koca.test.array(value)) {
          return uni.$koca.error("手风琴模式下，u-collapse组件的value参数不能为数组");
        }
        this.expanded = this.name == value;
      } else {
        if (!uni.$koca.test.array(value) && value !== null) {
          return uni.$koca.error("非手风琴模式下，u-collapse组件的value参数必须为数组");
        }
        this.expanded = (value || []).some((item) => item == this.name);
      }
      this.$nextTick(function() {
        this.setContentAnimate();
      });
    },
    updateParentData() {
      this.getParentData("u-collapse");
    },
    async setContentAnimate() {
      const rect = await this.queryRect();
      const height = this.expanded ? rect.height : 0;
      this.animating = true;
      const animation = createAnimation$1({
        timingFunction: "ease-in-out"
      });
      animation.height(height).step({
        duration: this.duration
      }).step();
      this.animationData = animation.export();
      uni.$koca.sleep(this.duration).then(() => {
        this.animating = false;
      });
    },
    // 点击collapsehead头部
    clickHandler() {
      if (this.disabled && this.animating)
        return;
      this.parent && this.parent.onChange(this);
    },
    // 查询内容高度
    queryRect() {
      return new Promise((resolve) => {
        this.$uGetRect(`#${this.elId}`).then((size) => {
          resolve(size);
        });
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_cell = resolveComponent("kui-cell");
  const _component_v_uni_view = index$h;
  const _component_kui_line = resolveComponent("kui-line");
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-collapse-item" }, {
    default: withCtx(() => [
      createVNode(_component_kui_cell, {
        title: _ctx.title,
        value: _ctx.value,
        label: _ctx.label,
        icon: _ctx.icon,
        isLink: _ctx.isLink,
        clickable: _ctx.clickable,
        border: $data.parentData.border && $data.showBorder,
        onClicked: $options.clickHandler,
        arrowDirection: $data.expanded ? "up" : "down",
        disabled: _ctx.disabled
      }, createSlots({ _: 2 }, [
        _ctx.$slots.title ? {
          name: "title",
          fn: withCtx(() => [
            renderSlot(_ctx.$slots, "title", {}, void 0, true)
          ])
        } : void 0,
        _ctx.$slots.icon ? {
          name: "icon",
          fn: withCtx(() => [
            renderSlot(_ctx.$slots, "icon", {}, void 0, true)
          ])
        } : void 0,
        _ctx.$slots.value ? {
          name: "value",
          fn: withCtx(() => [
            renderSlot(_ctx.$slots, "value", {}, void 0, true)
          ])
        } : void 0,
        _ctx.$slots["right-icon"] ? {
          name: "right-icon",
          fn: withCtx(() => [
            renderSlot(_ctx.$slots, "right-icon", {}, void 0, true)
          ])
        } : void 0
      ]), 1032, ["title", "value", "label", "icon", "isLink", "clickable", "border", "onClicked", "arrowDirection", "disabled"]),
      createVNode(_component_v_uni_view, {
        class: "u-collapse-item__content",
        animation: $data.animationData,
        ref: "animation"
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, {
            class: "u-collapse-item__content__text content-class",
            id: $data.elId,
            ref: $data.elId
          }, {
            default: withCtx(() => [
              renderSlot(_ctx.$slots, "default", {}, void 0, true)
            ]),
            _: 3
          }, 8, ["id"])
        ]),
        _: 3
      }, 8, ["animation"]),
      $data.parentData.border ? (openBlock(), createBlock(_component_kui_line, { key: 0 })) : createCommentVNode("", true)
    ]),
    _: 3
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-774f00a4"]]);
export {
  index as default
};
