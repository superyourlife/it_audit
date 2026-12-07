import type { TechRiskScoreRuleDraft } from "./types";

/** Preserve the current row order and rewrite consecutive execution priorities. */
export function normalizeRuleOrder(
  rules: TechRiskScoreRuleDraft[],
): TechRiskScoreRuleDraft[] {
  return rules.map((rule, ruleIndex) => ({ ...rule, sortNo: ruleIndex + 1 }));
}

/** Move one scoring rule by one slot and rewrite its execution priority. */
export function moveRule(
  rules: TechRiskScoreRuleDraft[],
  index: number,
  offset: -1 | 1,
): TechRiskScoreRuleDraft[] {
  const target = index + offset;
  if (index < 0 || index >= rules.length || target < 0 || target >= rules.length) {
    return normalizeRuleOrder(rules);
  }
  const moved = [...rules];
  [moved[index], moved[target]] = [moved[target], moved[index]];
  return normalizeRuleOrder(moved);
}
