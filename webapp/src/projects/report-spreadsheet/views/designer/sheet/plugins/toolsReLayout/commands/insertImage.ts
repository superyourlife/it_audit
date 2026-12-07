import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget, SheetsSelectionsService } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";

export const INSERT_IMAGE_DIALOG_ID = "UNIVER_SHEET_INSERT_IMAGE_DIALOG_ID";
export const InsertImageCommand: ICommand = {
  id: "report-menu.operation.insert-image",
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
      id: INSERT_IMAGE_DIALOG_ID,
      title: { title: "dialog.insertImage" },
      children: { label: { name: "ImageSelector", props: { accessor } } },
      width: 600,
      destroyOnClose: true,
      onClose: () => dialogService.close(INSERT_IMAGE_DIALOG_ID),
    });

    return true;
  },
};
