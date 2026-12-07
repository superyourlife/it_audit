import { defineComponent, inject, PropType, ref } from "vue";
import { collectFormItems } from "../../../../utils/schema";
import { useVModel } from "@vueuse/core";
import { getEditor } from "@szkingdom.koca/lowcode-engine";
type FormSelectType = "form" | "page";
export default defineComponent({
  name: "FieldSelect",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
    type: {
      type: String as PropType<FormSelectType>,
      default: "form",
    },
  },
  setup(props, { emit }) {
    const LinkageRulesSetter = inject("LinkageRulesSetter");

    const modelValue = useVModel(props, "modelValue", emit);

    const fieldOpts = ref([]);

    // const ctx = inject('$LC_CTX_KEY$');

    // const
    const editor = getEditor();

    watch(
      () => props.type,
      async () => {
        if (props.type === "form") {
          const items = await collectFormItems(LinkageRulesSetter?.getSchema());
          fieldOpts.value = items.map((item) => ({
            label: item.itemName,
            value: item.id,
            dataType: item.itemDataType,
          }));
        } else if (props.type === "page") {
          fieldOpts.value = Object.keys(LinkageRulesSetter.getState())
            .filter((key) => key !== "form")
            .map((key) => ({ label: key, value: key }));
        }
      },
      { immediate: true },
    );

    return () => <kui-select v-model={modelValue.value} options={fieldOpts.value}></kui-select>;
  },
});
