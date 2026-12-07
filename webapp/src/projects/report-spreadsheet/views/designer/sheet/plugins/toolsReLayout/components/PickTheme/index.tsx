import { defineComponent } from "vue";
import { presetThemes } from "/@/projects/report-spreadsheet/views/designer/sheet/theme";
import ThemeCard from "./theme-card";
import { ICommandService, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import DialogFooter from "@/projects/report-spreadsheet/views/designer/components/dialogFooter";
import "./index.scss";
import { IDialogService } from "@univerjs/ui";
import { UNIVER_SHEET_THEME_SETTING_DIALOG_ID } from "../../commands/themesetting";
import { ThemePickOperation } from "../../commands/themesetting";

export default defineComponent({
  name: "PickTheme",
  props: ["accessor"],
  setup(props) {
    const state = reactive({
      theme: "KOCA表格",
    });
    onMounted(() => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const custom = target.workbook.getCustomMetadata();
      if (custom?.theme) {
        state.theme = custom.theme;
      }
    });

    const handleSelect = (name) => {
      state.theme = name;
    };
    const handleOk = () => {
      const { accessor } = props;
      const commandService = accessor.get(ICommandService);
      commandService.executeCommand(ThemePickOperation.id, { value: state.theme });

      handleCancel();
    };
    const handleCancel = () => {
      props.accessor.get(IDialogService).close(UNIVER_SHEET_THEME_SETTING_DIALOG_ID);
    };
    return () => {
      return (
        <div class="theme-picker">
          <div class="theme-list">
            {presetThemes.map((theme) => {
              return <ThemeCard item={theme} selectName={state.theme} onSelect={handleSelect} />;
            })}
          </div>
          <DialogFooter okCallback={handleOk} cancelCallback={handleCancel} />
        </div>
      );
    };
  },
});
