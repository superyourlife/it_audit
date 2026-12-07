import {
  Disposable,
  ICommandInfo,
  Inject,
  IUniverInstanceService,
  ObjectMatrix,
  Tools,
  UniverInstanceType,
  Workbook,
} from "@univerjs/core";
import { SheetInterceptorService } from "@univerjs/sheets";
import { getReferenceMoveParams } from "./utils/ref-range-param";
import {
  getFormulaReferenceMoveUndoRedo,
  getParentCellData,
  IParentItem,
} from "./utils/ref-range-formula";
import { deserializeRange } from "./utils/reference";
import { getNewRangeByMoveParam } from "./utils/ref-range-move";
import {
  generateStringWithSequence,
  LexerTreeBuilder,
  sequenceNodeType,
} from "@univerjs/engine-formula";
import { ParamsType } from "../../../../utils/param";
import { cloneDeep } from "lodash-es";

/**
 * 行列变化后，修改单元格引用
 */
export class UpdateParentCellController extends Disposable {
  constructor(
    @IUniverInstanceService private readonly _univerInstanceService: IUniverInstanceService,
    @Inject(SheetInterceptorService) private _sheetInterceptorService: SheetInterceptorService,
    @Inject(LexerTreeBuilder) private readonly _lexerTreeBuilder: LexerTreeBuilder,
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
    const result = getReferenceMoveParams(workbook, command);

    if (result) {
      // 获取有单元格引用的数据
      const oldParentData = getParentCellData(workbook);

      // 计算移动后的单元格引用
      const { newParentData } = this._getParentReferenceMoveInfo(oldParentData, result);

      // 计算移动后的单元格坐标
      const { undos, redos } = getFormulaReferenceMoveUndoRedo(
        oldParentData,
        newParentData,
        result,
      );

      return {
        undos,
        redos,
      };
    }

    return {
      undos: [],
      redos: [],
    };
  }

  private _getParentReferenceMoveInfo(parentData, parentReferenceMoveParam) {
    if (!Tools.isDefine(parentData)) return { newParentData: {}, oldParentData: {} };
    const newParentData = new ObjectMatrix({});

    const matrixData = new ObjectMatrix(parentData);

    matrixData.forValue((row, col, parentCellItem: IParentItem) => {
      const { leftParentCell, topParentCell, hyperlink, condition } = parentCellItem;
      let newL = "";
      let newT = "";
      if (leftParentCell) {
        const { range } = deserializeRange(leftParentCell);
        newL = getNewRangeByMoveParam(range, parentReferenceMoveParam);
      }
      if (topParentCell) {
        const { range } = deserializeRange(topParentCell);
        newT = getNewRangeByMoveParam(range, parentReferenceMoveParam);
      }
      let hyperlinkFlag = false;
      const newHyperlink = hyperlink?.map((h) => {
        const { args } = h;
        const newArgs = args?.map((arg) => {
          const { type, v } = arg;
          if (type == ParamsType.EXPR && v) {
            const newExpr = this._getNewExprByMoveParam(v, parentReferenceMoveParam);
            if (newExpr.shouldModify) {
              hyperlinkFlag = newExpr.shouldModify;
              return {
                ...arg,
                v: newExpr.expr,
              };
            }
          }
          return {
            ...arg,
          };
        });
        return {
          ...h,
          args: newArgs,
        };
      });
      let conditionFlag = false;
      const newCondition = condition?.map((c) => {
        const { rule } = c;
        const newExpr = this._getNewExprByMoveParam(rule.expr, parentReferenceMoveParam);
        if (newExpr.shouldModify) {
          conditionFlag = newExpr.shouldModify;
          return {
            ...c,
            rule: {
              ...rule,
              expr: newExpr.expr,
            },
          };
        }
        return cloneDeep(c);
      });
      if (newL || newT || hyperlinkFlag || conditionFlag) {
        newParentData.setValue(row, col, {
          ...parentCellItem,
          leftParentCell: newL,
          topParentCell: newT,
          hyperlink: newHyperlink,
          condition: newCondition,
        });
      }
    });

    return {
      newParentData: newParentData.getMatrix(),
    };
  }

  private _getNewExprByMoveParam(expr, parentReferenceMoveParam) {
    const sequenceNodes = this._lexerTreeBuilder.sequenceNodesBuilder(expr);

    if (sequenceNodes == null) {
      return {
        shouldModify: false,
        expr,
      };
    }
    let shouldModify = false;
    for (let i = 0, len = sequenceNodes.length; i < len; i++) {
      const node = sequenceNodes[i];

      if (typeof node === "string") {
        continue;
      }

      const { token, nodeType } = node;
      if (nodeType !== sequenceNodeType.REFERENCE) {
        continue;
      }

      const { range } = deserializeRange(token);
      let newRefString = getNewRangeByMoveParam(range, parentReferenceMoveParam);

      if (newRefString != null) {
        sequenceNodes[i] = {
          ...node,
          token: newRefString,
        };
        shouldModify = true;
      }
    }

    if (!shouldModify) {
      return { shouldModify, expr };
    }

    return { shouldModify, expr: generateStringWithSequence(sequenceNodes) };
  }
}
