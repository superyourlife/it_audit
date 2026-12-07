import type { TechRiskDomain } from "./api";

export interface DomainRelationSummary {
  objects: number;
  metrics: number;
  strategies: number;
  ratings: number;
  models: number;
  total: number;
}

export interface DomainStatusPrompt {
  action: "启用" | "停用";
  title: string;
  message: string;
  detail: string;
  targetState: "0" | "1";
}

export interface DomainDeletePrompt {
  blocked: boolean;
  title: string;
  message: string;
  detail: string;
}

export function getDomainRelationSummary(domain: TechRiskDomain): DomainRelationSummary {
  const objects = domain.objectCount || 0;
  const metrics = domain.metricCount || 0;
  const strategies = domain.strategyCount || 0;
  const ratings = domain.ratingCount || 0;
  const models = domain.modelCount || 0;

  return {
    objects,
    metrics,
    strategies,
    ratings,
    models,
    total: objects + metrics + strategies + ratings + models,
  };
}

export function createDomainStatusPrompt(domain: TechRiskDomain): DomainStatusPrompt {
  const stopping = domain.state === "1";
  const action = stopping ? "停用" : "启用";

  return {
    action,
    title: `${action}领域`,
    message: `确认${action}领域「${domain.domainName}」吗？`,
    detail: stopping ? "停用后历史模型和批次仍可查看，但不可新建模型或发起执行。" : "",
    targetState: stopping ? "0" : "1",
  };
}

export function createDomainDeletePrompt(domain: TechRiskDomain): DomainDeletePrompt {
  const relation = getDomainRelationSummary(domain);

  if (relation.total > 0) {
    return {
      blocked: true,
      title: "领域存在关联数据，不能删除",
      message: "请先停用领域，保留历史追溯关系。",
      detail:
        `当前关联：${relation.objects} 个对象、${relation.metrics} 个指标、` +
        `${relation.strategies} 个时间策略、${relation.ratings} 套评级标准、` +
        `${relation.models} 个模型。`,
    };
  }

  return {
    blocked: false,
    title: "确认删除空领域",
    message: `领域「${domain.domainName}」没有关联业务数据，确认永久删除吗？`,
    detail: "",
  };
}
