import type { ICommand, IAccessor, Workbook } from "@univerjs/core";
import {
  BooleanNumber,
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
} from "@univerjs/core";
import { getSheetCommandTarget, SheetsSelectionsService } from "@univerjs/sheets";

export const DuplicateRowFooterOperation: ICommand = {
  id: "report-menu.operation.duplicate-row-footer",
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
    const result = commandService.syncExecuteCommand(DuplicateRowFooterMutation.id, redoParam);
    if (!result) {
      return false;
    }

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations: [{ id: DuplicateRowFooterMutation.id, params: undoParam }],
      redoMutations: [{ id: DuplicateRowFooterMutation.id, params: redoParam }],
    });

    return true;
  },
};

export const DuplicateRowFooterMutation: ICommand = {
  id: "report-menu.mutation.duplicate-row-footer",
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
    const rowManager = worksheet.getRowManager();

    for (let i = range.startRow; i <= range.endRow; i++) {
      const custom = rowManager.getCustomMetadata(i);
      rowManager.getRowOrCreate(i); // 必须先获取一次，没有就创建
      rowManager.setCustomMetadata(i, {
        ...custom,
        repeatFooter,
      });
    }

    return true;
  },
};
