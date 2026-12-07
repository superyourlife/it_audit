import "./view.d362bcbf.js";
import { _ as _props, g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, z as normalizeClass, k as renderSlot, n as normalizeStyle, j as createCommentVNode, i as index$h } from "./index.11e532eb.js";
import { m as mpMixin } from "./mpMixin.942cc71e.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 默认的显示占位高度
  showHeight: {
    type: [String, Number],
    default: _props.readMore.showHeight
  },
  // 展开后是否显示"收起"按钮
  toggle: {
    type: Boolean,
    default: _props.readMore.toggle
  },
  // 关闭时的提示文字
  closeText: {
    type: String,
    default: _props.readMore.closeText
  },
  // 展开时的提示文字
  openText: {
    type: String,
    default: _props.readMore.openText
  },
  // 提示的文字颜色
  color: {
    type: String,
    default: _props.readMore.color
  },
  // 提示文字的大小
  fontSize: {
    type: [String, Number],
    default: _props.readMore.fontSize
  },
  // 是否显示阴影
  // 此参数不能写在props/readMore.js中进行默认配置，因为使用了条件编译，在外部js中
  // uni无法准确识别当前是否处于nvue还是非nvue下
  shadowStyle: {
    type: Object,
    default: () => ({
      backgroundImage: "linear-gradient(-180deg, rgba(255, 255, 255, 0) 0%, #fff 80%)",
      paddingTop: "100px",
      marginTop: "-100px"
    })
  },
  // 段落首行缩进的字符个数
  textIndent: {
    type: String,
    default: _props.readMore.textIndent
  },
  // open和close事件时，将此参数返回在回调参数中
  name: {
    type: [String, Number],
    default: _props.readMore.name
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-read-more",
  mixins: [mpMixin, mixin],
  props,
  data() {
    return {
      isLongContent: false,
      // 是否需要隐藏一部分内容
      status: "close",
      // 当前隐藏与显示的状态，close-收起状态，open-展开状态
      elId: uni.$koca.guid(),
      // 生成唯一class
      contentHeight: 100
      // 内容高度
    };
  },
  computed: {
    // 展开后无需阴影，收起时才需要阴影样式
    innerShadowStyle() {
      if (this.status === "open")
        return {};
      else
        return this.shadowStyle;
    }
  },
  mounted() {
    this.init();
  },
  methods: {
    async init() {
      this.getContentHeight().then((height) => {
        this.contentHeight = height;
        if (height > uni.$koca.getPx(this.showHeight)) {
          this.isLongContent = true;
          this.status = "close";
        }
      });
    },
    // 获取内容的高度
    async getContentHeight() {
      await uni.$koca.sleep(30);
      return new Promise((resolve) => {
        this.$uGetRect("." + this.elId).then((res) => {
          resolve(res.height);
        });
      });
    },
    // 展开或者收起
    toggleReadMore() {
      this.status = this.status === "close" ? "open" : "close";
      if (this.toggle == false)
        this.isLongContent = false;
      this.$emit(this.status, this.name);
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_view = index$h;
  const _component_kui_text = resolveComponent("kui-text");
  const _component_kui_icon = resolveComponent("kui-icon");
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-read-more" }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: "u-read-more__content",
        style: normalizeStyle({
          height: $data.isLongContent && $data.status === "close" ? _ctx.$koca.addUnit(_ctx.showHeight) : _ctx.$koca.addUnit($data.contentHeight),
          textIndent: _ctx.textIndent
        })
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, {
            class: normalizeClass(["u-read-more__content__inner", [$data.elId]]),
            ref: "u-read-more__content__inner"
          }, {
            default: withCtx(() => [
              renderSlot(_ctx.$slots, "default", {}, void 0, true)
            ]),
            _: 3
          }, 8, ["class"])
        ]),
        _: 3
      }, 8, ["style"]),
      $data.isLongContent ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 0,
        class: "u-read-more__toggle",
        style: normalizeStyle([$options.innerShadowStyle])
      }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "toggle", {}, () => [
            createVNode(_component_v_uni_view, {
              class: "u-read-more__toggle__text",
              onClick: $options.toggleReadMore
            }, {
              default: withCtx(() => [
                createVNode(_component_kui_text, {
                  text: $data.status === "close" ? _ctx.closeText : _ctx.openText,
                  color: _ctx.color,
                  size: _ctx.fontSize,
                  lineHeight: _ctx.fontSize,
                  margin: "0 5px 0 0"
                }, null, 8, ["text", "color", "size", "lineHeight"]),
                createVNode(_component_v_uni_view, { class: "u-read-more__toggle__icon" }, {
                  default: withCtx(() => [
                    createVNode(_component_kui_icon, {
                      color: _ctx.color,
                      size: _ctx.fontSize + 2,
                      name: $data.status === "close" ? "arrow-down" : "arrow-up"
                    }, null, 8, ["color", "size", "name"])
                  ]),
                  _: 1
                })
              ]),
              _: 1
            }, 8, ["onClick"])
          ], true)
        ]),
        _: 3
      }, 8, ["style"])) : createCommentVNode("", true)
    ]),
    _: 3
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-537748ea"]]);
export {
  index as default
};
