/**
 *  默认属性配置，即每个节点对应属性盘里面应当有哪些表单项
 *  属性propertyPackages中的项对应./propertyFormItems.tsx表单项的name
 */
export const propertyPackages = [
  {
    type: "GLOBAL",
    description: "",
    propertyPackages: [
      "process_idpackage",
      "namepackage",
      "processSolutionUserLinkValuepackage",
      "processInstanceIdGenerateStragypackage",
      "privilegeUserpackage", // 特权人
      "repeatSkipStrategypackage", // 身份重复策略
      "customizeHandlerpackage", // 自定义处理人
      "proc_inst_name_settingspackage", // 流程实例名称生成规则
      "notificationConfigpackage",
      // "global_form_package",
      // "global_finish_task_package",
      // "global_add_index_package",
      // "global_custom_key_package",
      // 'global_task_listener_package', --找不到
      // 'global_delay_data_package', --找不到
      // 'global_countersign_package', --找不到
      // "global_start_callback_package",
      // "global_run_callback_package",
      // "global_end_callback_package",
      // 'global_other_callback_package', --找不到
      // "global_complete_alias_package",
      // "global_veto_alias_package",
      // "global_cc_alias_package",
      // "global_assist_alias_package",
      // "global_reject_alias_package",
      // "global_handover_alias_package",
      // "global_rollback_alias_package",
      // "global_revoke_alias_package",
      // "process_authorpackage",
      "messagedefinitionspackage",
      "completeFirstUserTaskpackage", //是否完成第一个用户任务

      "bizProcessStartCallbackpackage", //业务流程启动回调接口
      "bizProcessEndCallbackpackage", //业务流程结束回调接口
      // "biz_node_run_callbackpackage", //业务流程运行时回调接口
      "bizNodeRunDefaultCallbackpackage", //业务流程节点扭转默认回调接口
      "draftSaveCallbackConfigpackage", // 草稿相关的回调接口
      "draftDelCallbackConfigpackage", // 草稿相关的回调接口
      // "insertBizIndexDatapackage", //是否添加业务索引数据
      // "bizIndexDataKeyspackage", //bizIndexData 中的一些自定义 key 设置，多个 key 按照逗号分隔
      "defaultFormIdpackage", //全局默认表单
      "completeAliaspackage", //完成任务别名
      "vetoAliaspackage", //否决别名
      "ccAliaspackage", //抄送别名
      "assistAliaspackage", //协助别名
      "rejectAliaspackage", //驳回别名
      "handoverAliaspackage", //移交别名
      "rollbackAliaspackage", //回退别名
      "revokeAliaspackage", //撤回别名
      "beforeAddSignAliaspackage", // 向前加签别名
      "freeFlowAliaspackage",
    ],
    hiddenPropertyPackages: [
      // 'documentationpackage',
      // 'process_versionpackage',
      // 'process_namespacepackage',
      // 'executionlistenerspackage',
      // 'eventlistenerspackage',
      // 'signaldefinitionspackage',
    ],
    roles: [],
  },
  {
    type: "START",
    title: "开始",
    description: "",
    propertyPackages: [
      "overrideidpackage",
      "namepackageUnnecessary",
      "initiatorpackage",
      "formpropertiespackage",
    ],
    hiddenPropertyPackages: [
      // 'documentationpackage',
      // 'formkeydefinitionpackage',
    ],
    roles: ["sequence_start", "Startevents_all", "StartEventsMorph", "all"],
  },
  {
    type: "END",
    title: "结束",
    description: "",
    propertyPackages: ["overrideidpackage", "namepackageUnnecessary", "documentationpackage"],
    hiddenPropertyPackages: [],
    roles: ["EndEventsMorph", "sequence_end", "all"],
  },
  {
    type: "NODE-MANUAL",
    title: "人工节点",
    name: "人工节点",
    description: "",
    propertyPackages: [
      "overrideidpackage", // ID
      "namepackage", // 名称
      "formkeydefinitionpackage", //表单标识
      "usertaskassignmentpackage", //完成人
      "taskAssignStrategypackage", // 任务分配策略
      "repeatSkipStrategyAlias",
      // "vetopackage", // 否决
      // "ccpackage", // 抄送
      // "cc_user_scope_package", // 选择抄送人
      // // "cc_userspackage", // 抄送人员信息
      // "assistpackage", // 协助
      // // "assistuserspackage", // 选择协助人（旧）
      // "assist_user_scope_package", // 选择协助人（新）
      // "rejectpackage", // 驳回
      // "handoverpackage", // 移交
      // "handover_user_scope_package", // 选择移交人
      // "rollbackpackage", // 回退
      // // "rollback_specific_activitypackage", // 回退节点：回退到指定节点时 指定节点配置
      // "countersignpackage", // 会签
      // "countersign_grouppackage", // 会签分组
      // "countersign_min_complete_numberpackage", // 会签选择人数： 最少完成人数 时，设置的完成人数
      // "countersign_custom_expressionpackage", // 会签选择表达式： 自定义条件 时，设置的表达式
      // "revokepackage", // 撤销
      // "before_addsign_package", // 向前加签
      // "before_addsign_user_scope_package", // 向前加签人
      // "freeFlowpackage",
      "operationspackage", //节点按钮配置包
      // "timeoutpackage", //超时处理
      "timeouthandlerpackage", //设置超时
      "callbackConfigpackage", // 节点扭转回调接口回调配置
      "biz_node_run_callbackpackage", // 节点扭转回调接口(beanType:6),这里 前端只能小写
      // "custom_configpackage", // 自定义配置
      // "assign_exppackage", // 驳回
      // "before_addsignpackage", // 向前加签
      // "form_permissionspackage", // 数据权限

      // "formpropertiespackage", // 流程变量
      // "biz_node_run_callback_package", // 运行时回调接口

      // "ccpackage", // 抄送
      // "handoverpackage", // 移交
      // "rollbackpackage", // 退回
      // "assistpackage", // 协助
      // "rejectpackage", // 驳回
      // "countersignpackage", // 会签
      // "revoke_package", // 撤回
      // "veto_package", // 否决

      // "custom_configpackage", // 自定义配置

      // 'multiinstance_typepackage', // 多实例类型
      // 'multiinstance_cardinalitypackage', // 基数 ---多实例类型
      // 'multiinstance_collectionpackage', // 集合 ---多实例类型
      // 'multiinstance_variablepackage', // 变量 ---多实例类型
      // 'multiinstance_conditionpackage', // 完成条件 ---多实例类型

      // 'duedatedefinitionpackage', //到期的日期 --
      // 'tasklistenerspackage', //任务监听器 --
      // 'prioritydefinitionpackage', // 优先级
      "prelistenerpackage", // 前置监听
      "postlistenerpackage", // 后置监听
      "canModifyAssigneeTaskIdpackage", // 可修改完成人的节点
      "notificationConfigpackage", // 推送通知
      // 'assistuserspackage', // 协助人 --协助
      // 'countersign_group_package', // 分组会签 --会签
      // 'countersign_custom_expression_package', // 自定义表达式 --会签
      // 'countersign_min_complete_number_package', // 最少完成人数 --会签
    ],
    hiddenPropertyPackages: [
      // 'documentationpackage', //说明
      // 'asynchronousdefinitionpackage', //异步
      // 'exclusivedefinitionpackage', // 排它性
      // 'executionlistenerspackage', //执行监听器
      // 'isforcompensationpackage', // 作为修正
      // 'prioritydefinitionpackage', // 优先级
    ],
    roles: ["Activity", "sequence_start", "sequence_end", "ActivitiesMorph", "all"],
  },
  {
    type: "NODE-DRAFT",
    title: "起草节点",
    description: "",
    propertyPackages: [
      "overrideidpackage", // ID
      "namepackage", // 名称
      "formkeydefinitionpackage", //表单标识
      "rejectCanVetopackage", // 退回驳回等后可废弃
      "biz_node_run_callbackpackage", // 节点扭转回调接口(beanType:6),这里 前端只能小写
      // 'assistuserspackage', // 协助人 --协助
      // 'countersign_group_package', // 分组会签 --会签
      // 'countersign_custom_expression_package', // 自定义表达式 --会签
      // 'countersign_min_complete_number_package', // 最少完成人数 --会签
    ],
    hiddenPropertyPackages: [
      // 'documentationpackage', //说明
      // 'asynchronousdefinitionpackage', //异步
      // 'exclusivedefinitionpackage', // 排它性
      // 'executionlistenerspackage', //执行监听器
      // 'isforcompensationpackage', // 作为修正
      // 'prioritydefinitionpackage', // 优先级
    ],
    roles: ["Activity", "sequence_start", "sequence_end", "ActivitiesMorph", "all"],
  },
  {
    type: "NODE-AUTO",
    title: "自动节点",
    propertyPackages: [
      "overrideidpackage",
      "namepackage",
      // "multiinstance_typepackage",
      // "multiinstance_cardinalitypackage",
      // "multiinstance_collectionpackage",
      // "multiinstance_variablepackage",
      // "multiinstance_conditionpackage",
      "expressiontypepackage",
      "servicetaskclasspackage",
      "servicetaskexpressionpackage",
      "servicetaskdelegateexpressionpackage",
      "servicetaskfieldspackage",
      "servicetaskresultvariablepackage",
      "documentationpackage",
    ],
    hiddenPropertyPackages: [
      "asynchronousdefinitionpackage",
      "exclusivedefinitionpackage",
      "isforcompensationpackage",
    ],
    roles: ["Activity", "sequence_start", "sequence_end", "ActivitiesMorph", "all"],
  },
  {
    type: "SUB-PROCESS",
    title: "子流程",
    description: "",
    propertyPackages: [
      "overrideidpackage",
      "namepackage",
      "callactivitycalledelementpackage",
      // "documentationpackage",
      // "asynchronousdefinitionpackage",
      // "exclusivedefinitionpackage",
      // "multiinstance_typepackage",
      // "multiinstance_cardinalitypackage",
      // "multiinstance_collectionpackage",
      // "multiinstance_variablepackage",
      // "multiinstance_conditionpackage",
      // "istransactionpackage",
    ],
    hiddenPropertyPackages: [],
    roles: ["Activity", "sequence_start", "sequence_end", "all"],
  },
  {
    type: "BRANCH-CONDITIONAL",
    title: "条件分支",
    description: "",
    propertyPackages: ["overrideidpackage", "namepackage"],
    hiddenPropertyPackages: [
      "documentationpackage",
      "asynchronousdefinitionpackage",
      "exclusivedefinitionpackage",
      "sequencefloworderpackage",
    ],
    roles: ["sequence_start", "GatewaysMorph", "sequence_end", "all"],
  },
  {
    type: "BRANCH-MANUAL",
    title: "人工分支",
    description: "",
    propertyPackages: [
      "overrideidpackage",
      "namepackage",
      "decideActIdpackage",
      "defTgtActIdpackage",
    ],
    hiddenPropertyPackages: [
      "documentationpackage",
      "asynchronousdefinitionpackage",
      "exclusivedefinitionpackage",
      "sequencefloworderpackage",
    ],
    roles: ["sequence_start", "GatewaysMorph", "sequence_end", "all"],
  },
  {
    type: "BRANCH-PARALLEL",
    title: "并行分支",
    description: "",
    propertyPackages: ["overrideidpackage", "namepackage"],
    hiddenPropertyPackages: [
      "documentationpackage",
      "asynchronousdefinitionpackage",
      "exclusivedefinitionpackage",
      "sequencefloworderpackage",
    ],
    roles: ["sequence_start", "GatewaysMorph", "sequence_end", "all"],
  },
  {
    type: "BRANCH-INCLUDE",
    title: "包含分支",
    description: "",
    propertyPackages: ["overrideidpackage", "namepackage"],
    hiddenPropertyPackages: [
      "documentationpackage",
      "asynchronousdefinitionpackage",
      "exclusivedefinitionpackage",
      "sequencefloworderpackage",
    ],
    roles: ["sequence_start", "GatewaysMorph", "sequence_end", "all"],
  },
  {
    type: "BRANCH-EVENT",
    title: "事件分支",
    description: "",
    propertyPackages: ["overrideidpackage", "namepackage"],
    hiddenPropertyPackages: [
      "documentationpackage",
      "asynchronousdefinitionpackage",
      "exclusivedefinitionpackage",
      "sequencefloworderpackage",
    ],
    roles: ["sequence_start", "GatewaysMorph", "sequence_end", "all"],
  },
  {
    type: "EVENT-TIMER-CATCH",
    title: "定时器捕获事件",
    description: "",
    propertyPackages: [
      "overrideidpackage",
      "namepackageUnnecessary",
      "timercycledefinitionpackage",
      "timerdatedefinitionpackage",
      "timerdurationdefinitionpackage",
    ],
    hiddenPropertyPackages: [],
    roles: ["Activity", "sequence_start", "sequence_end", "all"],
  },
  {
    type: "EVENT-MESSAGE-CATCH",
    title: "消息捕获事件",
    description: "",
    propertyPackages: [
      "overrideidpackage",
      "namepackageUnnecessary",
      "messagerefpackage",
      "documentationpackage",
    ],
    hiddenPropertyPackages: [],
    roles: ["Activity", "sequence_start", "sequence_end", "all"],
  },
  {
    type: "EDGE",
    title: "连接线",
    description: "连接线",
    layout: [
      {
        type: "layout.bpmn2_0.sequenceflow",
      },
    ],
    propertyPackages: [
      "overrideidpackage",
      "namepackageUnnecessary",
      "documentationpackage",
      "conditionsequenceflowpackage",
      "conditionSettingspackage",
      "defaultflowpackage",
    ],
    hiddenPropertyPackages: [],
    roles: ["ConnectingObjectsMorph", "all"],
  },
  {
    type: "LANE",
    title: "泳道",
    description: "",
    propertyPackages: ["overrideidpackage", "namepackageUnnecessary"],
    hiddenPropertyPackages: [],
    roles: [],
  },
  {
    type: "LANEVER",
    title: "泳道",
    description: "",
    propertyPackages: ["overrideidpackage", "namepackageUnnecessary"],
    hiddenPropertyPackages: [],
    roles: [],
  },
  {
    type: "EVENT-TIMER-CATCH",
    title: "定时器捕获事件",
    description: "",
    propertyPackages: [
      "overrideidpackage",
      "namepackageUnnecessary",
      "timercycledefinitionpackage",
      "timerdatedefinitionpackage",
      "timerdurationdefinitionpackage",
    ],
    hiddenPropertyPackages: [],
    roles: ["Activity", "sequence_start", "sequence_end", "all"],
  },
  {
    type: "EVENT-MESSAGE-CATCH",
    title: "消息捕获事件",
    description: "",
    propertyPackages: [
      "overrideidpackage",
      "namepackageUnnecessary",
      "messagerefpackage",
      "documentationpackage",
    ],
    hiddenPropertyPackages: [],
    roles: ["Activity", "sequence_start", "sequence_end", "all"],
  },
];

const _propertyPackagesMap = new Map();

propertyPackages.forEach((item) => {
  if (!_propertyPackagesMap.has(item.type)) {
    _propertyPackagesMap.set(item.type, item);
  }
});

export const propertyPackagesMap = _propertyPackagesMap;
