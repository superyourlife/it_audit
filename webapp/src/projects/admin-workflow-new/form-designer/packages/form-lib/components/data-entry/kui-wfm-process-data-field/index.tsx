/*
 * @Author: luoguo
 * @Date: 2024-09-13 13:52:05
 * @LastEditTime: 2025-07-02 17:17:51
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent, withModifiers, watch, computed } from "vue";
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
    field: {
      type: String,
      default: "",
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
  emits: ["update:modelValue"],
  setup(props, { attrs, emit }) {
    const ctx = inject("$LC_CTX_KEY$");

    const processFieldVal = computed(() => ctx.state?.__PROCESS_INFO__?.[props.field]);
    props.model[props.field] = processFieldVal.value;

    watch(processFieldVal, (n) => {
      props.model[props.field] = n;
    });

    const onChange = (e) => {
      props.model[props.field] = e;
      // emit("update:modelValue", e);
    };

    return () => (
      <VanField
        class={s["form-m-input"]}
        {...transToFieldProps(props)}
        {...transToFieldProps(attrs)}
        rules={transRules(props, attrs)}
        placeholder={props.disabled ? "--" : props.placeholder}
        v-model={props.model[props.field]}
        onUpdate:modelValue={onChange}
        clearable={false}
        disabled={true}
        label-width={Math.min(120, props.labelWidth || 0)}
        right-icon={!props.disabled && props.clearable && props.model[props.prop] && "clear"}
        type={props.disabled ? "textarea" : attrs._pd || ""}
        autosize={true}
        rows={1}
        onClickRightIcon={withModifiers(() => {
          if (attrs.disabled) {
            return;
          }
          onChange("");
        }, ["stop", "prevent"])}
        onClear={() => {
          if (attrs.disabled) {
            return;
          }
          onChange("");
        }}
      ></VanField>
    );
  },
});
