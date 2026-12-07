/*
 * @Author: luoguo
 * @Date: 2024-09-13 13:52:05
 * @LastEditTime: 2025-07-02 17:16:46
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent, withModifiers } from "vue";
import s from "./index.module.scss";
import { CommonDataEntryProps } from "../../../config/index";

import { transToFieldProps, transRules } from "./utils";
import { Field as VanField } from "vant";

export default defineComponent({
  name: "KuiWfmInput",
  components: { VanField },
  props: {
    ...CommonDataEntryProps,
    model: {
      type: Object,
      default: function () {
        return {};
      },
    },
    modelValue: {
      type: [String, Number],
      default: "",
    },
    placeholder: {
      type: String,
      default: "请输入",
    },
    maxlength: {
      type: Number,
    },
    clearable: {
      type: Boolean,
      default: true,
    },
    suffixIcon: String,
    prefixIcon: String,

    rules: Array,
  },
  emits: ["update:modelValue", "input", "change", "clear", "focus", "blur"],
  setup(props, { attrs, emit }) {
    const getValue = () => {
      if (attrs.formatter) {
        const a = attrs.formatter(props.model, props.model[props.prop]);
        return a;
      } else {
        return props.model[props.prop];
      }
    };

    const target = reactive<any>({
      value: getValue(),
    });

    let timer: any = null;
    const formatValueIfNeed = () => {
      if (attrs.formatter) {
        target.value = getValue();
        if (!target.value) {
          timer = setTimeout(() => {
            formatValueIfNeed();
          }, 1000);
        }
      }
    };
    formatValueIfNeed();

    const clearTimer = () => {
      if (timer) {
        clearTimeout(timer);
        timer = null;
      }
    };

    const onChange = (e) => {
      clearTimer();
      if (props.disabled) return;
      target.value = e;
      props.model[props.prop] = e;
      // emit("update:modelValue", e);
      emit("input", e);
      emit("change", e);
    };

    const onClear = () => {
      clearTimer();
      props.model[props.prop] = "";
      emit("clear");
    };

    return () => (
      <div class={s["form-m-input"]}>
        <VanField
          {...transToFieldProps(props)}
          // {...transToFieldProps(attrs)}
          rules={transRules(props, attrs)}
          placeholder={props.disabled ? "--" : props.placeholder}
          v-model={target.value}
          onUpdate:modelValue={onChange}
          clearable={false}
          label-width={Math.min(120, props.labelWidth || 0)}
          right-icon={!props.disabled && props.clearable && target.value && "clear"}
          type={props.disabled ? "textarea" : attrs._pd || ""}
          autosize={true}
          rows={1}
          onClickRightIcon={withModifiers(() => {
            if (attrs.disabled) {
              return;
            }
            onClear();
          }, ["stop", "prevent"])}
          onFocus={(e) => {
            emit("focus", target.value, e);
          }}
          onBlur={(e) => {
            emit("blur", target.value, e);
          }}
        ></VanField>
      </div>
    );
  },
});
