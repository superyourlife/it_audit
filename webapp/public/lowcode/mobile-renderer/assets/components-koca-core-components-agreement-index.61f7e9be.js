import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, s as ref, u as reactive, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, f as createTextVNode, t as toDisplayString, j as createCommentVNode, i as index$h } from "./index.11e532eb.js";
const props = {
  content: "",
  // label: 协议内容
  type: "normal",
  // label: 类型 tips: normal / popup / fullscreen
  show: false,
  // label: 是否显示
  shape: "square"
  // label: 形状 tips: square: 方形 circle: 圆形
  //countdown: '5' // label: 倒计时秒数
  //TODO: 是否显示不同意，显示倒计时，倒计时秒数
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    content: null,
    type: null,
    countdown: null,
    show: { type: Boolean },
    shape: null
  }, {
    ...props
  }),
  emits: ["update:show", "kuiOutput"],
  setup(__props, { emit }) {
    const props2 = __props;
    const selected = ref(false);
    const contentStyle = {
      a: "color: #3261FF; font-size:32rpx",
      span: "font-size: 30rpx"
    };
    const tagStyle = reactive({
      table: "box-sizing: border-box; border-top: 1px solid #dfe2e5; border-left: 1px solid #dfe2e5;",
      th: "border-right: 1px solid #dfe2e5; border-bottom: 1px solid #dfe2e5;",
      td: "border-right: 1px solid #dfe2e5; border-bottom: 1px solid #dfe2e5;",
      li: "margin: 5px 0;"
    });
    const change = (v) => {
      emit("kuiOutput", selected.value);
    };
    const onSelect = () => {
      selected.value = !selected.value;
      emit("kuiOutput", selected.value);
    };
    const linkTap = (obj) => {
      console.log(obj);
    };
    const cancel = () => {
      emit("update:show", false);
      emit("kuiOutput", false);
    };
    const confirm = () => {
      emit("update:show", false);
      emit("kuiOutput", true);
    };
    return (_ctx, _cache) => {
      const _component_kui_checkbox = resolveComponent("kui-checkbox");
      const _component_kui_parse = resolveComponent("kui-parse");
      const _component_v_uni_view = index$h;
      const _component_kui_checkbox_group = resolveComponent("kui-checkbox-group");
      const _component_kui_gap = resolveComponent("kui-gap");
      const _component_kui_button = resolveComponent("kui-button");
      const _component_kui_footer = resolveComponent("kui-footer");
      const _component_kui_view = resolveComponent("kui-view");
      const _component_kui_page = resolveComponent("kui-page");
      const _component_kui_overlay = resolveComponent("kui-overlay");
      const _component_kui_modal = resolveComponent("kui-modal");
      return props2.type == "normal" ? (openBlock(), createBlock(_component_v_uni_view, {
        key: 0,
        class: "padding"
      }, {
        default: withCtx(() => [
          createVNode(_component_kui_checkbox_group, null, {
            default: withCtx(() => [
              createVNode(_component_v_uni_view, {
                class: "flex",
                onClick: onSelect
              }, {
                default: withCtx(() => [
                  createVNode(_component_kui_checkbox, {
                    onChange: change,
                    shape: props2.shape,
                    checked: selected.value
                  }, null, 8, ["shape", "checked"]),
                  createVNode(_component_kui_parse, {
                    content: props2.content,
                    tagStyle: contentStyle,
                    onLinktap: linkTap
                  }, null, 8, ["content"])
                ]),
                _: 1
              })
            ]),
            _: 1
          })
        ]),
        _: 1
      })) : props2.type == "fullscreen" ? (openBlock(), createBlock(_component_kui_overlay, {
        key: 1,
        show: props2.show,
        opacity: "0.0"
      }, {
        default: withCtx(() => [
          createVNode(_component_kui_page, { style: { "background-color": "white" } }, {
            default: withCtx(() => [
              createVNode(_component_kui_view, { style: { "height": "100vh", "overflow-y": "scroll" } }, {
                default: withCtx(() => [
                  createVNode(_component_kui_parse, {
                    "container-style": "padding: 20px",
                    content: props2.content,
                    "lazy-load": "",
                    "scroll-table": "",
                    selectable: "",
                    "use-anchor": "",
                    "tag-style": tagStyle
                  }, null, 8, ["content", "tag-style"]),
                  createVNode(_component_kui_gap, { height: "20" }),
                  createVNode(_component_kui_footer, null, {
                    default: withCtx(() => [
                      createVNode(_component_v_uni_view, { class: "flex" }, {
                        default: withCtx(() => [
                          createVNode(_component_kui_button, {
                            customStyle: {
                              width: _ctx.$koca.addUnit(320),
                              height: _ctx.$koca.addUnit(80),
                              backgroundColor: "white",
                              color: "black",
                              border: "1rpx solid #dcdcdc"
                            },
                            onClick: cancel,
                            text: "不同意"
                          }, null, 8, ["customStyle"]),
                          createVNode(_component_kui_button, {
                            customStyle: {
                              width: _ctx.$koca.addUnit(320),
                              height: _ctx.$koca.addUnit(80),
                              backgroundColor: "#3261FF",
                              color: "white"
                            },
                            onClick: confirm,
                            text: "同意"
                          }, null, 8, ["customStyle"])
                        ]),
                        _: 1
                      })
                    ]),
                    _: 1
                  })
                ]),
                _: 1
              })
            ]),
            _: 1
          })
        ]),
        _: 1
      }, 8, ["show"])) : props2.type == "popup" ? (openBlock(), createBlock(_component_kui_modal, {
        key: 2,
        show: props2.show,
        mode: "center",
        cancelText: "不同意",
        confirmText: "同意",
        showCancelButton: "",
        onCancel: cancel,
        onConfirm: confirm,
        customStyle: { width: "320px", height: "500px" }
      }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, { style: { "height": "400px", "overflow-y": "scroll" } }, {
            default: withCtx(() => [
              createTextVNode(toDisplayString(props2.content), 1)
            ]),
            _: 1
          })
        ]),
        _: 1
      }, 8, ["show"])) : createCommentVNode("", true);
    };
  }
});
export {
  _sfc_main as default
};
