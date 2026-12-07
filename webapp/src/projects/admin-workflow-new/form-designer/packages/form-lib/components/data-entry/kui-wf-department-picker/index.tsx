import { getEditor } from "@szkingdom.koca/lowcode-engine";

export default (Vue, components) => {
  const { defineComponent, ref, onMounted, computed } = Vue;
  const { KuiTreeSelect } = components;

  return defineComponent({
    name: "KuiWfDepartmentPicker",
    props: {
      modelValue: {
        type: String,
        default: "",
      },
    },
    emits: ["update:modelValue"],
    setup(props, { emit, attrs }) {
      const treeData = ref([]);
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

      const getDepartment = async () => {
        const { data } = await api.getDepartment();
        const transform = (data) => {
          return data.map((i) => ({
            label: i.deptName,
            value: i.deptCode,
            children: Array.isArray(i.children) ? transform(i.children) : [],
          }));
        };
        treeData.value = transform(data);
      };

      onMounted(() => {
        getDepartment();
      });

      return () => {
        return (
          <KuiTreeSelect
            v-model={val.value}
            data={treeData.value}
            {...attrs}
            render-after-expand={false}
          />
        );
      };
    },
  });
};
