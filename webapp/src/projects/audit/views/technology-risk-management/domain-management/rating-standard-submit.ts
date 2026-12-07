import { DEFAULT_SCORE_COLORS, normalizeScoreColor } from "../score-color";
import type {
  TechRiskRatingSegment,
  TechRiskRatingStandardAdd,
} from "./api/rating-standard";

export interface RatingStandardSubmitSource
  extends Omit<TechRiskRatingStandardAdd, "segments"> {
  segments: TechRiskRatingSegment[];
}

/** Build the add/modify body with stable ordering and an explicit HEX color on every segment. */
export function buildRatingStandardSubmitBody(
  source: RatingStandardSubmitSource,
): TechRiskRatingStandardAdd {
  const segments = [...source.segments]
    .sort(
      (left, right) =>
        (right.lowerScore ?? -Infinity) - (left.lowerScore ?? -Infinity),
    )
    .map((item, index) => ({
      ...item,
      colorValue:
        normalizeScoreColor(item.colorValue) ||
        DEFAULT_SCORE_COLORS[index % DEFAULT_SCORE_COLORS.length],
      sortNo: index + 1,
    }));
  return { ...source, segments };
}
