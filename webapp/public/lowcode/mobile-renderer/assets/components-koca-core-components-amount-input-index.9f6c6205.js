import { d as defineComponent, m as mergeDefaults, s as ref, w as watch, o as onMounted, r as resolveComponent, a as openBlock, l as createElementBlock, e as createVNode, b as withCtx, f as createTextVNode, t as toDisplayString, A as withDirectives, B as vShow, F as Fragment, C as getCurrentInstance, D as nextTick, E as pageScrollTo, q as index$j, i as index$h } from "./index.11e532eb.js";
import "./text.99ce2b32.js";
import "./view.d362bcbf.js";
import { _ as _export_sfc } from "./plugin-vue_export-helper.cc2b3d55.js";
const props = {
  kuiMeta: {},
  modelValue: ""
};
const index_vue_vue_type_style_index_0_scoped_true_lang = "";
const _sfc_main = /* @__PURE__ */ defineComponent({
  __name: "index",
  props: mergeDefaults({
    kuiMeta: null,
    modelValue: null
  }, {
    ...props
  }),
  emits: ["update:modelValue", "kuiOutput", "focus", "blur"],
  setup(__props, { emit }) {
    const props2 = __props;
    const showKeyboard = ref(false);
    const onClicked = () => {
      showKeyboard.value = !showKeyboard.value;
    };
    const cursorShowing = ref(false);
    const placeBottomShowing = ref(false);
    watch(showKeyboard, (n) => {
      emit(n ? "focus" : "blur");
      cursorShowing.value = n;
      if (!n) {
        emit(
          "update:modelValue",
          "" + uni.$koca.priceFormat(("" + props2.modelValue).replace(/,/g, ""), 2)
        );
        placeBottomShowing.value = false;
      } else {
        scrollIfNeed();
      }
    });
    const onChange = (e) => {
      if (e == "." && ("" + props2.modelValue).indexOf(".") != -1) {
        return;
      }
      emit("update:modelValue", "" + props2.modelValue + e);
    };
    const onBack = () => {
      if (props2.modelValue.length > 0)
        emit(
          "update:modelValue",
          ("" + props2.modelValue).substring(0, props2.modelValue.length - 1)
        );
    };
    const instance = getCurrentInstance();
    const kuiKeyboardddd = ref(null);
    let inputViewBottom = 0;
    let windowHeight = uni.$koca.sys().windowHeight;
    let safeBottom = uni.$koca.sys().safeAreaInsets.bottom;
    const scrollIfNeed = async () => {
      const inputView = await uni.$koca.measureViewById("amount_input", instance);
      await uni.$koca.sleep(200);
      const keyboard = await kuiKeyboardddd.value.detectContentHeight();
      if (windowHeight - keyboard.height < inputView.bottom) {
        placeBottomShowing.value = true;
        nextTick(() => {
          pageScrollTo({
            scrollTop: inputViewBottom - (windowHeight - keyboard.height) + safeBottom
          });
        });
      } else {
        placeBottomShowing.value = false;
      }
    };
    onMounted(async () => {
      setTimeout(async () => {
        const inputView = await uni.$koca.measureViewById("amount_input", instance);
        inputViewBottom = inputView.bottom;
      }, 300);
    });
    return (_ctx, _cache) => {
      const _component_v_uni_text = index$j;
      const _component_v_uni_view = index$h;
      const _component_kui_keyboard = resolveComponent("kui-keyboard");
      return openBlock(), createElementBlock(Fragment, null, [
        createVNode(_component_v_uni_view, {
          id: "amount_input",
          class: "padding-lr padding-tb-mini border radius-small",
          onClick: onClicked
        }, {
          default: withCtx(() => [
            createVNode(_component_v_uni_view, { class: "" }, {
              default: withCtx(() => [
                createTextVNode(toDisplayString(props2.modelValue), 1),
                withDirectives(createVNode(_component_v_uni_text, { class: "cursor" }, {
                  default: withCtx(() => [
                    createTextVNode("|")
                  ]),
                  _: 1
                }, 512), [
                  [vShow, cursorShowing.value]
                ])
              ]),
              _: 1
            })
          ]),
          _: 1
        }),
        withDirectives(createVNode(_component_v_uni_view, { style: { "height": "800px" } }, null, 512), [
          [vShow, placeBottomShowing.value]
        ]),
        createVNode(_component_kui_keyboard, {
          ref_key: "kuiKeyboardddd",
          ref: kuiKeyboardddd,
          show: showKeyboard.value,
          mode: "number",
          overlay: true,
          overlayOpacity: 0.01,
          closeOnClickOverlay: true,
          onChange,
          onBackspace: onBack,
          onClose: _cache[0] || (_cache[0] = ($event) => showKeyboard.value = false)
        }, null, 8, ["show", "overlayOpacity"])
      ], 64);
    };
  }
});
const index = /* @__PURE__ */ _export_sfc(_sfc_main, [["__scopeId", "data-v-bd75df56"]]);
export {
  index as default
};
