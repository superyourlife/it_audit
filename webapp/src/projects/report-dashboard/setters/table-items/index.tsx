import { defineComponent, watch, computed, inject } from "vue";
import ListSetter from "../list";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "TableItems",
  props: {
    modelValue: {
      type: Array,
      default: () => [],
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit, attrs }) {
    const { t } = useI18n();
    const rootModel = inject<{
      dimensions: { id: string; fieldName: string }[];
      measures: { id: string; fieldName: string }[];
      [p: string]: any;
    }>("rootModel");
    const params = [
      {
        label: t("reportDashboard.setters.tableItems.columnDisplayText"),
        prop: "label",
        setter: "KuiInput",
        setterProps: {
          size: "small",
        },
      },
      {
        label: t("reportDashboard.setters.tableItems.fixedColumn"),
        prop: "fixed",
        tip: t("reportDashboard.setters.tableItems.fixedColumnTip"),
        setter: "KuiRadioGroup",
        setterProps: {
          size: "small",
          isButton: true,
          options: [
            {
              label: t("reportDashboard.setters.tableItems.notFixed"),
              value: false,
            },
            {
              label: t("reportDashboard.setters.tableItems.leftSide"),
              value: "left",
            },
            {
              label: t("reportDashboard.setters.tableItems.rightSide"),
              value: "right",
            },
          ],
        },
        defaultValue: false,
      },
      {
        label: t("reportDashboard.setters.tableItems.tableColumnSort"),
        prop: "sortable",
        tip: t("reportDashboard.setters.tableItems.backendSort"),
        setter: "KuiSwitch",
        setterProps: {
          activeValue: "custom",
          inactiveValue: false,
        },
        supportVariable: true,
      },
      {
        label: t("reportDashboard.setters.tableItems.tableColumnFilter"),
        prop: "filterable",
        setter: "KuiSwitch",
        supportVariable: true,
      },
    ];
    const val = computed({
      get() {
        return props.modelValue;
      },
      set(v) {
        emit("update:modelValue", v);
      },
    });

    const syncItems = ([dimensions, measures]: [any[], any[]]) => {
      if (!dimensions || !measures) return;

      // 合并所有可用的字段
      const allFields = [...(dimensions || []), ...(measures || [])];
      const fieldIds = new Set(allFields.map((field: any) => field.id));

      // 保持现有顺序，过滤掉不存在的字段
      const existingItems = (val.value as any[]).filter((item: any) => fieldIds.has(item.id));

      // 找出新增的字段
      const existingProps = new Set(existingItems.map((item: any) => item.id));
      const newFields = allFields.filter((field: any) => !existingProps.has(field.id));

      // 为新字段创建默认项
      const newItems = newFields.map((field: any) => ({
        prop: field.fieldName,
        label: field.fieldName,
        id: field.id,
      }));

      // 更新val.value：保持现有顺序 + 添加新项
      val.value = [...existingItems, ...newItems];
    };

    watch(
      [() => rootModel?.value?.dimensions, () => rootModel?.value?.measures],
      (v) => {
        syncItems(v);
      },
      {
        immediate: true,
        deep: true,
      },
    );

    return () => {
      return (
        <ListSetter
          v-model={val.value}
          labelKey="label"
          valueKey="prop"
          params={params}
          canAdd={false}
        />
      );
    };
  },
});
