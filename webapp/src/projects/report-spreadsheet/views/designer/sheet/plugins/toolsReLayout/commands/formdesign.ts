import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";

export const UNIVER_SHEET_FORM_DESIGN_DIALOG_ID = "UNIVER_SHEET_FORM_DESIGN_DIALOG_ID";
export const FormDesignOperation: ICommand = {
  id: "report-menu.operation.form-design",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const dialogService = accessor.get(IDialogService);

    dialogService.open({
      id: UNIVER_SHEET_FORM_DESIGN_DIALOG_ID,
      title: { title: "menu.paramSetting" },
      children: { label: { name: "FormDesigner", props: { accessor } } },
      width: "100%",
      className: "form-designer-dialog",
      destroyOnClose: true,
      onClose: () => dialogService.close(UNIVER_SHEET_FORM_DESIGN_DIALOG_ID),
    });

    return true;
  },
};
