import { defineComponent } from "vue";
import "./index.scss";
import { Obj2Base64 } from "/@/projects/report-base/http/utils";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "Preview",
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
    reportId: {
      type: String,
      default: "",
    },
    fullContent: {
      type: Boolean,
      default: false,
    },
    fullScreen: {
      type: Boolean,
      default: false,
    },
    appendToBody: {
      type: Boolean,
      default: false,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const visible = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    return () => {
      const { fullContent, fullScreen, appendToBody } = props;
      return (
        <kui-dialog
          v-model={visible.value}
          title={t("manager.preview")}
          fullcontent={fullContent}
          fullscreen={fullScreen}
          append-to-body={appendToBody}
          show-footer={false}
          class="preview-dialog"
        >
          {visible.value && (
            <iframe
              src={`/renderer.html?data=${Obj2Base64({ reportId: props.reportId })}`}
              frameborder="0"
              width="100%"
              height="100%"
            ></iframe>
          )}
        </kui-dialog>
      );
    };
  },
});
