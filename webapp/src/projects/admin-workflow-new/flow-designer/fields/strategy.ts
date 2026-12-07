export default [
  {
    name: "rollbackpackage",
    group: 2,
    item: {
      mold: "select",
      prop: "rollback",
      label: "退回",
      options: [
        { value: "", label: "不允许" },
        { value: "rollback2last", label: "退回到上个节点" },
        { value: "rollback2InputActivity", label: "退回到自定义节点" },
        { value: "rollback2SpecificActivity", label: "退回到指定节点" },
      ],
    },
  },
  {
    // rollback = "rollback2SpecificActivity"时候有
    name: "rollback_specific_activitypackage",
    group: 2,
    item: {
      prop: "rollback_specific_activity",
      label: "退回节点",
    },
  },
  /* ---用户节点-- */
  {
    name: "vetopackage",
    group: 2,
    item: {
      mold: "radio-group",
      prop: "veto",
      label: "否决",
      options: [
        { value: "True", label: "允许" },
        { value: "", label: "不允许" },
      ],
      // toolTip: '直接结束流程',
    },
  },
  {
    name: "ccpackage",
    group: 2,
    item: {
      mold: "radio-group",
      prop: "cc",
      label: "抄送",
      options: [
        { value: "True", label: "允许" },
        { value: "", label: "不允许" },
      ],
    },
  },
  {
    name: "cc_user_scope_package",
    group: 2,
    item: {
      prop: "cc_user_scope",
      label: "选择抄送人",
      visible: (formModel) => formModel.cc,
    },
  },
  // {
  //   name: "cc_userspackage",
  //   group: 2,
  //   item: {
  //     prop: "cc_user_scope",
  //     label: "抄送人员信息",
  //   },
  // },
  {
    name: "assistpackage",
    group: 2,
    item: {
      mold: "radio-group",
      prop: "assist",
      label: "协助",
      options: [
        { value: "True", label: "允许" },
        { value: "", label: "不允许" },
      ],
    },
  },
  {
    name: "assist_user_scope_package",
    group: 2,
    item: {
      prop: "assist_user_scope",
      label: "选择协助人",
      visible: (formModel) => formModel.assist,
    },
  },
  // {
  //   name: "assistuserspackage",
  //   group: 2,
  //   item: {
  //     prop: "assistusers",
  //     label: "协助人",
  //   },
  // },
  {
    name: "rejectpackage",
    group: 2,
    item: {
      mold: "select",
      prop: "reject",
      label: "驳回",
      options: [
        { value: "", label: "不允许" },
        { value: "submitInOrder", label: "重新按顺序走流程" },
        { value: "submit2OriginActivity", label: "跳转到驳回节点" },
        { value: "submit2InputActivity", label: "自定义跳转节点" },
      ],
    },
  },
  {
    name: "handoverpackage",
    group: 2,
    item: {
      mold: "radio-group",
      prop: "handover",
      label: "移交",
      options: [
        { value: "True", label: "允许" },
        { value: "", label: "不允许" },
      ],
    },
  },
  {
    name: "handover_user_scope_package",
    group: 2,
    item: {
      prop: "handover_user_scope",
      label: "选择移交人",
      visible: (formModel) => formModel.handover,
    },
  },
  {
    name: "countersignpackage",
    group: 2,
    item: {
      prop: "countersign",
      label: "会签",
      mold: "select",
      options: [
        { value: "", label: "不允许" },
        {
          value: "oneVoteNo",
          label: "一票否决",
        },
        {
          value: "0Point5",
          label: "少数服从多数",
        },
        {
          value: "minCompleteNumber",
          label: "最少完成人数",
        },
        {
          value: "customExpression",
          label: "自定义表达式",
        },
      ],
    },
  },
  {
    // countersign !== ""时候有
    name: "countersign_grouppackage",
    group: 2,
    item: {
      prop: "countersign_group",
      label: "分组会签",
      mold: "radio-group",
      // itemVisible: false,
      tips: "勾选后只按候选组选择内容生成会签任务",
      options: [
        { value: "True", label: "是" },
        { value: "", label: "否" },
      ],
    },
  },
  {
    // countersign = "minCompleteNumber"时候有
    name: "countersign_min_complete_numberpackage",
    group: 2,
    item: {
      prop: "countersign_min_complete_number",
      label: "最少完成人数",
    },
  },
  {
    // countersign = "customExpression"时候有
    name: "countersign_custom_expressionpackage",
    group: 2,
    item: {
      prop: "countersign_custom_expression",
      label: "自定义表达式",
    },
  },
  {
    name: "revokepackage",
    group: 2,
    item: {
      mold: "radio-group",
      prop: "revoke",
      label: "撤回",
      options: [
        { value: "True", label: "允许" },
        { value: "", label: "不允许" },
      ],
    },
  },
  {
    name: "before_addsign_package",
    group: 2,
    item: {
      mold: "radio-group",
      prop: "before_addsign",
      label: "向前加签",
      options: [
        { value: "True", label: "允许" },
        { value: "", label: "不允许" },
      ],
    },
  },
  {
    name: "before_addsign_user_scope_package",
    group: 2,
    item: {
      prop: "before_addsign_user_scope",
      label: "选择向前加签人",
      visible: (formModel) => formModel.before_addsign,
    },
  },
  {
    name: "freeFlowpackage",
    group: 2,
    item: {
      mold: "radio-group",
      prop: "freeFlow",
      label: "自定义节点",
      options: [
        { value: "True", label: "允许" },
        { value: "", label: "不允许" },
      ],
    },
  },
  {
    name: "custom_configpackage",
    item: {
      prop: "custom_config",
      label: "自定义配置",
      // toolTip: '增加想保存在节点中的额外数据',
    },
  },
  {
    name: "assign_exppackage",
    group: 2,
    item: {
      prop: "assign_exp",
      label: "(assign_exp:待定)",
    },
  },
];
