import { Disposable, ICellData, IMutationInfo, ObjectMatrix, Tools } from "@univerjs/core";
import {
  ICellDataWithSpanInfo,
  ICopyPastePayload,
  ISheetClipboardHook,
  ISheetClipboardService,
  ISheetDiscreteRangeLocation,
  virtualizeDiscreteRanges,
} from "@univerjs/sheets-ui";
import { SetRangeValuesMutation } from "@univerjs/sheets";
import { genId } from "../services/clipboard/copy-content-cache";

//  复制粘贴时，拷贝custom属性
export class SheetCopyPasteController extends Disposable {
  constructor(
    @ISheetClipboardService private readonly _sheetClipboardService: ISheetClipboardService,
  ) {
    super();
    this._init();
  }

  _init() {
    this.disposeWithMe(this._sheetClipboardService.addClipboardHook(this._initPastingHook()));
  }

  private _initPastingHook(): ISheetClipboardHook {
    return {
      id: "sheet-paste-custom",
      isDefaultHook: true,

      onPasteCells(
        pasteFrom: ISheetDiscreteRangeLocation,
        pasteTo: ISheetDiscreteRangeLocation,
        data: ObjectMatrix<ICellDataWithSpanInfo>,
        payload: ICopyPastePayload,
      ) {
        return getSetCellValueMutations(pasteTo, pasteFrom, data);
      },
    };
  }
}

/**
 *
 * @param pasteTo
 * @param pasteFrom
 * @param matrix
 * @param accessor
 */
export function getSetCellValueMutations(
  pasteTo: ISheetDiscreteRangeLocation,
  pasteFrom: Nullable<ISheetDiscreteRangeLocation>,
  matrix: ObjectMatrix<ICellDataWithSpanInfo>,
) {
  const { unitId, subUnitId, range } = pasteTo;
  const redoMutationsInfo: IMutationInfo[] = [];
  const undoMutationsInfo: IMutationInfo[] = [];
  const { mapFunc } = virtualizeDiscreteRanges([range]);
  const valueMatrix = new ObjectMatrix<ICellData>();
  const oldValueMatrix = new ObjectMatrix<ICellData>();

  matrix.forValue((row, col, value) => {
    const { row: realRow, col: realCol } = mapFunc(row, col);

    valueMatrix.setValue(realRow, realCol, {
      custom: resetIndex(value.custom),
    });
    oldValueMatrix.setValue(realRow, realCol, {
      custom: null,
    });
  });
  // set cell value and style
  const setValuesMutation: any = {
    unitId,
    subUnitId,
    cellValue: Tools.deepClone(valueMatrix.getMatrix()),
  };

  redoMutationsInfo.push({
    id: SetRangeValuesMutation.id,
    params: setValuesMutation,
  });

  // undo
  const undoSetValuesMutation: any = {
    unitId,
    subUnitId,
    cellValue: Tools.deepClone(oldValueMatrix.getMatrix()),
  };

  undoMutationsInfo.push({
    id: SetRangeValuesMutation.id,
    params: undoSetValuesMutation,
  });
  return {
    undos: undoMutationsInfo,
    redos: redoMutationsInfo,
  };
}

/**
 * 重置ci，hi
 * @param custom
 */
function resetIndex(custom) {
  if (custom) {
    if (custom.hyperlink) {
      custom.hyperlink = custom.hyperlink?.map((h) => {
        return {
          ...h,
          hi: genId(),
        };
      });
    }
    if (custom.condition) {
      custom.condition = custom.condition?.map((c) => {
        return {
          ...c,
          ci: genId(),
        };
      });
    }
    if (custom.uid) {
      custom.uid = genId();
    }
  }
  return custom;
}
