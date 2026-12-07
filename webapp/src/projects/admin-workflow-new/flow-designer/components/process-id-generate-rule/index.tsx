import { defineComponent } from "vue";
import type { PropType } from "vue";
import { useVModel } from "@vueuse/core";
import styles from "./index.module.scss";

type ModelValue = {
  prefix: string;
  postfix: string;
  nolength: number;
  notype: string;
};
export default defineComponent({
  name: "ProcessIdGenerateRule",
  props: {
    modelValue: {
      type: Object as PropType<ModelValue>,
      required: true,
    },
    formProps: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props, { emit }) {
    const items = [
      {
        label: "前缀",
        prop: "prefix",
      },
      {
        label: "后缀",
        prop: "postfix",
      },
      {
        mold: "number",
        label: "长度",
        prop: "nolength",
        moldProps: {
          textAlign: "left",
        },
      },
      {
        mold: "select",
        label: "类型",
        prop: "notype",
        moldProps: {
          clearable: true,
          options: [
            { label: "不复位", value: 1 },
            { label: "按年复位", value: 2 },
            { label: "按月复位", value: 3 },
            { label: "按日复位", value: 4 },
          ],
        },
      },
    ];

    const model = useVModel(props, "modelValue", emit, {
      defaultValue: {
        prefix: "",
        postfix: "",
        nolength: 0,
        notype: "",
      },
    });

    return () => (
      <kui-form
        class={styles["process-id-generate-rule"]}
        inline={false}
        {...props.formProps}
        items={items}
        model={model.value}
      ></kui-form>
    );
  },
});
