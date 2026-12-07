import {
  DeltaColumnWidthCommand,
  DeltaRowHeightCommand,
  SetStyleCommand,
} from "@univerjs/sheets";
import { ThemeCellBlockOperation } from "../../../toolsReLayout/commands/themesetting";
export function getSlashHeaderParam(command, workbook, sheetsSelectionsService) {
  const { id } = command;
  let result: any = null;

  switch (id) {
    case DeltaRowHeightCommand.id:
      result = handleChangeRow(command);
      break;
    case DeltaColumnWidthCommand.id:
      result = handleChangeCol(command);
      break;
    case SetStyleCommand.id:
      result = handleStyleChange(command, workbook, sheetsSelectionsService);
      break;
    case ThemeCellBlockOperation.id:
      result = handleThemeChange(command, sheetsSelectionsService);
    // case RemoveWorksheetMergeCommand.id:
    //   result = handleChangeRow(command);
    //   break;
    // case AddWorksheetMergeCommand.id:
    //   result = handleChangeRow(command);
    //   break;
  }
  return result;
}

function handleChangeRow(command) {
  const { params } = command;
  if (!params) return null;

  const { ranges, unitId, subUnitId } = params;
  return {
    type: "changeRow",
    range: ranges[0],
    unitId,
    sheetId: subUnitId,
  };
}

function handleChangeCol(command) {
  const { params } = command;
  if (!params) return null;

  const { ranges, unitId, subUnitId } = params;
  return {
    type: "changeCol",
    range: ranges[0],
    unitId,
    sheetId: subUnitId,
  };
}

function handleStyleChange(command, workbook, sheetsSelectionsService) {
  const { params } = command;
  const types = ["cl", "bl", "bg", "fs"];
  if (types.includes(params?.style?.type)) {
    const ranges = sheetsSelectionsService.getCurrentSelections()?.map((s) => s.range);
    return {
      type: "changeStyle",
      range: ranges[0],
      unitId: workbook.getUnitId(),
      sheetId: workbook.getActiveSheet().getSheetId(),
    };
  }
}

function handleThemeChange(command, sheetsSelectionsService) {
  const { params } = command;
  const { unitId, subUnitId, style } = params;
  const types = ["cl", "bl", "bg", "fs"];
  const keys = Object.keys(style);
  const flag = keys.some((key) => types.includes(key));
  if (flag) {
    const ranges = sheetsSelectionsService.getCurrentSelections()?.map((s) => s.range);
    return {
      type: "changeStyle",
      range: ranges[0],
      unitId: unitId,
      sheetId: subUnitId,
    };
  }
}
