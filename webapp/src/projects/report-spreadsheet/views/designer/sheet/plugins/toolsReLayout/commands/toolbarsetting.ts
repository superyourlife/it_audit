import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";

export const UNIVER_SHEET_TOOLBAR_SETTING_DIALOG_ID = "UNIVER_SHEET_TOOLBAR_SETTING_DIALOG_ID";
export const ToolbarSettingOperation: ICommand = {
  id: "report-menu.operation.toolbar-setting",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const dialogService = accessor.get(IDialogService);

    dialogService.open({
      id: UNIVER_SHEET_TOOLBAR_SETTING_DIALOG_ID,
      title: { title: "menu.toolbar" },
      children: { label: { name: "ToolbarSetting", props: { accessor } } },
      width: "60%",
      destroyOnClose: true,
      onClose: () => dialogService.close(UNIVER_SHEET_TOOLBAR_SETTING_DIALOG_ID),
    });

    return true;
  },
};
