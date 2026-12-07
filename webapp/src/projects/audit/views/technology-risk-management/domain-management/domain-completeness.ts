export type DomainCompletenessKey = "objects" | "metrics" | "strategies" | "ratings" | "models";

export interface DomainCompletenessSource {
  objectCount?: number;
  metricCount?: number;
  strategyCount?: number;
  defaultTimeStrategyId?: string;
  ratingCount?: number;
  modelCount?: number;
}

export interface DomainCompletenessMissingItem {
  key: DomainCompletenessKey;
  label: string;
}

export interface DomainCompleteness {
  percent: number;
  missing: DomainCompletenessMissingItem[];
}

interface DomainCompletenessCheck extends DomainCompletenessMissingItem {
  completed: boolean;
}

export function calculateDomainCompleteness(source: DomainCompletenessSource): DomainCompleteness {
  const checks: DomainCompletenessCheck[] = [
    { key: "objects", label: "对象", completed: (source.objectCount || 0) > 0 },
    { key: "metrics", label: "指标", completed: (source.metricCount || 0) > 0 },
    {
      key: "strategies",
      label: "默认时间策略",
      completed: (source.strategyCount || 0) > 0 && Boolean(source.defaultTimeStrategyId),
    },
    { key: "ratings", label: "评级标准", completed: (source.ratingCount || 0) > 0 },
    { key: "models", label: "有效模型", completed: (source.modelCount || 0) > 0 },
  ];
  const completedCount = checks.filter((item) => item.completed).length;

  return {
    percent: Math.round((completedCount / checks.length) * 100),
    missing: checks.filter((item) => !item.completed).map(({ key, label }) => ({ key, label })),
  };
}
