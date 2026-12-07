import type {
  TechRiskTimeStrategy,
  TechRiskTimeStrategyFixedMode,
  TechRiskTimeStrategyHandler,
  TechRiskTimeStrategyType,
} from "./api/time-strategy";

export function formatTimeStrategyValue(
  strategy: TechRiskTimeStrategy,
  handlers: TechRiskTimeStrategyHandler[] = [],
): string {
  if (strategy.strategyType === "DYNAMIC") {
    const handlerCode = strategy.handlerCode;
    if (!handlerCode) return "—";
    const displayName = handlers.find((item) => item.beanName === handlerCode)?.displayName;
    return displayName ? `${displayName}（${handlerCode}）` : handlerCode;
  }
  if (strategy.fixedMode === "RANGE")
    return `${strategy.startTime || "—"} ~ ${strategy.endTime || "—"}`;
  return strategy.timePoint || "—";
}

export function formatTimeStrategyMode(
  strategyType: TechRiskTimeStrategyType,
  fixedMode?: TechRiskTimeStrategyFixedMode,
): string {
  if (strategyType === "DYNAMIC") return "动态计算";
  return fixedMode === "RANGE" ? "时间范围" : "固定时间点";
}
