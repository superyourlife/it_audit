import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent, toRaw, reactive } from "vue";
import { IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";
import DialogFooter from "/@/projects/report-spreadsheet/views/designer/components/dialogFooter";
import { UNIVER_SHEET_TOOLBAR_SETTING_DIALOG_ID } from "../../commands/toolbarsetting";
import "./index.scss";
import Toolbar from "/@/projects/report-spreadsheet/components/toolbar";
import { cloneDeep } from "lodash-es";

export default defineComponent({
  name: "ToolbarSetting",
  props: ["accessor"],
  setup(props) {
    const { t } = useI18n();
    const state = reactive<any>({
      model: {
        position: "t",
        items: [],
      },
      type: "",
    });
    onMounted(() => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const custom = target.workbook.getCustomMetadata();
      state.type = custom?.type;
      if (custom?.toolbar) {
        state.model = cloneDeep(custom.toolbar);
      }
    });
    const handleOk = () => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const custom = target.workbook.getCustomMetadata();
      target.workbook.setCustomMetadata({
        ...custom,
        toolbar: {
          ...toRaw(state.model),
        },
      });
      handleCancel();
    };
    const handleCancel = () => {
      props.accessor.get(IDialogService).close(UNIVER_SHEET_TOOLBAR_SETTING_DIALOG_ID);
    };
    return () => {
      return (
        <div class="toolbar-setting">
          <div>
            <kui-form-item label={t("menu.toolbar.position")} itemWidth="100%">
              <kui-radio-group v-model={state.model.position}>
                <kui-radio label="t">{t("menu.toolbar.top")}</kui-radio>
                <kui-radio label="b">{t("menu.toolbar.bottom")}</kui-radio>
              </kui-radio-group>
            </kui-form-item>

            <Toolbar items={state.model.items} reportType={state.type} />
          </div>
          <DialogFooter okCallback={handleOk} cancelCallback={handleCancel} />
        </div>
      );
    };
  },
});
