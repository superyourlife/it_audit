import type { IRange } from "@univerjs/core";
import { RANGE_TYPE } from "@univerjs/core";

export class ParentCellRangeCollection {
  private _ranges: IRange[] = [];

  public addRange(range: IRange) {
    if (
      range.rangeType === RANGE_TYPE.COLUMN ||
      range.rangeType === RANGE_TYPE.ROW ||
      range.rangeType === RANGE_TYPE.ALL
    ) {
      return;
    }

    this._ranges.push(range);
  }

  getRanges() {
    return this._ranges;
  }

  reset() {
    this._ranges = [];
  }
}
