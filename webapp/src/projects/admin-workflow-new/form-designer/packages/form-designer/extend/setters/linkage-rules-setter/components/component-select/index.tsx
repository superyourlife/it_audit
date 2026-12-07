import { defineComponent, inject, ref } from "vue";
import { collectComponent } from "../../../../../../form-lib/utils/schema";
import { useVModel } from "@vueuse/core";
export default defineComponent({
  name: "ComponentSelect",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  setup(props, { emit }) {
    const LinkageRulesSetter = inject("LinkageRulesSetter");

    const modelValue = useVModel(props, "modelValue", emit);

    const componentOpts = ref<any>([]);

    onMounted(() => {
      const items = collectComponent(LinkageRulesSetter?.getSchema());
      componentOpts.value = items;
    });


    return () => (
      <kui-tree-select
        v-model={modelValue.value}
        data={componentOpts.value}
        valueKey="id"
        props={{ label: "itemName" }}
      ></kui-tree-select>
    );
  },
});
