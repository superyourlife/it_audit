/*
 * @Author: luoguo
 * @Date: 2024-09-24 13:28:42
 * @LastEditTime: 2025-06-25 10:08:35
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent, withModifiers, ref, reactive } from "vue";
import s from "./index.module.scss";
import { CommonDataEntryProps } from "../../../config/index";
import KuiWfFormItem from "../../common/kui-wf-form-item";

import { transToFieldProps, transRules } from "../kui-wfm-input/utils";
import { Field as VanField, TimePicker as VanTimePicker, Popup as VanPopup } from "vant";

import { formatTime, afterHours, parseTime, formatTimeToLocalTime } from "./time";

export default defineComponent({
  name: "KuiWfmTime",
  components: { KuiWfFormItem, VanField, VanTimePicker, VanPopup },
  props: {
    ...CommonDataEntryProps,
    placeholder: {
      type: String,
      default: "请选择时间",
    },
    clearable: {
      type: Boolean,
      default: true,
    },
    startPlaceholder: {
      type: String,
      default: "开始时间",
    },
    endPlaceholder: {
      type: String,
      default: "结束时间",
    },
    isRange: {
      type: Boolean,
      default: false,
    },
    unlinkPanels: Boolean,
    prefixIcon: String,
    model: {
      type: Object,
      default: function () {
        return {};
      },
    },
  },
  emits: ["update:modelValue"],
  setup(props, { attrs, emit }) {
    const showStart = ref(false);
    const showEnd = ref(false);

    const target = reactive({
      start: formatTime(new Date()).split(":"),
      end: formatTime(afterHours(1)).split(":"),
      startDisplay:
        props.isRange && props.model[props.prop].length > 0
          ? formatTimeToLocalTime(props.model[props.prop][0])
          : formatTimeToLocalTime(props.model[props.prop]),
      endDisplay:
        props.isRange && props.model[props.prop].length > 1
          ? formatTimeToLocalTime(props.model[props.prop][1])
          : "",
    });

    const onShow = (type) => {
      if (props.disabled) {
        return;
      }
      showStart.value = type === "start";
      showEnd.value = type !== "start";
    };

    const onClear = (type) => {
      if (props.disabled) {
        return;
      }
      if (props.isRange) {
        if (type == "start") {
          target.startDisplay = "";
        } else {
          target.endDisplay = "";
        }
        props.model[props.prop] = [];
      } else {
        target.startDisplay = "";
        props.model[props.prop] = "";
      }
    };

    const onChange = (e) => {
      if (props.isRange) {
        if (showStart.value) {
          target.startDisplay = e.selectedValues.join(":");
        } else {
          target.endDisplay = e.selectedValues.join(":");
        }
        props.model[props.prop] = [parseTime(target.startDisplay), parseTime(target.endDisplay)];
      } else {
        target.startDisplay = e.selectedValues.join(":");
        props.model[props.prop] = parseTime(target.startDisplay);
      }
      onCancel();
    };

    const onCancel = () => {
      showStart.value = false;
      showEnd.value = false;
    };

    return () => (
      <>
        <van-field
          class={s["form-m-time"]}
          {...transToFieldProps(props)}
          {...transToFieldProps(attrs)}
          placeholder={
            props.disabled ? "" : props.isRange ? props.startPlaceholder : props.placeholder
          }
          rules={transRules(props, attrs)}
          v-model={target.startDisplay}
          is-link={!props.disabled}
          readonly
          label-width={Math.min(120, props.labelWidth || 0)}
          right-icon={!props.disabled && props.clearable && target.startDisplay && "clear"}
          onClick={() => onShow("start")}
          onClickRightIcon={withModifiers(() => {
            onClear("start");
          }, ["stop", "prevent"])}
        ></van-field>
        {props.isRange && (
          <van-field
            class={s["form-m-time"]}
            {...transToFieldProps(props)}
            {...transToFieldProps(attrs)}
            label=""
            placeholder={props.disabled ? "--" : props.endPlaceholder}
            rules={transRules(props, attrs)}
            v-model={target.endDisplay}
            is-link={!props.disabled}
            readonly
            right-icon={!props.disabled && props.clearable && target.endDisplay && "clear"}
            onClick={() => onShow("end")}
            onClickRightIcon={withModifiers(onClear, ["stop", "prevent"])}
            v-slots={{
              label: () => {
                return "";
              },
            }}
          ></van-field>
        )}
        <van-popup
          v-model:show={showStart.value}
          position="bottom"
          style={{ padding: "32px 12px" }}
        >
          <van-time-picker
            v-model={target.start}
            title="选择时间"
            columns-type={["hour", "minute", "second"]}
            onConfirm={onChange}
            onCancel={onCancel}
          />
        </van-popup>
        {props.isRange && (
          <van-popup
            v-model:show={showEnd.value}
            position="bottom"
            style={{ padding: "32px 12px" }}
          >
            <van-time-picker
              v-model={target.end}
              title="选择时间"
              columns-type={["hour", "minute", "second"]}
              onConfirm={onChange}
              onCancel={onCancel}
            />
          </van-popup>
        )}
      </>
    );
  },
});
