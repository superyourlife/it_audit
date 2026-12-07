/*
 * @Author: luoguo
 * @Date: 2024-10-18 14:11:40
 * @LastEditTime: 2024-10-18 14:23:27
 * @LastEditors: luoguo
 * @Description: 
 */
import { defineComponent } from "vue";
import { KuiRichtext } from "@szkingdom.koca.pro/richtext";
import { CommonDataEntryProps } from "../../../config/index";
import { kuiFormKey, type KuiFormContext } from "@szkingdom.koca/ui";

import s from "./index.module.scss";
import { transToFieldProps, transRules } from "../kui-wfm-input/utils";
import { Field as VanField } from "vant";

export default defineComponent({
  name: "KuiWfmRichtext",
  components: { KuiRichtext, VanField },
  props: {
    ...CommonDataEntryProps,
    model: {
      type: Object,
      default: function () {
        return {};
      },
    },
    config: {
      type: Object,
      default: () => ({}),
    },
    tips: {
      type: String,
      default: "请输入您的内容……",
    },
    height: {
      type: Number,
      default: 400,
    },
    scriptSrc: {
      type: String,
      default: "",
    },
  },
  setup(props, { attrs }) {
    const form = inject(kuiFormKey, {} as KuiFormContext);
    const modelValue = computed({
      get() {
        if (props.prop && props.model) {
          return props.model![props.prop] ?? "";
        }
      },
      set(val) {
        if (props.prop && props.model) {
          props.model[props.prop] = val;
        }
      },
    });

    if (props.tips && !modelValue.value) {
      modelValue.value = props.tips;
    }

    return () => (
      <van-field
        class={s["form-m-input"]}
        {...transToFieldProps(props)}
        {...transToFieldProps(attrs)}
        rules={transRules(props, attrs)}
        v-model={modelValue.value}
        clearable={false}
        v-slots={{
          input: () => (
            <kui-richtext
              scriptSrc={props.scriptSrc || "/tinymce/tinymce.min.js"}
              style={{ height: props.height + "px", width: "100%" }}
              v-model={modelValue.value}
              config={props.config}
              readonly={attrs.disabled}
            ></kui-richtext>
          )
        }}>
      </van-field>  
    );
  },
});
