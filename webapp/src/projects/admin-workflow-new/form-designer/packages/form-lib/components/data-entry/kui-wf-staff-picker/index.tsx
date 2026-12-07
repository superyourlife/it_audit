import { getEditor } from "@szkingdom.koca/lowcode-engine";

export default (Vue, components) => {
  const { defineComponent, computed, watch, nextTick, ref } = Vue;
  const { KuiUSelect } = components;

  return defineComponent({
    name: "KuiWfStaffPicker",
    props: {
      modelValue: {
        type: String,
        default: "",
      },
    },
    emits: ["update:modelValue"],
    setup(props, { emit, attrs }) {
      const filterOptions = [
        { label: "按姓名", value: "userName", placeholder: "请输入姓名" },
        { label: "按工号", value: "userNo", placeholder: "请输入工号" },
        {
          label: "按部门",
          value: "deptId",
          linkComponentOptions: {
            componentType: "DepartmentPicker",
          },
        },
      ];
      const tableItems = [
        {
          prop: "userName",
          label: "姓名",
        },
        {
          prop: "userNo",
          label: "工号",
        },
        {
          prop: "deptName",
          label: "部门",
        },
      ];
      const initOption = ref([]);
      const editor = getEditor();
      const { api } = editor.get("business");

      const val = computed({
        get() {
          return props.modelValue;
        },
        set(v) {
          emit("update:modelValue", v);
        },
      });

      // watch once
      const stop = watch(
        () => val.value,
        async (val) => {
          if (val?.length) {
            const userNoList = Array.isArray(val) ? val : val.split(",").filter(Boolean);
            const { data } = await api.getStaffByName(userNoList);
            initOption.value = data;
            nextTick(stop);
          }
        },
        { immediate: true },
      );

      const requestData = (p) => {
        return api.getStaff(p);
      };

      return () => {
        return (
          <KuiUSelect
            {...attrs}
            v-model={val.value}
            labelKey="userName"
            valueKey="userNo"
            tableItems={tableItems}
            filterOptions={filterOptions}
            options={initOption.value}
            ajax={requestData}
          />
        );
      };
    },
  });
};
