import { ref } from "vue";
import { Search, DocumentDefault, Return, Forward } from "@szkingdom.koca/icons-vue";
import { map } from "rxjs";
import { IUndoRedoService } from "@univerjs/core";
import { EditableComponent } from "/@/projects/report-spreadsheet/components";
import { useUniverAPI } from "/@/projects/report-spreadsheet/hooks/use-univer";
import { changeReportName, saveReportMeta } from "../apis";
import { ElMessage } from "element-plus";
import Preview from "../../components/preview";
import { useChange } from "/@/projects/report-spreadsheet/hooks/useChange";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { normalizeColumnData } from "../utils/workbook";

export default defineComponent({
  name: "TitlePart",
  setup() {
    const univerAPI = useUniverAPI();
    const reportName = inject<string>("reportName");
    const title = ref(reportName);
    const { t } = useI18n();

    const undoDisabled = ref(false);
    const redoDisabled = ref(false);
    const previewVis = ref(false);
    const reportId = inject<string>("reportId");
    const { setChange } = useChange();

    watch(
      () => univerAPI?.value,
      (nv) => {
        if (nv) {
          const injector = univerAPI.value.getActiveWorkbook().getActiveSheet().getInject();
          const undoRedoService = injector.get(IUndoRedoService);
          const undoDisabled$ = undoRedoService.undoRedoStatus$.pipe(map((v) => v.undos <= 0));
          const redoDisabled$ = undoRedoService.undoRedoStatus$.pipe(map((v) => v.redos <= 0));

          undoDisabled$.subscribe((v) => {
            undoDisabled.value = v;
          });
          redoDisabled$.subscribe((v) => {
            redoDisabled.value = v;
          });
        }
      },
    );

    const toolsHandlers = {
      preview: () => {
        // TODO: 预览
        previewVis.value = true;
      },
      save: async () => {
        // TODO: 保存
        const meta = univerAPI.value.getActiveWorkbook().getSnapshot();
        normalizeColumnData(meta);
        const data = {
          id: reportId,
          meta,
        };
        await saveReportMeta(data);
        setChange(meta);
        ElMessage.success(t("menu.menu.saveSuccess"));
      },
      redo: () => {
        univerAPI.value.redo();
      },
      undo: () => {
        univerAPI.value.undo();
      },
    };


    const handleSheetNameChange = async (val) => {
      if (!val) {
        ElMessage.error(t("menu.menu.reportNameTips"));
        title.value = reportName;
        return;
      }
      title.value = val;

      await changeReportName({
        id: reportId,
        sheetName: val,
      });
      ElMessage.success(t("menu.menu.updateReportName"));
    };

    return () => (
      <div class="title-part">
        <EditableComponent value={title.value} maxlength={32} onChange={handleSheetNameChange}>
          <div class="label">{title.value}</div>
        </EditableComponent>

        <div class="tools">
          <kui-tooltip effect="dark" content={t("menu.menu.preview")} placement="bottom">
            <kui-icon size={12} onClick={toolsHandlers.preview}>
              <Search />
            </kui-icon>
          </kui-tooltip>

          <kui-tooltip effect="dark" content={t("menu.menu.save")} placement="bottom">
            <kui-icon size={12} onClick={toolsHandlers.save}>
              <DocumentDefault />
            </kui-icon>
          </kui-tooltip>

          <kui-tooltip effect="dark" content={t("menu.menu.undo")} placement="bottom">
            <kui-icon
              size={12}
              class={undoDisabled.value ? "disabled-btn" : ""}
              onClick={toolsHandlers.undo}
            >
              <Return />
            </kui-icon>
          </kui-tooltip>

          <kui-tooltip effect="dark" content={t("menu.menu.redo")} placement="bottom">
            <kui-icon
              size={12}
              class={redoDisabled.value ? "disabled-btn" : ""}
              onClick={toolsHandlers.redo}
            >
              <Forward />
            </kui-icon>
          </kui-tooltip>
        </div>

        {/* <div class="get-metadata">
          <kui-button size="small" onClick={showMetadataDialog}>
            查看元数据
          </kui-button>
          <kui-dialog
            v-model={metadataVisible.value}
            title="元数据"
            width="80%"
            append-to-body
            class="lc-dialog"
          >
            <KuiJsonEditor ref="editor" v-model={metadata.value} height="400px" type="json" />
          </kui-dialog>
        </div> */}
        <Preview v-model={previewVis.value} reportId={reportId} appendToBody fullScreen />
      </div>
    );
  },
});
