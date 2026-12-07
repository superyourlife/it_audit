import type { ICommand, IAccessor } from "@univerjs/core";
import {
  CommandType,
  IUniverInstanceService,
  ObjectMatrix,
  UniverInstanceType,
} from "@univerjs/core";
import {
  getSheetCommandTarget,
  ISheetLocationBase,
  SheetsSelectionsService,
} from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";
import { buildSlashHeader } from "../../../../apis";
import { base64ToFile } from "/@/projects/report-spreadsheet/utils";
import { getCurrentTypeOfRenderer, IRenderManagerService } from "@univerjs/engine-render";
import { SheetDrawingUpdateController } from "@univerjs/sheets-drawing-ui";
import { getMergedCellHeight, getMergedCellWidth } from "../../../../utils/cell";

export const INSERT_SLASH_HEADER_DIALOG_ID = "UNIVER_SHEET_INSERT_IMAGE_DIALOG_ID";
export const InsertSlashHeaderCommand: ICommand = {
  id: "report-menu.operation.insert-slash-header",
  type: CommandType.COMMAND,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const selectionManagerService = accessor.get(SheetsSelectionsService);
    let range;
    if (!range) {
      range = selectionManagerService.getCurrentLastSelection()?.range;
    }

    const dialogService = accessor.get(IDialogService);

    dialogService.open({
      id: INSERT_SLASH_HEADER_DIALOG_ID,
      title: { title: "dialog.insertSlashHeader" },
      children: { label: { name: "SlashHeaderConfigure", props: { accessor } } },
      width: 400,
      destroyOnClose: true,
      onClose: () => dialogService.close(INSERT_SLASH_HEADER_DIALOG_ID),
    });

    return true;
  },
};

export const InsertSlashHeaderImageCommand: ICommand = {
  id: "report-menu.command.insert-slash-header-image",
  type: CommandType.COMMAND,
  handler: (accessor: IAccessor, params: any) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return;
    // const selectionManagerService = accessor.get(SheetsSelectionsService);
    // const selections = selectionManagerService.getCurrentLastSelection();
    // if (!selections?.primary) {
    //   // 多选，更新选择
    //   selectionManagerService.setSelections([
    //     {
    //       range: selections?.range!,
    //       primary: getPrimaryForRange(selections?.range!, target.worksheet),
    //       style: selections?.style,
    //     },
    //   ]);
    // }
    const { subUnitId, unitId, cellValue } = params;
    new ObjectMatrix(cellValue).forValue(async (r, c, cell) => {
      const { custom } = cell;
      const { slashHeader } = custom;
      const { text, orientation } = slashHeader;
      let rowHeightOld = target.worksheet.getRowHeight(r); // 获取行高
      let colWidthOld = target.worksheet.getColumnWidth(c); // 获取列宽
      const mergeCell = target.worksheet.getMergedCell(r, c);
      if (mergeCell) {
        rowHeightOld = getMergedCellHeight(mergeCell, target.worksheet); // 获取行高
        colWidthOld = getMergedCellWidth(mergeCell, target.worksheet); // 获取列宽
      }

      const { data } = await buildSlashHeader({
        text,
        orientation,
        width: colWidthOld,
        height: rowHeightOld,
        s: target.worksheet.getCellStyle(r, c),
      });

      const file = base64ToFile(data, "text.jpg");

      const renderManagerService = accessor.get(IRenderManagerService);
      const controller = getCurrentTypeOfRenderer(
        UniverInstanceType.UNIVER_SHEET,
        univerInstanceService,
        renderManagerService,
      )?.with(SheetDrawingUpdateController);
      if (!controller) {
        return false;
      }
      const location: ISheetLocationBase = {
        unitId,
        subUnitId,
        row: r,
        col: c,
      };

      if (typeof file === "string") {
        controller.insertCellImageByUrl(file, location);
      } else {
        controller.insertCellImageByFile(file, location);
      }
      return true;
    });

    return true;
  },
};
