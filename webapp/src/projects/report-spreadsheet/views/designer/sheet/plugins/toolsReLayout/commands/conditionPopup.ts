import type { ICommand, IAccessor } from "@univerjs/core";
import { CommandType, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";

export const UNIVER_SHEET_CONDITION_POPUP_DIALOG_ID = "UNIVER_SHEET_CONDITION_POPUP_DIALOG_ID";
export const ConditionPopupOperation: ICommand = {
  id: "report-menu.operation.condition-popup",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const dialogService = accessor.get(IDialogService);

    dialogService.open({
      id: UNIVER_SHEET_CONDITION_POPUP_DIALOG_ID,
      title: { title: "menu.conditionPopup" },
      children: { label: { name: "ConditionPopup", props: { accessor } } },
      width: 1200,
      destroyOnClose: true,
      onClose: () => dialogService.close(UNIVER_SHEET_CONDITION_POPUP_DIALOG_ID),
      style: {
        zIndex: 1000,
      },
    });

    return true;
  },
};

export const ConditionPopupMutation: ICommand = {
  id: "report-menu.mutation.condition-popup",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor, params: any) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const custom = target.workbook.getCustomMetadata();
    target.workbook.setCustomMetadata({
      ...custom,
      ...params,
    });
    return true;
  },
};
