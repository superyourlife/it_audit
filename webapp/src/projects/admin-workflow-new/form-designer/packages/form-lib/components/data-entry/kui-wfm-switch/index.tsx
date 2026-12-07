/*
 * @Author: luoguo
 * @Date: 2024-09-24 13:28:42
 * @LastEditTime: 2024-09-26 09:40:38
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent } from "vue";
import { CommonDataEntryProps, OnlyFormItemPropKeys } from "../../../config/index";
import { omit } from "lodash-es";
import KuiWfFormItem from "../../common/kui-wf-form-item";

import { transToFieldProps, transRules } from "../kui-wfm-input/utils";
import { Field as VanField } from "vant";

export default defineComponent({
  name: "KuiWfmSwitch",
  components: { KuiWfFormItem, VanField },
  props: {
    ...CommonDataEntryProps,
    activeIcon: [String, Object],
    inactiveIcon: [String, Object],
    activeText: {
      type: String,
      default: "",
    },
    inactiveText: {
      type: String,
      default: "",
    },
    activeValue: {
      type: [String, Number, Boolean],
      default: true,
    },
    inactiveValue: {
      type: [String, Number, Boolean],
      default: false,
    },
    activeColor: {
      type: String,
      default: "",
    },
    inactiveColor: {
      type: String,
      default: "",
    },
    model: {
      type: Object,
      default: function () {
        return {};
      },
    },
  },
  emits: ["update:modelValue"],
  setup(props, { attrs }) {
    const onChange = (e) => {
      props.model[props.prop] = e;
    };

    return () => (
      <van-field
        {...transToFieldProps(props)}
        {...transToFieldProps(attrs)}
        rules={transRules(props, attrs)}
        label-width={Math.min(120, props.labelWidth || 0)}
        v-slots={{
          input: () => {
            return (
              <kui-switch
                {...omit(attrs, ["class"])}
                {...omit(props, Object.keys(OnlyFormItemPropKeys))}
                v-model={props.model[props.prop]}
                onChange={onChange}
              ></kui-switch>
            );
          },
        }}
      ></van-field>
    );
  },
});
