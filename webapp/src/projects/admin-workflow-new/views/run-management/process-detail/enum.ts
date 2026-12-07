import ApiList from "/@/projects/admin-workflow-new/url.config";
/**
 * cc: 抄送
 * rollbackStrategy: 回退
 * handover: 移交
 * assist: 协助
 * rejectStrategy: 驳回
 * veto: 否决
 * canRevocation: 撤回
 */
export const operateBtnMap = {
  handover: {
    label: "移交",
    aliasKey: "handoverAlias",
  },
  assist: {
    label: "协助",
    aliasKey: "assistAlias",
  },
  rollbackStrategy: {
    label: "回退",
    aliasKey: "rollbackAlias",
  },
  rejectStrategy: {
    label: "驳回",
    aliasKey: "rejectAlias",
  },
  // veto: {
  //   label: "否决",
  //   aliasKey: "vetoAlias",
  // },
};

export const submitUrlMap = {
  // 同意
  agree: {
    api: ApiList.completeTask,
    method: "post",
  },
  // 抄送
  cc: {
    api: ApiList.cc,
    method: "get",
  },
  // 否决
  veto: {
    api: ApiList.veto,
    method: "post",
  },
  // 协助
  assist: {
    api: ApiList.assist,
    method: "post",
  },
  // 移交
  handover: {
    api: ApiList.handover,
    method: "post",
  },
  // 回退
  rollbackStrategy: {
    api: ApiList.rollback,
    method: "post",
  },
  // 驳回
  rejectStrategy: {
    api: "",
    method: "post",
  },
};
