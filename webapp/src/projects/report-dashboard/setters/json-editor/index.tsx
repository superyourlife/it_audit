import { defineComponent, computed, ref, watch } from "vue";
import { KuiJsonEditor } from "@szkingdom.koca.pro/json-editor";
import { emitRefreshChart } from "@/projects/report-dashboard/utils/useEvents";
import "@szkingdom.koca.pro/json-editor/dist/es/style.css";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "JsonEditor",
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
    btnText: {
      type: String,
      default: "",
    },
    nodeId: {
      type: String,
      default: "",
    },
    defaultValue: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const { t } = useI18n();
    const visible = ref(false);
    const json = ref("");

    const val = computed<any>(() => props.modelValue);

    const openDialog = () => {
      visible.value = true;
      if (!val.value.data?.length) {
        json.value = JSON.stringify(props.defaultValue, null, 2);
      } else {
        json.value = val.value.data;
      }
    };

    const handleConfirm = () => {
      val.value.data = json.value;
      emitRefreshChart(props.nodeId);
      visible.value = false;
    };

    watch(
      () => val.value.enable,
      () => {
        if (!visible.value) {
          emitRefreshChart(props.nodeId);
        }
      },
    );

    return () => {
      return (
        <>
          <kui-checkbox
            modelValue={!!val.value.enable}
            onUpdate:modelValue={(v) => (val.value.enable = !!v)}
            size="small"
          >
            {t("reportDashboard.settingsPane.common.enable")}
          </kui-checkbox>
          {val.value.enable && (
            <>
              <kui-button type="default" width="100%" size="small" onClick={openDialog}>
                {props.btnText}
              </kui-button>
              <kui-dialog title={props.btnText} v-model={visible.value} ok-callback={handleConfirm}>
                <KuiJsonEditor v-model={json.value} height={400} />
              </kui-dialog>
            </>
          )}
        </>
      );
    };
  },
});
