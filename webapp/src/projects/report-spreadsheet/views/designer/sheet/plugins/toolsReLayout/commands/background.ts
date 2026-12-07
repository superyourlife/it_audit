import type { ICommand, IAccessor, Workbook } from "@univerjs/core";
import {
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
} from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";

export const UNIVER_SHEET_BACKGROUND_DIALOG_ID = "UNIVER_SHEET_BACKGROUND_DIALOG_ID";
export const BackgroundOperation: ICommand = {
  id: "report-menu.operation.background",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const dialogService = accessor.get(IDialogService);

    dialogService.open({
      id: UNIVER_SHEET_BACKGROUND_DIALOG_ID,
      title: { title: "menu.background" },
      children: { label: { name: "Background", props: { accessor } } },
      width: 600,
      destroyOnClose: true,
      onClose: () => dialogService.close(UNIVER_SHEET_BACKGROUND_DIALOG_ID),
    });

    return true;
  },
};

export const SetBackgroundOperation: ICommand = {
  id: "report-menu.operation.set-background",
  type: CommandType.OPERATION,
  handler: (accessor: IAccessor, params: any) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const undoRedoService = accessor.get(IUndoRedoService);
    const commandService = accessor.get(ICommandService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const custom = target.worksheet.getCustomMetadata();
    const undoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      custom: custom?.background,
    };

    const redoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      custom: params,
    };
    const result = commandService.syncExecuteCommand(SetBackgroundMutation.id, redoParam);
    if (!result) {
      return false;
    }

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations: [{ id: SetBackgroundMutation.id, params: undoParam }],
      redoMutations: [{ id: SetBackgroundMutation.id, params: redoParam }],
    });

    return true;
  },
};

export const SetBackgroundMutation: ICommand = {
  id: "report-menu.mutation.set-background",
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
      background: custom,
    });

    return true;
  },
};
