import type { ICommandInfo, Nullable, Workbook } from "@univerjs/core";

import type {
  IDeleteRangeMoveLeftCommandParams,
  IDeleteRangeMoveUpCommandParams,
  IInsertColCommandParams,
  IInsertRowCommandParams,
  InsertRangeMoveDownCommandParams,
  InsertRangeMoveRightCommandParams,
  IRemoveRowColCommandParams,
} from "@univerjs/sheets";
import {
  DeleteRangeMoveLeftCommand,
  DeleteRangeMoveUpCommand,
  InsertColCommand,
  InsertRangeMoveDownCommand,
  InsertRangeMoveRightCommand,
  InsertRowCommand,
  RemoveColCommand,
  RemoveRowCommand,
} from "@univerjs/sheets";
import { FormulaReferenceMoveType, type IFormulaReferenceMoveParam } from "./ref-range-formula";

export function getReferenceMoveParams(workbook: Workbook, command: ICommandInfo) {
  const { id } = command;
  let result: Nullable<IFormulaReferenceMoveParam> = null;

  switch (id) {
    case InsertRowCommand.id:
      result = handleRefInsertRow(command as ICommandInfo<IInsertRowCommandParams>);
      break;
    case InsertColCommand.id:
      result = handleRefInsertCol(command as ICommandInfo<IInsertColCommandParams>);
      break;
    case InsertRangeMoveRightCommand.id:
      result = handleRefInsertRangeMoveRight(
        command as ICommandInfo<InsertRangeMoveRightCommandParams>,
        workbook,
      );
      break;
    case InsertRangeMoveDownCommand.id:
      result = handleRefInsertRangeMoveDown(
        command as ICommandInfo<InsertRangeMoveDownCommandParams>,
        workbook,
      );
      break;
    case RemoveRowCommand.id:
      result = handleRefRemoveRow(command as ICommandInfo<IRemoveRowColCommandParams>, workbook);
      break;
    case RemoveColCommand.id:
      result = handleRefRemoveCol(command as ICommandInfo<IRemoveRowColCommandParams>, workbook);
      break;
    case DeleteRangeMoveUpCommand.id:
      result = handleRefDeleteRangeMoveUp(
        command as ICommandInfo<IDeleteRangeMoveUpCommandParams>,
        workbook,
      );
      break;
    case DeleteRangeMoveLeftCommand.id:
      result = handleRefDeleteRangeMoveLeft(
        command as ICommandInfo<IDeleteRangeMoveLeftCommandParams>,
        workbook,
      );
      break;
  }

  return result;
}

function getCurrentSheetInfo(workbook: Workbook) {
  const unitId = workbook.getUnitId();
  const sheetId = workbook.getActiveSheet()?.getSheetId() || "";

  return {
    unitId,
    sheetId,
  };
}

function handleRefInsertRow(command: ICommandInfo<IInsertRowCommandParams>) {
  const { params } = command;
  if (!params) return null;

  const { range, unitId, subUnitId } = params;
  return {
    type: FormulaReferenceMoveType.InsertRow,
    range,
    unitId,
    sheetId: subUnitId,
  };
}

function handleRefInsertCol(command: ICommandInfo<IInsertColCommandParams>) {
  const { params } = command;
  if (!params) return null;

  const { range, unitId, subUnitId } = params;
  return {
    type: FormulaReferenceMoveType.InsertColumn,
    range,
    unitId,
    sheetId: subUnitId,
  };
}

function handleRefInsertRangeMoveRight(
  command: ICommandInfo<InsertRangeMoveRightCommandParams>,
  workbook: Workbook,
) {
  const { params } = command;
  if (!params) return null;

  const { range } = params;
  const { unitId, sheetId } = getCurrentSheetInfo(workbook);

  return {
    type: FormulaReferenceMoveType.InsertMoveRight,
    range,
    unitId,
    sheetId,
  };
}

function handleRefInsertRangeMoveDown(
  command: ICommandInfo<InsertRangeMoveDownCommandParams>,
  workbook: Workbook,
) {
  const { params } = command;
  if (!params) return null;

  const { range } = params;
  const { unitId, sheetId } = getCurrentSheetInfo(workbook);

  return {
    type: FormulaReferenceMoveType.InsertMoveDown,
    range,
    unitId,
    sheetId,
  };
}

function handleRefRemoveRow(command: ICommandInfo<IRemoveRowColCommandParams>, workbook: Workbook) {
  const { params } = command;
  if (!params) return null;

  const { range } = params;
  const { unitId, sheetId } = getCurrentSheetInfo(workbook);

  return {
    type: FormulaReferenceMoveType.RemoveRow,
    range,
    unitId,
    sheetId,
  };
}

function handleRefRemoveCol(command: ICommandInfo<IRemoveRowColCommandParams>, workbook: Workbook) {
  const { params } = command;
  if (!params) return null;

  const { range } = params;
  const { unitId, sheetId } = getCurrentSheetInfo(workbook);

  return {
    type: FormulaReferenceMoveType.RemoveColumn,
    range,
    unitId,
    sheetId,
  };
}

function handleRefDeleteRangeMoveUp(
  command: ICommandInfo<IDeleteRangeMoveUpCommandParams>,
  workbook: Workbook,
) {
  const { params } = command;
  if (!params) return null;

  const { range } = params;
  const { unitId, sheetId } = getCurrentSheetInfo(workbook);

  return {
    type: FormulaReferenceMoveType.DeleteMoveUp,
    range,
    unitId,
    sheetId,
  };
}

function handleRefDeleteRangeMoveLeft(
  command: ICommandInfo<IDeleteRangeMoveLeftCommandParams>,
  workbook: Workbook,
) {
  const { params } = command;
  if (!params) return null;

  const { range } = params;
  const { unitId, sheetId } = getCurrentSheetInfo(workbook);

  return {
    type: FormulaReferenceMoveType.DeleteMoveLeft,
    range,
    unitId,
    sheetId,
  };
}
