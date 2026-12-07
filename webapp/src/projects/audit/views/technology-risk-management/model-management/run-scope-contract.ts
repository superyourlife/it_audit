import { withCurrentObjectCount } from "./object-scope";
import type {
  TechRiskRunScope,
  TechRiskRunSubmit,
  TechRiskSceneOption,
  TechRiskScopeResponse,
} from "./types";

function normalizedIdSet(ids: string[]): string[] {
  return [...new Set(ids.map((id) => id.trim()).filter(Boolean))].sort();
}

export function sameScopeRule(
  scope: TechRiskRunScope,
  original: Pick<TechRiskRunScope, "type" | "categoryIds" | "sceneIds">,
): boolean {
  if (scope.type !== original.type) return false;
  if (scope.type === "ALL") return true;
  const currentIds = scope.type === "CATEGORY" ? scope.categoryIds : scope.sceneIds;
  const originalIds = original.type === "CATEGORY" ? original.categoryIds : original.sceneIds;
  return (
    JSON.stringify(normalizedIdSet(currentIds)) === JSON.stringify(normalizedIdSet(originalIds))
  );
}

export function cloneScopeResponse(scope: TechRiskScopeResponse): TechRiskScopeResponse {
  return {
    ...scope,
    categoryIds: [...scope.categoryIds],
    sceneIds: [...scope.sceneIds],
  };
}

export function toEditableRunScope(
  scope: TechRiskScopeResponse,
  categories: TechRiskSceneOption[],
  scenes: TechRiskSceneOption[],
  totalObjectCount: number,
): TechRiskRunScope {
  return withCurrentObjectCount(
    {
      type: scope.type,
      categoryIds: scope.categoryIds,
      sceneIds: scope.sceneIds,
      objectCount: 0,
    },
    scenes,
    totalObjectCount,
    categories,
  );
}

export function buildRunRequest(
  form: TechRiskRunSubmit,
  originalScope?: TechRiskScopeResponse,
): TechRiskRunSubmit {
  const request: TechRiskRunSubmit = {
    modelId: form.modelId,
    versionId: form.versionId,
    timeStrategyId: form.timeStrategyId,
    scope: {
      type: form.scope.type,
      categoryIds: [...form.scope.categoryIds],
      sceneIds: [...form.scope.sceneIds],
      objectCount: form.scope.objectCount,
    },
    remark: form.remark,
  };
  if (originalScope && sameScopeRule(form.scope, originalScope)) {
    request.scopeId = originalScope.id;
  }
  return request;
}

export function isRunSubmitAllowed(
  form: TechRiskRunSubmit,
  originalScope: TechRiskScopeResponse | undefined,
  runningBatchId: string,
): boolean {
  if (runningBatchId || !form.versionId || !form.timeStrategyId) return false;
  return (
    form.scope.objectCount > 0 || Boolean(originalScope && sameScopeRule(form.scope, originalScope))
  );
}

export function runConfirmationMessage(
  trial: boolean,
  form: TechRiskRunSubmit,
  originalScope?: TechRiskScopeResponse,
): string {
  if (form.scope.objectCount <= 0 && originalScope && sameScopeRule(form.scope, originalScope)) {
    return trial
      ? "确认按原范围重新解析当前有效对象并试跑吗？"
      : "确认按原范围重新解析当前有效对象并立即执行吗？";
  }
  return trial
    ? `确认试跑最多 ${Math.min(10, form.scope.objectCount)} 个对象吗？`
    : `确认立即执行 ${form.scope.objectCount} 个对象吗？`;
}
