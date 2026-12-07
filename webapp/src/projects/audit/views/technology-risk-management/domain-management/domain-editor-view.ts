export interface DomainEditorView {
  title: "新建领域" | "编辑领域";
  direction: "rtl";
  size: "34%";
  layout: "single-column";
  gridTemplateColumns: "minmax(0, 1fr)";
  descriptionControl: "input";
  controlWidth: "100%";
  strategyDisabled: boolean;
  strategyPlaceholder: string;
}

export function createDomainEditorView(editing: boolean): DomainEditorView {
  return {
    title: editing ? "编辑领域" : "新建领域",
    direction: "rtl",
    size: "34%",
    layout: "single-column",
    gridTemplateColumns: "minmax(0, 1fr)",
    descriptionControl: "input",
    controlWidth: "100%",
    strategyDisabled: !editing,
    strategyPlaceholder: editing ? "请选择默认时间策略" : "创建领域后配置",
  };
}
