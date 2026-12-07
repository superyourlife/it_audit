import "./view.d362bcbf.js";
import { i as index$h, a as index$j } from "./index.27da5249.js";
import "./text.99ce2b32.js";
import { defineComponent, mergeDefaults, ref, watch, onUnmounted, computed, reactive, onMounted, resolveComponent, openBlock, createBlock, withCtx, createVNode, normalizeStyle, createCommentVNode, createTextVNode, toDisplayString, unref, createElementBlock, Fragment, renderList, withDirectives, vShow } from "vue";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  modelId: "101640",
  pageId: "-1",
  endTime: "",
  publishTime: "2024年5月",
  title: "员工食堂\n满意度评价",
  backgroundImg: "",
  content: "&emsp;&emsp;为持续完善公司员工食堂管理，进一步提盛照务陌量，行政事业雷透请您对放工食家进行月度满京皮评价。就考评数为岛工教厅运营公司的月度考校中的一部分。月度考核满分为100分，其中满京皮洋价占30分。请恢本者客观公正、实事求是的原则认貢填写，我们将根据您的感见，托姨对员工我堂进行改函。评分说用：以下各琐均采双百分别洋分，图品商分为100分，最低分为0分。请松我频的满京度在相匜空格肉頃写分聚。",
  // endTimeDesc: "截止时间2024年5月10日",
  tipIcon: "volume",
  tip: "您已完成本轮问券调查，可修改内容并再次提交",
  publishTimeColor: "#232323",
  titleColor: "#232323",
  endTimeColor: "#333333",
  submitColor: "#3261ff",
  submitTextColor: "#ffffff",
  publishTimeSize: "14px",
  titleSize: "40px",
  endTimeSize: "14px",
  publishTimeWeight: "bold",
  titleWeight: "bold",
  endTimeWeight: "normal",
  publishTimeStyle: {},
  titleStyle: {}
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    modelId: null,
    pageId: null,
    title: null,
    publishTime: { type: Boolean },
    backgroundImg: null,
    bgColor: null,
    content: null,
    endTime: null,
    tipIcon: null,
    tip: null,
    publishTimeColor: null,
    titleColor: null,
    endTimeColor: null,
    publishTimeSize: null,
    titleSize: null,
    endTimeSize: null,
    titleFontWeight: null,
    endTimeWeight: null,
    publishTimeStyle: null,
    titleStyle: null,
    submitColor: null,
    submitTextColor: null
  }, {
    ...props
  }),
  emits: ["done"],
  setup(__props, { expose, emit }) {
    const props2 = __props;
    const isEnd = ref(false);
    let timer = null;
    const clearTimer = () => {
      if (timer) {
        clearInterval(timer);
        timer = null;
      }
    };
    const checkIsEnded = () => {
      if (!props2.endTime) {
        clearTimer();
        return;
      }
      if (Date.parse(props2.endTime) < Date.now()) {
        isEnd.value = true;
        clearTimer();
      } else {
        isEnd.value = false;
        timer = setTimeout(checkIsEnded, 1e3);
      }
    };
    watch(
      () => props2.endTime,
      () => {
        clearTimer();
        checkIsEnded();
      }
    );
    onUnmounted(() => {
      clearTimer();
    });
    checkIsEnded();
    const endTimeDesc = computed(() => {
      return `截止日期${props2.endTime}`;
    });
    const formRef = ref(null);
    const formData = reactive({});
    const submitDisabled = ref(false);
    const submited = ref(false);
    const fields = ref([]);
    let queryModelUrl = `/lcp/data/model/detail`;
    let queryDictItemsUrl = `/lcp/data/dic/item/all/out`;
    let queryModelMetaUrl = `/lcp/data/model/metaDetail`;
    let addUrl = ``;
    let updateUrl = ``;
    let queryUrl = ``;
    const requestUrl = (url) => {
      {
        return url;
      }
    };
    const parseRes = (res) => {
      if (res && "body" in res) {
        return res.body;
      }
    };
    const queryModel = async () => {
      const { data } = await uni.$koca.http.get(`${requestUrl(queryModelUrl)}?id=${props2.modelId}`);
      let realData = parseRes(data);
      fields.value = realData.fieldList.filter((field) => field.editUsed);
      initRules(fields.value, realData.checkRuleList);
      queryDicts(fields.value);
    };
    const dictOptions = ref({});
    const queryDicts = async (fieldList) => {
      fieldList.forEach(async (field) => {
        if ((field.component == "checkbox" || field.component == "radio") && field.dataDictCode) {
          const { data } = await uni.$koca.http.get(
            `${requestUrl(queryDictItemsUrl)}?dicKey=${field.dataDictCode}`
          );
          let realData = parseRes(data);
          dictOptions.value[field.dataDictCode] = realData;
        }
      });
    };
    const rules = ref({});
    const parseType = (field) => {
      if (field.component == "radio") {
        return "string";
      } else if (field.component == "checkbox") {
        return "array";
      } else {
        return "string";
      }
    };
    const initRules = (fieldList, checkRuleList) => {
      var _a;
      const res = {};
      fieldList.forEach((field) => {
        res[field.fieldCode] = [];
        if (field.notNull) {
          res[field.fieldCode].push({
            type: parseType(field),
            required: true,
            message: "请填写",
            trigger: ["blur"]
          });
        }
        if (field.length) {
          res[field.fieldCode].push({
            validator(rule, value, callback) {
              return value.length < Number(field.length);
            },
            message: "长度超出限制",
            trigger: ["change", "blur"]
          });
        }
        const checks = checkRuleList.filter((rule) => rule.modelFieldCode == field.fieldCode);
        checks.forEach((check) => {
          if (check.checkRuleType == "REGEX") {
            res[field.fieldCode].push({
              message: check.errorTip,
              pattern: check.checkRuleContent
            });
          }
        });
      });
      rules.value = res;
      (_a = formRef.value) == null ? void 0 : _a.setRules(rules.value);
    };
    const onCheckboxChange = (e, fieldCode) => {
      if (!fieldCode)
        return;
      formData[fieldCode] = e;
    };
    const onRadioChange = (e, fieldCode) => {
      if (!fieldCode)
        return;
      formData[fieldCode] = e;
    };
    const queryModelMeta = async () => {
      const { data } = await uni.$koca.http.post(requestUrl(queryModelMetaUrl), {
        modelId: props2.modelId,
        metaFlag: "COMMON"
      });
      let realData = parseRes(data);
      addUrl = realData.apiType.create.url;
      updateUrl = realData.apiType.modify.url;
      queryUrl = realData.apiType.queryDetail.url;
      queryInfo();
    };
    watch(
      () => props2.modelId,
      async () => {
        await queryModel();
        await queryModelMeta();
      }
    );
    onMounted(async () => {
      await queryModel();
      await queryModelMeta();
      checkSubmitEnable();
    });
    watch(formData, () => {
      checkSubmitEnable();
    });
    const checkSubmitEnable = async () => {
      var _a;
      try {
        const valid = await ((_a = formRef.value) == null ? void 0 : _a.validate(true));
        submitDisabled.value = !valid;
      } catch (e) {
        submitDisabled.value = true;
      }
    };
    const getUserCode = () => {
      var _a;
      const userinfo = sessionStorage.getItem("KOCA_APP-USER");
      let user = userinfo;
      if (uni.$koca.test.string(user)) {
        user = JSON.parse(user);
      }
      return ((_a = user.userInfo) == null ? void 0 : _a.userCode) || "";
    };
    const queryInfo = async () => {
      if (!queryUrl) {
        uni.$koca.toast("出错啦，请刷新页面后重试");
        return;
      }
      if (!getUserCode()) {
        uni.$koca.toast("未获取到登录信息，请登录后重试");
        return;
      }
      const { data } = await uni.$koca.http.post(`${requestUrl("/lcp" + queryUrl)}`, {
        USER_CODE: getUserCode(),
        PAGE_ID: props2.pageId
      });
      const realData = parseRes(data);
      submited.value = !!realData;
      if (submited.value) {
        parseDatas(realData);
      }
    };
    const parseDatas = (data) => {
      fields.value.forEach((field) => {
        if (field.component == "checkbox") {
          formData[field.fieldCode] = (data[field.fieldCode] || "").split(",");
        } else {
          formData[field.fieldCode] = `${data[field.fieldCode] || ""}`;
        }
      });
    };
    const payloadData = () => {
      const params = {
        USER_CODE: getUserCode(),
        PAGE_ID: props2.pageId
      };
      const keys = Object.keys(formData);
      for (let i = 0; i < keys.length; i++) {
        const key = keys[i];
        if (uni.$koca.test.array(formData[key])) {
          params[key] = formData[key].join(",");
        } else {
          params[key] = formData[key];
        }
        const field = fields.value.find((f) => f.fieldCode == key);
        if (field.component == "number") {
          params[key] = Number(formData[key]);
        }
      }
      return params;
    };
    const onSubmit = async () => {
      var _a;
      if (submitDisabled.value)
        return;
      if (!updateUrl) {
        uni.$koca.toast("出错啦，请刷新页面后重试");
        return;
      }
      const valid = await ((_a = formRef.value) == null ? void 0 : _a.validate());
      if (valid) {
        if (!getUserCode()) {
          uni.$koca.toast("未获取到登录信息，请登录后重试");
          return;
        }
        const params = payloadData();
        let url = submited.value ? updateUrl : addUrl;
        const { data } = await uni.$koca.http.post(`${requestUrl("/lcp" + url)}`, params);
        if (data.body) {
          uni.$koca.toast("提交成功！");
        } else {
          uni.$koca.toast("提交失败，请重试！");
        }
      }
    };
    expose({});
    return (_ctx, _cache) => {
      const _component_kui_icon = resolveComponent("kui-icon");
      const _component_v_uni_view = index$h;
      const _component_kui_image = resolveComponent("kui-image");
      const _component_v_uni_text = index$j;
      const _component_kui_gap = resolveComponent("kui-gap");
      const _component_kui_parse = resolveComponent("kui-parse");
      const _component_kui_line = resolveComponent("kui-line");
      const _component_kui_radio = resolveComponent("kui-radio");
      const _component_kui_radio_group = resolveComponent("kui-radio-group");
      const _component_kui_checkbox = resolveComponent("kui-checkbox");
      const _component_kui_checkbox_group = resolveComponent("kui-checkbox-group");
      const _component_kui_textarea = resolveComponent("kui-textarea");
      const _component_kui_input = resolveComponent("kui-input");
      const _component_kui_form_item = resolveComponent("kui-form-item");
      const _component_kui_form = resolveComponent("kui-form");
      const _component_kui_button = resolveComponent("kui-button");
      const _component_kui_view = resolveComponent("kui-view");
      return openBlock(), createBlock(_component_v_uni_view, null, {
        default: withCtx(() => [
          isEnd.value ? (openBlock(), createBlock(_component_v_uni_view, { key: 0 }, {
            default: withCtx(() => [
              createVNode(_component_v_uni_view, { style: { "margin-top": "32px" } }, {
                default: withCtx(() => [
                  createVNode(_component_kui_icon, {
                    name: "clock-fill",
                    size: "64px",
                    color: "green",
                    label: "问卷已结束, 如有疑问请联系管理员",
                    "label-pos": "bottom",
                    "label-size": "13px",
                    space: "12px"
                  })
                ]),
                _: 1
              })
            ]),
            _: 1
          })) : (openBlock(), createBlock(_component_v_uni_view, { key: 1 }, {
            default: withCtx(() => [
              createVNode(_component_v_uni_view, {
                class: "ques-container",
                style: normalizeStyle({ background: __props.bgColor })
              }, {
                default: withCtx(() => [
                  __props.backgroundImg ? (openBlock(), createBlock(_component_v_uni_view, {
                    key: 0,
                    class: "bg"
                  }, {
                    default: withCtx(() => [
                      createVNode(_component_kui_image, {
                        src: __props.backgroundImg,
                        width: "100%",
                        mode: "widthFix",
                        height: "auto"
                      }, null, 8, ["src"])
                    ]),
                    _: 1
                  })) : createCommentVNode("", true),
                  createVNode(_component_v_uni_view, { class: "content" }, {
                    default: withCtx(() => [
                      createVNode(_component_v_uni_view, { class: "" }, {
                        default: withCtx(() => [
                          createVNode(_component_v_uni_view, null, {
                            default: withCtx(() => [
                              createVNode(_component_v_uni_text, {
                                style: normalizeStyle({
                                  color: __props.publishTimeColor,
                                  fontSize: _ctx.$koca.addUnit(__props.publishTimeSize),
                                  fontWeight: _ctx.publishTimeWeight
                                })
                              }, {
                                default: withCtx(() => [
                                  createTextVNode(toDisplayString(__props.publishTime), 1)
                                ]),
                                _: 1
                              }, 8, ["style"])
                            ]),
                            _: 1
                          }),
                          createVNode(_component_kui_gap, { height: "8px" }),
                          createVNode(_component_v_uni_view, null, {
                            default: withCtx(() => [
                              createVNode(_component_v_uni_text, {
                                style: normalizeStyle({
                                  color: __props.titleColor,
                                  fontSize: _ctx.$koca.addUnit(__props.titleSize),
                                  fontWeight: _ctx.titleWeight
                                })
                              }, {
                                default: withCtx(() => [
                                  createTextVNode(toDisplayString(__props.title), 1)
                                ]),
                                _: 1
                              }, 8, ["style"])
                            ]),
                            _: 1
                          })
                        ]),
                        _: 1
                      }),
                      createVNode(_component_v_uni_view, { class: "desc" }, {
                        default: withCtx(() => [
                          createVNode(_component_kui_parse, { content: __props.content }, null, 8, ["content"]),
                          createVNode(_component_v_uni_view, { class: "padding-tb" }, {
                            default: withCtx(() => [
                              createVNode(_component_kui_line, { dashed: true })
                            ]),
                            _: 1
                          }),
                          createVNode(_component_v_uni_view, {
                            class: "text-center",
                            style: normalizeStyle({
                              color: __props.endTimeColor,
                              fontSize: _ctx.$koca.addUnit(__props.endTimeSize),
                              fontWeight: __props.endTimeWeight
                            })
                          }, {
                            default: withCtx(() => [
                              createTextVNode(toDisplayString(unref(endTimeDesc)), 1)
                            ]),
                            _: 1
                          }, 8, ["style"])
                        ]),
                        _: 1
                      }),
                      submited.value ? (openBlock(), createBlock(_component_v_uni_view, {
                        key: 0,
                        class: "hint"
                      }, {
                        default: withCtx(() => [
                          createVNode(_component_kui_icon, {
                            name: __props.tipIcon,
                            size: "16px",
                            color: "#000000",
                            label: __props.tip,
                            "label-color": "#000000",
                            "label-pos": "right",
                            "label-size": "13px"
                          }, null, 8, ["name", "label"])
                        ]),
                        _: 1
                      })) : createCommentVNode("", true),
                      createVNode(_component_v_uni_view, { class: "form" }, {
                        default: withCtx(() => [
                          createVNode(_component_kui_form, {
                            ref_key: "formRef",
                            ref: formRef,
                            "label-position": "top",
                            "border-bottom": false,
                            model: formData
                          }, {
                            default: withCtx(() => [
                              (openBlock(true), createElementBlock(Fragment, null, renderList(fields.value, (item, index2) => {
                                return openBlock(), createBlock(_component_v_uni_view, { class: "form-item" }, {
                                  default: withCtx(() => [
                                    createVNode(_component_v_uni_text, { class: "form-item-label" }, {
                                      default: withCtx(() => [
                                        createTextVNode(toDisplayString(index2 + 1) + ".", 1)
                                      ]),
                                      _: 2
                                    }, 1024),
                                    createVNode(_component_v_uni_view, { class: "form-item-content" }, {
                                      default: withCtx(() => [
                                        createVNode(_component_v_uni_view, { class: "form-item-label" }, {
                                          default: withCtx(() => [
                                            createVNode(_component_v_uni_text, null, {
                                              default: withCtx(() => [
                                                createTextVNode(toDisplayString(item.fieldDesc), 1)
                                              ]),
                                              _: 2
                                            }, 1024),
                                            withDirectives(createVNode(_component_v_uni_text, null, {
                                              default: withCtx(() => [
                                                createTextVNode("(" + toDisplayString(item.component == "radio" ? "单选" : "多选") + ")", 1)
                                              ]),
                                              _: 2
                                            }, 1536), [
                                              [vShow, item.component == "radio" || item.component == "checkbox"]
                                            ]),
                                            item.notNull ? (openBlock(), createBlock(_component_v_uni_text, {
                                              key: 0,
                                              class: "required_tag"
                                            }, {
                                              default: withCtx(() => [
                                                createTextVNode("必填")
                                              ]),
                                              _: 1
                                            })) : createCommentVNode("", true)
                                          ]),
                                          _: 2
                                        }, 1024),
                                        createVNode(_component_kui_form_item, {
                                          prop: item.fieldCode,
                                          "border-bottom": false
                                        }, {
                                          default: withCtx(() => [
                                            item.component == "radio" ? (openBlock(), createBlock(_component_kui_radio_group, {
                                              key: 0,
                                              modelValue: formData[item.fieldCode],
                                              "onUpdate:modelValue": ($event) => formData[item.fieldCode] = $event,
                                              placement: "column",
                                              onChange: ($event) => onRadioChange($event, item.fieldCode)
                                            }, {
                                              default: withCtx(() => [
                                                (openBlock(true), createElementBlock(Fragment, null, renderList(dictOptions.value[item.dataDictCode], (r, idx) => {
                                                  return openBlock(), createBlock(_component_kui_radio, {
                                                    customStyle: { marginTop: "8px" },
                                                    key: idx,
                                                    label: r.dicItemName,
                                                    name: r.dicItemName
                                                  }, null, 8, ["label", "name"]);
                                                }), 128))
                                              ]),
                                              _: 2
                                            }, 1032, ["modelValue", "onUpdate:modelValue", "onChange"])) : item.component == "checkbox" ? (openBlock(), createBlock(_component_kui_checkbox_group, {
                                              key: 1,
                                              modelValue: formData[item.fieldCode],
                                              "onUpdate:modelValue": ($event) => formData[item.fieldCode] = $event,
                                              shape: "square",
                                              placement: "column",
                                              onChange: ($event) => onCheckboxChange($event, item.fieldCode)
                                            }, {
                                              default: withCtx(() => [
                                                (openBlock(true), createElementBlock(Fragment, null, renderList(dictOptions.value[item.dataDictCode], (c, idx) => {
                                                  return openBlock(), createBlock(_component_kui_checkbox, {
                                                    customStyle: { marginTop: "8px" },
                                                    key: idx,
                                                    label: c.dicItemName,
                                                    name: c.dicItemName
                                                  }, null, 8, ["label", "name"]);
                                                }), 128))
                                              ]),
                                              _: 2
                                            }, 1032, ["modelValue", "onUpdate:modelValue", "onChange"])) : item.component == "textarea" ? (openBlock(), createBlock(_component_kui_textarea, {
                                              key: 2,
                                              modelValue: formData[item.fieldCode],
                                              "onUpdate:modelValue": ($event) => formData[item.fieldCode] = $event,
                                              placeholder: item.fieldExplain
                                            }, null, 8, ["modelValue", "onUpdate:modelValue", "placeholder"])) : (openBlock(), createBlock(_component_kui_input, {
                                              key: 3,
                                              modelValue: formData[item.fieldCode],
                                              "onUpdate:modelValue": ($event) => formData[item.fieldCode] = $event,
                                              type: item.component == "number" ? "number" : "text",
                                              placeholder: item.fieldExplain,
                                              customStyle: { border: "1px solid #cccccc !important" }
                                            }, null, 8, ["modelValue", "onUpdate:modelValue", "type", "placeholder"]))
                                          ]),
                                          _: 2
                                        }, 1032, ["prop"])
                                      ]),
                                      _: 2
                                    }, 1024)
                                  ]),
                                  _: 2
                                }, 1024);
                              }), 256))
                            ]),
                            _: 1
                          }, 8, ["model"])
                        ]),
                        _: 1
                      })
                    ]),
                    _: 1
                  }),
                  createVNode(_component_kui_view, { paddingBottom: "32px" }, {
                    default: withCtx(() => [
                      createVNode(_component_kui_button, {
                        type: "primary",
                        text: "立即提交",
                        shape: "circle",
                        size: "normal",
                        plain: false,
                        disabled: isEnd.value || submitDisabled.value,
                        hairline: false,
                        customStyle: {
                          border: "none !important",
                          backgroundColor: __props.submitColor,
                          color: __props.submitTextColor
                        },
                        onClick: onSubmit
                      }, null, 8, ["disabled", "customStyle"])
                    ]),
                    _: 1
                  })
                ]),
                _: 1
              }, 8, ["style"])
            ]),
            _: 1
          }))
        ]),
        _: 1
      });
    };
  }
});
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["__scopeId", "data-v-714fd8d3"]]);
export {
  index as default
};
