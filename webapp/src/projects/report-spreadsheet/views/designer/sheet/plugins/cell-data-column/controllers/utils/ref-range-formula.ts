import { ParamsType } from "@/projects/report-spreadsheet/views/designer/utils/param";
import {
  cellToRange,
  Direction,
  ICellData,
  IMutationInfo,
  ObjectMatrix,
  Tools,
  type IObjectMatrixPrimitiveType,
  type IRange,
} from "@univerjs/core";
import type { IRangeChange } from "@univerjs/engine-formula";
import {
  EffectRefRangId,
  handleDeleteRangeMoveLeft,
  handleDeleteRangeMoveUp,
  handleInsertCol,
  handleInsertRangeMoveDown,
  handleInsertRangeMoveRight,
  handleInsertRow,
  handleIRemoveCol,
  handleIRemoveRow,
  ISetRangeValuesMutationParams,
  runRefRangeMutations,
  SetRangeValuesMutation,
} from "@univerjs/sheets";

export enum FormulaReferenceMoveType {
  InsertRow, // row
  InsertColumn, // column
  RemoveRow, // row
  RemoveColumn, // column
  DeleteMoveLeft, // range
  DeleteMoveUp, // range
  InsertMoveDown, // range
  InsertMoveRight, // range
}

export interface IFormulaReferenceMoveParam {
  type: FormulaReferenceMoveType;
  unitId: string;
  sheetId: string;
  range?: IRange;
  from?: IRange;
  to?: IRange;
  sheetName?: string;
  definedNameId?: string; // defined name id
  definedName?: string; // new defined name
}

export interface IParentItem {
  [key: string]: any;
}

export type IParentCellData = Nullable<IObjectMatrixPrimitiveType<Nullable<IParentItem>>>;

export function getParentCellData(workbook) {
  const worksheet = workbook.getActiveSheet();
  const cellMatrix = worksheet.getCellMatrix();
  const parentCellData = new ObjectMatrix<Nullable<IParentItem>>({});
  cellMatrix.forValue((r, c, cell) => {
    const custom = cell?.custom || {};
    const { leftParentType, topParentType, hyperlink, condition } = custom;
    const hyperlinkFlag = hyperlink?.some((h) => {
      const { args } = h;
      return args.some((arg) => arg.type == ParamsType.EXPR && arg.v);
    });
    // 父格
    // 链接
    // 条件
    if (
      leftParentType == "custom" ||
      topParentType == "custom" ||
      hyperlinkFlag ||
      condition?.length > 0
    ) {
      parentCellData.setValue(r, c, custom);
    }
  });
  return parentCellData.getMatrix();
}

export function getFormulaReferenceMoveUndoRedo(
  oldParentData: IParentCellData,
  newParentData: IParentCellData,
  formulaReferenceMoveParam: IFormulaReferenceMoveParam,
) {
  const { sheetRedoParentData, sheetUndoParentData } = refRangeFormula(
    oldParentData,
    newParentData,
    formulaReferenceMoveParam,
  );

  // If the formula data is the same, no operation is required
  if (Tools.diffValue(sheetRedoParentData, sheetUndoParentData)) {
    return {
      undos: [],
      redos: [],
    };
  }

  const redos: IMutationInfo[] = [];
  const undos: IMutationInfo[] = [];

  const { unitId, sheetId: subUnitId } = formulaReferenceMoveParam;

  const redoSetRangeValuesMutationParams: ISetRangeValuesMutationParams = {
    subUnitId,
    unitId,
    cellValue: sheetRedoParentData,
  };
  const redoMutation = {
    id: SetRangeValuesMutation.id,
    params: redoSetRangeValuesMutationParams,
  };
  redos.push(redoMutation);

  const undoSetRangeValuesMutationParams: ISetRangeValuesMutationParams = {
    subUnitId,
    unitId,
    cellValue: sheetUndoParentData,
  };
  const undoMutation = {
    id: SetRangeValuesMutation.id,
    params: undoSetRangeValuesMutationParams,
  };
  undos.push(undoMutation);

  return {
    undos,
    redos,
  };
}

/**
 * For different Command operations, it may be necessary to perform traversal in reverse or in forward order, so first determine the type of Command and then perform traversal.
 * @param oldFormulaData
 * @param newFormulaData
 * @param formulaReferenceMoveParam
 * @returns
 */
export function refRangeFormula(
  oldFormulaData: IParentCellData,
  newFormulaData: IParentCellData,
  formulaReferenceMoveParam: IFormulaReferenceMoveParam,
) {
  const { type, range } = formulaReferenceMoveParam;

  const oldParentMatrix = new ObjectMatrix(oldFormulaData || {});
  const newFormulaMatrix = new ObjectMatrix(newFormulaData || {});

  let rangeList: IRangeChange[] = [];

  rangeList = processFormulaChanges(oldParentMatrix, type, range);

  const sheetRedoParentData = getRedoFormulaData(rangeList, oldParentMatrix, newFormulaMatrix);
  const sheetUndoParentData = getUndoFormulaData(rangeList, oldParentMatrix);

  return {
    sheetRedoParentData,
    sheetUndoParentData,
  };
}

function processFormulaChanges(
  oldParentMatrix: ObjectMatrix<Nullable<IParentItem>>,
  type: FormulaReferenceMoveType,
  range: Nullable<IRange>,
) {
  const rangeList: IRangeChange[] = [];

  oldParentMatrix.forValue((row, column, cell) => {
    // Offset is only needed when there is a formula
    if (cell == null) return true;

    const oldCell = cellToRange(row, column);
    let newCell = null;
    let isReverse = false;

    if (range !== undefined && range !== null) {
      const result = handleInsertDelete(type, range, oldCell);
      // When removing a cell containing a formula, newCell is null, but the formula value of oldCell is required when undoing it, newCell can be null
      newCell = result.newCell;
      isReverse = result.isReverse;
    }

    // Note: The formula may only update the reference and not offset the position. The situation where the position is not shifted cannot be intercepted here.
    isReverse ? rangeList.unshift({ oldCell, newCell }) : rangeList.push({ oldCell, newCell });
  });

  return rangeList;
}


function handleInsertDelete(type: FormulaReferenceMoveType, range: IRange, oldCell: IRange) {
  let newCell: IRange | null = null;
  let isReverse = false;

  switch (type) {
    case FormulaReferenceMoveType.InsertRow:
      newCell = handleRefInsertRow(range, oldCell);
      isReverse = true;
      break;
    case FormulaReferenceMoveType.InsertColumn:
      newCell = handleRefInsertCol(range, oldCell);
      isReverse = true;
      break;
    case FormulaReferenceMoveType.RemoveRow:
      newCell = handleRefRemoveRow(range, oldCell);
      break;
    case FormulaReferenceMoveType.RemoveColumn:
      newCell = handleRefRemoveCol(range, oldCell);
      break;
    case FormulaReferenceMoveType.DeleteMoveLeft:
      newCell = handleRefDeleteMoveLeft(range, oldCell);
      break;
    case FormulaReferenceMoveType.DeleteMoveUp:
      newCell = handleRefDeleteMoveUp(range, oldCell);
      break;
    case FormulaReferenceMoveType.InsertMoveDown:
      newCell = handleRefInsertMoveDown(range, oldCell);
      isReverse = true;
      break;
    case FormulaReferenceMoveType.InsertMoveRight:
      newCell = handleRefInsertMoveRight(range, oldCell);
      isReverse = true;
      break;
    default:
      break;
  }

  return { newCell, isReverse };
}

function handleRefInsertRow(range: IRange, oldCell: IRange) {
  const operators = handleInsertRow(
    {
      id: EffectRefRangId.InsertRowCommandId,
      params: { range, unitId: "", subUnitId: "", direction: Direction.DOWN },
    },
    oldCell,
  );

  return runRefRangeMutations(operators, oldCell);
}

function handleRefInsertCol(range: IRange, oldCell: IRange) {
  const operators = handleInsertCol(
    {
      id: EffectRefRangId.InsertColCommandId,
      params: { range, unitId: "", subUnitId: "", direction: Direction.RIGHT },
    },
    oldCell,
  );

  return runRefRangeMutations(operators, oldCell);
}

function handleRefRemoveRow(range: IRange, oldCell: IRange) {
  const operators = handleIRemoveRow(
    {
      id: EffectRefRangId.RemoveRowCommandId,
      params: { range },
    },
    oldCell,
  );

  return runRefRangeMutations(operators, oldCell);
}

function handleRefRemoveCol(range: IRange, oldCell: IRange) {
  const operators = handleIRemoveCol(
    {
      id: EffectRefRangId.RemoveColCommandId,
      params: { range },
    },
    oldCell,
  );

  return runRefRangeMutations(operators, oldCell);
}

function handleRefDeleteMoveLeft(range: IRange, oldCell: IRange) {
  const operators = handleDeleteRangeMoveLeft(
    {
      id: EffectRefRangId.DeleteRangeMoveLeftCommandId,
      params: { range },
    },
    oldCell,
  );

  return runRefRangeMutations(operators, oldCell);
}

function handleRefDeleteMoveUp(range: IRange, oldCell: IRange) {
  const operators = handleDeleteRangeMoveUp(
    {
      id: EffectRefRangId.DeleteRangeMoveUpCommandId,
      params: { range },
    },
    oldCell,
  );

  return runRefRangeMutations(operators, oldCell);
}

function handleRefInsertMoveDown(range: IRange, oldCell: IRange) {
  const operators = handleInsertRangeMoveDown(
    {
      id: EffectRefRangId.InsertRangeMoveDownCommandId,
      params: { range },
    },
    oldCell,
  );

  return runRefRangeMutations(operators, oldCell);
}

function handleRefInsertMoveRight(range: IRange, oldCell: IRange) {
  const operators = handleInsertRangeMoveRight(
    {
      id: EffectRefRangId.InsertRangeMoveRightCommandId,
      params: { range },
    },
    oldCell,
  );

  return runRefRangeMutations(operators, oldCell);
}

function getRedoFormulaData(
  rangeList: IRangeChange[],
  oldParentMatrix: ObjectMatrix<Nullable<IParentItem>>,
  newParentMatrix: ObjectMatrix<Nullable<IParentItem>>,
) {
  const redoFormulaData = new ObjectMatrix<Nullable<ICellData>>({});

  rangeList.forEach((item) => {
    const { oldCell, newCell } = item;

    const { startRow: oldStartRow, startColumn: oldStartColumn } = oldCell;

    const newFormula =
      newParentMatrix.getValue(oldStartRow, oldStartColumn) ||
      oldParentMatrix.getValue(oldStartRow, oldStartColumn);
    // Use the formula result value to update the data to ensure accuracy, otherwise the new formula cannot be inferred from #REF
    const newValue = formulaDataItemToCellData(newFormula);

    redoFormulaData.setValue(oldStartRow, oldStartColumn, { custom: null });

    if (newCell) {
      const { startRow: newStartRow, startColumn: newStartColumn } = newCell;
      redoFormulaData.setValue(newStartRow, newStartColumn, newValue);
    }
  });

  return redoFormulaData.getMatrix();
}

/**
 * The old position on the match saves the old value, and the new position delete value（for formulaData）
 * @param rangeList
 * @param oldFormulaData
 * @param newFormulaData
 */
function getUndoFormulaData(
  rangeList: IRangeChange[],
  oldParentMatrix: ObjectMatrix<Nullable<IParentItem>>,
) {
  const undoFormulaData = new ObjectMatrix<Nullable<ICellData>>({});

  // Maintaining the correct assignment order prevents overwriting data
  rangeList.reverse().forEach((item) => {
    const { oldCell, newCell } = item;

    const { startRow: oldStartRow, startColumn: oldStartColumn } = oldCell;

    const oldFormula = oldParentMatrix.getValue(oldStartRow, oldStartColumn);
    const oldValue = formulaDataItemToCellData(oldFormula);

    if (newCell) {
      const { startRow: newStartRow, startColumn: newStartColumn } = newCell;
      undoFormulaData.setValue(newStartRow, newStartColumn, { custom: null });
    }

    undoFormulaData.setValue(oldStartRow, oldStartColumn, oldValue);
  });

  return undoFormulaData.getMatrix();
}

export function formulaDataItemToCellData(
  parentCellItem: Nullable<IParentItem>,
): Nullable<ICellData> {
  if (parentCellItem == null) {
    return {};
  }

  return {
    custom: parentCellItem,
  };
}
