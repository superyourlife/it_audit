import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent } from "vue";

export default defineComponent({
  name: "Dbf",
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const val = computed({
      get() {
        return props.modelValue;
      },
      set(value) {
        emit("update:modelValue", value);
      },
    });
    return () => {
      return (
        <div>
          <kui-checkbox
            v-model={val.value}
            label={t("menu.export.dbf.enabled")}
            size="small"
          ></kui-checkbox>
        </div>
      );
    };
  },
});
