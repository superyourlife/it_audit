import { ISheetLocationBase, SheetsSelectionsService } from "@univerjs/sheets";
import { IUniverInstanceService, UniverInstanceType, IAccessor } from "@univerjs/core";
import { getCurrentTypeOfRenderer, IRenderManagerService } from "@univerjs/engine-render";
import { SheetDrawingUpdateController } from "@univerjs/sheets-drawing-ui";
import { getCommandTarget } from "../sheet/utils";

export async function insertCellImage(file: string | File, accessor: IAccessor) {
  const selectionManagerService = accessor.get(SheetsSelectionsService);
  const { workbook, worksheet } = getCommandTarget(accessor);

  const selection = selectionManagerService
    .getWorkbookSelections(workbook.getUnitId())
    .getCurrentLastSelection();
  if (!selection) {
    return false;
  }

  const renderManagerService = accessor.get(IRenderManagerService);
  const controller = getCurrentTypeOfRenderer(
    UniverInstanceType.UNIVER_SHEET,
    accessor.get(IUniverInstanceService),
    renderManagerService,
  )?.with(SheetDrawingUpdateController);
  if (!controller) {
    return false;
  }
  const location: ISheetLocationBase = {
    unitId: workbook.getUnitId(),
    subUnitId: worksheet.getSheetId(),
    row: selection.range.startRow,
    col: selection.range.startColumn,
  };

  if (typeof file === "string") {
    return await controller.insertCellImageByUrl(file, location);
  } else {
    return await controller.insertCellImageByFile(file, location);
  }
}
