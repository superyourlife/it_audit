import { getEditor } from "@szkingdom.koca/lowcode-engine";

export default (Vue, components) => {
  const { defineComponent, computed } = Vue;
  const { KuiCascader } = components;

  return defineComponent({
    name: "KuiWfAreaPicker",
    props: {
      modelValue: {
        type: String,
        default: "",
      },
      initCode: {
        type: String,
        default: "",
      },
      areaLevel: {
        type: Number,
        default: 3,
      },
      multiple: {
        type: Boolean,
      },
      checkStrictly: {
        type: Boolean,
      },
      emitPath: {
        type: Boolean,
      },
    },
    emits: ["update:modelValue"],
    setup(props, { emit, attrs }) {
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

      const cascaderProps = computed(() => {
        return {
          lazyLoad: handleLazyLoad,
          lazy: true,
          multiple: props.multiple,
          checkStrictly: props.checkStrictly,
          emitPath: props.emitPath,
        };
      });

      const handleLazyLoad = async (node, resolve) => {
        const { data } = await api.getArea(node?.value || props.initCode || "");
        resolve(
          (data || []).map((i) => ({
            label: i.name,
            value: i.code,
            leaf: node.level === props.areaLevel - 1,
          })),
        );
      };

      return () => {
        return (
          <KuiCascader v-model={val.value} props={cascaderProps.value} {...attrs} emitPath={true} />
        );
      };
    },
  });
};
