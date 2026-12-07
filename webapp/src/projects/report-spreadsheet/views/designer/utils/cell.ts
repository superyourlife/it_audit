import {
  ICellData,
  ICommandService,
  IRange,
  IUndoRedoService,
  IUniverInstanceService,
  ObjectMatrix,
  Worksheet,
  type IAccessor,
  type Injector,
} from "@univerjs/core";
import {
  getSheetCommandTarget,
  SetRangeValuesCommand,
  SheetsSelectionsService,
  SetRangeValuesMutation,
} from "@univerjs/sheets";
import { buildSlashHeader } from "../apis";
import { base64ToFile, ptToPx } from "/@/projects/report-spreadsheet/utils";
import { insertCellImage } from "./insert-cell";
import { getCommandTarget } from "../sheet/utils";
import { InsertFunctionCommand } from "@univerjs/sheets-formula";
import { uid } from "./uid";
import { cloneDeep } from "lodash-es";
export async function insertSlashHeader(
  accessor: IAccessor | Injector,
  text: string,
  orientation: string,
  lightFont?: string,
  boldFont?: string,
) {
  const univerInstanceService = accessor.get(IUniverInstanceService);
  const target = getSheetCommandTarget(univerInstanceService);
  if (!target) return;
  const cell = accessor.get(SheetsSelectionsService).getCurrentLastSelection();
  const rowHeight = getMergedCellHeight(cell!.range, target.worksheet); // 获取行高
  const colWidth = getMergedCellWidth(cell!.range, target.worksheet); // 获取列宽
  const params: any = {
    text,
    orientation,
    width: colWidth,
    height: rowHeight,
    s: target.worksheet.getCellStyle(cell!.range.startRow, cell!.range.startColumn),
  };

  if (lightFont) {
    params.lightFont = lightFont;
  }

  if (boldFont) {
    params.boldFont = boldFont;
  }

  const { data } = await buildSlashHeader(params);
  const file = base64ToFile(data, "test.jpg");
  const result = insertCellImage(file, accessor);
  if (!result) {
    return false;
  }
  // TODO：存入元数据
  const commandService = accessor.get(ICommandService);
  const cellData = target.worksheet.getCell(cell!.range.startRow, cell!.range.startColumn);
  commandService.syncExecuteCommand(SetRangeValuesCommand.id, {
    unitId: target.unitId,
    subUnitId: target.subUnitId,
    range: cell?.range,
    value: {
      custom: {
        ...cellData?.custom,
        t: "slashHeader",
        slashHeader: {
          text,
          orientation,
          lightFont,
          boldFont,
        },
      },
    },
  });
}

export function getCell(context) {
  const sheet = context.univerAPI.getActiveWorkbook().getActiveSheet().getSheet();
  const { startRow, startColumn } = context.selections[0];
  return sheet.getCell(startRow, startColumn);
}

/**
 * 通用设置数据列
 * 封装：数据主题、数据列统一设置
 * 扩展：支持额外元数据的覆盖
 */
export const setCellCustomMetadata = (context, custom, extra?) => {
  const injector = context.univer.__getInjector();
  const univerInstanceService = injector.get(IUniverInstanceService);
  const target = getSheetCommandTarget(univerInstanceService);
  if (!target) return;
  const { unitId, subUnitId, worksheet } = target;
  const commandService = injector.get(ICommandService);
  const undoRedoService = injector.get(IUndoRedoService);
  const cellValue = new ObjectMatrix<ICellData>();
  const oldCellValue = new ObjectMatrix<ICellData>();
  const { selections } = context;
  for (let i = 0; i < selections.length; i++) {
    const { startRow, startColumn, endRow, endColumn } = selections[i];

    for (let r = startRow; r <= endRow; r++) {
      for (let c = startColumn; c <= endColumn; c++) {
        const cell = worksheet.getCell(r, c);
        const oldMeta = cell?.custom;
        const value = {
          custom: cloneDeep(oldMeta),
        };
        if (extra) {
          for (const key in extra) {
            value[key] = cell?.[key];
          }
        }
        oldCellValue.setValue(r, c, value);
        if (custom.header !== undefined) {
          // 设置标题列
          if (!oldMeta?.uid) {
            custom.uid = uid(6);
          }
        }
        cellValue.setValue(r, c, {
          custom: {
            ...oldMeta,
            ...custom,
          },
          ...extra,
        });
      }
    }
  }

  const undoParam = {
    unitId: unitId,
    subUnitId: subUnitId,
    cellValue: oldCellValue.getMatrix(),
  };

  const redoParam = {
    unitId: unitId,
    subUnitId: subUnitId,
    cellValue: cellValue.getMatrix(),
  };

  const result = commandService.syncExecuteCommand(SetRangeValuesMutation.id, redoParam);
  if (!result) {
    return false;
  }

  undoRedoService.pushUndoRedo({
    unitID: target.unitId,
    undoMutations: [{ id: SetRangeValuesMutation.id, params: undoParam }],
    redoMutations: [{ id: SetRangeValuesMutation.id, params: redoParam }],
  });
};

/**
 * 设置单元格样式
 */
export const setCellFormatter = (context, custom, extra?) => {
  const injector = context.univer.__getInjector();
  const univerInstanceService = injector.get(IUniverInstanceService);
  const target = getSheetCommandTarget(univerInstanceService);
  if (!target) return;
  const { unitId, subUnitId, worksheet } = target;
  const commandService = injector.get(ICommandService);
  const undoRedoService = injector.get(IUndoRedoService);
  const cellValue = new ObjectMatrix<ICellData>();
  const oldCellValue = new ObjectMatrix<ICellData>();
  const { selections } = context;
  for (let i = 0; i < selections.length; i++) {
    const { startRow, startColumn, endRow, endColumn } = selections[i];

    for (let r = startRow; r <= endRow; r++) {
      for (let c = startColumn; c <= endColumn; c++) {
        const cell = worksheet.getCell(r, c);
        const oldMeta = cell?.custom;
        const value = {
          custom: cloneDeep(oldMeta),
        };
        const item = extra[i]?.[r]?.[c];
        if (item) {
          value.t = cell?.t;
        }
        oldCellValue.setValue(r, c, value);
        if (custom.header !== undefined) {
          // 设置标题列
          if (!oldMeta?.uid) {
            custom.uid = uid(6);
          }
        }
        cellValue.setValue(r, c, {
          custom: {
            ...oldMeta,
            ...custom,
          },
          t: item || cell?.t,
          v: cell?.v,
        });
      }
    }
  }

  const undoParam = {
    unitId: unitId,
    subUnitId: subUnitId,
    cellValue: oldCellValue.getMatrix(),
  };

  const redoParam = {
    unitId: unitId,
    subUnitId: subUnitId,
    cellValue: cellValue.getMatrix(),
  };

  const result = commandService.syncExecuteCommand(SetRangeValuesMutation.id, redoParam);
  if (!result) {
    return false;
  }

  undoRedoService.pushUndoRedo({
    unitID: target.unitId,
    undoMutations: [{ id: SetRangeValuesMutation.id, params: undoParam }],
    redoMutations: [{ id: SetRangeValuesMutation.id, params: redoParam }],
  });
};

export function setCellValue(context, v) {
  const injector = context.univer.__getInjector();
  const commandService = injector.get(ICommandService);
  const range = context.selections[0];

  commandService.syncExecuteCommand(SetRangeValuesCommand.id, {
    unitId: range.unitId,
    subUnitId: range.subUnitId,
    range,
    value: {
      v,
    },
  });
}

export function setCellStyle(context, style) {
  const injector = context.univer.__getInjector();
  const commandService = injector.get(ICommandService);
  const range = context.selections[0];

  commandService.syncExecuteCommand(SetRangeValuesCommand.id, {
    unitId: range.unitId,
    subUnitId: range.subUnitId,
    range,
    value: {
      s: style,
    },
  });
}
/**
 * 单元格类型翻译
 * @param cell
 * @returns
 */
export const translateCellType = (cell) => {
  const customMetadata = cell?.custom;
  const t = customMetadata?.t;
  if (t) {
    return t;
  } else if (cell.f || cell.si) {
    //f有值，代表是公式
    return "formula";
  } else if (cell.v) {
    // v有值，代表是文本
    return "text";
  } else if (cell.p?.drawing) {
    // 富文本有值，代表是图片
    return "image";
  }
  return "";
};

// 获取worksheet对象
export function getWorksheet(context) {
  const target = getCommandTarget(context.univer.__getInjector());
  return target;
}

export function insertFormula(accessor: IAccessor | Injector, expr) {
  const univerInstanceService = accessor.get(IUniverInstanceService);
  const target = getSheetCommandTarget(univerInstanceService);
  if (!target) return false;

  const selectionManagerService = accessor.get(SheetsSelectionsService);
  const currentSelections = selectionManagerService.getCurrentSelections();
  if (!currentSelections || !currentSelections.length) {
    return false;
  }
  let range;
  if (!range) {
    range = selectionManagerService.getCurrentLastSelection()?.range;
  }
  const commandService = accessor.get(ICommandService);

  const formulaString = expr ? `=${expr}` : "";
  const list: any = [];
  // const selection = currentSelections[0];
  const row = range.startRow;
  const column = range.startColumn;

  list.push({
    range: target.worksheet.getRange(row, column),
    primary: {
      row,
      column,
    },
    formula: formulaString,
  });

  return commandService.executeCommand(InsertFunctionCommand.id, {
    list,
    listOfRangeHasNumber: [],
  });
}

export function getMergedCellWidth(mergeCell: IRange, worksheet: Worksheet) {
  const { startColumn, endColumn } = mergeCell;
  let w = 0;
  for (let i = startColumn; i <= endColumn; i++) {
    w += worksheet.getColumnWidth(i);
  }
  return w;
}

export function getMergedCellHeight(mergeCell: IRange, worksheet: Worksheet) {
  const { startRow, endRow } = mergeCell;
  let w = 0;
  for (let i = startRow; i <= endRow; i++) {
    w += worksheet.getRowHeight(i);
  }
  return w;
}

/**
 * univer Style对象转css 样式
 * @param univerStyle
 */
export function univerStyle2CssStyle(univerStyle) {
  const cssStyle: any = {
    fontFamily: univerStyle.ff,
    fontSize: ptToPx(univerStyle.fs) + "px",
    FontWeight: univerStyle.bl ? "bold" : "normal",
    color: univerStyle.cl?.rgb,
    justifyContent: transHt(univerStyle.ht),
    alignItems: transVt(univerStyle.vt),
  };
  if (univerStyle.bd?.t?.s) {
    cssStyle.borderTop = `1px solid ${univerStyle.bd.t?.cl?.rgb}`;
  }
  if (univerStyle.bd?.l?.s) {
    cssStyle.borderLeft = `1px solid ${univerStyle.bd.l?.cl?.rgb}`;
  }
  if (univerStyle.bd?.r?.s) {
    cssStyle.borderRight = `1px solid ${univerStyle.bd.r?.cl?.rgb}`;
  }
  if (univerStyle.bd?.b?.s) {
    cssStyle.borderBottom = `1px solid ${univerStyle.bd.b?.cl?.rgb}`;
  }

  if (univerStyle.bg) {
    // 有背景色
    cssStyle.backgroundColor = univerStyle.bg.rgb;
  } else {
    //无背景色
    cssStyle.backgroundColor = "#ffffff";
    cssStyle.backgroundImage =
      "linear-gradient(45deg, #ddd 25%, transparent 25%, transparent 75%, #ddd 75%, #ddd 100%),linear-gradient(45deg, #ddd 25%, transparent 25%, transparent 75%, #ddd 75%, #ddd 100%)";
    cssStyle.backgroundSize = "20px 20px";
    cssStyle.backgroundPosition = "0 0, 10px 10px";
  }

  return cssStyle;
}

function transHt(ht) {
  switch (ht) {
    case 1:
      return "flex-start";
    case 2:
      return "center";
    case 3:
      return "flex-end";
  }
}

function transVt(vt) {
  switch (vt) {
    case 1:
      return "start";
    case 2:
      return "center";
    case 3:
      return "end";
  }
}