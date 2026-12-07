/*
 * @Author: luoguo
 * @Date: 2024-09-24 13:28:42
 * @LastEditTime: 2025-07-12 09:56:30
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent, withModifiers, ref, reactive, computed } from "vue";
import s from "./index.module.scss";
import { CommonDataEntryProps } from "../../../config/index";
import KuiWfFormItem from "../../common/kui-wf-form-item";

import { transToFieldProps, transRules } from "../kui-wfm-input/utils";
import {
  Field as VanField,
  TimePicker as VanTimePicker,
  Popup as VanPopup,
  Calendar as VanCalendar,
} from "vant";

import { formatDateWithFormat, parseDate } from "../kui-wfm-time/time";

export default defineComponent({
  name: "KuiWfmDate",
  components: { KuiWfFormItem, VanField, VanTimePicker, VanPopup, VanCalendar },
  props: {
    ...CommonDataEntryProps,
    placeholder: {
      type: String,
      default: "请选择日期",
    },
    type: {
      type: String,
      default: "date",
    },
    clearable: {
      type: Boolean,
      default: true,
    },
    startPlaceholder: String,
    endPlaceholder: String,
    format: {
      type: String,
      default: "YYYY-MM-DD",
    },
    valueFormat: {
      type: String,
      default: "YYYYMMDD",
    },
    unlinkPanels: Boolean,
    prefixIcon: String,
    max: Number,
    min: Number,
    disabledDate: Function,
    model: {
      type: Object,
      default: function () {
        return {};
      },
    },
  },
  emits: ["update:modelValue"],
  setup(props, { attrs }) {
    const show = ref(false);

    const isRange = computed(() => {
      return props.type.indexOf("range") != -1;
    });

    const target = reactive({
      value: props.model[props.prop]
        ? isRange.value
          ? props.model[props.prop].map((item) => {
              return parseDate(item, props.valueFormat);
            })
          : parseDate(props.model[props.prop], props.valueFormat)
        : isRange.value
          ? []
          : new Date(),
      display: props.model[props.prop]
        ? isRange.value
          ? [
              formatDateWithFormat(
                parseDate(props.model[props.prop][0], props.valueFormat),
                props.format,
              ),
              formatDateWithFormat(
                parseDate(props.model[props.prop][1], props.valueFormat),
                props.format,
              ),
            ].join(" - ")
          : formatDateWithFormat(
              parseDate(props.model[props.prop], props.valueFormat),
              props.format,
            )
        : "",
    });

    const onShow = () => {
      if (props.disabled) {
        return;
      }
      show.value = true;
    };

    const onClear = () => {
      if (props.disabled) {
        return;
      }
      if (isRange.value) {
        target.display = "";
        props.model[props.prop] = [];
      } else {
        target.display = "";
        props.model[props.prop] = "";
      }
    };

    const onChange = (e) => {
      if (isRange.value) {
        target.display = e.map((date) => formatDateWithFormat(date, props.format)).join(" - ");
        props.model[props.prop] = e.map((date) => formatDateWithFormat(date, props.valueFormat));
      } else {
        target.display = formatDateWithFormat(e, props.format);
        props.model[props.prop] = formatDateWithFormat(e, props.valueFormat);
      }
      onCancel();
    };

    const onCancel = () => {
      show.value = false;
    };

    return () => (
      <>
        <van-field
          class={s["form-m-date"]}
          {...transToFieldProps(props)}
          {...transToFieldProps(attrs)}
          rules={transRules(props, attrs)}
          placeholder={props.disabled ? "--" : props.placeholder}
          v-model={target.display}
          is-link={!props.disabled}
          readonly
          label-width={Math.min(120, props.labelWidth || 0)}
          clearable={false}
          right-icon={!props.disabled && props.clearable && target.display && "clear"}
          onClick={() => onShow("start")}
          onClickRightIcon={withModifiers(() => {
            onClear("start");
          }, ["stop", "prevent"])}
          v-slots={{
            input: () => {
              return (
                <div style={{ color: attrs.disabled ? "#c8c9cc" : "#323232" }}>
                  {target.display}
                </div>
              );
            },
          }}
        ></van-field>
        <van-calendar
          v-model:show={show.value}
          type={isRange.value ? "range" : "single"}
          default-date={target.value}
          onConfirm={onChange}
        />
      </>
    );
  },
});
