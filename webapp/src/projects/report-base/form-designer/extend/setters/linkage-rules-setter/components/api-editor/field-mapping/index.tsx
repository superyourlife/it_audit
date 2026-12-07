import { defineComponent, PropType } from "vue";
import { useVModel } from "@vueuse/core";
import FieldSelect from "../../field-select";

type FieldMapping = {
  formField: string;
  apiField: string;
}[];

export default defineComponent({
  name: "FieldMapping",
  components: {
    FieldSelect,
  },
  props: {
    modelValue: {
      type: Array as PropType<FieldMapping>,
      default: () => [],
    },
  },
  setup(props, { emit }) {
    const modelValue = useVModel(props, "modelValue", emit);

    function handleAddMapping() {
      modelValue.value.push({
        formField: "",
        apiField: "",
      });
      emit("update:modelValue", modelValue.value);
    }

    function handleDeleteMapping(item, index) {
      modelValue.value.splice(index, 1);
      emit("update:modelValue", modelValue.value);
    }

    return () => (
      <div class="field-mapping">
        {modelValue.value.map((item, index) => (
          <div>
            <FieldSelect v-model={item.formField} />
            <kui-input v-model={item.apiField} placeholder="映射相应数据的字段"></kui-input>
            <kui-button
              icon="kui-icon-minus-circle"
              onClick={() => handleDeleteMapping(item, index)}
            ></kui-button>
          </div>
        ))}
        <kui-button type="text" icon="kui-icon-plus" onClick={handleAddMapping}>
          新增字段
        </kui-button>
      </div>
    );
  },
});
