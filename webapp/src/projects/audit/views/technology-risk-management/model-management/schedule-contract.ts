import type {
  TechRiskRunScope,
  TechRiskSchedule,
  TechRiskScheduleRequest,
  TechRiskScheduleResponse,
  TechRiskScheduleSave,
} from "./types";
import { sameScopeRule } from "./run-scope-contract";

export function fromScheduleResponse(row: TechRiskScheduleResponse): TechRiskSchedule {
  return {
    id: row.id,
    modelId: row.modelId,
    modelName: row.modelName,
    name: row.scheduleName,
    timeStrategyId: row.timeStrategyId,
    timeStrategyName: row.timeStrategyName,
    period: row.periodType,
    firstRunTime: row.firstRunTime,
    nextRunTime: row.nextRunTime,
    enabled: row.enabledFlag === "1",
    revision: row.revision,
    scopeId: row.scopeId,
    scope: {
      type: row.scope.type,
      categoryIds: [...row.scope.categoryIds],
      sceneIds: [...row.scope.sceneIds],
      objectCount: 0,
    },
  };
}

export function toScheduleSaveRequest(value: TechRiskScheduleSave): TechRiskScheduleRequest {
  return {
    id: value.id,
    modelId: value.modelId,
    scheduleName: value.name,
    timeStrategyId: value.timeStrategyId,
    periodType: value.period,
    firstRunTime: value.firstRunTime,
    scope: {
      type: value.scope.type,
      categoryIds: [...value.scope.categoryIds],
      sceneIds: [...value.scope.sceneIds],
      objectCount: value.scope.objectCount,
    },
    revision: value.revision,
  };
}

export function isScheduleSaveAllowed(
  scope: TechRiskRunScope,
  originalScope?: Pick<TechRiskRunScope, "type" | "categoryIds" | "sceneIds">,
): boolean {
  return scope.objectCount > 0 || Boolean(originalScope && sameScopeRule(scope, originalScope));
}
