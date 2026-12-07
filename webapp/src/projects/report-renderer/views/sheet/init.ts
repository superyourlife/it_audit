import { createUniver, defaultTheme, LocaleType, merge } from "@univerjs/presets";
import { UniverSheetsCorePreset } from "@univerjs/presets/preset-sheets-core";
import UniverPresetSheetsCoreZhCN from "@univerjs/presets/preset-sheets-core/locales/zh-CN";
import UniverPresetSheetsCoreEn from "@univerjs/presets/preset-sheets-core/locales/en-US";
import { UniverWatermarkPlugin } from "@univerjs/watermark";
import { ComponentManager, IDialogService } from "@univerjs/ui";

import {
  CopySheetCommand,
  SetTabColorCommand,
  SetWorksheetHideCommand,
  ToggleGridlinesCommand,
} from "@univerjs/sheets";
import {
  AddRangeProtectionFromSheetBarCommand,
  ChangeSheetProtectionFromSheetBarCommand,
  DeleteWorksheetProtectionFormSheetBarCommand,
  RemoveSheetConfirmCommand,
  RenameSheetOperation,
  ShowMenuListCommand,
  ViewSheetPermissionFromSheetBarCommand,
} from "@univerjs/sheets-ui";
import { IRenderManagerService } from "@univerjs/engine-render";
// 国际化
import UniverSheetsDrawingUIPluginZhCN from "@univerjs/sheets-drawing-ui/lib/es/locale/zh-CN";
import UniverSheetsDrawingUIPluginEn from "@univerjs/sheets-drawing-ui/lib/es/locale/en-US";
import UniverDrawingUIPluginZhCN from "@univerjs/drawing-ui/lib/es/locale/zh-CN";
import UniverDrawingUIPluginEn from "@univerjs/drawing-ui/lib/es/locale/en-US";
import ZhCN from "/@/locale/lang/zh-CN/menu";
import en from "/@/locale/lang/en/menu";
// 扩展
import BackgroundExtension from "/@/projects/report-spreadsheet/views/designer/sheet/extentions/background";
// 样式
import "@univerjs/drawing-ui/lib/index.css";
import "@univerjs/presets/lib/styles/preset-sheets-core.css";

// 链接
import { UniverSheetsHyperLinkPlugin } from "@univerjs/sheets-hyper-link";
import { UniverSheetsHyperLinkUIPlugin } from "@univerjs/sheets-hyper-link-ui";
import SheetsHyperLinkUIZhCN from "@univerjs/sheets-hyper-link-ui/locale/zh-CN";

import "@univerjs/sheets-hyper-link-ui/lib/index.css";

import "@univerjs/sheets-hyper-link/facade";
import "@univerjs/sheets-hyper-link-ui/facade";
import { useHyperlinkStoreWithOut } from "../../store/modules/Hyperlink";
import { uid } from "/@/projects/report-spreadsheet/views/designer/utils/uid";
import ConditionPopup from "/@/projects/report-renderer/views/components/condition-popup";
import { ElMessage } from "element-plus";
import { teleportVueComponent } from "/@/projects/report-spreadsheet/views/designer/sheet/utils";
import SignatureExtension from "./extentions/signature";
import { showWatermark } from "@/projects/report-spreadsheet/views/designer/sheet/init-helper/watermark";
import { useTooltipStoreWithOut } from "../../store/modules/Tooltip";
import { getCalcDeps, getHoverCellPosition } from "../utils";
import { localeMap } from "@/projects/report-spreadsheet/utils/locale";
import { currentLocale } from "@/projects/report-spreadsheet/utils/locale";

export function initSheet({ containerRef, sheetMetadata, showFooter }) {
  const store = useHyperlinkStoreWithOut();
  const tipStore = useTooltipStoreWithOut();
  const { univerAPI, univer } = createUniver({
    locale: localeMap[currentLocale()],
    locales: {
      [LocaleType.ZH_CN]: merge(
        {},
        UniverPresetSheetsCoreZhCN,
        ZhCN,
        UniverSheetsDrawingUIPluginZhCN,
        UniverDrawingUIPluginZhCN,
        SheetsHyperLinkUIZhCN,
      ),
      [LocaleType.EN_US]: merge(
        {},
        UniverPresetSheetsCoreEn,
        en,
        UniverSheetsDrawingUIPluginEn,
        UniverDrawingUIPluginEn,
      ),
    },
    theme: defaultTheme,
    presets: [
      UniverSheetsCorePreset({
        container: containerRef.value,
        header: false,
        toolbar: false,
        footer: showFooter, // 设置底部工具栏
        hyperlink: true,
        menu: {
          [ToggleGridlinesCommand.id]: {
            hidden: true,
          },
          [RemoveSheetConfirmCommand.id]: {
            hidden: true,
          },
          [CopySheetCommand.id]: {
            hidden: true,
          },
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
        },
        disableTextFormatAlert: true,
        disableTextFormatMark: true,
      }),
    ],
    plugins: [UniverWatermarkPlugin, UniverSheetsHyperLinkPlugin, UniverSheetsHyperLinkUIPlugin],
  });

  const workbook = univerAPI.createUniverSheet(sheetMetadata);

  const permission = univerAPI.getPermission();
  permission.setPermissionDialogVisible(false); // 隐藏权限弹窗
  const workbookEditablePermission =
    permission.permissionPointsDefinition.WorkbookEditablePermission;
  permission.setWorkbookPermissionPoint(workbook.id, workbookEditablePermission, false); // 禁止编辑

  univerAPI.getHooks().onRendered(() => {
    univerAPI.registerSheetMainExtension(workbook.id, new BackgroundExtension());
    univerAPI.registerSheetMainExtension(workbook.id, new SignatureExtension());
    showConditionDialog(sheetMetadata, univer);
    hideFreezeLine(univerAPI, workbook);
  });

  // 单元格点击事件
  univerAPI.addEvent(univerAPI.Event.CellClicked, (params) => {
    const { worksheet, row, column } = params;
    const cell = worksheet.getSheet().getCell(row, column);
    if (cell.hyperlink?.length == 1) {
      store.setVisible(false);
      store.openLink(cell.hyperlink[0]);
    } else if (cell.hyperlink?.length > 1) {
      store.setPosition(params.position.endX, params.position.endY);
      store.setHyperlink(cell.hyperlink);
      store.setVisible(true);
    } else {
      store.setVisible(false);
    }
  });

  //单元格hover事件 CellHover
  univerAPI.addEvent(univerAPI.Event.CellPointerMove, (params) => {
    const { worksheet, row, column, event } = params;
    const cell = worksheet.getSheet().getCell(row, column);
    if (cell.tips) {
      const { currentRender, skeletonParam } = getCalcDeps(
        univerAPI._injector,
        workbook,
        worksheet,
      )!;
      const { position } = getHoverCellPosition(
        currentRender,
        workbook,
        worksheet,
        skeletonParam,
        event.offsetX,
        event.offsetY,
      )!;
      tipStore.setPosition(position?.endX, position?.endY);
      tipStore.setTooltip(cell.tips);
      tipStore.setVisible(true);
    } else {
      tipStore.setVisible(false);
    }
  });

  showWatermark(univer, workbook);

  return { univerAPI, univer, unitId: workbook.id };
}

function showConditionDialog(sheetMetadata, univer) {
  const injector = univer.__getInjector();
  const componentManager = injector.get(ComponentManager);
  componentManager.register(
    "ConditionPopup",
    teleportVueComponent(ConditionPopup, sheetMetadata.id),
    {
      framework: "vue3",
    },
  );
  const dialogService = injector.get(IDialogService);
  const condition = sheetMetadata.custom.conditionPopup;
  condition?.forEach((c) => {
    if (c.popupStyle == "message") {
      ElMessage({
        type: c.type || "info",
        message: c.popupContent,
        dangerouslyUseHTMLString: true,
      });
    } else if (c.popupStyle == "dialog") {
      const id = uid(16);
      dialogService.open({
        id,
        title: { title: c.label },
        children: {
          label: {
            name: "ConditionPopup",
            props: { content: c.popupContent, accessor: injector, dialogId: id },
          },
        },
        width: 800,
        destroyOnClose: true,
        onClose: () => dialogService.close(id),
      });
    }
  });
}

// 隐藏冻结线

function hideFreezeLine(univerAPI, workbook) {
  // 获取当前工作表的场景
  const renderManagerService = univerAPI._injector.get(IRenderManagerService);

  // 获取当前活动单元的unitId
  const unitId = workbook?.getId();

  if (unitId) {
    // 通过unitId获取渲染器
    const renderObject = renderManagerService.getRenderById(unitId);

    // 获取Scene实例
    const scene = renderObject?.scene;

    if (scene) {
      // 现在您可以使用scene实例了
      console.log('Scene实例:', scene);
      // 获取冻结线对象
      const rowFreezeHeaderRect = scene.getObject('__SpreadsheetFreezeRowHeaderName__');
      const rowFreezeMainRect = scene.getObject('__SpreadsheetFreezeRowMainName__');
      const columnFreezeHeaderRect = scene.getObject('__SpreadsheetFreezeColumnHeaderName__');
      const columnFreezeMainRect = scene.getObject('__SpreadsheetFreezeColumnMainName__');

      // 修改样式
      if (rowFreezeHeaderRect) {
        rowFreezeHeaderRect.setProps({
          fill: 'RGBA(0,0,0,0.04)',      // 修改填充颜色
        });
      }

      if (rowFreezeMainRect) {
        rowFreezeMainRect.setProps({
          fill: 'RGBA(0,0,0,0.04)',      // 修改填充颜色
        });
      }
      if (columnFreezeHeaderRect) {
        columnFreezeHeaderRect.setProps({
          fill: 'RGBA(0,0,0,0.04)',      // 修改填充颜色
        });
      }
      if (columnFreezeMainRect) {
        columnFreezeMainRect.setProps({
          fill: 'RGBA(0,0,0,0.04)',      // 修改填充颜色
        });
      }
    }
  }

}
