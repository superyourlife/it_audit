/*
 * @Author: luoguo
 * @Date: 2024-09-13 13:52:05
 * @LastEditTime: 2025-07-02 16:59:42
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent, ref, withModifiers } from "vue";
import s from "./index.module.scss";
import { CommonDataEntryProps } from "../../../config/index";

import { transToFieldProps, transRules } from "../kui-wfm-input/utils";
import { Field as VanField } from "vant";

export default defineComponent({
  name: "KuiWfmNumber",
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
    const value = ref(props.modelValue);

    const onChange = (e) => {
      props.model[props.prop] = e;
      // emit("update:modelValue", e);
      emit("input", e);
      emit("change", e);
    };

    const onClear = () => {
      props.model[props.prop] = "";
      emit("clear");
    };

    return () => (
      <VanField
        class={s["form-m-input"]}
        {...transToFieldProps(props)}
        {...transToFieldProps(attrs)}
        rules={transRules(props, attrs)}
        placeholder={props.disabled ? "--" : props.placeholder}
        v-model={props.model[props.prop]}
        onUpdate:modelValue={onChange}
        clearable={false}
        label-width={Math.min(120, props.labelWidth || 0)}
        right-icon={!props.disabled && props.clearable && props.model[props.prop] && "clear"}
        type={props.disabled ? "textarea" : "number"}
        autosize={true}
        rows={1}
        onClickRightIcon={withModifiers(() => {
          if (attrs.disabled) {
            return;
          }
          onClear();
        }, ["stop", "prevent"])}
        onFocus={(e) => {
          emit("focus", props.model[props.prop], e);
        }}
        onBlur={(e) => {
          emit("blur", props.model[props.prop], e);
        }}
      ></VanField>
    );
  },
});
