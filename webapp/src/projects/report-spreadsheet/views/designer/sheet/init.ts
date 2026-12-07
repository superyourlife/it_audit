import { createUniver, defaultTheme, LocaleType, merge } from "@univerjs/presets";
import { ICommandService, RANGE_TYPE, RedoCommand, UndoCommand } from "@univerjs/core";
import { InsertFunctionOperation } from "@univerjs/sheets-formula-ui";
import { UniverSheetsCorePreset } from "@univerjs/presets/preset-sheets-core";
import UniverPresetSheetsCoreZhCN from "@univerjs/presets/preset-sheets-core/locales/zh-CN";
import UniverPresetSheetsCoreEn from "@univerjs/presets/preset-sheets-core/locales/en-US";
import { UniverSheetsDrawingPlugin } from "@univerjs/sheets-drawing";
import { UniverSheetsDrawingUIPlugin, SHEETS_IMAGE_MENU_ID } from "@univerjs/sheets-drawing-ui";
import { UniverWatermarkPlugin } from "@univerjs/watermark";
import { ToggleShortcutPanelOperation } from "@univerjs/ui";
import {
  AddDecimalCommand,
  SetCurrencyCommand,
  SetPercentCommand,
  SubtractDecimalCommand,
} from "@univerjs/sheets-numfmt";

// 国际化
import UniverSheetsDrawingUIPluginZhCN from "@univerjs/sheets-drawing-ui/lib/es/locale/zh-CN";
import UniverSheetsDrawingUIPluginEn from "@univerjs/sheets-drawing-ui/lib/es/locale/en-US";
import UniverDrawingUIPluginZhCN from "@univerjs/drawing-ui/lib/es/locale/zh-CN";
import UniverDrawingUIPluginEn from "@univerjs/drawing-ui/lib/es/locale/en-US";
import ZhCN from "/@/locale/lang/zh-CN/menu";
import EnUS from "/@/locale/lang/en/menu";
// 插件
import { ToolsReLayoutPlugin } from "./plugins/toolsReLayout";
import {
  AddRangeProtectionFromSheetBarCommand,
  AddRangeProtectionFromToolbarCommand,
  ChangeSheetProtectionFromSheetBarCommand,
  DeleteWorksheetProtectionFormSheetBarCommand,
  PASTE_SPECIAL_MENU_ID,
  RenameSheetOperation,
  SetOnceFormatPainterCommand,
  SetWorksheetColAutoWidthCommand,
  SheetCopyCommand,
  SheetPasteCommand,
  ShowMenuListCommand,
  ViewSheetPermissionFromSheetBarCommand,
} from "@univerjs/sheets-ui";
import { DataColumnPlugin } from "./plugins/cell-data-column/plugin";
// 扩展
import BreaklineExtension from "./extentions/breakline";
import BackgroundExtension from "./extentions/background";
import RowHeaderExtension from "./extentions/rowHeader";
// 单元格渲染
import dataColumnCellRender from "./cell-render/data-column";
// 样式
import "@univerjs/drawing-ui/lib/index.css";
import "@univerjs/presets/lib/styles/preset-sheets-core.css";

import defaultSchema from "./defaultSchema";
import ColumnHeaderExtension from "./extentions/columnHeader";
import {
  SetRangeValuesCommand,
  SetTabColorCommand,
  SetWorksheetHideCommand,
} from "@univerjs/sheets";
import { registerTheme } from "./theme";

import "@univerjs/sheets-hyper-link-ui/lib/index.css";

import "@univerjs/sheets-hyper-link/facade";
import "@univerjs/sheets-hyper-link-ui/facade";

// 隐藏函数
import { unregisterDescriptions } from "./init-helper/formula";
import { showWatermark } from "./init-helper/watermark";
import { SlashHeaderPlugin } from "./plugins/slash-header";
import { syncSubjectName } from "./init-helper/dataSubject";

// 自定义函数
import { functionZhCN, functionEnUS } from "./extentions/custom-formula/locale";
import { functionUser } from "./extentions/custom-formula/formula";
import { FUNCTION_LIST_USER } from "./extentions/custom-formula/description";
import { useChange } from "/@/projects/report-spreadsheet/hooks/useChange";
import { setAutoSave } from "./init-helper/autoSave";
import { watchItemRef } from "./init-helper/itemRef";
import { ReportThemePlugin } from "./plugins/report-theme";
import { currentLocale, localeMap } from "@/projects/report-spreadsheet/utils/locale";

/**
 * 获取需要隐藏的菜单
 * doc: https://docs.univer.ai/zh-CN/guides/sheets/advanced/custom-ui#customizing-menu-items-hiding-menu-items
 * @returns
 */
function getHiddenMenus() {
  return {
    [UndoCommand.id]: {
      hidden: true,
    },
    [RedoCommand.id]: {
      hidden: true,
    },
    [AddRangeProtectionFromToolbarCommand.id]: {
      hidden: true,
    },
    [SetOnceFormatPainterCommand.id]: {
      hidden: true,
    },
    // 内部没有export出来菜单ID
    ["sheet.contextMenu.permission"]: {
      hidden: true,
    },
    // 隐藏函数
    [InsertFunctionOperation.id]: {
      hidden: true,
    },
    // 隐藏图片插入
    [SHEETS_IMAGE_MENU_ID]: {
      hidden: true,
    },
    // footer_tabs 右键菜单
    [RenameSheetOperation.id]: {
      hidden: true,
    },
    [SetTabColorCommand.id]: {
      hidden: true,
    },
    [SetWorksheetHideCommand.id]: {
      hidden: true,
    },
    [ShowMenuListCommand.id]: {
      hidden: true,
    },
    [AddRangeProtectionFromSheetBarCommand.id]: {
      hidden: true,
    },
    [DeleteWorksheetProtectionFormSheetBarCommand.id]: {
      hidden: true,
    },
    [ChangeSheetProtectionFromSheetBarCommand.id]: {
      hidden: true,
    },
    [ViewSheetPermissionFromSheetBarCommand.id]: {
      hidden: true,
    },
    [ToggleShortcutPanelOperation.id]: {
      hidden: true,
    },
    // 格式化
    [SetCurrencyCommand.id]: {
      hidden: true,
    },
    [AddDecimalCommand.id]: {
      hidden: true,
    },
    [SubtractDecimalCommand.id]: {
      hidden: true,
    },
    [SetPercentCommand.id]: {
      hidden: true,
    },
    "sheet.operation.open.numfmt.panel": {
      hidden: true,
    },
    // 复制、粘贴
    [SheetCopyCommand.name]: {
      hidden: true,
    },
    [SheetPasteCommand.name]: {
      hidden: true,
    },
    [PASTE_SPECIAL_MENU_ID]: {
      hidden: true,
    },
    [SetWorksheetColAutoWidthCommand.id]: {
      hidden: true,
    },
  };
}

export async function initSheet({ containerRef, sheetMetadata, reportId }) {
  const { hasChanged } = useChange();
  const { univerAPI, univer } = createUniver({
    locale: localeMap[currentLocale()],
    locales: {
      [LocaleType.ZH_CN]: merge(
        {},
        UniverPresetSheetsCoreZhCN,
        ZhCN,
        UniverSheetsDrawingUIPluginZhCN,
        UniverDrawingUIPluginZhCN,
        functionZhCN,
      ),
      [LocaleType.EN_US]: merge(
        {},
        UniverPresetSheetsCoreEn,
        EnUS,
        UniverSheetsDrawingUIPluginEn,
        UniverDrawingUIPluginEn,
        functionEnUS,
      ),
    },
    // logLevel: LogLevel.VERBOSE,
    theme: defaultTheme,
    presets: [
      UniverSheetsCorePreset({
        container: containerRef.value,
        menu: getHiddenMenus(),
        disableTextFormatAlert: true,
        disableTextFormatMark: true,
        formula: {
          function: functionUser,
          description: FUNCTION_LIST_USER,
        },
      }),
    ],
    plugins: [
      ToolsReLayoutPlugin,
      UniverSheetsDrawingPlugin,
      UniverSheetsDrawingUIPlugin,
      UniverWatermarkPlugin,
      DataColumnPlugin,
      SlashHeaderPlugin,
      ReportThemePlugin,
    ],
  });

  const workbook = univerAPI.createUniverSheet(sheetMetadata || defaultSchema(reportId));

  univerAPI.getHooks().onRendered(() => {
    univerAPI.registerSheetMainExtension(
      workbook.id,
      new BackgroundExtension(),
      new BreaklineExtension(),
    );
    univerAPI.registerSheetRowHeaderExtension(workbook.id, new RowHeaderExtension());
    univerAPI.registerSheetColumnHeaderExtension(workbook.id, new ColumnHeaderExtension());
  });

  univerAPI.getSheetHooks().onCellRender([dataColumnCellRender()]);

  // 拖入字段
  univerAPI.addEvent(univerAPI.Event.Drop, (params) => {
    const { workbook, worksheet, row, column, dataTransfer } = params;
    const fieldId = dataTransfer.getData("fieldId");
    const fieldName = dataTransfer.getData("fieldName");
    const custom = workbook.getCustomMetadata();
    const type = custom.type || "list";

    const injector = univer.__getInjector();
    const commandService = injector.get(ICommandService);
    const range = worksheet.getRange(row, column).getRange();

    commandService.syncExecuteCommand(SetRangeValuesCommand.id, {
      unitId: range.unitId,
      subUnitId: range.subUnitId,
      range,
      value: {
        custom: {
          t: "dataColumn",
          expand: "v",
          v: fieldId,
          label: fieldName,
          leftParentType: "default",
          topParentType: "default",
          dataSetting: {
            type: type == "list" ? "list" : "group",
            groupType: "normal",
          },
        },
        v: fieldName,
      },
    });
  });

  if (sheetMetadata?.custom?.type == "list") {
    // 清单表，禁止新增sheet页
    const permission = univerAPI.getPermission();
    const workbookCreateSheetPermission =
      permission.permissionPointsDefinition.WorkbookCreateSheetPermission;
    const workbookDuplicatePermission =
      permission.permissionPointsDefinition.WorkbookDuplicatePermission;
    // unitId 是工作簿的 id, WorkbookEditablePermission 是权限点位, false 表示该权限不可使用
    permission.setWorkbookPermissionPoint(workbook.id, workbookCreateSheetPermission, false);
    permission.setWorkbookPermissionPoint(workbook.id, workbookDuplicatePermission, false);
  }

  addEventListener(univerAPI);
  watchItemRef(univerAPI, workbook);
  registerTheme(univerAPI);
  unregisterDescriptions(univer);
  showWatermark(univer, workbook);
  await syncSubjectName(workbook);

  hasChanged(workbook.getSnapshot());

  setAutoSave(workbook, reportId);

  return { univerAPI, univer };
}

function addEventListener(univerAPI) {
  univerAPI.onBeforeCommandExecute((command) => {
    console.log(command);
    if (command.id == "sheet.mutation.set-range-values") {
      // 批量设值   // 监听赋值， 修改公式
      const cellValue = command?.params?.cellValue;
      if (cellValue) {
        const row = Object.keys(cellValue)?.[0];
        const col = Object.keys(cellValue[row] || {})?.[0];
        if (col && cellValue[row][col]?.si) {
          //批量修改公式，将公式id转为实际值
          const siMap = new Map(); // 记录所有的初始公式
          const formula = univerAPI.getFormula();
          if (cellValue[row][col].f) {
            // 拖动单元格，快速填充
            for (const i in cellValue) {
              for (const j in cellValue[i]) {
                const item = cellValue[i][j];
                if (item.si && item.f) {
                  siMap[item.si] = {
                    ...item,
                    row: i,
                    col: j,
                  };
                } else if (item.si && !item.f) {
                  const anchor = siMap[item.si];
                  item.f = formula.lexerTreeBuilder.moveFormulaRefOffset(
                    anchor.f,
                    getOffet(j, anchor.col),
                    getOffet(i, anchor.row),
                  );
                }
                delete item.si;
              }
            }
          }
        }
      }
    } else if (command.id == "sheet.operation.set-selections") {
      // 设置选择范围
      const selections = command.params.selections;
      const select = selections[0];
      if (select.range.rangeType !== RANGE_TYPE.NORMAL) {
        // debugger;
        const { worksheet } = univerAPI.getActiveSheet();
        const col = worksheet.getLastColumn();
        const row = worksheet.getLastRow();
        if (select.range.rangeType == RANGE_TYPE.ROW) {
          select.range.endColumn = col;
          if (select.primary) {
            select.primary.endColumn = col;
          }
        } else if (select.range.rangeType == RANGE_TYPE.COLUMN) {
          select.range.endRow = row;
          if (select.primary) {
            select.primary.endRow = row;
          }
        } else if (select.range.rangeType == RANGE_TYPE.ALL) {
          select.range.endColumn = col;
          select.range.endRow = row;
          if (select.primary) {
            select.primary.endColumn = col;
            select.primary.endRow = row;
          }
        }
      }
    }
  });
}

function getOffet(x1, x2) {
  return parseInt(x1) - parseInt(x2);
}
