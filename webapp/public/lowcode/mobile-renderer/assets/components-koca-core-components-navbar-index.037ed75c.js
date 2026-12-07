import "./view.d362bcbf.js";
import { ao as theme, d as defineComponent, m as mergeDefaults, C as getCurrentInstance, s as ref, o as onMounted, a as openBlock, c as createBlock, b as withCtx, e as createVNode, z as normalizeClass, n as normalizeStyle, k as renderSlot, A as withDirectives, B as vShow, H as unref, f as createTextVNode, t as toDisplayString, j as createCommentVNode, D as nextTick, i as index$h, q as index$j } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import _sfc_main$1 from "./components-koca-core-components-view-index.6dfc5b66.js";
import KuiIcon from "./components-koca-core-components-icon-index.1cab6afc.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
import "./image.37801764.js";
import "./resize-sensor.e7233ed3.js";
import "./mpMixin.942cc71e.js";
const props = {
  kuiMeta: {},
  isBack: true,
  // label: 是否可返回
  fixed: true,
  // label: 是否固定
  immersive: false,
  // label: 是否沉浸式
  bgColor: theme.colorWhite,
  // label: 背景色  setter: string
  title: "",
  // label: 标题
  titleColor: theme.colorBlack,
  // label: 标题颜色 setter：string
  titleSize: 32,
  // label: 标题字体 setter: number
  leftIcon: "arrow-left",
  // label: 左侧图标 setter: string
  leftIconColor: theme.colorBlack,
  // label: 左侧图标颜色  tip: 左侧图标颜色
  rightIcon: "",
  // label: 右侧图标 setter: string
  rightIconColor: theme.colorBlack,
  // label: 右侧图标颜色  tip: 右侧图标颜色
  rightTextColor: theme.colorBlack,
  // label: 右侧文本颜色  tip: 右侧文本颜色
  borderBottom: false,
  // label: 底部边框
  autoBack: true,
  // label: 自动返回
  safeAreaInsetTop: true
  // label: 是否开启顶部安全区适配
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    isBack: { type: Boolean },
    fixed: { type: Boolean },
    immersive: { type: Boolean },
    bgColor: null,
    title: null,
    titleColor: null,
    titleSize: null,
    leftIcon: null,
    leftIconColor: null,
    rightIcon: null,
    rightIconColor: null,
    rightText: null,
    rightTextColor: null,
    borderBottom: { type: Boolean },
    autoBack: { type: Boolean },
    safeAreaInsetTop: { type: Boolean },
    contentNeedChange: { type: Boolean }
  }, {
    ...props
  }),
  emits: ["leftClicked", "rightClicked"],
  setup(__props, { expose, emit }) {
    const props2 = __props;
    const instance = getCurrentInstance();
    const { $koca } = getCurrentInstance().proxy;
    const systemInfo = $koca.base.sys();
    const statusBarHeight = ref(props2.safeAreaInsetTop ? systemInfo.statusBarHeight : 0);
    const backAction = () => {
      emit("leftClicked");
      if (props2.autoBack) {
        uni.$koca.router.back();
      }
    };
    const navbarHeight = ref(0);
    let retryCount = 0;
    const maxRetry = 3;
    const detectContentHeight = () => {
      nextTick(async () => {
        const nav = await $koca.view.measureViewById("navbar_content", instance);
        if ((!nav || nav.height == 0) && retryCount < maxRetry) {
          retryCount += 1;
          setTimeout(detectContentHeight, 300);
        } else {
          navbarHeight.value = nav.height;
        }
      });
    };
    onMounted(() => {
      detectContentHeight();
    });
    expose({
      detectContentHeight
    });
    return (_ctx, _cache) => {
      const _component_v_uni_view = index$h;
      const _component_v_uni_text = index$j;
      return openBlock(), createBlock(_sfc_main$1, { padding: 0 }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, { class: "navbar-container" }, {
            default: withCtx(() => [
              createVNode(_component_v_uni_view, {
                id: "navbar_content",
                class: normalizeClass([props2.fixed && "navbar-content"]),
                style: normalizeStyle({
                  paddingTop: statusBarHeight.value + "px",
                  background: props2.bgColor,
                  borderBottom: props2.borderBottom ? `1px #eaeaea solid` : ""
                })
              }, {
                default: withCtx(() => [
                  createVNode(_component_v_uni_view, null, {
                    default: withCtx(() => [
                      createVNode(_component_v_uni_view, {
                        class: "flex flex-center",
                        style: { "height": "44px" }
                      }, {
                        default: withCtx(() => [
                          createVNode(_component_v_uni_view, { class: "icon-wrap" }, {
                            default: withCtx(() => [
                              renderSlot(_ctx.$slots, "left", {}, () => [
                                withDirectives(createVNode(_component_v_uni_view, {
                                  class: "flex flex-center",
                                  style: { "height": "44px", "width": "60px" },
                                  onClick: backAction
                                }, {
                                  default: withCtx(() => [
                                    withDirectives(createVNode(KuiIcon, {
                                      name: props2.leftIcon,
                                      color: props2.leftIconColor,
                                      size: "44"
                                    }, null, 8, ["name", "color"]), [
                                      [vShow, props2.isBack]
                                    ])
                                  ]),
                                  _: 1
                                }, 512), [
                                  [vShow, props2.isBack]
                                ])
                              ], true)
                            ]),
                            _: 3
                          }),
                          createVNode(_component_v_uni_view, {
                            class: "flex-sub text-center",
                            style: normalizeStyle({
                              color: props2.titleColor,
                              fontSize: unref($koca).css.addUnit(props2.titleSize)
                            })
                          }, {
                            default: withCtx(() => [
                              createTextVNode(toDisplayString(props2.title), 1)
                            ]),
                            _: 1
                          }, 8, ["style"]),
                          createVNode(_component_v_uni_view, { class: "icon-wrap" }, {
                            default: withCtx(() => [
                              renderSlot(_ctx.$slots, "right", {}, () => [
                                createVNode(_component_v_uni_view, {
                                  class: "icon-wrap",
                                  style: { "justify-content": "end" }
                                }, {
                                  default: withCtx(() => [
                                    withDirectives(createVNode(_component_v_uni_view, {
                                      class: "flex flex-center",
                                      style: { "height": "44px", "width": "44px" },
                                      onClick: _cache[0] || (_cache[0] = ($event) => emit("rightClicked"))
                                    }, {
                                      default: withCtx(() => [
                                        createVNode(KuiIcon, {
                                          name: props2.rightIcon,
                                          color: props2.rightIconColor,
                                          size: "44"
                                        }, null, 8, ["name", "color"])
                                      ]),
                                      _: 1
                                    }, 512), [
                                      [vShow, props2.rightIcon]
                                    ]),
                                    withDirectives(createVNode(_component_v_uni_view, {
                                      class: "flex flex-center",
                                      style: { "height": "44px", "width": "88px" },
                                      onClick: _cache[1] || (_cache[1] = ($event) => emit("rightClicked"))
                                    }, {
                                      default: withCtx(() => [
                                        createVNode(_component_v_uni_text, {
                                          class: "font-small line-1",
                                          style: normalizeStyle({ color: props2.rightTextColor })
                                        }, {
                                          default: withCtx(() => [
                                            createTextVNode(toDisplayString(__props.rightText), 1)
                                          ]),
                                          _: 1
                                        }, 8, ["style"])
                                      ]),
                                      _: 1
                                    }, 512), [
                                      [vShow, props2.rightText]
                                    ])
                                  ]),
                                  _: 1
                                })
                              ], true)
                            ]),
                            _: 3
                          })
                        ]),
                        _: 3
                      })
                    ]),
                    _: 3
                  }),
                  createVNode(_component_v_uni_view, { id: "custom_content" }, {
                    default: withCtx(() => [
                      renderSlot(_ctx.$slots, "custom", {}, void 0, true)
                    ]),
                    _: 3
                  })
                ]),
                _: 3
              }, 8, ["class", "style"]),
              !props2.immersive ? (openBlock(), createBlock(_component_v_uni_view, {
                key: 0,
                class: "kui-navbar-placeholder",
                style: normalizeStyle({
                  width: "100%",
                  height: Number(navbarHeight.value) + "px"
                })
              }, null, 8, ["style"])) : createCommentVNode("", true)
            ]),
            _: 3
          })
        ]),
        _: 3
      });
    };
  }
});
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["__scopeId", "data-v-72207e2e"]]);
export {
  index as default
};
