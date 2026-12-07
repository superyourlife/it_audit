import { d as defineComponent, m as mergeDefaults, s as ref, w as watch, G as computed$1, u as reactive, r as resolveComponent, a as openBlock, l as createElementBlock, e as createVNode, b as withCtx, c as createBlock, j as createCommentVNode, A as withDirectives, B as vShow, H as unref, k as renderSlot, f as createTextVNode, t as toDisplayString, z as normalizeClass, F as Fragment, p as renderList, n as normalizeStyle, D as nextTick, Z as showLoading, a0 as hideLoading, i as index$h, q as index$j, V as chooseImage } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import "./text.99ce2b32.js";
const props = {
  modelValue: "",
  // label: 输入值
  multipleModelValues: [],
  // label: 多个输入值
  placeholder: "",
  // label: 占位提示
  label: "标题",
  // label: 标题
  sublabel: "",
  // label: 副标题
  prop: "",
  // label: 表单域model对象的属性名 tips: 在使用 validate、resetFields 方法的情况下，该属性是必填的
  labelWidth: 0,
  // label: label的宽度，单位rpx
  required: false,
  // label: 是否必填
  type: "text",
  // label: 类型 tips: text/password/number/digit/amount/email/mobile/area/avatar/gender/date/textarea/idcard/smscode/add/multipleadd;number/digit/amount区别：number为纯数字，digit为带小数点数字，amount为金额数字
  showMobileAreaCode: true,
  // label: 是否显示区号
  mobileAreaCode: "+86",
  // label: 区号
  mobileAreaCodes: ["+86", "+852", "+853", "+886"],
  // label: 支持的区号
  avatarMaxSize: 20 * 1024 * 1024,
  // label: 头像最大尺寸
  showRightArrow: true,
  // label: 是否显示右箭头
  textareaAutoHeight: false,
  // label: textarea是否自动计算高度
  unit: "",
  // label: 单位 tips: 不为空则在右侧显示
  kuiMeta: {
    smscode: {
      apiUrl: "",
      // label: 验证码接口地址
      // label: 验证码接口参数
      params: {},
      // label: 接口对应键名
      keys: {
        resPeriodKey: ""
        // label: 响应间隔倒计时键名
      }
    }
  },
  // label: 执行操作前校验 tips: 返回false时不进行后续的发送，可以为异步函数
  beforeAction: () => {
    console.log("beforeAction...");
    return true;
  },
  aliginItems: "center",
  // label: 轴对齐方式 tips: 控制左中右水平轴的对齐方式
  inputFontSize: 30,
  // label: 输入框字体大小
  inputFontColor: "",
  // label: 输入框字体颜色
  mainContentStyle: {},
  // label: 主内容区域样式
  borderBottom: true,
  // label: 是否显示底部分割线
  showSmscodeSeperator: true,
  // label: 是否显示验证码分隔线
  smscodeStartText: "获取验证码",
  // label: 获取验证码按钮初始文本
  smscodeChangeText: "X秒重新获取",
  // label: 获取验证码按钮计时文本 tips: X会自动填充为倒计时
  smscodeColor: "#3261FF",
  // label: 获取验证码按钮字体颜色
  customStyle: { padding: "10px 0" }
  // label: 自定义样式
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    kuiMeta: null,
    modelValue: null,
    multipleModelValues: null,
    placeholder: null,
    label: null,
    sublabel: null,
    prop: null,
    border: null,
    labelWidth: null,
    required: { type: Boolean },
    type: null,
    showMobileAreaCode: { type: Boolean },
    mobileAreaCode: null,
    mobileAreaCodes: null,
    avatarMaxSize: null,
    showRightArrow: { type: Boolean },
    textareaAutoHeight: { type: Boolean },
    unit: null,
    beforeAction: null,
    aliginItems: null,
    inputFontSize: null,
    inputFontColor: null,
    mainContentStyle: null,
    borderBottom: { type: Boolean },
    showSmscodeSeperator: { type: Boolean },
    smscodeStartText: null,
    smscodeChangeText: null,
    smscodeColor: null,
    customStyle: null
  }, {
    ...props
  }),
  emits: [
    "update:modelValue",
    "update:mobileAreaCode",
    "kuiOutput"
  ],
  setup(__props, { emit }) {
    var _a;
    const props2 = __props;
    const currentValue = ref(props2.modelValue);
    const gap = "-";
    watch(
      () => props2.modelValue,
      () => {
        if (props2.type == "idcard") {
          currentValue.value = uni.$koca.formatIDCard(props2.modelValue, gap);
        } else if (props2.type == "mobile") {
          currentValue.value = uni.$koca.formatMobile(props2.modelValue, gap);
        } else {
          currentValue.value = props2.modelValue;
        }
      }
    );
    watch(currentValue, (n) => {
      if (props2.type == "idcard" || props2.type == "mobile") {
        const newValue = uni.$koca.removeGapFromFromatStr(n, gap);
        if (props2.modelValue != newValue) {
          nextTick(() => {
            emit("update:modelValue", newValue);
          });
        }
      } else {
        emit("update:modelValue", n);
      }
    });
    const currentType = computed$1(() => {
      if (props2.type == "mobile") {
        return "text";
      }
      if (props2.type == "area" || props2.type == "avatar" || props2.type == "textarea" || props2.type == "gender" || props2.type == "date" || props2.type == "idcard" || props2.type == "amount" || props2.type == "smscode") {
        return "text";
      }
      return props2.type;
    });
    const isInputDisabled = computed$1(() => {
      return ["area", "avatar", "gender", "date"].indexOf(props2.type || "") != -1;
    });
    const isShowTextarea = computed$1(() => {
      return props2.type == "textarea" || props2.type == "add" || props2.type == "multipleadd";
    });
    const sheetParams = reactive({
      id: "",
      title: "请选择",
      list: [],
      show: false
    });
    const onSheetSelect = (e) => {
      if (sheetParams.id == "10000") {
        emit("update:mobileAreaCode", e.name);
      } else {
        emit("update:modelValue", e.name);
      }
    };
    const onSheetClose = () => {
      sheetParams.show = false;
    };
    const codeParams = reactive({
      id: "10000",
      title: "请选择区号",
      list: ((_a = props2.mobileAreaCodes) == null ? void 0 : _a.map((item) => {
        return {
          name: item
        };
      })) || []
    });
    const genderParams = reactive({
      id: "10001",
      title: "请选择性别",
      list: [
        {
          name: "男"
        },
        {
          name: "女"
        }
      ]
    });
    ref("");
    const chooseImage$1 = () => {
      chooseImage({
        count: 1,
        extension: ["png", "jpg", "jpeg"],
        success: async (e) => {
          console.log(e);
          if (e.tempFilePaths.length) {
            if (e.tempFiles[0].size > props2.avatarMaxSize) {
              uni.$koca.toast("图片过大，请重新选取");
              return;
            }
            emit("update:modelValue", e.tempFilePaths[0]);
          }
        },
        fail(e) {
          uni.$koca.toast("选取失败，请重试");
        }
      });
    };
    const choosedDate = ref("");
    const showDatePicker = ref(false);
    const onDateConfirm = (e) => {
      showDatePicker.value = false;
      emit("update:modelValue", uni.$koca.timeFormat(e.value));
    };
    const doAction = () => {
      if (!isInputDisabled.value)
        return;
      if (props2.type == "area") {
        console.log("TODO: 选择地区");
        emit("update:modelValue", "四川省 成都市 天府新区");
        console.log("TODO: 地区code");
      }
      if (props2.type == "avatar") {
        chooseImage$1();
      }
      if (props2.type == "gender") {
        sheetParams.id = genderParams.id;
        sheetParams.title = genderParams.title;
        sheetParams.list = genderParams.list;
        sheetParams.show = true;
      }
      if (props2.type == "date") {
        showDatePicker.value = true;
      }
    };
    const chooseMobileAreaCode = () => {
      var _a2;
      sheetParams.id = codeParams.id;
      sheetParams.title = codeParams.title;
      sheetParams.list = ((_a2 = props2.mobileAreaCodes) == null ? void 0 : _a2.map((item) => {
        return {
          name: item
        };
      })) || [];
      sheetParams.show = true;
    };
    const kocaCode = ref(null);
    const period = ref(60);
    const tips = ref("");
    const codeChange = (text) => {
      tips.value = text;
    };
    const sendValid = async () => {
      if (!props2.beforeAction)
        return true;
      return await props2.beforeAction();
    };
    const { http } = uni.$koca;
    const getCode = async () => {
      if (!kocaCode.value)
        return;
      const sendable = await sendValid();
      if (!sendable)
        return;
      if (kocaCode.value.canGetCode) {
        showLoading({ title: "正在发送验证码" });
        console.log("getCode url: " + props2.kuiMeta.smscode.apiUrl);
        console.log("getCode params: " + JSON.stringify(props2.kuiMeta.smscode.params));
        const resp = await http.post(
          props2.kuiMeta.smscode.apiUrl,
          props2.kuiMeta.smscode.params
        );
        if (resp.err) {
          uni.$koca.toast("发送失败");
        } else {
          if (props2.kuiMeta.smscode && props2.kuiMeta.smscode.keys && props2.kuiMeta.smscode.keys.resPeriodKey) {
            period.value = resp.data[props2.kuiMeta.smscode.keys.resPeriodKey];
          }
          hideLoading();
          uni.$koca.toast("验证码已发送");
          kocaCode.value.start();
        }
      } else {
        uni.$koca.toast("倒计时结束后再发送");
      }
    };
    const multipleValues = ref(props2.multipleModelValues);
    const onAddClick = (type, index) => {
      if (type == "add") {
        multipleValues.value.push({
          value: ""
        });
      } else if (type == "delete") {
        multipleValues.value.splice(index, 1);
      }
    };
    return (_ctx, _cache) => {
      const _component_v_uni_view = index$h;
      const _component_v_uni_text = index$j;
      const _component_kui_icon = resolveComponent("kui-icon");
      const _component_kui_input = resolveComponent("kui-input");
      const _component_kui_textarea = resolveComponent("kui-textarea");
      const _component_kui_avatar = resolveComponent("kui-avatar");
      const _component_kui_code = resolveComponent("kui-code");
      const _component_kui_button = resolveComponent("kui-button");
      const _component_kui_form_item = resolveComponent("kui-form-item");
      const _component_kui_action_sheet = resolveComponent("kui-action-sheet");
      const _component_kui_datetime_picker = resolveComponent("kui-datetime-picker");
      return openBlock(), createElementBlock(Fragment, null, [
        createVNode(_component_kui_form_item, {
          label: props2.label,
          sublabel: props2.sublabel,
          prop: props2.prop,
          labelWidth: props2.labelWidth,
          alignItems: props2.aliginItems,
          required: props2.required,
          borderBottom: props2.borderBottom,
          customStyle: props2.customStyle,
          onClicked: doAction
        }, {
          right: withCtx(() => [
            props2.type == "add" ? (openBlock(), createBlock(_component_v_uni_view, {
              key: 0,
              class: "padding-lr"
            }, {
              default: withCtx(() => [
                createVNode(_component_kui_icon, {
                  name: "plus-circle",
                  size: "34",
                  color: "#3261FF"
                })
              ]),
              _: 1
            })) : createCommentVNode("", true),
            withDirectives(createVNode(_component_v_uni_view, { class: "flex flex-center" }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_view, { class: "padding-l" }, {
                  default: withCtx(() => [
                    props2.type == "avatar" ? (openBlock(), createBlock(_component_kui_avatar, {
                      key: 0,
                      src: currentValue.value,
                      shape: "square"
                    }, null, 8, ["src"])) : createCommentVNode("", true)
                  ]),
                  _: 1
                }),
                createVNode(_component_v_uni_view, { class: "padding-l" }, {
                  default: withCtx(() => [
                    props2.showRightArrow && !props2.unit && props2.type != "smscode" ? (openBlock(), createBlock(_component_kui_icon, {
                      key: 0,
                      name: "arrow-right",
                      size: "34",
                      color: "#D8D8D8"
                    })) : createCommentVNode("", true)
                  ]),
                  _: 1
                })
              ]),
              _: 1
            }, 512), [
              [vShow, unref(isInputDisabled)]
            ]),
            renderSlot(_ctx.$slots, "suffix", {}, () => [
              withDirectives(createVNode(_component_v_uni_view, { class: "padding-lr" }, {
                default: withCtx(() => [
                  createTextVNode(toDisplayString(props2.unit), 1)
                ]),
                _: 1
              }, 512), [
                [vShow, props2.unit]
              ])
            ]),
            props2.type == "smscode" ? (openBlock(), createBlock(_component_v_uni_view, {
              key: 1,
              class: "margin-l"
            }, {
              default: withCtx(() => [
                createVNode(_component_v_uni_view, {
                  class: normalizeClass([props2.showSmscodeSeperator ? "border-l" : ""])
                }, {
                  default: withCtx(() => [
                    createVNode(_component_kui_code, {
                      ref_key: "kocaCode",
                      ref: kocaCode,
                      onChange: codeChange,
                      seconds: period.value || 60,
                      startText: props2.smscodeStartText,
                      changeText: props2.smscodeChangeText
                    }, null, 8, ["seconds", "startText", "changeText"]),
                    createVNode(_component_kui_button, {
                      onClick: getCode,
                      text: tips.value,
                      type: "success",
                      fontSize: 32,
                      size: "mini",
                      color: "none",
                      customStyle: {
                        background: "none",
                        border: "none",
                        color: props2.smscodeColor
                      }
                    }, null, 8, ["text", "customStyle"])
                  ]),
                  _: 1
                }, 8, ["class"])
              ]),
              _: 1
            })) : createCommentVNode("", true)
          ]),
          default: withCtx(() => [
            !unref(isShowTextarea) ? (openBlock(), createBlock(_component_kui_input, {
              key: 0,
              modelValue: currentValue.value,
              "onUpdate:modelValue": _cache[0] || (_cache[0] = ($event) => currentValue.value = $event),
              placeholder: props2.placeholder,
              type: unref(currentType),
              readonly: unref(isInputDisabled),
              color: props2.type == "avatar" ? "rgba(0,0,0,0)" : props2.inputFontColor || "#303133",
              fontSize: _ctx.$koca.addUnit(props2.inputFontSize || 30),
              mainInputStyle: props2.mainContentStyle,
              border: "none"
            }, {
              prefix: withCtx(() => [
                createVNode(_component_v_uni_view, { class: "flex flex-center" }, {
                  default: withCtx(() => [
                    renderSlot(_ctx.$slots, "prefix")
                  ]),
                  _: 3
                }),
                props2.type == "mobile" && props2.showMobileAreaCode ? (openBlock(), createBlock(_component_v_uni_view, {
                  key: 0,
                  class: "flex flex-center",
                  onClick: chooseMobileAreaCode
                }, {
                  default: withCtx(() => [
                    createVNode(_component_v_uni_text, { class: "padding-lr" }, {
                      default: withCtx(() => [
                        createTextVNode(toDisplayString(props2.mobileAreaCode), 1)
                      ]),
                      _: 1
                    }),
                    createVNode(_component_kui_icon, {
                      name: "arrow-down",
                      size: "34",
                      color: "#D8D8D8"
                    })
                  ]),
                  _: 1
                })) : createCommentVNode("", true)
              ]),
              _: 3
            }, 8, ["modelValue", "placeholder", "type", "readonly", "color", "fontSize", "mainInputStyle"])) : createCommentVNode("", true),
            props2.type == "textarea" || props2.type == "add" ? (openBlock(), createBlock(_component_kui_textarea, {
              key: 1,
              modelValue: currentValue.value,
              "onUpdate:modelValue": _cache[1] || (_cache[1] = ($event) => currentValue.value = $event),
              placeholder: props2.placeholder,
              autoHeight: props2.textareaAutoHeight,
              customStyle: props2.mainContentStyle,
              border: "none"
            }, null, 8, ["modelValue", "placeholder", "autoHeight", "customStyle"])) : createCommentVNode("", true),
            props2.type == "multipleadd" ? (openBlock(), createBlock(_component_v_uni_view, {
              key: 2,
              class: "width-full"
            }, {
              default: withCtx(() => [
                (openBlock(true), createElementBlock(Fragment, null, renderList(multipleValues.value, (mod, index) => {
                  return openBlock(), createBlock(_component_v_uni_view, {
                    class: "flex",
                    key: index,
                    style: normalizeStyle({ marginTop: index > 0 ? "10px" : 0 })
                  }, {
                    default: withCtx(() => [
                      createVNode(_component_kui_textarea, {
                        modelValue: mod.value,
                        "onUpdate:modelValue": ($event) => mod.value = $event,
                        placeholder: props2.placeholder,
                        autoHeight: props2.textareaAutoHeight,
                        customStyle: props2.mainContentStyle,
                        border: "none"
                      }, null, 8, ["modelValue", "onUpdate:modelValue", "placeholder", "autoHeight", "customStyle"]),
                      props2.type == "multipleadd" ? (openBlock(), createBlock(_component_v_uni_view, { key: 0 }, {
                        default: withCtx(() => [
                          createVNode(_component_v_uni_view, { class: "padding-lr" }, {
                            default: withCtx(() => [
                              createVNode(_component_kui_icon, {
                                onClick: ($event) => onAddClick(index == 0 ? "add" : "delete", index),
                                name: index == 0 ? "plus-circle" : "minus-circle",
                                size: "34",
                                color: index == 0 ? "#3261FF" : "red"
                              }, null, 8, ["onClick", "name", "color"])
                            ]),
                            _: 2
                          }, 1024)
                        ]),
                        _: 2
                      }, 1024)) : createCommentVNode("", true)
                    ]),
                    _: 2
                  }, 1032, ["style"]);
                }), 128))
              ]),
              _: 1
            })) : createCommentVNode("", true)
          ]),
          _: 3
        }, 8, ["label", "sublabel", "prop", "labelWidth", "alignItems", "required", "borderBottom", "customStyle"]),
        createVNode(_component_kui_action_sheet, {
          actions: sheetParams.list,
          title: sheetParams.title,
          show: sheetParams.show,
          cancelText: "取消",
          closeOnClickOverlay: "",
          onSelect: onSheetSelect,
          onClose: onSheetClose
        }, null, 8, ["actions", "title", "show"]),
        createVNode(_component_kui_datetime_picker, {
          show: showDatePicker.value,
          modelValue: choosedDate.value,
          "onUpdate:modelValue": _cache[2] || (_cache[2] = ($event) => choosedDate.value = $event),
          mode: "date",
          onConfirm: onDateConfirm,
          onCancel: _cache[3] || (_cache[3] = ($event) => showDatePicker.value = false)
        }, null, 8, ["show", "modelValue"])
      ], 64);
    };
  }
});
export {
  _sfc_main as default
};
