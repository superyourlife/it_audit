/*
 * @Author: luoguo
 * @Date: 2024-10-23 09:56:24
 * @LastEditTime: 2024-10-24 10:19:54
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent } from "vue";
import { Popup as VanPopup, Form as VanForm } from "vant";

export default defineComponent({
  name: "KuiWfmDialog",
  components: {
    VanPopup,
    VanForm,
  },
  props: {
    model: {
      type: Object,
      default: () => ({}),
    },
    modelValue: {
      type: Boolean,
      default: false,
    },
    title: {
      type: String,
      default: "标题",
    },
    showClose: {
      type: Boolean,
      default: true,
    },
    showOkBtn: {
      type: Boolean,
      default: true,
    },
    showCancelBtn: {
      type: Boolean,
      default: true,
    },
    showFooter: {
      type: Boolean,
      default: true,
    },
    okCallback: {
      type: Function,
      default: () => {},
    },
    cancelCallback: {
      type: Function,
      default: () => {},
    },
    okBtnProps: {
      type: Object,
      default: () => ({}),
    },
    cancelBtnProps: {
      type: Object,
      default: () => ({}),
    },
    labelWidth: {
      type: Number,
      default: 120,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { attrs, slots, emit, expose }) {
    const formRef = ref(null);

    async function validate(...args) {
      return await formRef.value?.validate?.(...args);
    }

    expose({
      validate,
    });

    return () => (
      <van-popup
        v-model:show={props.modelValue}
        closeable={props.showClose}
        round
        onClickCloseIcon={() => {
          emit("update:modelValue", false);
        }}
      >
        <div style={{ width: "86vw", minHeight: "100px", padding: "20px" }}>
          <div class="flex flex-justify-center font-size-16px font-600 pt-4 pb-4">
            {props.title}
          </div>
          <van-form ref={formRef} model={props.model}>
            {slots.default?.().map((item) => {
              if (item && item.children && item.children?.map) {
                return item.children?.map?.((child) => {
                  if (child && !child.props["model"]) {
                    child.props["model"] = props.model;
                  }
                  return child;
                });
              } else if (item && item.props && !item.props["model"]) {
                item.props["model"] = props.model;
              }
              return item;
            })}
          </van-form>
          {props.showFooter && (
            <div class="flex mt-4">
              {props.showCancelBtn && (
                <kui-button
                  style="width: 100%; margin-right: 12px"
                  {...props.cancelBtnProps}
                  onClick={() => {
                    props.cancelCallback();
                    // emit('update:modelValue', false)
                  }}
                ></kui-button>
              )}
              {props.showOkBtn && (
                <kui-button
                  style="width: 100%"
                  {...props.okBtnProps}
                  onClick={() => {
                    props.okCallback();
                  }}
                ></kui-button>
              )}
            </div>
          )}
        </div>
      </van-popup>
    );
  },
});
