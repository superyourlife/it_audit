import "./text.99ce2b32.js";
import { g as mixin, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, l as createElementBlock, p as renderList, h as withModifiers, n as normalizeStyle, f as createTextVNode, t as toDisplayString, z as normalizeClass, F as Fragment, k as renderSlot, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  // 标题选中时的样式
  activeStyle: {
    type: [String, Object],
    default: () => ({
      color: "#2979ff",
      fontSize: "14px"
    })
  },
  // 标题未选中时的样式
  inactiveStyle: {
    type: [String, Object],
    default: () => ({
      color: "#606266",
      fontSize: "14px"
    })
  },
  // 点击遮罩是否关闭菜单
  closeOnClickMask: {
    type: Boolean,
    default: true
  },
  // 点击当前激活项标题是否关闭菜单
  closeOnClickSelf: {
    type: Boolean,
    default: true
  },
  // 过渡时间
  duration: {
    type: [Number, String],
    default: 300
  },
  // 标题菜单的高度
  height: {
    type: [Number, String],
    default: 40
  },
  // 是否显示下边框
  borderBottom: {
    type: Boolean,
    default: false
  },
  // 标题的字体大小
  titleSize: {
    type: [Number, String],
    default: 14
  },
  // 下拉出来的内容部分的圆角值
  borderRadius: {
    type: [Number, String],
    default: 0
  },
  // 菜单右侧的icon图标
  menuIcon: {
    type: String,
    default: "arrow-down"
  },
  // 菜单右侧图标的大小
  menuIconSize: {
    type: [Number, String],
    default: 14
  }
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = {
  name: "u-dropdown",
  mixins: [mixin],
  props,
  data() {
    return {
      // �˵�����
      menuList: [],
      current: 0
    };
  },
  computed: {},
  created() {
    this.children = [];
  },
  methods: {
    clickHandler(item, index2) {
      this.children.map((child) => {
        if (child.title === item.title) {
          child.$emit("clicked");
          child.setContentAnimate(child.show ? 0 : 300);
          child.show = !child.show;
        } else {
          child.show = false;
          child.setContentAnimate(0);
        }
      });
    },
    // ��ȡ��ǩ�ĳߴ�λ��
    queryRect(el) {
      return new Promise((resolve) => {
        this.$uGetRect(`.${el}`).then((size) => {
          resolve(size);
        });
      });
    }
  }
};
function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
  const _component_v_uni_text = index$j;
  const _component_kui_icon = resolveComponent("kui-icon");
  const _component_v_uni_view = index$h;
  return openBlock(), createBlock(_component_v_uni_view, { class: "u-drawdown" }, {
    default: withCtx(() => [
      createVNode(_component_v_uni_view, {
        class: "u-dropdown__menu",
        style: normalizeStyle({
          height: _ctx.$koca.addUnit(_ctx.height)
        }),
        ref: "u-dropdown__menu"
      }, {
        default: withCtx(() => [
          (openBlock(true), createElementBlock(Fragment, null, renderList($data.menuList, (item, index2) => {
            return openBlock(), createBlock(_component_v_uni_view, {
              class: "u-dropdown__menu__item",
              key: index2,
              onClick: withModifiers(($event) => $options.clickHandler(item, index2), ["stop"])
            }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_view, { class: "u-dropdown__menu__item__content" }, {
                  default: withCtx(() => [
                    createVNode(_component_v_uni_text, {
                      class: "u-dropdown__menu__item__content__text",
                      style: normalizeStyle([index2 === $data.current ? _ctx.activeStyle : _ctx.inactiveStyle])
                    }, {
                      default: withCtx(() => [
                        createTextVNode(toDisplayString(item.title), 1)
                      ]),
                      _: 2
                    }, 1032, ["style"]),
                    createVNode(_component_v_uni_view, {
                      class: normalizeClass(["u-dropdown__menu__item__content__arrow", [
                        index2 === $data.current && "u-dropdown__menu__item__content__arrow--rotate"
                      ]])
                    }, {
                      default: withCtx(() => [
                        createVNode(_component_kui_icon, {
                          name: _ctx.menuIcon,
                          size: _ctx.$koca.addUnit(_ctx.menuIconSize)
                        }, null, 8, ["name", "size"])
                      ]),
                      _: 2
                    }, 1032, ["class"])
                  ]),
                  _: 2
                }, 1024)
              ]),
              _: 2
            }, 1032, ["onClick"]);
          }), 128))
        ]),
        _: 1
      }, 8, ["style"]),
      createVNode(_component_v_uni_view, { class: "u-dropdown__content" }, {
        default: withCtx(() => [
          renderSlot(_ctx.$slots, "default", {}, void 0, true)
        ]),
        _: 3
      })
    ]),
    _: 3
  });
}
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["render", _sfc_render], ["__scopeId", "data-v-ab7e0156"]]);
export {
  index as default
};
