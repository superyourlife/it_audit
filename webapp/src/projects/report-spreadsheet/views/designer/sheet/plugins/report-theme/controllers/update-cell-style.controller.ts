import {
  Disposable,
  ICommandInfo,
  Inject,
  IUniverInstanceService,
  UniverInstanceType,
  Workbook,
} from "@univerjs/core";
import {
  ISetRangeValuesMutationParams,
  SetRangeValuesMutation,
  SheetInterceptorService,
} from "@univerjs/sheets";
import { ThemePickOperation } from "../../toolsReLayout/commands/themesetting";
import { getThemeCellData, updateCellStyle } from "./utils";
import { presetThemes } from "../../../theme";

/**
 * 行列变化后，修改单元格引用
 */
export class UpdateCellStyleController extends Disposable {
  constructor(
    @IUniverInstanceService private readonly _univerInstanceService: IUniverInstanceService,
    @Inject(SheetInterceptorService) private _sheetInterceptorService: SheetInterceptorService,
  ) {
    super();
    this._commandExecutedListener();
  }

  private _commandExecutedListener() {
    this.disposeWithMe(
      this._sheetInterceptorService.interceptCommand({
        getMutations: (command) => this._getUpdateParentCell(command),
      }),
    );
  }

  private _getUpdateParentCell(command: ICommandInfo) {
    const workbook = this._univerInstanceService.getCurrentUnitOfType<Workbook>(
      UniverInstanceType.UNIVER_SHEET,
    );

    if (!workbook) {
      return {
        undos: [],
        redos: [],
      };
    }

    // 获取变化参数
    const result = getThemeParam(command);

    if (result) {
      // 获取跟随主题样式的单元格
      const theme = presetThemes.find((t) => t.themeName == result.value);
      if (!theme) {
        return {
          undos: [],
          redos: [],
        };
      }
      const oldThemeCellData = getThemeCellData(workbook);

      const { oldCellValue, newCellValue } = updateCellStyle(oldThemeCellData, theme);

      const redoInsertSlashHeaderImageParams: ISetRangeValuesMutationParams = {
        unitId: result.unitId,
        subUnitId: result.sheetId,
        cellValue: newCellValue,
      };

      const redoMutation = {
        id: SetRangeValuesMutation.id,
        params: redoInsertSlashHeaderImageParams,
      };

      const undoSetRangeValuesMutationParams: ISetRangeValuesMutationParams = {
        subUnitId: result.sheetId,
        unitId: result.unitId,
        cellValue: oldCellValue,
      };
      const undoMutation = {
        id: SetRangeValuesMutation.id,
        params: undoSetRangeValuesMutationParams,
      };
      return {
        redos: [redoMutation],
        undos: [undoMutation],
      };
    }

    return {
      undos: [],
      redos: [],
    };
  }
}

export function getThemeParam(command) {
  const { id, params } = command;
  let result: any = null;
  if (id == ThemePickOperation.id) {
    // 报表主题切换
    result = {
      unitId: params.unitId,
      sheetId: params.subUnitId,
      value: params.value,
    };
  }
  return result;
}
