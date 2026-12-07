export default [
  {
    name: "privilegeUserpackage",
    group: 3,
    item: {
      prop: "privilegeUser",
      label: "流程特权人",
    },
  },
  {
    name: "repeatSkipStrategypackage",
    group: 3,
    item: {
      prop: "repeatSkipStrategy",
      label: "两个节点身份重复时",
      mold: "RadioGroup",
      options: [
        { value: "after", label: "跳过后面的节点" },
        { value: "before", label: "跳过前面的节点" },
      ],
      labelTips:
        "注：只有对应节点开启了重复跳过，当前配置才会生效，否则不会做任何跳过动作，适用于审批节点跳过后面节点：流程运行到当前节点时，检测下游节点处理人是否满足跳过节点，如果满足，当前节点审批，下游节点跳过；跳过前面节点：流程运行到当前节点时，检测下游节点处理人是否满足跳过节点，如果满足，当前节点自动跳过，下游节点再审批；",
    },
  },
  {
    name: "customizeHandlerpackage",
    group: 3,
    item: {
      mold: "kui-select",
      labelTips: "当人工节点未设置完成人时，将按照执行人为空时的策略将任务进行分配",
      prop: "customizeHandler",
      label: "执行人为空时",
      options: [{ label: "特权人", value: "privilegeUser" }],
      clearable: true,
    },
  },
  {
    name: "processSolutionUserLinkValuepackage",
    group: 3,
    item: {
      prop: "processSolutionUserLinkValue",
      label: "可发起人",
    },
  },
  // 流水号生成策略
  {
    name: "processInstanceIdGenerateStragypackage",
    group: 3,
    item: {
      prop: "processInstanceIdGenerateStragy",
      label: "",
    },
  },
  {
    name: "proc_inst_name_settingspackage",
    group: 3,
    item: {
      prop: "proc_inst_name_settings",
      label: "流程实例名称",
    },
  },
  {
    name: "completeFirstUserTaskpackage",
    group: 3,
    item: {
      mold: "checkbox",
      prop: "completeFirstUserTask",
      label: "完成首个用户任务",
      // options: [
      //   { value: true, label: "是" },
      //   { value: false, label: "否" },
      // ],
    },
  },
  {
    name: "bizProcessStartCallbackpackage",
    group: 3,
    item: {
      prop: "bizProcessStartCallback",
      label: "启动回调配置",
    },
  },
  {
    name: "bizProcessEndCallbackpackage",
    group: 3,
    item: {
      prop: "bizProcessEndCallback",
      label: "结束回调配置",
    },
  },
  {
    name: "callbackConfigpackage",
    group: 3,
    item: {
      prop: "callbackConfig",
      label: "回调配置",
      // wrap: true,
    },
  },
  {
    name: "biz_node_run_callbackpackage",
    group: 3,
    item: {
      prop: "biz_node_run_callback",
      label: "运行时回调配置",
      labelTips: "总运行时回调配置，如果需要细分触发时机，可在【回调配置】中配置",
      // wrap: true,
    },
  },

  {
    name: "bizNodeRunDefaultCallbackpackage",
    group: 3,
    item: {
      prop: "bizNodeRunDefaultCallback",
      label: "默认运行时回调配置",
    },
  },
  {
    name: "draftSaveCallbackConfigpackage",
    group: 3,
    item: {
      prop: "draftSaveCallbackConfig",
      label: "暂存草稿回调配置",
    },
  },
  {
    name: "draftDelCallbackConfigpackage",
    group: 3,
    item: {
      prop: "draftDelCallbackConfig",
      label: "删除草稿回调配置",
    },
  },
  {
    name: "insertBizIndexDatapackage",
    group: 3,
    item: {
      mold: "radio-group",
      prop: "insertBizIndexData",
      label: "是否添加业务索引数据",
      options: [
        { value: "true", label: "是" },
        { value: "false", label: "否" },
      ],
    },
  },
  {
    name: "bizIndexDataKeyspackage",
    group: 3,
    item: {
      prop: "bizIndexDataKeys",
      label: "自定义key", // bizIndexData 中的一些自定义 key 设置，多个 key 按照逗号分隔
    },
  },
  {
    name: "defaultFormIdpackage",
    group: 3,
    item: {
      prop: "defaultFormId",
      label: "全局默认表单",
    },
  },
  {
    name: "enableNotificationpackage",
    item: {
      prop: "enableNotification",
      label: "是否通知",
      mold: "radio-group",
      options: [
        { value: true, label: "是" },
        { value: false, label: "否" },
      ],
    },
  },
  {
    name: "notificationTypepackage",
    item: {
      prop: "notificationTypes",
      label: "通知方式",
      mold: "radio-group",
      options: [
        { value: true, label: "系统通知" },
        { value: false, label: "邮件" },
      ],
    },
  },
  // 推送设置
  {
    name: "notificationConfigpackage",
    item: {
      prop: "notificationConfig",
      label: "",
      labelWidth: 0,
    },
  },

  // {
  //   name: "global_add_index_package",
  //   group: 3,
  //   item: {
  //     prop: "global_add_index",
  //     // type: 'Boolean',
  //     label: "添加业务索引",
  //     // value: 'false',
  //     // description: '是否添加业务索引数据',
  //     // popular: true,
  //     // toolTip: '是否添加业务索引数据',
  //   },
  // },
  // {
  //   name: "global_custom_key_package",
  //   group: 3,
  //   item: {
  //     prop: "global_custom_key",
  //     label: "自定义key",
  //     // description: '业务索引数据的自定义key',
  //     // toolTip: '业务索引数据的自定义key，多个key以英文逗号分隔',
  //   },
  // },
  // {
  //   name: "global_form_package",
  //   group: 3,
  //   item: {
  //     prop: "global_form",
  //     label: "全局默认表单",
  //     // description: '全局默认表单',
  //   },
  // },
  // {
  //   name: "global_finish_task_package",
  //   group: 3,
  //   item: {
  //     prop: "global_finish_task",
  //     // type: 'Boolean',
  //     label: "完成首个用户任务",
  //     // value: 'false',
  //     // description: '完成首个用户任务',
  //   },
  // },
  // {
  //   name: "global_start_callback_package",
  //   group: 3,
  //   item: {
  //     prop: "global_start_callback",
  //     label: "启动回调接口",
  //     // description: '流程启动回调接口（全局配置）',
  //     // toolTip: '流程启动回调接口',
  //   },
  // },
  // {
  //   name: "global_run_callback_package",
  //   group: 3,
  //   item: {
  //     prop: "global_run_callback",
  //     label: "运行时回调接口",
  //     // description: '流程运行过程中结点扭转的回调接口（全局配置）',
  //     // toolTip: '流程运行过程中结点扭转的默认回调接口',
  //   },
  // },
  // {
  //   name: "global_end_callback_package",
  //   group: 3,
  //   item: {
  //     prop: "global_end_callback",
  //     label: "结束回调接口",
  //     // description: '流程结束回调接口（全局配置）',
  //     // toolTip: '流程结束回调接口',
  //   },
  // },
];
