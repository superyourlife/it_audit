import { defineComponent } from "vue";

export default defineComponent({
  name: "KuiWfTable",
  props: {
    modelValue: {
      type: Array,
      default: () => [],
    },
    items: {
      type: Array,
      default: () => [],
    },
  },
  setup(props) {
    return () => <kui-table items={props.items} data={props.modelValue}></kui-table>;
  },
});
