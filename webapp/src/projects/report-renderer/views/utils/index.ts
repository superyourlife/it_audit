import type { IPosition, IRange, Worksheet } from "@univerjs/core";
import type { IRender, Scene, SpreadsheetSkeleton } from "@univerjs/engine-render";
import { IRenderManagerService, Vector2 } from "@univerjs/engine-render";
import type { ISheetLocation } from "@univerjs/sheets";
import { SheetScrollManagerService, SheetSkeletonManagerService } from "@univerjs/sheets-ui";

export function getCellIndexByOffsetWithMerge(
  offsetX: number,
  offsetY: number,
  scene: Scene,
  skeleton: SpreadsheetSkeleton,
) {
  const activeViewport = scene.getActiveViewportByCoord(Vector2.FromArray([offsetX, offsetY]));

  if (!activeViewport) {
    return;
  }

  const { scaleX, scaleY } = scene.getAncestorScale();

  const scrollXY = {
    x: activeViewport.viewportScrollX,
    y: activeViewport.viewportScrollY,
  };

  const cellIndex = skeleton.getCellIndexByOffset(offsetX, offsetY, scaleX, scaleY, scrollXY);

  // const mergeCell = skeleton.mergeData.find((range) => {
  //     const { startColumn, startRow, endColumn, endRow } = range;
  //     return cellPos.row >= startRow && cellPos.column >= startColumn && cellPos.row <= endRow && cellPos.column <= endColumn;
  // });
  const mergeCell = skeleton.worksheet.getMergedCell(cellIndex.row, cellIndex.column);

  const params = {
    actualRow: mergeCell ? mergeCell.startRow : cellIndex.row,
    actualCol: mergeCell ? mergeCell.startColumn : cellIndex.column,
    mergeCell,
    row: cellIndex.row,
    col: cellIndex.column,
  };

  return params;
}

export function getCellRealRange(
  workbook: any,
  worksheet: Worksheet,
  skeleton: SpreadsheetSkeleton,
  row: number,
  col: number,
) {
  let actualRow = row;
  let actualCol = col;

  skeleton.overflowCache.forValue((r, c, range) => {
    if (
      range.startRow <= actualRow &&
      range.endRow >= actualRow &&
      range.startColumn <= actualCol &&
      range.endColumn >= actualCol
    ) {
      actualCol = c;
      actualRow = r;
    }
  });

  const actualCell = skeleton.getCellWithCoordByIndex(actualRow, actualCol);

  const location: ISheetLocation = {
    unitId: workbook.getId(),
    subUnitId: worksheet.getSheetId(),
    workbook,
    worksheet,
    row: actualCell.actualRow,
    col: actualCell.actualColumn,
  };

  return location;
}

export function getHoverCellPosition(
  currentRender: IRender,
  workbook: any,
  worksheet: Worksheet,
  skeletonParam: any,
  offsetX: number,
  offsetY: number,
) {
  const { scene } = currentRender;

  const unitId = workbook.getId();
  const { skeleton, sheetId } = skeletonParam;

  const cellIndex = getCellIndexByOffsetWithMerge(offsetX, offsetY, scene, skeleton);

  if (!cellIndex) {
    return null;
  }

  let { actualCol, actualRow } = cellIndex;
  const originLocation = {
    unitId,
    subUnitId: sheetId,
    workbook,
    worksheet,
    row: actualRow,
    col: actualCol,
  };

  skeleton.overflowCache.forValue((r, c, range) => {
    if (
      range.startRow <= actualRow &&
      range.endRow >= actualRow &&
      range.startColumn <= actualCol &&
      range.endColumn >= actualCol
    ) {
      actualCol = c;
      actualRow = r;
    }
  });

  const actualCell = skeleton.getCellWithCoordByIndex(actualRow, actualCol);
  const location: ISheetLocation = getCellRealRange(
    workbook,
    worksheet,
    skeleton,
    actualRow,
    actualCol,
  );
  let anchorCell: IRange;
  if (actualCell.mergeInfo) {
    anchorCell = actualCell.mergeInfo;
  } else {
    anchorCell = {
      startRow: location.row,
      endRow: location.row,
      startColumn: location.col,
      endColumn: location.col,
    };
  }

  const activeViewport = scene.getActiveViewportByCoord(Vector2.FromArray([offsetX, offsetY]));

  if (!activeViewport) {
    return;
  }

  const { scaleX, scaleY } = scene.getAncestorScale();

  const scrollXY = {
    x: activeViewport.viewportScrollX,
    y: activeViewport.viewportScrollY,
  };

  const position: IPosition = {
    startX: (skeleton.getOffsetByColumn(anchorCell.startColumn - 1) - scrollXY.x) * scaleX,
    endX: (skeleton.getOffsetByColumn(anchorCell.endColumn) - scrollXY.x) * scaleX,
    startY: (skeleton.getOffsetByRow(anchorCell.startRow - 1) - scrollXY.y) * scaleY,
    endY: (skeleton.getOffsetByRow(anchorCell.endRow) - scrollXY.y) * scaleY,
  };

  return {
    position,
    location: originLocation,
    overflowLocation: location,
  };
}

export function getCalcDeps(accessor, workbook, worksheet) {
  const _renderManagerService = accessor.get(IRenderManagerService);
  const currentRender = _renderManagerService.getRenderById(workbook.getId());
  if (!currentRender) return null;
  const skeletonParam = currentRender
    .with(SheetSkeletonManagerService)
    .getSkeletonParam(worksheet.getSheetId());
  if (!skeletonParam) return null;

  const scrollManagerService = currentRender.with(SheetScrollManagerService);
  const scrollInfo = scrollManagerService?.getCurrentScrollState();

  if (!scrollInfo || !currentRender) return;

  return { currentRender, skeletonParam };
}
