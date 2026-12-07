import { RANGE_TYPE, IRange } from "@univerjs/core";
import type { IAccessor, Injector, Worksheet } from "@univerjs/core";
import { SheetsSelectionsService } from "@univerjs/sheets";

export function getCurrentSelection(accessor: IAccessor | Injector) {
  const selectionManagerService = accessor.get(SheetsSelectionsService);
  return selectionManagerService.getCurrentLastSelection()?.range;
}

export function isSelectSingleCell(range: IRange, worksheet: Worksheet) {
  if (range?.rangeType == RANGE_TYPE.NORMAL) {
    if (range.startRow === range.endRow && range.startColumn === range.endColumn) {
      return true;
    } else {
      const mergedCell = worksheet.getMergedCell(range.startRow, range.startColumn);
      if (sameRange(mergedCell, range)) {
        return true;
      }
    }
  }

  return false;
}

export function isSelectSingleUnit(selection) {
  const { range, primary } = selection;

  if (
    range?.rangeType === RANGE_TYPE.NORMAL &&
    range.startRow === range.endRow &&
    range.startColumn === range.endColumn
  ) {
    // 单个单元格
    return true;
  } else if (primary?.isMerged && sameRange(primary, range)) {
    // 多个单元格，判断是否合并
    return true;
  }
  return false;
}

function sameRange(range1, range2) {
  return (
    range1?.startRow == range2.startRow &&
    range1?.startColumn == range2.startColumn &&
    range1?.endRow == range2.endRow &&
    range1?.endColumn == range2.endColumn
  );
}

export function isSelectRow(range: IRange) {
  return range?.rangeType === RANGE_TYPE.ROW;
}

export function isSelectColumn(range: IRange) {
  return range?.rangeType === RANGE_TYPE.COLUMN;
}

export function isSelectArea(range: IRange, worksheet: Worksheet) {
  return range?.rangeType === RANGE_TYPE.NORMAL && !isSelectSingleCell(range, worksheet);
}

export function isSelectAll(range: IRange) {
  return range?.rangeType === RANGE_TYPE.ALL;
}
