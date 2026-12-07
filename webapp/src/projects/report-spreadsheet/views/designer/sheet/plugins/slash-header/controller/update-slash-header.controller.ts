import {
  Disposable,
  ICellData,
  ICommandInfo,
  Inject,
  IUniverInstanceService,
  ObjectMatrix,
  UniverInstanceType,
  Workbook,
} from "@univerjs/core";
import {
  ISetRangeValuesMutationParams,
  SetRangeValuesMutation,
  SheetInterceptorService,
  SheetsSelectionsService,
} from "@univerjs/sheets";
import { getSlashHeaderParam } from "./utils/ref-range-param";
import { InsertSlashHeaderImageCommand } from "../../toolsReLayout/commands/insertSlashHeader";

export class UpdateSlashHeaderController extends Disposable {
  constructor(
    @IUniverInstanceService private readonly _univerInstanceService: IUniverInstanceService,
    @Inject(SheetInterceptorService) private _sheetInterceptorService: SheetInterceptorService,
    @Inject(SheetsSelectionsService) private _sheetSelectionsService: SheetsSelectionsService,
  ) {
    super();
    this._commandExecutedListener();
  }

  private _commandExecutedListener() {
    this.disposeWithMe(
      this._sheetInterceptorService.interceptCommand({
        getMutations: (command) => this._getUpdateSlashHeader(command),
      }),
    );
  }

  private _getUpdateSlashHeader(command: ICommandInfo) {
    const workbook = this._univerInstanceService.getCurrentUnitOfType<Workbook>(
      UniverInstanceType.UNIVER_SHEET,
    );

    if (!workbook) {
      return {
        undos: [],
        redos: [],
      };
    }

    const result = getSlashHeaderParam(command, workbook, this._sheetSelectionsService);

    if (result) {
      const slashHeaderData = getSlashHeaderData(workbook, result);

      const redoInsertSlashHeaderImageParams: any = {
        unitId: result.unitId,
        subUnitId: result.sheetId,
        cellValue: slashHeaderData,
      };

      const redoMutation = {
        id: InsertSlashHeaderImageCommand.id,
        params: redoInsertSlashHeaderImageParams,
      };

      const undoSetRangeValuesMutationParams: ISetRangeValuesMutationParams = {
        subUnitId: result.sheetId,
        unitId: result.unitId,
        cellValue: getUndoFormulaData(new ObjectMatrix(slashHeaderData || {})),
      };
      const undoMutation = {
        id: SetRangeValuesMutation.id,
        params: undoSetRangeValuesMutationParams,
      };
      return {
        redos: [redoMutation],
        undos: [undoMutation],
      };
    }

    return {
      undos: [],
      redos: [],
    };
  }
}

function getSlashHeaderData(workbook, result) {
  const worksheet = workbook.getActiveSheet();
  const cellMatrix = worksheet.getCellMatrix();
  const slashHeaderData = new ObjectMatrix<Nullable<ICellData>>({});
  cellMatrix.forValue((r, c, cell) => {
    if (inRange(result, r, c, worksheet)) {
      const custom = cell?.custom || {};
      const { slashHeader } = custom;
      if (slashHeader?.text) {
        slashHeaderData.setValue(r, c, cell);
      }
    }
  });
  return slashHeaderData.getMatrix();
}

function inRange(result, r, c, worksheet) {
  const { range, type } = result;
  if (type == "changeRow") {
    if (r == range.startRow) {
      return true;
    } else if (worksheet.isRowContainsMergedCell(range.startRow)) {
      const mergeCell = worksheet.getMergedCell(r, c);
      if (mergeCell && range.startRow >= mergeCell.startRow && range.startRow <= mergeCell.endRow) {
        return true;
      }
    }
  } else if (type == "changeCol") {
    if (c == range.startColumn) {
      return true;
    } else if (worksheet.isColumnContainsMergedCell(range.startColumn)) {
      const mergeCell = worksheet.getMergedCell(r, c);
      if (
        mergeCell &&
        range.startColumn >= mergeCell.startColumn &&
        range.startColumn <= mergeCell.endColumn
      ) {
        return true;
      }
    }
  } else if (type == "changeStyle") {
    const { startRow, endRow, startColumn, endColumn } = range;
    return r >= startRow && r <= endRow && c >= startColumn && c <= endColumn;
  }
  return false;
}

function getUndoFormulaData(oldSlashHeaderMatrix: ObjectMatrix<Nullable<ICellData>>) {
  const undoData = new ObjectMatrix<Nullable<ICellData>>({});

  oldSlashHeaderMatrix.forValue((r, c, cell) => {
    undoData.setValue(r, c, {
      p: cell?.p,
    });
  });
  return oldSlashHeaderMatrix.getMatrix();
}
