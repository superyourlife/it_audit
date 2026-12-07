import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";

export const UNIVER_SHEET_SHORT_CUT_DIALOG_ID = "UNIVER_SHEET_SHORT_CUT_DIALOG_ID";
export const ShortCutOperation: ICommand = {
  id: "report-menu.operation.short-cut",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const dialogService = accessor.get(IDialogService);

    dialogService.open({
      id: UNIVER_SHEET_SHORT_CUT_DIALOG_ID,
      title: { title: "shortcut-panel.title" },
      children: { label: "ShortcutPanel" },
      width: 800,
      destroyOnClose: true,
      style: {
        height: "80%",
        overflow: "auto",
      },
      onClose: () => dialogService.close(UNIVER_SHEET_SHORT_CUT_DIALOG_ID),
    });

    return true;
  },
};
