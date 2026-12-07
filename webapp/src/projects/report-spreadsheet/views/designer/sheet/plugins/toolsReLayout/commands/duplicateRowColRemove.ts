import type { ICommand, IAccessor, Workbook } from "@univerjs/core";
import {
  BooleanNumber,
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
  RANGE_TYPE,
} from "@univerjs/core";
import { getSheetCommandTarget, SheetsSelectionsService } from "@univerjs/sheets";

export const DuplicateRowColRemoveOperation: ICommand = {
  id: "report-menu.operation.duplicate-row-col-remove",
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

    const { worksheet } = target;

    const undoRepeat = {};
    const redoRepeat = {};

    if (range.rangeType == RANGE_TYPE.ROW) {
      const rowManager = worksheet.getRowManager();

      for (let i = range.startRow; i <= range.endRow; i++) {
        const custom = rowManager.getCustomMetadata(i);
        undoRepeat[i] = {
          repeatHeader: custom?.repeatHeader,
          repeatFooter: custom?.repeatFooter,
        };
        redoRepeat[i] = {
          repeatHeader: BooleanNumber.FALSE,
          repeatFooter: BooleanNumber.FALSE,
        };
      }
    } else if (range.rangeType == RANGE_TYPE.COLUMN) {
      const colManager = worksheet.getColumnManager();
      for (let i = range.startColumn; i <= range.endColumn; i++) {
        const custom = colManager.getCustomMetadata(i);
        undoRepeat[i] = {
          repeatHeader: custom?.repeatHeader,
          repeatFooter: custom?.repeatFooter,
        };
        redoRepeat[i] = {
          repeatHeader: BooleanNumber.FALSE,
          repeatFooter: BooleanNumber.FALSE,
        };
      }
    }

    const undoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      range,
      repeatHash: undoRepeat,
    };

    const redoParam = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      range,
      repeatHash: redoRepeat,
    };
    const result = commandService.syncExecuteCommand(DuplicateRowColRemoveMutation.id, redoParam);
    if (!result) {
      return false;
    }

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations: [{ id: DuplicateRowColRemoveMutation.id, params: undoParam }],
      redoMutations: [{ id: DuplicateRowColRemoveMutation.id, params: redoParam }],
    });

    return true;
  },
};

export const DuplicateRowColRemoveMutation: ICommand = {
  id: "report-menu.mutation.duplicate-row-col-remove",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor, params: any) => {
    const { range, unitId, subUnitId, repeatHash } = params;

    const univerInstanceService = accessor.get(IUniverInstanceService);
    const workbook = univerInstanceService.getUnit<Workbook>(unitId);
    if (!workbook) {
      return false;
    }
    const worksheet = workbook.getSheetBySheetId(subUnitId);
    if (!worksheet) {
      return false;
    }
    if (range.rangeType == RANGE_TYPE.ROW) {
      const rowManager = worksheet.getRowManager();

      for (let i = range.startRow; i <= range.endRow; i++) {
        const custom = rowManager.getCustomMetadata(i);
        rowManager.setCustomMetadata(i, {
          ...custom,
          repeatHeader: repeatHash[i].repeatHeader,
          repeatFooter: repeatHash[i].repeatFooter,
        });
      }
    } else if (range.rangeType == RANGE_TYPE.COLUMN) {
      const colManager = worksheet.getColumnManager();
      for (let i = range.startColumn; i <= range.endColumn; i++) {
        const custom = colManager.getCustomMetadata(i);
        colManager.setCustomMetadata(i, {
          ...custom,
          repeatHeader: repeatHash[i].repeatHeader,
          repeatFooter: repeatHash[i].repeatFooter,
        });
      }
    }

    return true;
  },
};
