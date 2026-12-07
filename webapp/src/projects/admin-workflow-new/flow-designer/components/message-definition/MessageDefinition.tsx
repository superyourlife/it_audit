import { defineComponent, ref, shallowRef, watch } from "vue";
import cloneDeep from "lodash-es/cloneDeep";
export default defineComponent({
  name: "MessageDefinition",
  inheritAttrs: false,
  emits: ["update:modelValue"],
  props: {
    modelValue: {
      type: Array,
      default: () => [],
    },
  },
  setup(props, { emit }) {
    const dialogVisible = shallowRef(false);
    const data = ref([] as Array<Record<string, any>>);
    const items = [
      {
        prop: "id",
        label: "ID",
        props: {
          inputWidth: 230,
        },
      },
      {
        prop: "name",
        label: "Name",
        props: {
          inputWidth: 230,
        },
      },
    ];

    function initFromProps() {
      const source = Array.isArray(props.modelValue) ? props.modelValue : [];
      data.value = cloneDeep(source);
    }

    watch(
      () => dialogVisible.value,
      (visible) => {
        if (visible) initFromProps();
        else data.value = [];
      },
      { flush: "sync" },
    );

    function handleClick() {
      dialogVisible.value = true;
    }
    function handleSave() {
      emit("update:modelValue", cloneDeep(data.value));
      dialogVisible.value = false;
    }
    return () => (
      <>
        <kui-input
          model-value={props.modelValue?.length ? `消息定义:${props.modelValue?.length}` : ""}
          onClick={handleClick}
          readonly={true}
        ></kui-input>
        <kui-dialog
          v-model={dialogVisible.value}
          show-close={false}
          title="消息定义"
          width="748"
          ok-callback={handleSave}
        >
          <kui-editlist v-model={data.value} items={items}></kui-editlist>
        </kui-dialog>
      </>
    );
  },
});
