import {
  Disposable,
  ICellData,
  ICommandInfo,
  Inject,
  IUniverInstanceService,
  ObjectMatrix,
  UniverInstanceType,
  Workbook,
} from "@univerjs/core";
import {
  ISetRangeValuesMutationParams,
  SetRangeValuesMutation,
  SheetInterceptorService,
} from "@univerjs/sheets";
import { getDataColumnParam } from "./utils/data-column-param";

export interface ICellDataSetting {
  type: "list" | "group" | "summary";
  groupType?: "normal" | "adjacent-continuous" | "custom";
  summaryType?: "sum" | "average" | "max" | "min" | "count";
}

//  报表类型切换，修改数据列数据设置类型
export class UpdateDataColumnController extends Disposable {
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
        getMutations: (command) => this._getUpdateDataColumn(command),
      }),
    );
  }

  private _getUpdateDataColumn(command: ICommandInfo) {
    const workbook = this._univerInstanceService.getCurrentUnitOfType<Workbook>(
      UniverInstanceType.UNIVER_SHEET,
    );

    if (!workbook) {
      return {
        undos: [],
        redos: [],
      };
    }

    const result = getDataColumnParam(command);

    if (result) {
      const { data, oldData } = getDataColumnData(workbook);

      const redoDataColumnParams: any = {
        unitId: result.unitId,
        subUnitId: result.sheetId,
        cellValue: data,
      };

      const redoMutation = {
        id: SetRangeValuesMutation.id,
        params: redoDataColumnParams,
      };

      const undoSetRangeValuesMutationParams: ISetRangeValuesMutationParams = {
        subUnitId: result.sheetId,
        unitId: result.unitId,
        cellValue: oldData,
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

function getDataColumnData(workbook) {
  const worksheet = workbook.getActiveSheet();
  const cellMatrix = worksheet.getCellMatrix();
  const dataColumnData = new ObjectMatrix<Nullable<ICellData>>({});
  const oldDataColumnData = new ObjectMatrix<Nullable<ICellData>>({});
  cellMatrix.forValue((r, c, cell) => {
    const custom = cell?.custom || {};
    const { t, dataSetting } = custom;
    if (t == "dataColumn" && dataSetting?.type !== "list") {
      oldDataColumnData.setValue(r, c, {
        custom,
      });
      dataColumnData.setValue(r, c, {
        custom: {
          ...custom,
          dataSetting: {
            type: "list",
          },
        },
      });
    }
  });
  return { data: dataColumnData.getMatrix(), oldData: oldDataColumnData.getMatrix() };
}
