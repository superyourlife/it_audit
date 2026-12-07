import { defineComponent } from "vue";
import { useExpression } from "../expression/expression";

export default defineComponent({
  name: "ExpressionInput",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
    showDataSubject: {
      type: Boolean,
      default: false,
    },
    scope: {
      type: Number,
      default: 3,
    },
  },
  emits: ["update:modelValue", "change"],
  setup(props, { emit }) {
    const expression = useExpression()!;
    const value = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
        emit("change", val);
      },
    });

    const handleEdit = async () => {
      value.value = await expression.show(value.value, {
        showDataSubject: props.showDataSubject,
        contextScope: props.scope,
      });
    };

    return () => {
      return (
        <kui-input
          v-model={value.value}
          size="small"
          width="100%"
          v-slots={{
            append() {
              return <kui-button size="small" icon="kui-icon-edit" onClick={handleEdit} />;
            },
          }}
        ></kui-input>
      );
    };
  },
});
