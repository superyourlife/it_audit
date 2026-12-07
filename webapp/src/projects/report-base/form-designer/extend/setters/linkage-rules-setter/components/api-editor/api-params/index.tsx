import { defineComponent, watch, onMounted, inject } from "vue";
import FieldSelect from "../../field-select";
import { collectFormItems } from "../../../../../utils/schema";
export default defineComponent({
  name: "ApiParams",
  components: { FieldSelect },
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props, { emit }) {
    // const modelValue = useVModel(props, "modelValue", emit);

    // const modelValue = computed(() => {
    //   return Object.entries(props.modelValue).map(([key, value]) => {
    //     return {
    //       label: key,
    //       value: value,
    //     };
    //   });
    // });


    const data = ref([]);

    // const data = computed(() => {
    //   return Object.entries(props.modelValue).map(([key, value]) => {
    //     return {
    //       key,
    //       value,
    //     };
    //   });
    // });

    watch(
      () => data.value,
      (val) => {
        // console.log("modelValue", data.value);
        const modelValue = {};
        val.forEach((dataItem) => {
          modelValue[dataItem.key] = `{${dataItem.value}}`;
        });
        emit("update:modelValue", modelValue);
      },
      {
        deep: true,
      },
    );

    const items = ref([
      {
        label: "Key",
        prop: "key",
      },
      {
        mold: "select",
        label: "Value",
        prop: "value",
        props: {
          options: [{ label: "11", value: 1 }],
          width: "100%",
        },
      },
    ]);

    const LinkageRulesSetter = inject("LinkageRulesSetter");

    onMounted(async () => {
      data.value = Object.entries(props.modelValue).map(([key, value]) => {
        return {
          key,
          value: value.replace(/{|}/g, ""),
        };
      });

      console.log(data.value);
      const fieldOpts = await collectFormItems(LinkageRulesSetter?.getSchema());
      items.value[1].props.options = fieldOpts.map((item) => ({
        label: item.itemName,
        value: item.id,
        dataType: item.itemDataType,
      }));
    });

    return () => <kui-table-edit data={data.value} items={items.value}></kui-table-edit>;
  },
});
