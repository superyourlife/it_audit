import type { ICommand, IAccessor, Workbook } from "@univerjs/core";
import {
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
} from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";

export const PageOrientationOperation: ICommand = {
  id: "report-menu.operation.page-orentation",
  type: CommandType.COMMAND,
  handler: async (accessor: IAccessor, params) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const undoRedoService = accessor.get(IUndoRedoService);
    const commandService = accessor.get(ICommandService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const custom = target.worksheet.getCustomMetadata();
    const undoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      custom: {
        orientation: custom?.page?.orientation,
      },
    };

    const redoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      custom: {
        orientation: params?.value,
      },
    };
    const result = commandService.syncExecuteCommand(PageOrientationMutation.id, redoParam);
    if (!result) {
      return false;
    }

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations: [{ id: PageOrientationMutation.id, params: undoParam }],
      redoMutations: [{ id: PageOrientationMutation.id, params: redoParam }],
    });

    return true;
  },
};

export const PageOrientationMutation: ICommand = {
  id: "report-menu.mutation.page-orentation",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor, params) => {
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
      page: {
        ...oldMeta?.page,
        ...custom,
      },
    });

    return true;
  },
};
