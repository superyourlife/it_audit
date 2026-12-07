import { d as defineComponent, m as mergeDefaults, s as ref, ad as createCanvasContext, o as onMounted, r as resolveComponent, a as openBlock, l as createElementBlock, e as createVNode, b as withCtx, A as withDirectives, B as vShow, n as normalizeStyle, f as createTextVNode, c as createBlock, j as createCommentVNode, F as Fragment, C as getCurrentInstance, ae as canvasToTempFilePath, D as nextTick, i as index$h, af as index$w } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import "./canvas.a9f63150.js";
import "./resize-sensor.e7233ed3.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  kuiMeta: {},
  horizontal: false,
  // label: 是否横向
  mode: "base64"
  // label: 获取数据模式 tips: base64/filepath， 当为filepath时，h5返回的是File，其他环境返回的是文件临时路径
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    kuiMeta: null,
    horizontal: { type: Boolean },
    mode: null
  }, {
    ...props
  }),
  emits: ["kuiOutput"],
  setup(__props, { emit }) {
    const props2 = __props;
    const instance = getCurrentInstance();
    const empty = ref(true);
    const ctx = createCanvasContext("signture_canvas", instance);
    const tempCtx = createCanvasContext("temp_canvas", instance);
    ctx.lineWidth = 2;
    ctx.lineCap = "round";
    ctx.lineJoin = "round";
    let points = [];
    const draw = () => {
      let point1 = points[0];
      let point2 = points[1];
      points.shift();
      ctx.moveTo(point1.X, point1.Y);
      ctx.lineTo(point2.X, point2.Y);
      ctx.stroke();
      ctx.draw(true);
      tempCtx.moveTo(point2.Y / 2, (canvasWidth.value - point2.X) / 2);
      tempCtx.lineTo(point1.Y / 2, (canvasWidth.value - point1.X) / 2);
      tempCtx.stroke();
      tempCtx.draw(true);
    };
    const onTouchStart = (e) => {
      empty.value = false;
      let startX = e.changedTouches[0].x;
      let startY = e.changedTouches[0].y;
      let startPoint = { X: startX, Y: startY };
      points.push(startPoint);
      ctx.beginPath();
    };
    const onTouchMove = (e) => {
      let moveX = e.changedTouches[0].x;
      let moveY = e.changedTouches[0].y;
      let movePoint = { X: moveX, Y: moveY };
      points.push(movePoint);
      let len = points.length;
      if (len >= 2) {
        draw();
      }
    };
    const onTouchEnd = () => {
      points = [];
    };
    const canvasWidth = ref(0);
    const canvasHeight = ref(443);
    const sys = uni.$koca.sys();
    const buttonWidth = ref(104);
    const buttonHeight = ref(40);
    const calcCanvasHeight = () => {
      if (props2.horizontal) {
        canvasHeight.value = sys.screenHeight - sys.statusBarHeight - 44 - 24;
      } else {
        canvasHeight.value = 443;
      }
    };
    calcCanvasHeight();
    const clear = () => {
      empty.value = true;
      ctx.clearRect(0, 0, canvasWidth.value, canvasHeight.value);
      ctx.draw();
    };
    const confirm = () => {
      if (canvasWidth.value == 0 || canvasHeight.value == 0)
        return;
      const canvasId = props2.horizontal ? "temp_canvas" : "signture_canvas";
      canvasToTempFilePath(
        {
          canvasId,
          success: async (res) => {
            if (props2.mode == "base64") {
              emit("kuiOutput", res.tempFilePath);
            } else {
              const file = await urlToFile(
                res.tempFilePath,
                "img.jpeg",
                "image/jpeg"
              );
              emit("kuiOutput", file);
            }
          },
          fail: () => {
            uni.$koca.toast("绘制错误，请重试");
          }
        },
        instance
      );
    };
    const urlToFile = async (url, filename, mimeType) => {
      const res = await fetch(url);
      const buf = await res.arrayBuffer();
      return new File([buf], filename, { type: mimeType });
    };
    let retryCount = 0;
    const maxRetry = 3;
    const detectCanvasHeight = () => {
      nextTick(async () => {
        const nav = await uni.$koca.view.measureViewById(
          "signture_container",
          instance
        );
        if ((!nav || nav.height == 0) && retryCount < maxRetry) {
          retryCount += 1;
          setTimeout(detectCanvasHeight, 300);
        } else if (nav) {
          canvasWidth.value = nav.width;
        }
      });
    };
    onMounted(() => {
      detectCanvasHeight();
    });
    return (_ctx, _cache) => {
      const _component_v_uni_view = index$h;
      const _component_v_uni_canvas = index$w;
      const _component_kui_button = resolveComponent("kui-button");
      return openBlock(), createElementBlock(Fragment, null, [
        createVNode(_component_v_uni_view, {
          class: "width-full",
          style: normalizeStyle({
            display: "flex",
            flexDirection: __props.horizontal ? "row-reverse" : "column"
          })
        }, {
          default: withCtx(() => [
            createVNode(_component_v_uni_view, {
              id: "signture_container",
              class: "width-full flex-sub signture-container"
            }, {
              default: withCtx(() => [
                withDirectives(createVNode(_component_v_uni_view, {
                  class: "flex flex-center bg-white width-full",
                  style: normalizeStyle({
                    height: canvasHeight.value + "px",
                    fontSize: "48px",
                    position: "absolute",
                    top: 0,
                    left: 0,
                    color: "#f3f3f3"
                  })
                }, {
                  default: withCtx(() => [
                    createVNode(_component_v_uni_view, {
                      style: normalizeStyle({ transform: __props.horizontal ? "rotate(90deg)" : "" })
                    }, {
                      default: withCtx(() => [
                        createVNode(_component_v_uni_view, null, {
                          default: withCtx(() => [
                            createTextVNode("在此处签署")
                          ]),
                          _: 1
                        }),
                        createVNode(_component_v_uni_view, null, {
                          default: withCtx(() => [
                            createTextVNode("您本人姓名")
                          ]),
                          _: 1
                        })
                      ]),
                      _: 1
                    }, 8, ["style"])
                  ]),
                  _: 1
                }, 8, ["style"]), [
                  [vShow, empty.value]
                ]),
                createVNode(_component_v_uni_canvas, {
                  "canvas-id": "signture_canvas",
                  id: "signture_canvas",
                  class: "width-full",
                  style: normalizeStyle({
                    background: empty.value ? "none" : "#ffffff",
                    height: canvasHeight.value + "px"
                  }),
                  "disable-scroll": true,
                  onTouchstart: onTouchStart,
                  onTouchmove: onTouchMove,
                  onTouchend: onTouchEnd
                }, null, 8, ["style"])
              ]),
              _: 1
            }),
            createVNode(_component_v_uni_view, {
              class: "",
              style: normalizeStyle({
                width: __props.horizontal ? "12px" : "100%",
                height: __props.horizontal ? "100%" : "24px"
              })
            }, null, 8, ["style"]),
            !__props.horizontal ? (openBlock(), createBlock(_component_v_uni_view, {
              key: 0,
              class: "flex flex-center"
            }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_view, { class: "flex flex-center" }, {
                  default: withCtx(() => [
                    createVNode(_component_kui_button, {
                      text: "清除重写",
                      type: "primary",
                      plain: "",
                      onClicked: clear,
                      customStyle: {
                        width: buttonWidth.value + "px",
                        height: buttonHeight.value + "px"
                      }
                    }, null, 8, ["customStyle"]),
                    createVNode(_component_v_uni_view, { style: { "width": "20px" } }),
                    createVNode(_component_kui_button, {
                      text: "确认提交",
                      type: "primary",
                      onClicked: confirm,
                      customStyle: {
                        width: buttonWidth.value + "px",
                        height: buttonHeight.value + "px"
                      }
                    }, null, 8, ["customStyle"])
                  ]),
                  _: 1
                })
              ]),
              _: 1
            })) : createCommentVNode("", true),
            __props.horizontal ? (openBlock(), createBlock(_component_v_uni_view, { key: 1 }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_view, { style: { "width": "42px", "position": "relative" } }, {
                  default: withCtx(() => [
                    createVNode(_component_v_uni_view, { style: { "position": "absolute" } }, {
                      default: withCtx(() => [
                        createVNode(_component_kui_button, {
                          text: "清除重写",
                          type: "primary",
                          plain: "",
                          onClicked: clear,
                          customStyle: {
                            width: buttonWidth.value + "px",
                            height: buttonHeight.value + "px",
                            transform: "rotate(90deg) translate(" + (canvasHeight.value / 2 - buttonWidth.value / 2 - 30) + "px, 31px)"
                          }
                        }, null, 8, ["customStyle"])
                      ]),
                      _: 1
                    })
                  ]),
                  _: 1
                }),
                createVNode(_component_v_uni_view, { style: { "width": "42px", "position": "relative" } }, {
                  default: withCtx(() => [
                    createVNode(_component_v_uni_view, { style: { "position": "absolute" } }, {
                      default: withCtx(() => [
                        createVNode(_component_kui_button, {
                          text: "确认提交",
                          type: "primary",
                          onClicked: confirm,
                          customStyle: {
                            width: buttonWidth.value + "px",
                            height: buttonHeight.value + "px",
                            transform: "rotate(90deg) translate(" + (canvasHeight.value / 2 + buttonWidth.value / 2 - 10) + "px, 31px)"
                          }
                        }, null, 8, ["customStyle"])
                      ]),
                      _: 1
                    })
                  ]),
                  _: 1
                })
              ]),
              _: 1
            })) : createCommentVNode("", true)
          ]),
          _: 1
        }, 8, ["style"]),
        __props.horizontal ? (openBlock(), createBlock(_component_v_uni_view, {
          key: 0,
          class: "temp-canvas"
        }, {
          default: withCtx(() => [
            createVNode(_component_v_uni_canvas, {
              id: "temp_canvas",
              "canvas-id": "temp_canvas",
              style: normalizeStyle({
                width: canvasHeight.value / 2 + "px",
                height: canvasWidth.value / 2 + "px"
              })
            }, null, 8, ["style"])
          ]),
          _: 1
        })) : createCommentVNode("", true)
      ], 64);
    };
  }
});
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["__scopeId", "data-v-58af0dde"]]);
export {
  index as default
};
