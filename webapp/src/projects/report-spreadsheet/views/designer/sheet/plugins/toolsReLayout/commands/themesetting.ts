import type { ICommand, IAccessor } from "@univerjs/core";
import {
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
  ObjectMatrix,
  sequenceExecute,
} from "@univerjs/core";
import {
  getSheetCommandTarget,
  SetRangeValuesMutation,
  SheetInterceptorService,
  SheetsSelectionsService,
} from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";

export const UNIVER_SHEET_THEME_SETTING_DIALOG_ID = "UNIVER_SHEET_THEME_SETTING_DIALOG_ID";
export const ThemeSettingOperation: ICommand = {
  id: "report-menu.operation.theme-setting",
  type: CommandType.OPERATION,
  handler: async (accessor: IAccessor) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const dialogService = accessor.get(IDialogService);

    dialogService.open({
      id: UNIVER_SHEET_THEME_SETTING_DIALOG_ID,
      title: { title: "menu.themeSetting" },
      children: { label: { name: "PickTheme", props: { accessor } } },
      width: 600,
      destroyOnClose: true,
      onClose: () => dialogService.close(UNIVER_SHEET_THEME_SETTING_DIALOG_ID),
    });

    return true;
  },
};

export const ThemePickOperation: ICommand = {
  id: "report-menu.operation.theme-pick",
  type: CommandType.OPERATION,
  handler: (accessor: IAccessor, params: any) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    const sheetInterceptorService = accessor.get(SheetInterceptorService);
    const commandService = accessor.get(ICommandService);
    const undoRedoService = accessor.get(IUndoRedoService);
    if (!target) return false;
    const custom = target.workbook.getCustomMetadata();

    const undoMutations = [
      {
        id: ThemeSettingMutation.id,
        params: { theme: custom?.theme },
      },
    ];
    const redoMutations = [
      {
        id: ThemeSettingMutation.id,
        params: {
          theme: params.value,
        },
      },
    ];

    const result = commandService.executeCommand(ThemeSettingMutation.id, {
      theme: params.value,
    });
    if (!result) {
      return false;
    }

    const { undos, redos } = sheetInterceptorService.onCommandExecute({
      id: ThemePickOperation.id,
      params: { ...params, unitId: target.unitId, subUnitId: target.subUnitId },
    });

    sequenceExecute([...redos], commandService);

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations: [...undoMutations, ...undos],
      redoMutations: [...redoMutations, ...redos],
    });

    return true;
  },
};

export const ThemeSettingMutation: ICommand = {
  id: "report-menu.mutation.theme-setting",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor, params: any) => {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;
    const custom = target.workbook.getCustomMetadata();
    target.workbook.setCustomMetadata({
      ...custom,
      ...params,
    });
    return true;
  },
};

export const ThemeCellBlockOperation: ICommand = {
  id: "report-menu.operation.theme-cell-block",
  type: CommandType.COMMAND,
  handler: (accessor: IAccessor, params: any) => {
    const selectionManagerService = accessor.get(SheetsSelectionsService);
    let range = params?.range;
    if (!range) {
      range = selectionManagerService.getCurrentLastSelection()?.range;
    }
    if (!range) {
      return false;
    }
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    const commandService = accessor.get(ICommandService);
    const sheetInterceptorService = accessor.get(SheetInterceptorService);
    const undoRedoService = accessor.get(IUndoRedoService);
    if (!target) return false;

    const oldCellValue = new ObjectMatrix({});
    const newCellValue = new ObjectMatrix({});
    const { worksheet } = target;
    const modifyS = !!params.style;
    for (let r = range.startRow; r <= range.endRow; r++) {
      for (let c = range.startColumn; c <= range.endColumn; c++) {
        const cell = worksheet.getCell(r, c);
        oldCellValue.setValue(
          r,
          c,
          modifyS
            ? {
                s: cell?.s,
                custom: cell?.custom || null,
              }
            : {
                custom: cell?.custom || null,
              },
        );

        newCellValue.setValue(
          r,
          c,
          modifyS
            ? {
                s: params.style,
                custom: {
                  ...cell?.custom,
                  theme: params.label,
                },
              }
            : {
                custom: {
                  ...cell?.custom,
                  theme: params.label,
                },
              },
        );
      }
    }

    const undoMutations = [
      {
        id: SetRangeValuesMutation.id,
        params: {
          unitId: target.unitId,
          subUnitId: target.subUnitId,
          cellValue: oldCellValue.getMatrix(),
        },
      },
    ];

    const redoParams = {
      unitId: target.unitId,
      subUnitId: target.subUnitId,
      cellValue: newCellValue.getMatrix(),
    };

    const redoMutations = [
      {
        id: SetRangeValuesMutation.id,
        params: redoParams,
      },
    ];

    const result = commandService.executeCommand(SetRangeValuesMutation.id, redoParams);
    if (!result) {
      return false;
    }

    const { undos, redos } = sheetInterceptorService.onCommandExecute({
      id: ThemeCellBlockOperation.id,
      params: { ...params, unitId: target.unitId, subUnitId: target.subUnitId },
    });

    sequenceExecute([...redos], commandService);

    undoRedoService.pushUndoRedo({
      unitID: target.unitId,
      undoMutations: [...undoMutations, ...undos],
      redoMutations: [...redoMutations, ...redos],
    });

    return true;
  },
};
