import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";

export const UNIVER_SHEET_EXPORT_SETTING_DIALOG_ID = "UNIVER_SHEET_EXPORT_SETTING_DIALOG_ID";
export const ExportSettingOperation: ICommand = {
  id: "report-menu.operation.export-setting",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const dialogService = accessor.get(IDialogService);

    dialogService.open({
      id: UNIVER_SHEET_EXPORT_SETTING_DIALOG_ID,
      title: { title: "menu.exportSetting" },
      children: { label: { name: "ExportSetting", props: { accessor } } },
      width: 600,
      destroyOnClose: true,
      onClose: () => dialogService.close(UNIVER_SHEET_EXPORT_SETTING_DIALOG_ID),
    });

    return true;
  },
};

export const ExportSettingMutation: ICommand = {
  id: "report-menu.mutation.export-setting",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor) => {
    return true;
  },
};
