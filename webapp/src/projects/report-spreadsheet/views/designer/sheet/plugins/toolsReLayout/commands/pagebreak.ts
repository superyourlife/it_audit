import type { ICommand, IAccessor, Workbook } from "@univerjs/core";
import {
  BooleanNumber,
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
} from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";

export const PageBreakOperation: ICommand = {
  id: "report-menu.operation.page-break",
  type: CommandType.COMMAND,
  handler: async (accessor: IAccessor) => {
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
        break: custom?.page?.break ? BooleanNumber.TRUE : BooleanNumber.FALSE,
      },
    };

    const redoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      custom: {
        break: custom?.page?.break ? BooleanNumber.FALSE : BooleanNumber.TRUE,
      },
    };
    const result = commandService.syncExecuteCommand(PageBreakMutation.id, redoParam);
    if (!result) {
      return false;
    }

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations: [{ id: PageBreakMutation.id, params: undoParam }],
      redoMutations: [{ id: PageBreakMutation.id, params: redoParam }],
    });

    return true;
  },
};

export const PageBreakMutation: ICommand = {
  id: "report-menu.mutation.page-break",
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
