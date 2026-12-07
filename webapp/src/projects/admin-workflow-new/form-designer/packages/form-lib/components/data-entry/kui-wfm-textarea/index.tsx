/*
 * @Author: luoguo
 * @Date: 2024-09-13 13:52:05
 * @LastEditTime: 2025-06-25 10:07:29
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent, withModifiers } from "vue";
import s from "./index.module.scss";
import { CommonDataEntryProps } from "../../../config/index";
import KuiWfFormItem from "../../common/kui-wf-form-item";

import { transToFieldProps, transRules } from "../kui-wfm-input/utils";
import { Field as VanField } from "vant";

export default defineComponent({
  name: "KuiWfmInput",
  components: { KuiWfFormItem },
  props: {
    ...CommonDataEntryProps,
    model: {
      type: Object,
      default: function () {
        return {};
      },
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
    rows: {
      type: Number,
      default: 2,
    },
  },
  emits: ["input", "change", "clear", "focus", "blur"],
  setup(props, { attrs, emit }) {
    const onChange = (e) => {
      props.model[props.prop] = e;
      emit("input", e);
      emit("change", e);
    };

    const onClear = () => {
      props.model[props.prop] = "";
      emit("clear");
    };

    return () => (
      <VanField
        class={s["form-m-textarea"]}
        {...transToFieldProps(props)}
        {...transToFieldProps(attrs)}
        v-model={props.model[props.prop]}
        placeholder={props.disabled ? "--" : props.placeholder}
        rules={transRules(props, attrs)}
        rows={props.rows}
        type="textarea"
        onUpdate:modelValue={onChange}
        clearable={false}
        label-width={Math.min(120, props.labelWidth || 0)}
        right-icon={!props.disabled && props.clearable && props.model[props.prop] && "clear"}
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
