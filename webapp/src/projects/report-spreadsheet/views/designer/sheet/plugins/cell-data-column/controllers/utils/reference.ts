import { Tools, IRange } from "@univerjs/core";
export function deserializeRange(refString: string) {
  const grid = singleReferenceToGrid(refString);
  const row = grid.row;
  const column = grid.column;
  const range: IRange = {
    startRow: row,
    startColumn: column,
    endRow: row,
    endColumn: column,
  };

  return {
    range,
  };
}

const $ROW_REGEX = /[^0-9]/g;
const $COLUMN_REGEX = /[^A-Za-z]/g;
export function singleReferenceToGrid(refBody: string) {
  const row = Number.parseInt(refBody.replace($ROW_REGEX, "")) - 1;
  const column = Tools.ABCatNum(refBody.replace($COLUMN_REGEX, ""));

  return {
    row,
    column,
  };
}
