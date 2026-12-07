import { getImageSize } from "@univerjs/drawing";
import { SheetsSelectionsService } from "@univerjs/sheets";
import {
  DrawingTypeEnum,
  ICommandService,
  UniverInstanceType,
  IAccessor,
  IRange,
  IUniverInstanceService,
  ImageSourceType,
} from "@univerjs/core";
import { getCurrentTypeOfRenderer, IRenderManagerService } from "@univerjs/engine-render";
import {
  ISheetSelectionRenderService,
  attachRangeWithCoord,
  convertPositionSheetOverGridToAbsolute,
  SheetSkeletonManagerService,
} from "@univerjs/sheets-ui";

import { getUnitInfo } from "./insert-helpers";
import type { ISheetDrawing, ISheetDrawingPosition } from "@univerjs/sheets-drawing";
import { InsertSheetDrawingCommand } from "@univerjs/sheets-drawing-ui";
function getImagePosition(
  accessor: IAccessor,
  imageWidth: number,
  imageHeight: number,
  sceneWidth: number,
  sceneHeight: number,
): any {
  const { unitId } = getUnitInfo(accessor);
  const _renderManagerService = accessor.get(IRenderManagerService);
  const _selectionRenderService = _renderManagerService
    .getRenderById(unitId)
    ?.with(ISheetSelectionRenderService);
  const _selectionManagerService = accessor.get(SheetsSelectionsService);
  const _skeletonManagerService = _renderManagerService
    .getRenderById(unitId)
    ?.with(SheetSkeletonManagerService);
  const selections = _selectionManagerService.getWorkbookSelections(unitId).getCurrentSelections();
  let range: IRange = {
    startRow: 0,
    endRow: 0,
    startColumn: 0,
    endColumn: 0,
  };
  if (selections && selections.length > 0) {
    range = selections[selections.length - 1].range;
  }

  const rangeWithCoord = attachRangeWithCoord(
    _skeletonManagerService.getCurrent()!.skeleton,
    range,
  );
  if (rangeWithCoord == null) {
    return;
  }

  let { startColumn, startRow, startX, startY } = rangeWithCoord;

  let isChangeStart = false;
  if (startX + imageWidth > sceneWidth) {
    startX = sceneWidth - imageWidth;

    if (startX < 0) {
      startX = 0;
      imageWidth = sceneWidth;
    }

    isChangeStart = true;
  }

  if (startY + imageHeight > sceneHeight) {
    startY = sceneHeight - imageHeight;

    if (startY < 0) {
      startY = 0;
      imageHeight = sceneHeight;
    }

    isChangeStart = true;
  }

  if (isChangeStart) {
    const newCoord = _selectionRenderService.getCellWithCoordByOffset(startX, startY);
    if (newCoord == null) {
      return;
    }
    startX = newCoord.startX;
    startY = newCoord.startY;
    startColumn = newCoord.actualColumn;
    startRow = newCoord.actualRow;
  }

  const from = {
    column: startColumn,
    columnOffset: 0,
    row: startRow,
    rowOffset: 0,
  };

  const endSelectionCell = _selectionRenderService.getCellWithCoordByOffset(
    startX + imageWidth,
    startY + imageHeight,
  );

  if (endSelectionCell == null) {
    return;
  }

  const to = {
    column: endSelectionCell.actualColumn,
    columnOffset: startX + imageWidth - endSelectionCell.startX,
    row: endSelectionCell.actualRow,
    rowOffset: startY + imageHeight - endSelectionCell.startY,
  };

  return {
    from,
    to,
  };
}

function drawingPositionToTransform(position: ISheetDrawingPosition, sheetSkeletonManagerService) {
  const { from, to, flipY = false, flipX = false, angle = 0, skewX = 0, skewY = 0 } = position;
  const skeletonParam = sheetSkeletonManagerService.getCurrent();
  if (skeletonParam == null) {
    return;
  }

  const absolutePosition = convertPositionSheetOverGridToAbsolute(
    skeletonParam.unitId,
    skeletonParam.sheetId,
    { from, to },
    sheetSkeletonManagerService,
  );

  let { left, top, width, height } = absolutePosition;

  const skeleton = sheetSkeletonManagerService.getCurrentSkeleton()!;

  const sheetWidth = skeleton.rowHeaderWidth + skeleton.columnTotalWidth;
  const sheetHeight = skeleton.columnHeaderHeight + skeleton.rowTotalHeight;

  if (left + width > sheetWidth) {
    left = sheetWidth - width;
  }
  if (top + height > sheetHeight) {
    top = sheetHeight - height;
  }

  return {
    flipY,
    flipX,
    angle,
    skewX,
    skewY,
    left,
    top,
    width,
    height,
  };
}

export async function insertFloatImage(file: string, accessor: IAccessor) {
  const { unitId, subUnitId } = getUnitInfo(accessor);
  const _commandService = accessor.get(ICommandService);
  const renderManagerService = accessor.get(IRenderManagerService);
  const _skeletonManagerService = renderManagerService
    .getRenderById(unitId)
    ?.with(SheetSkeletonManagerService);

  const { width, height } = await getImageSize(file);
  const renderUnit = getCurrentTypeOfRenderer(
    UniverInstanceType.UNIVER_SHEET,
    accessor.get(IUniverInstanceService),
    renderManagerService,
  );
  const { scene } = renderUnit;
  const { width: sceneWidth, height: sceneHeight } = scene;
  const scale = 1;
  const sheetTransform = getImagePosition(
    accessor,
    width * scale,
    height * scale,
    sceneWidth,
    sceneHeight,
  );

  if (sheetTransform == null) {
    return;
  }

  const sheetDrawingParam: ISheetDrawing = {
    unitId,
    subUnitId,
    drawingId: "",
    drawingType: DrawingTypeEnum.DRAWING_IMAGE,
    imageSourceType: ImageSourceType.URL,
    source: file,
    transform: drawingPositionToTransform(sheetTransform, _skeletonManagerService),
    sheetTransform,
  };

  _commandService.executeCommand(InsertSheetDrawingCommand.id, {
    unitId,
    drawings: [sheetDrawingParam],
  });
}
