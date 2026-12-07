import { defineComponent, computed, watch, ref } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "DisplayNameDialog",
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
    field: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue", "submit"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const model = ref<any>({
      displayName: "",
    });

    const visible = computed({
      get() {
        return props.modelValue;
      },
      set(value) {
        emit("update:modelValue", value);
      },
    });

    watch(
      () => props.field,
      () => {
        model.value = { displayName: props.field?.displayName || props.field?.fieldName };
      },
    );

    const handleSubmit = () => {
      emit("submit", model.value.displayName);
      visible.value = false;
    };

    return () => {
      return (
        <kui-dialog
          v-model={visible.value}
          title={t("reportDashboard.settingsPane.displayNameDialog.title")}
          ok-callback={handleSubmit}
          destroy-on-close={true}
        >
          <kui-form inline={false} label-width={160}>
            <kui-form-item
              label={t("reportDashboard.settingsPane.displayNameDialog.name")}
              prop="name"
            >
              <kui-input v-model={model.value.displayName} />
            </kui-form-item>
          </kui-form>
        </kui-dialog>
      );
    };
  },
});
