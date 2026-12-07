import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, f as createTextVNode, t as toDisplayString, k as renderSlot, n as normalizeStyle, j as createCommentVNode, i as index$h } from "./index.11e532eb.js";
const props = {
  title: "",
  // label: 标题
  subtitle: "",
  // label: 副标题
  value1: "",
  // 值1  tips: 右侧值1
  value2: "",
  // 值1  tips: 右侧值2
  value1Color: "#67c23a",
  // 值1颜色 tips: 右侧值1的字体颜色
  value2Color: "#3ab2fc",
  // 值2颜色 tips: 右侧值2的字体颜色
  value1Bgc1: "#f0f8e8",
  // 值1背景  tips: 右侧值1的背景色
  value1Bgc2: "#ebf5fe",
  // 值2背景  tips: 右侧值2的背景色
  arrow: true,
  // label: 显示箭头  tips: 是否显示箭头，默认显示
  haveLine: true,
  // label: 线条   tips: 是否显示线条
  dtitle1: "收益率",
  // label: 详情标题1   tips: 详情部分左侧标题
  dtitle2: "剩余期限",
  // label: 详情标题2   tips: 详情部分中间标题
  dtitle3: "转让份额",
  // label: 详情标题3  tips: 详情部分右侧标题
  dvalue1: "",
  // label: 详情值1   tips: 详情部分左侧值
  dvalue2: "",
  // label: 详情值2   tips: 详情部分值
  dvalue3: ""
  // label: 详情值3  tips: 详情部分值
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    title: null,
    subtitle: null,
    value1: null,
    value2: null,
    value1Color: null,
    value2Color: null,
    value1Bgc1: null,
    value1Bgc2: null,
    arrow: { type: Boolean },
    haveLine: { type: Boolean },
    dtitle1: null,
    dtitle2: null,
    dtitle3: null,
    dvalue1: null,
    dvalue2: null,
    dvalue3: null
  }, {
    ...props
  }),
  setup(__props) {
    const props2 = __props;
    return (_ctx, _cache) => {
      const _component_v_uni_view = index$h;
      const _component_kui_icon = resolveComponent("kui-icon");
      const _component_kui_line = resolveComponent("kui-line");
      return openBlock(), createBlock(_component_v_uni_view, {
        class: "flex flex-v radius padding-small",
        style: { "background-color": "white" }
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, {
            class: "flex center-v",
            style: { "height": "112rpx" }
          }, {
            default: withCtx(() => [
              createVNode(_component_v_uni_view, { class: "font-bold font-normal" }, {
                default: withCtx(() => [
                  createTextVNode(toDisplayString(props2.title), 1)
                ]),
                _: 1
              }),
              createVNode(_component_v_uni_view, { class: "font-mini color-gray" }, {
                default: withCtx(() => [
                  createTextVNode(toDisplayString(props2.subtitle), 1)
                ]),
                _: 1
              }),
              createVNode(_component_v_uni_view, { class: "flex-sub" }),
              renderSlot(_ctx.$slots, "value", {}, () => [
                props2.value1 ? (openBlock(), createBlock(_component_v_uni_view, {
                  key: 0,
                  class: "font-mini radius-mini margin-r-mini",
                  style: normalizeStyle([{ "padding": "6rpx" }, {
                    backgroundColor: props2.value1Bgc1,
                    color: props2.value1Color
                  }])
                }, {
                  default: withCtx(() => [
                    createTextVNode(toDisplayString(props2.value1), 1)
                  ]),
                  _: 1
                }, 8, ["style"])) : createCommentVNode("", true),
                props2.value2 ? (openBlock(), createBlock(_component_v_uni_view, {
                  key: 1,
                  class: "font-mini radius-mini margin-r",
                  style: normalizeStyle([{ "padding": "6rpx" }, {
                    backgroundColor: props2.value1Bgc2,
                    color: props2.value2Color
                  }])
                }, {
                  default: withCtx(() => [
                    createTextVNode(toDisplayString(props2.value2), 1)
                  ]),
                  _: 1
                }, 8, ["style"])) : createCommentVNode("", true)
              ]),
              props2.arrow ? (openBlock(), createBlock(_component_kui_icon, {
                key: 0,
                name: "arrow-right",
                color: "#999"
              })) : createCommentVNode("", true)
            ]),
            _: 3
          }),
          props2.haveLine ? (openBlock(), createBlock(_component_kui_line, { key: 0 })) : createCommentVNode("", true),
          renderSlot(_ctx.$slots, "detail", {}, () => [
            createVNode(_component_v_uni_view, {
              class: "flex center-v",
              style: { "height": "164rpx" }
            }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_view, { class: "flex-sub" }, {
                  default: withCtx(() => [
                    renderSlot(_ctx.$slots, "dvalue1", {}, () => [
                      createVNode(_component_v_uni_view, { class: "flex center-v" }, {
                        default: withCtx(() => [
                          createVNode(_component_v_uni_view, {
                            class: "font-bold",
                            style: { "color": "#f70000", "font-size": "48rpx" }
                          }, {
                            default: withCtx(() => [
                              createTextVNode(toDisplayString(props2.dvalue1), 1)
                            ]),
                            _: 1
                          }),
                          createVNode(_component_v_uni_view, { style: { "color": "#f70000", "font-size": "24rpx" } }, {
                            default: withCtx(() => [
                              createTextVNode("%")
                            ]),
                            _: 1
                          })
                        ]),
                        _: 1
                      })
                    ]),
                    createVNode(_component_v_uni_view, { style: { "font-size": "28rpx", "color": "#000000b8" } }, {
                      default: withCtx(() => [
                        createTextVNode(toDisplayString(props2.dtitle1), 1)
                      ]),
                      _: 1
                    })
                  ]),
                  _: 3
                }),
                createVNode(_component_v_uni_view, { class: "flex-sub" }, {
                  default: withCtx(() => [
                    renderSlot(_ctx.$slots, "dvalue2", {}, () => [
                      createVNode(_component_v_uni_view, { class: "flex center-v" }, {
                        default: withCtx(() => [
                          createVNode(_component_v_uni_view, {
                            class: "font-bold",
                            style: { "color": "black", "font-size": "48rpx" }
                          }, {
                            default: withCtx(() => [
                              createTextVNode(toDisplayString(props2.dvalue2), 1)
                            ]),
                            _: 1
                          })
                        ]),
                        _: 1
                      })
                    ]),
                    createVNode(_component_v_uni_view, { style: { "font-size": "28rpx", "color": "#000000b8" } }, {
                      default: withCtx(() => [
                        createTextVNode(toDisplayString(props2.dtitle2), 1)
                      ]),
                      _: 1
                    })
                  ]),
                  _: 3
                }),
                createVNode(_component_v_uni_view, { class: "flex-sub" }, {
                  default: withCtx(() => [
                    renderSlot(_ctx.$slots, "dvalue3", {}, () => [
                      createVNode(_component_v_uni_view, { class: "flex center-v" }, {
                        default: withCtx(() => [
                          createVNode(_component_v_uni_view, {
                            class: "font-bold margin-r-mini",
                            style: { "color": "black", "font-size": "48rpx" }
                          }, {
                            default: withCtx(() => [
                              createTextVNode(toDisplayString(props2.dvalue3), 1)
                            ]),
                            _: 1
                          })
                        ]),
                        _: 1
                      })
                    ]),
                    createVNode(_component_v_uni_view, { style: { "font-size": "28rpx", "color": "#000000b8" } }, {
                      default: withCtx(() => [
                        createTextVNode(toDisplayString(props2.dtitle3), 1)
                      ]),
                      _: 1
                    })
                  ]),
                  _: 3
                })
              ]),
              _: 3
            })
          ])
        ]),
        _: 3
      });
    };
  }
});
export {
  _sfc_main as default
};
