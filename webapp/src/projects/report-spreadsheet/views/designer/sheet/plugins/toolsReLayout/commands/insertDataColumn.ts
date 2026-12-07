import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget, SheetsSelectionsService } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";

export const INSERT_DATA_COLUMN_DIALOG_ID = "UNIVER_SHEET_INSERT_DATA_COLUMN_DIALOG_ID";
export const InsertDataColumnCommand: ICommand = {
  id: "report-menu.operation.insert-data-column",
  type: CommandType.MUTATION,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const selectionManagerService = accessor.get(SheetsSelectionsService);
    let range;
    if (!range) {
      range = selectionManagerService.getCurrentLastSelection()?.range;
    }

    const dialogService = accessor.get(IDialogService);

    dialogService.open({
      id: INSERT_DATA_COLUMN_DIALOG_ID,
      title: { title: "dialog.insertDataColumn" },
      children: { label: { name: "DataColumnSelector", props: { accessor } } },
      width: 600,
      destroyOnClose: true,
      onClose: () => dialogService.close(INSERT_DATA_COLUMN_DIALOG_ID),
    });

    return true;
  },
};
