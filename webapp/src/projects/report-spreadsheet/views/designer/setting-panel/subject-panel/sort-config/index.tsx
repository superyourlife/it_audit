import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent, computed } from "vue";

export default defineComponent({
  name: "SortConfig",
  props: {
    sort: {
      type: Array,
      default: () => [],
    },
    fieldList: {
      type: Array,
      default: () => [],
    },
  },
  setup(props, ctx) {
    const { t } = useI18n();
    const items = computed(() => {
      return [
        {
          prop: "field",
          label: t("attr.dataSubject.sortField"),
          mold: "select",
          props: {
            options: props.fieldList,
            labelKey: "fieldName",
            valueKey: "id",
          },
        },
        {
          prop: "order",
          label: t("attr.dataSubject.sortOrder"),
          mold: "select",
          props: {
            options: [
              {
                label: t("attr.dataSubject.asc"),
                value: "asc",
              },
              {
                label: t("attr.dataSubject.desc"),
                value: "desc",
              },
            ],
          },
        },
      ];
    });
    return () => {
      return <kui-table-edit v-model={props.sort} items={items.value} draggable></kui-table-edit>;
    };
  },
});
