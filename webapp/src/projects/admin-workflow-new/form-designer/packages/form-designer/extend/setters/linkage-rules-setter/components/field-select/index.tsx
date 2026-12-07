import { defineComponent, inject, PropType, ref } from "vue";
import { collectFormItems } from "../../../../../../form-lib/utils/schema";
import { useVModel } from "@vueuse/core";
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
    multiple: {
      type: Boolean,
      default: false,
    },
    withoutSubFields: {
      type: Boolean,
      default: false,
    },
  },
  setup(props, { emit }) {
    const LinkageRulesSetter = inject("LinkageRulesSetter");

    const modelValue = useVModel(props, "modelValue", emit);

    const fieldOpts = ref<any>([]);

    watch(
      () => props.type,
      async () => {
        if (props.type === "form") {
          const items = await collectFormItems(
            LinkageRulesSetter?.getSchema(),
            props.withoutSubFields,
          );
          fieldOpts.value = items;
        } else if (props.type === "page") {
          fieldOpts.value = Object.keys(LinkageRulesSetter.getState())
            .filter((key) => key !== "form")
            .map((key) => ({ itemName: key, id: key }));
        }
      },
      { immediate: true },
    );

    return () => (
      <kui-tree-select
        v-model={modelValue.value}
        data={fieldOpts.value}
        valueKey="id"
        props={{ label: "itemName" }}
        multiple={props.multiple}
        collapse-tags
      ></kui-tree-select>
    );
  },
});
