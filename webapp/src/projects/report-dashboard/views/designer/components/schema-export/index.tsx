import { defineComponent, reactive, inject } from "vue";
import { KuiJsonEditor } from "@szkingdom.koca.pro/json-editor";
import "@szkingdom.koca.pro/json-editor/dist/es/style.css";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  setup(_props) {
    const { t } = useI18n();
    const getDashboardSchema = inject<Function>("getDashboardSchema")!;
    const state = reactive({
      visible: false,
      schema: "",
    });

    const openDialog = async () => {
      state.visible = true;
      state.schema = JSON.stringify(getDashboardSchema());
    };

    return () => {
      return (
        <>
          <el-button size="small" text onClick={openDialog}>
            {t("reportDashboard.designerLayout.export")}
          </el-button>
          <kui-u-dialog
            show-footer={false}
            v-model={state.visible}
            title={t("reportDashboard.designerLayout.export")}
            width="80%"
            append-to-body
          >
            {state.visible && <KuiJsonEditor v-model={state.schema} height="400px" type="json" />}
          </kui-u-dialog>
        </>
      );
    };
  },
});
