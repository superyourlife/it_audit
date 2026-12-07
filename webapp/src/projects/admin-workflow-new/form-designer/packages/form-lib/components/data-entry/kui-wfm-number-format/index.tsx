/*
 * @Author: luoguo
 * @Date: 2024-09-13 13:52:05
 * @LastEditTime: 2025-06-25 10:06:07
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent, ref, reactive, withModifiers } from "vue";
import s from "./index.module.scss";
import { CommonDataEntryProps } from "../../../config/index";
import { isFunction } from "lodash-es";

import { transToFieldProps, transRules, convertCurrency } from "../kui-wfm-input/utils";
import { Field as VanField } from "vant";

export default defineComponent({
  name: "KuiWfmNumberFormat",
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

    formatter: Function, // 和Vant需要的formatter做区分

    rules: Array,
  },
  emits: ["update:modelValue", "input", "change", "clear", "focus", "blur"],
  setup(props, { attrs, emit }) {
    const focus = ref(false);

    const formatter = (value) => {
      if (value === null || value === undefined || value === "") {
        return "";
      }
      if (props.formatter && isFunction(props.formatter)) {
        return props.formatter(value);
      }
      if (attrs.type === "normal" || props.formatter) {
        return value;
      }
      if (attrs.type === "hundredRatio") {
        value = Number(value) * 100;
      } else if (attrs.type === "thousandRatio") {
        value = Number(value) * 1000;
      }
      const fixed = attrs.padZero ? attrs.precision || 0 : 0;
      const res = Number(value)
        .toFixed(fixed)
        .replace(/\B(?=(\d{3})+(?!\d))/g, ",");
      return res;
    };

    const value = reactive({
      value: props.model[props.prop],
      display: formatter(props.model[props.prop]),
      formatted: formatter(props.model[props.prop]),
    });

    const onChange = (e) => {
      props.model[props.prop] = e;
      value.value = e;
      if (!e) {
        value.display = formatter(value.value);
      }
      emit("input", e);
      emit("change", e);
    };

    const onClear = () => {
      props.model[props.prop] = "";
      value.value = "";
      value.display = "";
      emit("clear");
    };

    return () => (
      <>
        <VanField
          class={s["form-m-input"]}
          {...transToFieldProps(props)}
          {...transToFieldProps(attrs)}
          formatter={undefined}
          type={focus.value ? "number" : "text"}
          rules={transRules(props, attrs)}
          placeholder={props.disabled ? "--" : props.placeholder}
          v-model={value.display}
          onUpdate:modelValue={onChange}
          clearable={false}
          label-width={Math.min(120, props.labelWidth || 0)}
          border={!(attrs.showChineseNum || attrs.showChineseNumTooltip) || !value.value}
          right-icon={!props.disabled && props.clearable && props.model[props.prop] && "clear"}
          onClickRightIcon={withModifiers(() => {
            if (attrs.disabled) {
              return;
            }
            onClear();
          }, ["stop", "prevent"])}
          onFocus={() => {
            value.display = value.value;
            focus.value = true;
            emit("focus");
          }}
          onBlur={() => {
            value.display = formatter(value.value);
            focus.value = false;
            emit("blur");
          }}
          onStartValidate={() => {
            value.display = props.model[props.prop];
          }}
          onEndValidate={(e) => {
            if (e.status !== "failed") {
              value.display = formatter(props.model[props.prop]);
            }
          }}
        ></VanField>
        {(attrs.showChineseNum || attrs.showChineseNumTooltip) && value.value && (
          <div style="margin: -8px 16px 8px 16px; border-bottom: 0.5px solid #ebedf0">
            <span class="color-dark ml-100px font-size-12px">{convertCurrency(value.value)}</span>
          </div>
        )}
      </>
    );
  },
});
