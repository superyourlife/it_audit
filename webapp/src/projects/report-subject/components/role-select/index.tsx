import { defineComponent, computed } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "RoleSelect",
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
      return baseInfos?.value?.roleList || [];
    });

    const filterNodeMethod = (value, data) => data.roleName.includes(value);

    return () => {
      return (
        <kui-tree-select
          v-model={value.value}
          data={list.value}
          class='rs-role-select'
          placeholder={t("reportSubject.roleSelect.placeholder")}
          label-key='roleName'
          value-key='roleNo'
          multiple
          show-checkbox
          check-strictly
          check-on-click-node
          filterable
          filter-node-method={filterNodeMethod}
          render-after-expand={false}
        />
      );
    };
  },
});
