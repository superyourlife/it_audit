import { defineComponent, inject, ref, computed } from "vue";

export default defineComponent({
  name: "ParamsSelect",
  setup(_, { attrs }) {
    const options = inject<Ref<any>>("fieldOptionsList", ref<any[]>([]))!;

    const params = computed(() => {
      return options.value.filter((i) => i.type === "DATASET_PARAM");
    });

    return () => {
      return <kui-select options={params.value} {...attrs} />;
    };
  },
});
