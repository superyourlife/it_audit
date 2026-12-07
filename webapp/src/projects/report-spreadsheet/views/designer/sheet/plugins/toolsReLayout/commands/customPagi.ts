import type { ICommand, IAccessor, Workbook } from "@univerjs/core";
import {
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
} from "@univerjs/core";
import { getSheetCommandTarget, SheetsSelectionsService } from "@univerjs/sheets";

export const CustomPagiOperation: ICommand = {
  id: "report-menu.operation.custom-pagi",
  type: CommandType.OPERATION,
  handler: (accessor: IAccessor, params: any) => {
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

    const { prop, value } = params;
    const { worksheet } = target;
    const undoParam: any = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      range,
      prop,
      value,
    };

    const redoParam: any = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      range,
      prop,
      value,
    };

    if (prop.startsWith("row")) {
      const rowManager = worksheet.getRowManager();
      const custom = rowManager.getCustomMetadata(range.startRow);
      rowManager.getRowOrCreate(range.startRow); // 先创建row
      undoParam.value = custom?.[prop];
    } else {
      const colManager = worksheet.getColumnManager();
      const custom = colManager.getCustomMetadata(range.startColumn);
      colManager.getColumnOrCreate(range.startColumn); // 先创建row
      undoParam.value = custom?.[prop];
    }

    const result = commandService.syncExecuteCommand(CustonPagiMutation.id, redoParam);
    if (!result) {
      return false;
    }

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations: [{ id: CustonPagiMutation.id, params: undoParam }],
      redoMutations: [{ id: CustonPagiMutation.id, params: redoParam }],
    });

    return true;
  },
};

export const CustonPagiMutation: ICommand = {
  id: "report-menu.mutation.custom-pagi",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor, params: any) => {
    const { range, unitId, subUnitId, prop, value } = params;

    const univerInstanceService = accessor.get(IUniverInstanceService);
    const workbook = univerInstanceService.getUnit<Workbook>(unitId);
    if (!workbook) {
      return false;
    }
    const worksheet = workbook.getSheetBySheetId(subUnitId);
    if (!worksheet) {
      return false;
    }
    if (prop.startsWith("row")) {
      const rowManager = worksheet.getRowManager();
      const custom = rowManager.getCustomMetadata(range.startRow);
      rowManager.getRowOrCreate(range.startRow); // 先创建row
      rowManager.setCustomMetadata(range.startRow, {
        ...custom,
        [prop]: value,
      });
    } else {
      const colManager = worksheet.getColumnManager();
      const custom = colManager.getCustomMetadata(range.startColumn);
      colManager.getColumnOrCreate(range.startColumn); // 先创建row
      colManager.setCustomMetadata(range.startColumn, {
        ...custom,
        [prop]: value,
      });
    }

    return true;
  },
};
