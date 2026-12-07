import { defineComponent } from "vue";
import { KuiRichtext } from "@szkingdom.koca.pro/richtext";
import KuiWfFormItem from "../../common/kui-wf-form-item";
import { CommonDataEntryProps, KuiWfFormItemProps } from "../../../config/index";
import { pick } from "lodash-es";
import { kuiFormKey, type KuiFormContext, getByPath, setByPath } from "@szkingdom.koca/ui";
import ns from "./index.module.scss";
export default defineComponent({
  name: "KuiWfRichtext",
  components: { KuiRichtext, KuiWfFormItem },
  props: {
    ...CommonDataEntryProps,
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
        if (props.prop && form.model) {
          const p = props.prop as string;
          if (p.includes(".")) {
            const v = getByPath(form.model, p);
            return v === undefined ? props.modelValue : v;
          }
          return form.model![p] ?? "";
        }
      },
      set(val) {
        if (props.prop && form.model) {
          const p = props.prop as string;
          if (p.includes(".")) {
            setByPath(form.model, p, val);
          } else {
            form.model[p] = val;
          }
          
        }
      },
    });

    if (props.tips && !modelValue.value) {
      modelValue.value = props.tips;
    }

    return () => (
      <kui-wf-form-item
        {...pick(props, Object.keys(KuiWfFormItemProps))}
        {...pick(attrs, ["class"])}
        class={[ns["kui-wf-richtext"], attrs.class]}
      >
        <kui-richtext
          scriptSrc={props.scriptSrc || "/tinymce/tinymce.min.js"}
          style={{ height: props.height + "px", width: "100%" }}
          v-model={modelValue.value}
          config={props.config}
          readonly={attrs.disabled}
        ></kui-richtext>
      </kui-wf-form-item>
    );
  },
});
