import { defineComponent, reactive, inject } from "vue";
import { ElMessage } from "element-plus";
import { KuiJsonEditor } from "@szkingdom.koca.pro/json-editor";
import "@szkingdom.koca.pro/json-editor/dist/es/style.css";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  setup(_props) {
    const { t } = useI18n();
    const setDashboardSchema = inject<Function>("setDashboardSchema")!;
    const state = reactive({
      visible: false,
      schema: "",
    });

    const openDialog = async () => {
      state.visible = true;
      state.schema = JSON.stringify({
        layout: [],
        settings: {},
      });
    };

    const handleOK = () => {
      try {
        setDashboardSchema(JSON.parse(state.schema));
        state.visible = false;
      } catch (e) {
        ElMessage.error(e.message);
      }
    };

    return () => {
      return (
        <>
          <el-button size="small" text onClick={openDialog}>
            {t("reportDashboard.designerLayout.import")}
          </el-button>
          <kui-u-dialog
            v-model={state.visible}
            title={t("reportDashboard.designerLayout.import")}
            width="80%"
            append-to-body
            ok-callback={handleOK}
          >
            {state.visible && <KuiJsonEditor v-model={state.schema} height="400px" type="json" />}
          </kui-u-dialog>
        </>
      );
    };
  },
});
