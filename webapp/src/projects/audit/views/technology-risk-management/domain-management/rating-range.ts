import type { TechRiskRatingSegment } from "./api/rating-standard";

export function formatRatingRange(segment: TechRiskRatingSegment): string {
  const lowerBracket = segment.lowerInclusive ? "[" : "(";
  const upperBracket = segment.upperInclusive ? "]" : ")";
  const lower = segment.lowerScore == null ? "-∞" : String(segment.lowerScore);
  const upper = segment.upperScore == null ? "+∞" : String(segment.upperScore);
  return `${segment.gradeName} ${lowerBracket}${lower},${upper}${upperBracket}`;
}

export function validateRatingSegments(segments: TechRiskRatingSegment[]): string | null {
  if (segments.length === 0) return "请至少配置一个评级分段";
  for (const segment of segments) {
    const gradeName = segment.gradeName.trim() || "未命名";
    // 空下限和空上限是明确业务语义：分别代表 -∞ 与 +∞，不能包含无穷边界。
    if (segment.lowerScore == null && segment.lowerInclusive)
      return `分段 ${gradeName}：负无穷边界必须选择不包含`;
    if (segment.upperScore == null && segment.upperInclusive)
      return `分段 ${gradeName}：正无穷边界必须选择不包含`;
    if (segment.lowerScore == null || segment.upperScore == null) continue;
    if (segment.lowerScore > segment.upperScore)
      return `分段 ${gradeName}：得分下限不能大于得分上限`;
    if (
      segment.lowerScore === segment.upperScore &&
      (!segment.lowerInclusive || !segment.upperInclusive)
    )
      return `分段 ${gradeName}：相同上下限时必须同时包含边界`;
  }

  const sorted = [...segments].sort((left, right) =>
    (left.lowerScore ?? -Infinity) - (right.lowerScore ?? -Infinity),
  );
  for (let index = 0; index < sorted.length; index += 1) {
    const current = sorted[index];
    if (current.lowerScore == null && index !== 0)
      return `分段 ${current.gradeName}：负无穷只能作为最低档的得分下限`;
    if (current.upperScore == null && index !== sorted.length - 1)
      return `分段 ${current.gradeName}：正无穷只能作为最高档的得分上限`;
  }
  for (let index = 1; index < sorted.length; index += 1) {
    const previous = sorted[index - 1];
    const current = sorted[index];
    const previousUpper = previous.upperScore ?? Infinity;
    const currentLower = current.lowerScore ?? -Infinity;
    if (
      previousUpper > currentLower ||
      (previousUpper === currentLower && previous.upperInclusive && current.lowerInclusive)
    )
      return `分段 ${previous.gradeName} 与 ${current.gradeName} 的得分区间重叠，请调整边界包含方式`;
    if (
      previousUpper < currentLower ||
      (previousUpper === currentLower && !previous.upperInclusive && !current.lowerInclusive)
    )
      return `分段 ${previous.gradeName} 与 ${current.gradeName} 的得分区间不连续，请调整上下限`;
  }
  return null;
}
