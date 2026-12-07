export const OPERATION_ITEM_MAP = {
  // 批准
  complete: ["comment"],
  // 自由跳转
  jump: ["comment"],
  // 否决
  veto: ["comment"],
  // 移交
  handover: ["comment", "delegateUserId"],
  // 协助
  assist: ["comment", "assistant"],
  // 退回
  rollback: ["comment"],
  // 驳回
  reject: ["comment"],
  // 向前加签
  beforeAddSign: ["signUsers", "comment"],
  // 向后加签
  afterAddSign: ["signUsers", "comment"],
  // 抄送
  cc: ["ccUserIds", "ccComment"],
  // 自定义节点
  freeFlow: ["newActivityName", "assignee"],
  // 修改节点处理人
  modifyTaskAssignee: ["modifyTaskAssignee"],
};

export const OPERATION_LABEL_SUFFIX = {
  rollback2last: "上一个节点",
  rollback2InputActivity: "自定义节点",
  submitInOrder: "重新按顺序走流程",
  submit2OriginActivity: "跳转回当前节点",
  submit2InputActivity: "自定义节点",
};

export const MSG_OP = {
  REQUIRED: "required",
  OPTIONAL: "optional",
  SKIP: "skip",
};

export const ExtCfgOperationMap = {
  rollbackStrategy: "rollback",
  rejectStrategy: "reject",
  canComplete: "complete",
  canFreeFlow: "freeFlow",
  afterAddSign: "afterAddSign",
};
