import { defineComponent } from "vue";
import { ElMessage } from "element-plus";
import TableRender from "/@/projects/report-bi/components/table-render";
import { useI18n } from "vue-i18n";
import "./app.scss";

export default defineComponent({
  name: "Renderer",
  setup() {
    const { t } = useI18n();
    const params = new URLSearchParams(location.href.split("?")[1]);
    const { id, type = "pivot", ...rest } = Object.fromEntries(params.entries());
    if (!id) {
      ElMessage.error(t("reportBi.views.renderer.idRequired"));
      return;
    }

    return () => {
      return (
        <div style="height: 100%;">
          <TableRender id={id} type={type as "adhoc" | "pivot"} initFormState={rest} />
        </div>
      );
    };
  },
});
