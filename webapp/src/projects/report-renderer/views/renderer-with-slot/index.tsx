import { defineComponent } from "vue";
import SheetCanvas from "../sheet/canvas";
import Toolbar from "../components/toolbar";
import "./index.scss";
import { useAppStoreWithOut } from "../../store";
import { useToolbarStoreWithOut } from "../../store/modules/Toolbar";
import { ElMessage } from "element-plus";
import PDF from "../../views/components/PDF.vue";
import Contextmenu from "../components/hyperlink";
import { getTeleport } from "/@/projects/report-spreadsheet/views/designer/sheet/teleport";
import Tooltip from "../components/tooltip";

export default defineComponent({
  name: "RendererWithSlot",
  props: {
    params: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props, { slots, expose }) {
    const appStore = useAppStoreWithOut();
    const toolbarStore = useToolbarStoreWithOut();
    if (!props.params.reportId) {
      ElMessage.error("请传入报表唯一标识[reportId]");
      return;
    }

    watch(
      () => props.params,
      (newVal) => {
        appStore.setFormState(newVal);
        // appStore.queryReport(newVal);
      },
      {
        deep: true,
      },
    );

    const queryReport = () => {
      appStore.queryReport(props.params);
    };

    expose({ queryReport });

    appStore.initApp(props.params);

    onUnmounted(() => {
      appStore.destroy();
    });

    const TeleportContainer = getTeleport(props.params.reportId);
    return () => {
      const toolbar = toolbarStore.toolbar;
      return (
        <div class="report-renderer-with-slot" v-loading={appStore.loading}>
          {toolbar.position == "t" && <Toolbar class="toolbar-box" style="margin-bottom: 10px;" />}
          <div class="queryForm">{slots.default?.()}</div>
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
