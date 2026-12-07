import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent } from "vue";
import ImageSelector from "../../sheet/plugins/toolsReLayout/components/ImageSelector";

export default defineComponent({
  name: "InsertImage",
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
    accessor: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const vis = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    return () => {
      return (
        <kui-dialog title={t("menu.dialog.insertImage")} v-model={vis.value} showFooter={false}>
          <ImageSelector
            accessor={props.accessor}
            onClose={() => {
              vis.value = false;
            }}
          />
        </kui-dialog>
      );
    };
  },
});
