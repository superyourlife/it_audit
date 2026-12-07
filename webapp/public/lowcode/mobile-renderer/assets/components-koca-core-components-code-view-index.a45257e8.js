import "./view.d362bcbf.js";
import { d as defineComponent, m as mergeDefaults, s as ref, o as onMounted, D as nextTick, ah as onLoad, r as resolveComponent, a as openBlock, c as createBlock, b as withCtx, e as createVNode, f as createTextVNode, t as toDisplayString, n as normalizeStyle, j as createCommentVNode, i as index$h } from "./index.11e532eb.js";
const props = {
  phone: "",
  // label: 手机号 tips: 必传
  title: "请输入验证码",
  // label: 标题  tips:
  length: 6,
  // label: 验证码长度
  mode: "box",
  // label: 显示模式  tips: box:盒子模式 line: 底部横线模式
  countdown: 60,
  // label: 倒计时 tips: 倒计时秒数
  apiUrl: "",
  // label: 请求地址  tips: 发送验证码的请求地址
  params: {},
  // label: 参数 tips: 发送验证码的请求参数
  resPeriodKey: ""
  // label: 过期 key  tips: 接口返回数据的倒计时秒数 key
};
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    phone: null,
    title: null,
    length: null,
    mode: null,
    countdown: null,
    apiUrl: null,
    params: null,
    resPeriodKey: null
  }, {
    ...props
  }),
  emits: ["kuiOutput"],
  setup(__props, { emit }) {
    const props2 = __props;
    const state = ref("ready");
    const content = ref("");
    const count = ref(60);
    let timer = null;
    onMounted(() => {
      console.log("mounted");
      nextTick(() => {
        resend();
      });
    });
    onLoad(() => {
      count.value = props2.countdown;
    });
    const { http } = uni.$koca;
    const resend = async () => {
      state.value = "sending";
      if (props2.apiUrl == "" || null) {
        setTimeout(() => {
          state.value = "sended";
          count.value = props2.countdown;
          updateCountDesc();
          countdown();
        }, 2500);
        return;
      }
      const resp = await http.post(props2.apiUrl, props2.params);
      if (resp.err) {
        uni.$koca.toast("发送失败");
        state.value = "ready";
      } else {
        if (props2.resPeriodKey) {
          count.value = resp.data[props2.resPeriodKey] || 60;
        } else {
          count.value = props2.countdown;
        }
        state.value = "sended";
        uni.$koca.toast("验证码已发送");
        updateCountDesc();
        countdown();
      }
    };
    const countdown = () => {
      stopTimer();
      timer = setInterval(() => {
        count.value -= 1;
        if (count.value <= 0) {
          stopTimer();
          state.value = "ready";
        } else {
          updateCountDesc();
        }
      }, 1e3);
    };
    const stopTimer = () => {
      if (timer != null) {
        clearInterval(timer);
      }
    };
    const updateCountDesc = () => {
      content.value = `${count.value}s重新获取`;
    };
    return (_ctx, _cache) => {
      const _component_kui_navbar = resolveComponent("kui-navbar");
      const _component_v_uni_view = index$h;
      const _component_kui_code_input = resolveComponent("kui-code-input");
      const _component_kui_loading_icon = resolveComponent("kui-loading-icon");
      return openBlock(), createBlock(_component_v_uni_view, null, {
        default: withCtx(() => [
          createVNode(_component_kui_navbar, { title: "" }),
          createVNode(_component_v_uni_view, { style: { "padding": "210rpx 0 0 48rpx", "font-size": "60rpx" } }, {
            default: withCtx(() => [
              createTextVNode(toDisplayString(props2.title), 1)
            ]),
            _: 1
          }),
          createVNode(_component_v_uni_view, {
            style: normalizeStyle([{ visibility: state.value == "sended" ? "visible" : "hidden" }, { "padding": "20rpx 0 0 48rpx", "font-size": "28rpx" }]),
            class: "flex center-v"
          }, {
            default: withCtx(() => [
              createVNode(_component_v_uni_view, { style: { "color": "#0000006b" } }, {
                default: withCtx(() => [
                  createTextVNode(toDisplayString(props2.length) + "位验证码已发送到手机 ", 1)
                ]),
                _: 1
              }),
              createVNode(_component_v_uni_view, { style: { "padding-left": "6rpx", "color": "#000000cc" } }, {
                default: withCtx(() => [
                  createTextVNode(toDisplayString(props2.phone), 1)
                ]),
                _: 1
              })
            ]),
            _: 1
          }, 8, ["style"]),
          createVNode(_component_v_uni_view, {
            class: "flex flex-center-v",
            style: { "padding-top": "120rpx" }
          }, {
            default: withCtx(() => [
              createVNode(_component_kui_code_input, {
                maxlength: props2.length,
                mode: props2.mode,
                hairline: props2.mode == "line",
                focus: "",
                space: props2.mode == "line" ? 6 : 0,
                fontSize: "48",
                size: "96rpx",
                color: "#000000d6",
                borderColor: "#bebebe"
              }, null, 8, ["maxlength", "mode", "hairline", "space"])
            ]),
            _: 1
          }),
          createVNode(_component_v_uni_view, {
            class: "flex-e",
            style: { "padding": "32rpx 66rpx 0 0", "font-size": "32rpx" }
          }, {
            default: withCtx(() => [
              state.value == "sended" ? (openBlock(), createBlock(_component_v_uni_view, {
                key: 0,
                style: { "color": "#0000006b" }
              }, {
                default: withCtx(() => [
                  createTextVNode(toDisplayString(content.value), 1)
                ]),
                _: 1
              })) : state.value == "sending" ? (openBlock(), createBlock(_component_v_uni_view, { key: 1 }, {
                default: withCtx(() => [
                  createVNode(_component_kui_loading_icon)
                ]),
                _: 1
              })) : state.value == "ready" ? (openBlock(), createBlock(_component_v_uni_view, {
                key: 2,
                onClick: resend,
                class: "flex-e",
                style: { "color": "#3261ff", "width": "200rpx", "height": "60rpx" }
              }, {
                default: withCtx(() => [
                  createTextVNode("重新获取")
                ]),
                _: 1
              })) : createCommentVNode("", true)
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
