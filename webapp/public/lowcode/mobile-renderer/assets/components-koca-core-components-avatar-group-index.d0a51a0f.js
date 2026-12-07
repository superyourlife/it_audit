import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, l as createElementBlock, p as renderList, n as normalizeStyle, e as createVNode, j as createCommentVNode, F as Fragment, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 头像图片组
  urls: {
    type: Array,
    default: _props.avatarGroup.urls
  },
  // 最多展示的头像数量
  maxCount: {
    type: [String, Number],
    default: _props.avatarGroup.maxCount
  },
  // 头像形状
  shape: {
    type: String,
    default: _props.avatarGroup.shape
  },
  // 图片裁剪模式
  mode: {
    type: String,
    default: _props.avatarGroup.mode
  },
  // 超出maxCount时是否显示查看更多的提示
  showMore: {
    type: Boolean,
    default: _props.avatarGroup.showMore
  },
  // 头像大小
  size: {
    type: [String, Number],
    default: _props.avatarGroup.size
  },
  // 指定从数组的对象元素中读取哪个属性作为图片地址
  keyName: {
    type: String,
    default: _props.avatarGroup.keyName
  },
  // 头像之间的遮挡比例
  gap: {
    type: [String, Number],
    validator(value) {
      return value >= 0 && value <= 1;
    },
    default: _props.avatarGroup.gap
  },
  // 需额外显示的值
  extraValue: {
    type: [Number, String],
    default: _props.avatarGroup.extraValue
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-avatar-group",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {};
  },
  computed: {
    showUrl() {
      return this.urls.slice(0, this.maxCount);
    }
  },
  methods: {
    clickHandler() {
      this.$emit("showMore");
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_kui_avatar = resolveComponent("kui-avatar");
  const _component_kui_text = resolveComponent("kui-text");
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-avatar-group" }, {
    default: withCtx(() => [
      (openBlock(true), createElementBlock(Fragment, null, renderList($options.showUrl, (item, index2) => {
        return openBlock(), createBlock(_component_v_uni_view, {
          class: "u-avatar-group__item",
          key: index2,
          style: normalizeStyle({
            marginLeft: index2 === 0 ? 0 : _ctx.$koca.addUnit(-_ctx.size * _ctx.gap)
          })
        }, {
          default: withCtx(() => [
            createVNode(_component_kui_avatar, {
              size: _ctx.size,
              shape: _ctx.shape,
              mode: _ctx.mode,
              src: _ctx.$koca.test.object(item) ? _ctx.keyName && item[_ctx.keyName] || item.url : item
            }, null, 8, ["size", "shape", "mode", "src"]),
            _ctx.showMore && index2 === $options.showUrl.length - 1 && (_ctx.urls.length > _ctx.maxCount || _ctx.extraValue > 0) ? (openBlock(), createBlock(_component_v_uni_view, {
              key: 0,
              class: "u-avatar-group__item__show-more",
              onClick: $options.clickHandler
            }, {
              default: withCtx(() => [
                createVNode(_component_kui_text, {
                  color: "#ffffff",
                  size: _ctx.size * 0.4,
                  text: `+${_ctx.extraValue || _ctx.urls.length - $options.showUrl.length}`,
                  align: "center",
                  customStyle: "justify-content: center"
                }, null, 8, ["size", "text"])
              ]),
              _: 1
            }, 8, ["onClick"])) : createCommentVNode("", true)
          ]),
          _: 2
        }, 1032, ["style"]);
      }), 128))
    ]),
    _: 1
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-50269855"]]);
export {
  index as default
};
