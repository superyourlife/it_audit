import { d as defineComponent, m as mergeDefaults, s as ref, w as watch, G as computed$1, u as reactive, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, f as createTextVNode, n as normalizeStyle, D as nextTick, i as index$h, ag as Input } from "./index.11e532eb.js";
import "./view.d362bcbf.js";
import "./input.18765527.js";
const props = {
  modelValue: "",
  // label: 输入值
  placeholder: "",
  // label: 占位提示
  label: "标题",
  // label: 标题
  prop: "",
  // label: 表单域model对象的属性名 tips: 在使用 validate、resetFields 方法的情况下，该属性是必填的
  labelWidth: 0,
  // label: label的宽度，单位rpx
  required: false,
  // label: 是否必填
  type: "text",
  // label: 类型 tips: text/password/number/digit/amount/email/mobile/area/avatar/gender/date/textarea/idcard/smscode/add，number/digit/amount区别：number为纯数字，digit为带小数点数字，amount为金额数字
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
  inputFontSize: 30,
  // label: 输入框字体大小
  inputFontColor: "",
  // label: 输入框字体颜色
  borderBottom: true
  // label: 是否显示底部分割线
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    kuiMeta: null,
    modelValue: null,
    placeholder: null,
    label: null,
    prop: null,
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
    inputFontSize: null,
    inputFontColor: null,
    borderBottom: { type: Boolean }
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
    computed$1(() => {
      if (props2.type == "mobile") {
        return "text";
      }
      if (props2.type == "area" || props2.type == "avatar" || props2.type == "textarea" || props2.type == "gender" || props2.type == "date" || props2.type == "idcard" || props2.type == "amount" || props2.type == "smscode") {
        return "text";
      }
      return props2.type;
    });
    computed$1(() => {
      return ["area", "avatar", "gender", "date"].indexOf(props2.type || "") != -1;
    });
    computed$1(() => {
      return props2.type == "textarea";
    });
    reactive({
      id: "",
      title: "请选择",
      list: [],
      show: false
    });
    reactive({
      id: "10000",
      title: "请选择区号",
      list: ((_a = props2.mobileAreaCodes) == null ? void 0 : _a.map((item) => {
        return {
          name: item
        };
      })) || []
    });
    reactive({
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
    ref("");
    ref(false);
    ref(null);
    ref(60);
    ref("");
    uni.$koca;
    return (_ctx, _cache) => {
      const _component_v_uni_view = index$h;
      const _component_v_uni_input = Input;
      const _component_kui_icon = resolveComponent("kui-icon");
      return openBlock(), createBlock(_component_v_uni_view, { class: "flex padding-tb font-normal" }, {
        default: withCtx(() => [
          createVNode(_component_v_uni_view, {
            style: normalizeStyle({ width: _ctx.$koca.addUnit(__props.labelWidth) })
          }, {
            default: withCtx(() => [
              createTextVNode("label")
            ]),
            _: 1
          }, 8, ["style"]),
          createVNode(_component_v_uni_view, null, {
            default: withCtx(() => [
              createVNode(_component_v_uni_input)
            ]),
            _: 1
          }),
          createVNode(_component_v_uni_view, null, {
            default: withCtx(() => [
              createVNode(_component_kui_icon, {
                name: "plus-circle",
                size: "34",
                color: "#3261FF"
              })
            ]),
            _: 1
          })
        ]),
        _: 1
      });
    };
  }
});
export {
  _sfc_main as default
};
