import { defineComponent, ref, computed } from "vue";
import { Refresh } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { mitt } from "/@/projects/report-bi/utils/events";
import FormDesigner from "/@/projects/report-bi/components/form-designer";
import "./index.scss";

export default defineComponent({
  name: "FormDesign",
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const visible = ref(false);
    const val = computed({
      get() {
        return props.modelValue;
      },
      set(v) {
        if (!v) {
          mitt.emit("reRenderForm");
        }
        emit("update:modelValue", v);
      },
    });

    return () => {
      return (
        <>
          <div style="display: flex; align-items: center;">
            <kui-button
              size="small"
              style="flex: 1"
              onClick={() => (visible.value = !visible.value)}
            >
              {t("reportBi.settingsPane.formDesign.formDesign")}
            </kui-button>
            <kui-tooltip content={t("reportBi.settingsPane.formDesign.resetForm")} placement="top">
              <kui-button
                size="small"
                icon={Refresh}
                type="default"
                onClick={() => emit("update:modelValue", "")}
              />
            </kui-tooltip>
            <kui-dialog
              fullscreen
              v-model={visible.value}
              show-footer={false}
              title={t("reportBi.settingsPane.formDesign.formDesign")}
              class="bi-form-designer"
              append-to-body={true}
              destroy-on-close={true}
            >
              <FormDesigner v-model={val.value} />
            </kui-dialog>
          </div>
        </>
      );
    };
  },
});
