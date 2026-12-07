// 渲染器：调整schema，进行节点的过滤、editable、required属性配置
export interface IWorkflowNodeSetting {
  id: string;
  display?: boolean; // 是否可见，不可见节点及其子节点均会被移除
  editable?: boolean; // 是否可编辑，editable为false，将节点的disabled属性设置为true，如果该节点是FormItem，派发到子节点
  required?: boolean; // 是否必填，将节点的required属性设置为对应值
}
