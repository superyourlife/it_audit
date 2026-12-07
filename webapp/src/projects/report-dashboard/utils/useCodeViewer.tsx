import { ref, provide } from "vue";
import CodeViewer from "@/projects/report-dashboard/components/code-viewer";
import { useI18n } from "@szkingdom.koca/template/hooks";

export const useCodeViewer = () => {
  const { t } = useI18n();
  const showCode = ref(false);
  const codeContent = ref("");

  const handleOpenCodeDialog = (code) => {
    codeContent.value = code;
    showCode.value = true;
  };

  const renderCodeViewer = () => {
    return (
      <kui-drawer
        title={t("reportDashboard.designerLayout.code")}
        direction="rtl"
        size="50%"
        show-footer={false}
        destroy-on-close={true}
        v-model={showCode.value}
      >
        <CodeViewer code={codeContent.value} height="100%" />
      </kui-drawer>
    );
  };

  provide("handleOpenCodeDialog", handleOpenCodeDialog);

  return {
    handleOpenCodeDialog,
    renderCodeViewer,
  };
};
