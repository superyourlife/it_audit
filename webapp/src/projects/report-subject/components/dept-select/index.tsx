import { defineComponent, computed } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "DeptSelect",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const baseInfos: any = inject("BASE_INFOS");
    const value = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });
    const list = computed(() => {
      return baseInfos?.value?.deptList || [];
    });

    const filterNodeMethod = (value, data) => data.deptName.includes(value);

    return () => {
      return (
        <kui-tree-select
          v-model={value.value}
          data={list.value}
          class="rs-user-select"
          placeholder={t("reportSubject.deptSelect.placeholder")}
          label-key="deptName"
          value-key="deptNo"
          multiple
          show-checkbox
          check-on-click-node
          filterable
          filter-node-method={filterNodeMethod}
          render-after-expand={false}
        />
      );
    };
  },
});
