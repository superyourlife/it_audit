import type { ICommand, IAccessor, Workbook } from "@univerjs/core";
import {
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
} from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";

export const PageScaleOperation: ICommand = {
  id: "report-menu.operation.page-scale",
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
        scale: custom?.page?.scale,
      },
    };

    const redoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      custom: {
        scale: params?.value,
      },
    };
    const result = commandService.syncExecuteCommand(PageScaleMutation.id, redoParam);
    if (!result) {
      return false;
    }

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations: [{ id: PageScaleMutation.id, params: undoParam }],
      redoMutations: [{ id: PageScaleMutation.id, params: redoParam }],
    });

    return true;
  },
};

export const PageScaleMutation: ICommand = {
  id: "report-menu.mutation.page-scale",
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
