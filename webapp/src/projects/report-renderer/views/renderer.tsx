import { defineComponent } from "vue";
import SheetCanvas from "./sheet/canvas";
import Toolbar from "./components/toolbar";
import "./renderer.scss";
import { useAppStoreWithOut } from "../store";
import { useToolbarStoreWithOut } from "../store/modules/Toolbar";
import { getUrlParam } from "../utils";
import { ElMessage } from "element-plus";
import FormRenderer from "./form-renderer";
import PDF from "../views/components/PDF.vue";
import Contextmenu from "./components/hyperlink";
import { getTeleport } from "/@/projects/report-spreadsheet/views/designer/sheet/teleport";
import Tooltip from "./components/tooltip";

export default defineComponent({
  name: "Renderer",
  setup(props) {
    const appStore = useAppStoreWithOut();
    const toolbarStore = useToolbarStoreWithOut();
    const urlParams = getUrlParam();
    if (!urlParams.reportId) {
      ElMessage.error("请传入报表唯一标识[reportId]");
      return;
    }

    appStore.initApp(urlParams);

    onUnmounted(() => {
      appStore.destroy();
    });

    const TeleportContainer = getTeleport(urlParams.reportId);
    return () => {
      const toolbar = toolbarStore.toolbar;
      return (
        <div class="report-renderer" v-loading={appStore.loading}>
          {toolbar.position == "t" && <Toolbar class="toolbar-box" style="margin-bottom: 10px;" />}
          <FormRenderer class="queryForm" />
          {appStore.workbookData ? (
            !appStore.isPdf ? (
              <SheetCanvas class="canvas-box" />
            ) : (
              <>
                {appStore.isMultiplePdf && (
                  <kui-tabs
                    v-model={appStore.activePdf}
                    type="card"
                    panes={appStore.panes}
                    onTabChange={() => appStore.getPDFUrl()}
                  ></kui-tabs>
                )}
                {appStore.pdfUrl ? (
                  <PDF class="pdf-container" src={appStore.pdfUrl} pdfPage={toolbarStore.pdfPage} />
                ) : null}
              </>
            )
          ) : (
            <div class="empty"></div>
          )}
          {toolbar.position == "b" && <Toolbar class="toolbar-box" style="margin-top: 10px;" />}
          <Contextmenu />
          <Tooltip />
          <TeleportContainer />
        </div>
      );
    };
  },
});
