import { FormulaReferenceMoveType, IFormulaReferenceMoveParam } from "./ref-range-formula";
import { Direction, IRange } from "@univerjs/core";
import { ErrorType, serializeRange } from "@univerjs/engine-formula";
import {
  EffectRefRangId,
  handleDeleteRangeMoveLeft,
  handleDeleteRangeMoveUp,
  handleInsertCol,
  handleInsertRangeMoveDown,
  handleInsertRangeMoveRight,
  handleInsertRow,
  handleIRemoveCol,
  handleIRemoveRow,
  runRefRangeMutations,
} from "@univerjs/sheets";

export function getNewRangeByMoveParam(
  unitRange: IRange,
  parentReferenceMoveParam: IFormulaReferenceMoveParam,
) {
  const { type, range } = parentReferenceMoveParam;
  let newRange: Nullable<IRange> = null;

  if (range != null) {
    if (type === FormulaReferenceMoveType.InsertRow) {
      const operators = handleInsertRow(
        {
          id: EffectRefRangId.InsertRowCommandId,
          params: { range, unitId: "", subUnitId: "", direction: Direction.DOWN },
        },
        unitRange,
      );

      const result = runRefRangeMutations(operators, unitRange);

      if (result == null) {
        return;
      }

      newRange = {
        ...unitRange,
        ...result,
      };
    } else if (type === FormulaReferenceMoveType.InsertColumn) {
      const operators = handleInsertCol(
        {
          id: EffectRefRangId.InsertColCommandId,
          params: { range, unitId: "", subUnitId: "", direction: Direction.RIGHT },
        },
        unitRange,
      );

      const result = runRefRangeMutations(operators, unitRange);

      if (result == null) {
        return;
      }

      newRange = {
        ...unitRange,
        ...result,
      };
    } else if (type === FormulaReferenceMoveType.RemoveRow) {
      const operators = handleIRemoveRow(
        {
          id: EffectRefRangId.RemoveRowCommandId,
          params: { range },
        },
        unitRange,
      );

      const result = runRefRangeMutations(operators, unitRange);

      if (result == null) {
        return ErrorType.REF;
      }

      newRange = {
        ...unitRange,
        ...result,
      };
    } else if (type === FormulaReferenceMoveType.RemoveColumn) {
      const operators = handleIRemoveCol(
        {
          id: EffectRefRangId.RemoveColCommandId,
          params: { range },
        },
        unitRange,
      );

      const result = runRefRangeMutations(operators, unitRange);

      if (result == null) {
        return ErrorType.REF;
      }

      newRange = {
        ...unitRange,
        ...result,
      };
    } else if (type === FormulaReferenceMoveType.DeleteMoveLeft) {
      const operators = handleDeleteRangeMoveLeft(
        {
          id: EffectRefRangId.DeleteRangeMoveLeftCommandId,
          params: { range },
        },
        unitRange,
      );

      const result = runRefRangeMutations(operators, unitRange);

      if (result == null) {
        return ErrorType.REF;
      }

      newRange = {
        ...unitRange,
        ...result,
      };
    } else if (type === FormulaReferenceMoveType.DeleteMoveUp) {
      const operators = handleDeleteRangeMoveUp(
        {
          id: EffectRefRangId.DeleteRangeMoveUpCommandId,
          params: { range },
        },
        unitRange,
      );

      const result = runRefRangeMutations(operators, unitRange);

      if (result == null) {
        return ErrorType.REF;
      }

      newRange = {
        ...unitRange,
        ...result,
      };
    } else if (type === FormulaReferenceMoveType.InsertMoveDown) {
      const operators = handleInsertRangeMoveDown(
        {
          id: EffectRefRangId.InsertRangeMoveDownCommandId,
          params: { range },
        },
        unitRange,
      );

      const result = runRefRangeMutations(operators, unitRange);

      if (result == null) {
        return;
      }

      newRange = {
        ...unitRange,
        ...result,
      };
    } else if (type === FormulaReferenceMoveType.InsertMoveRight) {
      const operators = handleInsertRangeMoveRight(
        {
          id: EffectRefRangId.InsertRangeMoveRightCommandId,
          params: { range },
        },
        unitRange,
      );

      const result = runRefRangeMutations(operators, unitRange);

      if (result == null) {
        return;
      }

      newRange = {
        ...unitRange,
        ...result,
      };
    }
  }

  if (newRange == null) {
    return;
  }

  return serializeRange(newRange);
}
