import type { ICommand, IAccessor, Workbook } from "@univerjs/core";
import {
  BooleanNumber,
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
} from "@univerjs/core";
import { getSheetCommandTarget, SheetsSelectionsService } from "@univerjs/sheets";

export const DuplicateColFooterOperation: ICommand = {
  id: "report-menu.operation.duplicate-col-footer",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor, params: any) => {
    const selectionManagerService = accessor.get(SheetsSelectionsService);
    let range = params?.range;
    if (!range) {
      range = selectionManagerService.getCurrentLastSelection()?.range;
    }
    if (!range) {
      return false;
    }
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const undoRedoService = accessor.get(IUndoRedoService);
    const commandService = accessor.get(ICommandService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const undoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      range,
      repeatFooter: BooleanNumber.FALSE,
    };

    const redoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      range,
      repeatFooter: BooleanNumber.TRUE,
    };
    const result = commandService.syncExecuteCommand(DuplicateColFooterMutation.id, redoParam);
    if (!result) {
      return false;
    }

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations: [{ id: DuplicateColFooterMutation.id, params: undoParam }],
      redoMutations: [{ id: DuplicateColFooterMutation.id, params: redoParam }],
    });

    return true;
  },
};

export const DuplicateColFooterMutation: ICommand = {
  id: "report-menu.mutation.duplicate-col-footer",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor, params: any) => {
    const { range, unitId, subUnitId, repeatFooter } = params;

    const univerInstanceService = accessor.get(IUniverInstanceService);
    const workbook = univerInstanceService.getUnit<Workbook>(unitId);
    if (!workbook) {
      return false;
    }
    const worksheet = workbook.getSheetBySheetId(subUnitId);
    if (!worksheet) {
      return false;
    }
    const colManager = worksheet.getColumnManager();

    for (let i = range.startColumn; i <= range.endColumn; i++) {
      const custom = colManager.getCustomMetadata(i);
      colManager.getColumnOrCreate(i);
      colManager.setCustomMetadata(i, {
        ...custom,
        repeatFooter,
      });
    }

    return true;
  },
};
