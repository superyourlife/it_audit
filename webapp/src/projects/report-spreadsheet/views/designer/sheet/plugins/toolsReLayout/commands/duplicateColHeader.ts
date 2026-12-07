import type { ICommand, IAccessor, Workbook } from "@univerjs/core";
import {
  BooleanNumber,
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
} from "@univerjs/core";
import { getSheetCommandTarget, SheetsSelectionsService } from "@univerjs/sheets";

export const DuplicateColHeaderOperation: ICommand = {
  id: "report-menu.operation.duplicate-col-header",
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
      repeatHeader: BooleanNumber.FALSE,
    };

    const redoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      range,
      repeatHeader: BooleanNumber.TRUE,
    };
    const result = commandService.syncExecuteCommand(DuplicateColHeaderMutation.id, redoParam);
    if (!result) {
      return false;
    }

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations: [{ id: DuplicateColHeaderMutation.id, params: undoParam }],
      redoMutations: [{ id: DuplicateColHeaderMutation.id, params: redoParam }],
    });

    return true;
  },
};

export const DuplicateColHeaderMutation: ICommand = {
  id: "report-menu.mutation.duplicate-col-header",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor, params: any) => {
    const { range, unitId, subUnitId, repeatHeader } = params;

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
        repeatHeader,
      });
    }

    return true;
  },
};
