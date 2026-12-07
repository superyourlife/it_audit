export type FormInfo = {
  formId: string;
  formKey: string;
  formType: number;
  formName: string;
  formMetaInfo: string;
  processInstanceId: string;
  processInstanceName: string;
  businessKey: string;
  formDatas: Record<string, any>;
  activityId: string;
  canRevocation: boolean;
  alias: {
    ccAlias: string;
    vetoAlias: string;
    completeAlias: string;
    assistAlias: string;
    rejectAlias: string;
    handoverAlias: string;
    rollbackAlias: string;
    revokeAlias: string;
    beforeAddSignAlias: string;
    freeFlowAlias: string;
  };
  activityConfig: any;
  processInstanceInfo: any;
  processDefinitionInfo: {
    processDefinitionKey: string;
    processDefinitionId: string;
  };
  id: string;
  userId: string;
  name: string;
  commentId: string;
  comment: string;
  assist: boolean;
  // 驳回：重新按顺序走流程 ｜ 跳转到驳回节点 ｜ 自定义跳转节点
  rejectStrategy:
    | "submitInOrder"
    | "submit2OriginActivity"
    | "submit2InputActivity";
  // 退回到上个节点/退回到指定节点
  rollbackStrategy: "rollback2last" | "rollback2InputActivity";
  rollbackSpecificActivity: [];
  countersignStrategy: string;
  canComplete: boolean;
  nextNewTaskExecutor: string;
  modifyTask: {
    canModifyTask: boolean;
    taskConfigs: any[];
  };
  canFreeFlow: boolean;
  startFlag: boolean;
  cc: boolean;
  veto: boolean;
  handover: boolean;
  assisted: boolean;
  rejected: boolean;
  beforeAddSign: boolean;
  complete: boolean;
};
