import { defineComponent, provide } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import Manage from "/@/projects/report-bi/views/pivot-table/manage/index";

export default defineComponent({
  name: "manage",
  setup() {
    const { t } = useI18n();
    provide("biType", "AD_HOC");
    return () => {
      return <Manage title={t("reportBi.views.adHoc.title")} />;
    };
  },
});
