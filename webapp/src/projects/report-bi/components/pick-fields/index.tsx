import { defineComponent, computed, inject, ref } from "vue";
import { useI18n } from "vue-i18n";

export default defineComponent({
  name: "PickFields",
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
    state: {
      type: Object as any,
      default: () => ({}),
    },
  },
  emits: ["pick", "update:modelValue"],
  setup(props, { emit }) {
    const t: any = inject("t") || useI18n().t;
    const val = ref("");
    const options = inject<Ref<any>>("fieldOptionsList", ref<any[]>([]))!;

    const visible = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    const fieldList = computed(() => {
      return options.value
        .filter((i) => i.type === "LITERAL" && i.fieldCategory === "DIMENSION")
        .map((i) => ({
          label: i.label,
          value: i.value,
        }));
    });

    const handleSubmit = () => {
      const t = options.value.find((i) => i.value === val.value);
      emit("pick", t.raw);
      visible.value = false;
    };

    return () => {
      return (
        <kui-dialog
          v-model={visible.value}
          title={t("reportBi.pickFields.selectFields")}
          ok-callback={handleSubmit}
        >
          <kui-form>
            <kui-form-item label={t("reportBi.pickFields.selectFields")}>
              <kui-select options={fieldList.value} v-model={val.value} />
            </kui-form-item>
          </kui-form>
        </kui-dialog>
      );
    };
  },
});
