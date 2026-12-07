import type { ICommand, IAccessor, IRange, Workbook } from "@univerjs/core";
import {
  CommandType,
  ICommandService,
  IUndoRedoService,
  IUniverInstanceService,
} from "@univerjs/core";
import {
  DeleteWorksheetRangeThemeStyleCommand,
  DeleteWorksheetRangeThemeStyleMutation,
  getSheetCommandTarget,
  RangeThemeStyle,
  RegisterWorksheetRangeThemeStyleMutation,
  SetWorksheetRangeThemeStyleCommand,
  SetWorksheetRangeThemeStyleMutation,
  SheetRangeThemeService,
  UnregisterWorksheetRangeThemeStyleCommand,
  UnregisterWorksheetRangeThemeStyleMutation,
} from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";
import { themeList } from "../../../theme";

export const StripeOperation: ICommand = {
  id: "report-menu.operation.stripe",
  type: CommandType.OPERATION,
  handler: (accessor: IAccessor, params) => {
    const commandService = accessor.get(ICommandService);
    if (params?.value == "custom") {
      commandService.executeCommand(OtherStripeOperation.id);
    } else {
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const undoRedoService = accessor.get(IUndoRedoService);
      const sheetRangeThemeService = accessor.get(SheetRangeThemeService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return false;
      const custom = target.worksheet.getCustomMetadata();
      const themeName = params?.value;
      const undoParam = {
        unitId: target.unitId,
        subUnitId: target.subUnitId,
        custom: custom?.stripe,
      };
      const redoParam = {
        unitId: target.unitId,
        subUnitId: target.subUnitId,
        custom: {
          name: themeName,
          type: params?.type || "row",
          startRow: params?.startRow || 0,
          startColumn: params?.startColumn || 0,
          firstColor: params?.firstColor,
          secondColor: params?.secondColor,
        },
      };

      const undoMutations: any = [{ id: StripeMutation.id, params: undoParam }];
      const redoMutations: any = [{ id: StripeMutation.id, params: redoParam }];

      if (themeName.startsWith("koca-")) {
        // 预置主题
        const theme = themeList.find((t) => t.name == themeName);
        params!.firstColor = theme?.firstRowColor;
        params!.secondColor = theme?.secondRowColor;
        redoParam.custom.firstColor = theme?.firstRowColor;
        redoParam.custom.secondColor = theme?.secondRowColor;
      } else {
        const rangeTheme = buildRangeTheme(params, themeName);
        const undoParam = {
          unitId: target.unitId,
          themeName,
        };
        const redoParam = {
          unitId: target.unitId,
          themeName,
          rangeThemeStyleJson: rangeTheme.toJson(),
        };

        commandService.syncExecuteCommand(RegisterWorksheetRangeThemeStyleMutation.id, redoParam);
        undoMutations.push({
          id: UnregisterWorksheetRangeThemeStyleMutation.id,
          params: undoParam,
        });
        redoMutations.push({
          id: RegisterWorksheetRangeThemeStyleMutation.id,
          params: redoParam,
        });
      }

      const frange: IRange = {
        startRow: params?.startRow || 0,
        startColumn: params?.startColumn || 0,
        endRow: 10000,
        endColumn: 1000,
      };

      // 先移除旧样式
      const usedTheme = sheetRangeThemeService.getAppliedRangeThemeStyle({
        unitId: target.unitId,
        subUnitId: target.subUnitId,
        range: frange,
      });
      if (usedTheme) {
        const redoparams = {
          unitId: target.unitId,
          subUnitId: target.subUnitId,
          range: frange,
          themeName: usedTheme,
        };
        const undoparams = {
          unitId: target.unitId,
          subUnitId: target.subUnitId,
          range: {
            startRow: custom?.stripe?.startRow || 0,
            startColumn: custom?.stripe?.startColumn || 0,
            endRow: 10000,
            endColumn: 1000,
          },
          themeName: usedTheme,
        };
        redoMutations.push({
          id: DeleteWorksheetRangeThemeStyleMutation.id,
          params: redoparams,
        });
        undoMutations.push({
          id: SetWorksheetRangeThemeStyleMutation.id,
          params: undoparams,
        });
        commandService.executeCommand(DeleteWorksheetRangeThemeStyleMutation.id, redoparams);

        if (!usedTheme?.startsWith("koca-")) {
          // 自定义斑马纹，切换后删除，避免脏数据
          const rangeTheme = buildRangeTheme(custom.stripe, usedTheme);
          const redoParam = {
            unitId: target.unitId,
            themeName: usedTheme,
          };
          const undoParam = {
            unitId: target.unitId,
            themeName: usedTheme,
            rangeThemeStyleJson: rangeTheme.toJson(),
          };
          const result = commandService.syncExecuteCommand(
            UnregisterWorksheetRangeThemeStyleMutation.id,
            redoParam,
          );
          if (result) {
            undoMutations.push({
              id: RegisterWorksheetRangeThemeStyleMutation.id,
              params: undoParam,
            });
            redoMutations.push({
              id: UnregisterWorksheetRangeThemeStyleMutation.id,
              params: redoParam,
            });
          }
        }
      }
      // 再设置新样式
      if (themeName && themeName != "none") {
        const params = {
          unitId: target.unitId,
          subUnitId: target.subUnitId,
          range: frange,
          themeName: themeName,
        };
        commandService.executeCommand(SetWorksheetRangeThemeStyleMutation.id, params);
        undoMutations.push({
          id: DeleteWorksheetRangeThemeStyleMutation.id,
          params,
        });
        redoMutations.push({
          id: SetWorksheetRangeThemeStyleMutation.id,
          params,
        });
      }

      const result = commandService.syncExecuteCommand(StripeMutation.id, redoParam);
      if (!result) {
        return false;
      }

      undoRedoService.pushUndoRedo({
        unitID: target.unitId,
        undoMutations,
        redoMutations,
      });
    }

    return true;
  },
};

export const StripeMutation: ICommand = {
  id: "report-menu.mutation.stripe",
  type: CommandType.MUTATION,
  handler: (accessor: IAccessor, params) => {
    const { custom, unitId, subUnitId } = params;
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const workbook = univerInstanceService.getUnit<Workbook>(unitId);
    if (!workbook) {
      return false;
    }
    const worksheet = workbook.getSheetBySheetId(subUnitId);
    if (!worksheet) {
      return false;
    }
    const oldMeta = worksheet.getCustomMetadata();
    worksheet.setCustomMetadata({
      ...oldMeta,
      stripe: custom,
    });

    return true;
  },
};

export const stripeHandler = (accessor: IAccessor, params) => {
  const univerInstanceService = accessor.get(IUniverInstanceService);
  const commandService = accessor.get(ICommandService);
  const sheetRangeThemeService = accessor.get(SheetRangeThemeService);
  const target = getSheetCommandTarget(univerInstanceService);
  if (!target) return false;
  const custom = target.worksheet.getCustomMetadata();
  const themeName = params?.value;
  if (themeName.startsWith("koca-")) {
    // 预置主题
    const theme = themeList.find((t) => t.name == themeName);
    params.firstColor = theme?.firstRowColor;
    params.secondColor = theme?.secondRowColor;
  }
  target.worksheet.setCustomMetadata({
    ...custom,
    stripe: {
      name: themeName,
      type: params.type || "row",
      startRow: params.startRow || 0,
      startColumn: params.startColumn || 0,
      firstColor: params.firstColor,
      secondColor: params.secondColor,
    },
  });

  const frange: IRange = {
    startRow: params.startRow || 0,
    startColumn: params.startColumn || 0,
    endRow: 10000,
    endColumn: 1000,
  };
  // 先移除旧样式
  const usedTheme = sheetRangeThemeService.getAppliedRangeThemeStyle({
    unitId: target.workbook.getUnitId(),
    subUnitId: target.worksheet.getSheetId(),
    range: frange,
  });
  if (usedTheme) {
    commandService.executeCommand(DeleteWorksheetRangeThemeStyleCommand.id, {
      unitId: target.workbook.getUnitId(),
      subUnitId: target.worksheet.getSheetId(),
      range: frange,
      themeName: usedTheme,
    });

    if (!usedTheme.startsWith("koca-")) {
      // 自定义斑马纹，切换后删除，避免脏数据
      commandService.syncExecuteCommand(UnregisterWorksheetRangeThemeStyleCommand.id, {
        unitId: target.workbook.getUnitId(),
        themeName: usedTheme,
      });
    }
  }
  // 再设置新样式
  if (themeName != "none") {
    commandService.executeCommand(SetWorksheetRangeThemeStyleCommand.id, {
      unitId: target.workbook.getUnitId(),
      subUnitId: target.worksheet.getSheetId(),
      range: frange,
      themeName: themeName,
    });
  }
};

export const UNIVER_SHEET_STRIPE_DIALOG_ID = "UNIVER_SHEET_STRIPE_DIALOG_ID";
export const OtherStripeOperation: ICommand = {
  id: "report-menu.operation.other-strape",
  type: CommandType.COMMAND,
  handler(accessor) {
    const univerInstanceService = accessor.get(IUniverInstanceService);
    const target = getSheetCommandTarget(univerInstanceService);
    if (!target) return false;

    const dialogService = accessor.get(IDialogService);

    dialogService.open({
      id: UNIVER_SHEET_STRIPE_DIALOG_ID,
      title: { title: "menu.stripe" },
      children: { label: { name: "StripeSetting", props: { accessor } } },
      width: 600,
      destroyOnClose: true,
      onClose: () => dialogService.close(UNIVER_SHEET_STRIPE_DIALOG_ID),
    });

    return true;
  },
};

function buildRangeTheme(params, themeName) {
  // 注册主题
  const theme: any = {};
  if (params?.type == "row") {
    if (params?.secondColor) {
      theme.firstRowStyle = {
        bg: {
          rgb: params?.secondColor,
        },
      };
    }
    if (params?.firstColor) {
      theme.secondRowStyle = {
        bg: {
          rgb: params?.firstColor,
        },
      };
    }
  } else {
    if (params?.firstColor) {
      theme.secondColumnStyle = {
        bg: {
          rgb: params?.firstColor,
        },
      };
    }
    if (params?.secondColor) {
      theme.firstColumnStyle = {
        bg: {
          rgb: params?.secondColor,
        },
      };
    }
  }

  return new RangeThemeStyle(themeName, theme);
}
