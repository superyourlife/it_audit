export const OPERATION_SET = [
  {
    key: "complete",
    text: "批准",
    icon: "kui-icon-check",
    aliasKey: "completeAlias",
  },
  {
    key: "veto",
    text: "否决",
    type: "",
    icon: "kui-icon-close",
    class: "veto-button",
    aliasKey: "vetoAlias",
  },
  {
    key: "assist",
    text: "协助",
    type: "",
    icon: "kui-icon-member-set",
    aliasKey: "assistAlias",
  },
  {
    key: "handover",
    text: "移交",
    type: "",
    icon: "kui-icon-member-set",
    aliasKey: "handoverAlias",
  },
  {
    key: "reject",
    text: "驳回",
    type: "",
    icon: "kui-icon-closepage",
    aliasKey: "rejectAlias",
  },
  {
    key: "rollback",
    text: "退回",
    type: "",
    icon: "kui-icon-left",
    aliasKey: "rollbackAlias",
  },
  {
    key: "beforeAddSign",
    text: "向前加签",
    type: "",
    icon: "kui-icon-member-set",
    aliasKey: "beforeAddSignAlias",
  },
  {
    key: "afterAddSign",
    text: "向后加签",
    type: "",
    icon: "kui-icon-member-set",
    aliasKey: "beforeAddSignAlias",
  },
  {
    key: "cc",
    text: "抄送",
    type: "",
    icon: "kui-icon-promotion",
    aliasKey: "ccAlias",
  },
  {
    key: "freeFlow",
    text: "自定义节点",
    type: "",
    icon: "kui-icon-member-set",
    aliasKey: "freeFlowAlias",
  },
  {
    key: "jump",
    text: "自由跳转",
    type: "",
    icon: "kui-icon-member-set",
    aliasKey: "jumpAlias",
  },
];

export const OPERATION_KET_SET = OPERATION_SET.map((item) => item.key);

export const OPERATION_CONFIG = {
  externalOperateKeys: ["veto", "complete"],
};
