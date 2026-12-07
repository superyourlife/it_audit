import type { TechRiskRunFilter } from "./types";

export type ModelManagementView = 'list' | 'editor' | 'manual' | 'schedule' | 'batches' | 'batch' | 'object';
export interface ModelManagementState { view: ModelManagementView; domainId: string; modelId: string; batchId: string; objectId: string; scheduleId: string; }
export type ModelManagementRouteQuery = Record<string, string | string[] | null | undefined>;
export function createLatestRequestGuard(): { next: () => number; isCurrent: (requestId: number) => boolean } {
  let latestRequestId = 0;
  return {
    next: () => ++latestRequestId,
    isCurrent: (requestId) => requestId === latestRequestId,
  };
}
export function createModelManagementState(domainId = ''): ModelManagementState { return { view: 'list', domainId, modelId: '', batchId: '', objectId: '', scheduleId: '' }; }
const MODEL_MANAGEMENT_VIEWS = new Set<ModelManagementView>(['list', 'editor', 'manual', 'schedule', 'batches', 'batch', 'object']);
function queryString(value: ModelManagementRouteQuery[string]): string { return Array.isArray(value) ? String(value[0] || '') : String(value || ''); }
export function syncModelManagementState(state: ModelManagementState, query: ModelManagementRouteQuery): void {
  const view = queryString(query.view) as ModelManagementView;
  state.domainId = queryString(query.domainId);
  state.modelId = queryString(query.modelId);
  state.batchId = queryString(query.batchId);
  state.objectId = queryString(query.objectId);
  state.scheduleId = queryString(query.scheduleId);
  state.view = MODEL_MANAGEMENT_VIEWS.has(view) ? view : 'list';
}
export function createModelManagementNavigationQuery(state: ModelManagementState, view: ModelManagementView, extra: Record<string, string | undefined> = {}): Record<string, string | undefined> {
  return { domainId: state.domainId || undefined, modelId: state.modelId || undefined, scheduleId: state.scheduleId || undefined, view, metaopen: 'single', ...extra };
}
export function createRunBatchFilter(modelId = '', domainId = '', scheduleId = '', versionId = ''): TechRiskRunFilter {
  return {
    modelId: modelId || undefined,
    domainId: domainId || undefined,
    scheduleId: scheduleId || undefined,
    versionId: versionId || undefined,
  };
}
export function openModelView(state: ModelManagementState, view: ModelManagementView, modelId = '', domainId?: string): void {
  state.view = view;
  state.modelId = modelId;
  if (domainId !== undefined) state.domainId = domainId;
}
export function backToModelList(state: ModelManagementState): void { state.view = 'list'; state.modelId = ''; state.batchId='';state.objectId='';state.scheduleId=''; }
