import type { ICommand, IAccessor, Workbook } from "@univerjs/core";
import {
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
  sequenceExecute,
} from "@univerjs/core";
import { getSheetCommandTarget, SetWorksheetNameMutation } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";

export const UNIVER_SHEET_RENAME_DIALOG_ID = "UNIVER_SHEET_RENAME_DIALOG_ID";
export const RenameOperation: ICommand = {
  id: "report-menu.operation.rename",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const dialogService = accessor.get(IDialogService);

    dialogService.open({
      id: UNIVER_SHEET_RENAME_DIALOG_ID,
      title: { title: "menu.rename" },
      children: { label: { name: "Rename", props: { accessor } } },
      width: 600,
      destroyOnClose: true,
      onClose: () => dialogService.close(UNIVER_SHEET_RENAME_DIALOG_ID),
    });

    return true;
  },
};

export const SetRenameOperation: ICommand = {
  id: "report-menu.operation.set-rename",
  type: CommandType.OPERATION,
  handler: (accessor: IAccessor, params: any) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const undoRedoService = accessor.get(IUndoRedoService);
    const commandService = accessor.get(ICommandService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const custom = target.worksheet.getCustomMetadata();
    const undoMutations: any = [
      {
        id: SetRenameMutation.id,
        params: {
          unitId: target.unitId,
          subUnitId: target.subUnitId,
          custom: custom?.name,
        },
      },
      {
        id: SetWorksheetNameMutation.id,
        params: {
          unitId: target.unitId,
          subUnitId: target.subUnitId,
          name: custom?.name?.value || "Sheet1",
        },
      },
    ];
    const redoMutations: any = [
      {
        id: SetRenameMutation.id,
        params: {
          unitId: target.unitId,
          subUnitId: target.subUnitId,
          custom: params,
        },
      },
      {
        id: SetWorksheetNameMutation.id,
        params: {
          unitId: target.unitId,
          subUnitId: target.subUnitId,
          name: params.value,
        },
      },
    ];

    const result = sequenceExecute([...redoMutations], commandService);
    if (!result) {
      return false;
    }

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations,
      redoMutations,
    });
    return true;
  },
};

export const SetRenameMutation: ICommand = {
  id: "report-menu.mutation.set-rename",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor, params: any) => {
    const { custom, unitId, subUnitId } = params;

    const univerInstanceService = accessor.get(IUniverInstanceService);
    const workbook = univerInstanceService.getUnit<Workbook>(unitId);
    if (!workbook) {
      return false;
    }
    const worksheet = workbook.getSheetBySheetId(subUnitId);
    if (!worksheet) {
      return false;
    }
    const oldMeta = worksheet.getCustomMetadata();
    worksheet.setCustomMetadata({
      ...oldMeta,
      name: custom,
    });

    return true;
  },
};
