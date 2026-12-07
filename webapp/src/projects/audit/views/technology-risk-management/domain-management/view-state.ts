export type DomainModuleView =
  | "objects"
  | "metrics"
  | "strategies"
  | "summaryStrategies"
  | "ratings";
export type DomainManagementView = "list" | "detail" | DomainModuleView;
export interface DomainManagementState {
  view: DomainManagementView;
  domainId: string;
}
export interface ModelManagementLocation {
  path: string;
  query: { domainId: string };
}
export const DOMAIN_MODULES = [
  { key: "objects", title: "对象管理", mode: "component" },
  { key: "metrics", title: "指标管理", mode: "component" },
  { key: "strategies", title: "时间策略", mode: "component" },
  { key: "summaryStrategies", title: "汇总策略", mode: "component" },
  { key: "ratings", title: "评级标准", mode: "component" },
  { key: "models", title: "模型管理", mode: "route" },
] as const;
export function createDomainManagementState(): DomainManagementState {
  return { view: "list", domainId: "" };
}
export function enterDomain(state: DomainManagementState, domainId: string): void {
  state.domainId = domainId;
  state.view = "detail";
}
export function openDomainModule(state: DomainManagementState, view: DomainModuleView): void {
  state.view = view;
}
export function backDomainView(state: DomainManagementState): void {
  if (state.view === "detail") {
    state.view = "list";
    state.domainId = "";
    return;
  }
  state.view = "detail";
}
export function createModelManagementLocation(domainId: string): ModelManagementLocation {
  return {
    path: "/audit/views/technology-risk-management/model-management/index",
    query: { domainId },
  };
}
