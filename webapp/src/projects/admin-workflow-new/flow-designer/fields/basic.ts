export default [
  {
    name: "process_idpackage",
    group: 1,
    item: {
      prop: "process_id",
      label: "标识",
      required: true,
      rules: [{ validator: validate_solutionKey, trigger: "blur" }],
      // disabled: true,
      // description: '流程定义唯一的标识',
      // inputTip: '1到20位字符',
    },
  },
  {
    name: "overrideidpackage",
    group: 1,
    item: {
      prop: "overrideid",
      label: "编号",
      required: true,
      rules: [{ validator: validate_solutionKey, trigger: "blur" }],
      // disabled: true,
      // description: '元素的唯一标识',
    },
  },
  // 必要填的"名称"
  {
    name: "namepackage",
    group: 1,
    item: {
      prop: "name",
      label: "名称",
      required: true,
      rules: [{ valid: "length[1,64]", trigger: "blur" }],
    },
  },
  // 非必要填的"名称"
  {
    name: "namepackageUnnecessary",
    group: 1,
    item: {
      prop: "name",
      label: "名称",
    },
  },
  {
    name: "documentationpackage",
    group: 1,
    item: {
      prop: "documentation",
      label: "说明",
      // inputTip: '1到200个字符',
    },
  },
  {
    name: "documentationpackage",
    group: 1,
    item: {
      prop: "documentation",
      label: "说明",
      // inputTip: '1到200个字符',
    },
  },
  {
    name: "rejectCanVetopackage", // 退回驳回等后可废弃
    item: {
      prop: "rejectCanVeto",
      label: "退回驳回等后可废弃",
      mold: "switch",
      value: true,
    },
  },
  {
    name: "executionlistenerspackage",
    group: 1,
    item: {
      prop: "executionlisteners",
      // type: "multiplecomplex",
      label: "执行监听器",
      // value: "",
      // description: "活动、流程、流程跳转，开始、结事事件的监听器",
      // popular: true,
    },
  },
  {
    name: "tasklistenerspackage",
    group: 1,
    item: {
      prop: "tasklisteners",
      // type: "multiplecomplex",
      label: "任务监听器",
      // value: "",
      // description: "用户任务的监听器",
      // popular: true,
    },
  },
  {
    name: "prelistenerpackage",
    group: 1,
    item: {
      prop: "prelistener",
      // type: "kisbpm-multiinstance",
      label: "前置监听",
      // value: "",
      // popular: true,
      // toolTip: "继承TaskPreListener的spring beanId",
    },
  },
  {
    name: "postlistenerpackage",
    group: 1,
    item: {
      prop: "postlistener",
      // type: "kisbpm-multiinstance",
      label: "后置监听",
      // value: "",
      // popular: true,
      // toolTip: "继承TaskAfterListener的spring beanId",
    },
  },
  {
    name: "usertaskassignmentpackage",
    group: 1,
    item: {
      prop: "custom_assign_type",
      label: "完成人",
    },
  },
  {
    name: "taskAssignStrategypackage",
    group: 1,
    item: {
      mold: "kui-select",
      prop: "taskAssignStrategy",
      label: "任务分配策略",
      labelTips:
        "【按轮询】：多个完成人时轮询来分配任务 【按待办数量】：多个完成人时按待办数量少优先分配任务",
      options: [
        { label: "按轮询", value: "poll" },
        { label: "按待办数量", value: "todoTaskNum" },
      ],
      clearable: true,
    },
  },
  {
    name: "repeatSkipStrategyAlias",
    group: 1,
    item: {
      mold: "kui-select",
      label: "身份重复时跳过配置",
      prop: "repeatSkipStrategy",
      options: [
        { label: "处理人身份重复时不跳过", value: "noSkip" },
        { label: "处理人身份重复是跳过", value: "repeatSkip" },
        { label: "仅相邻处理人身份重复时跳过", value: "neighborRepeatSkip" },
      ],
    },
  },
  {
    name: "formpropertiespackage",
    group: 1,
    item: {
      prop: "formproperties",
      label: "流程变量",
      // description: '定义带有属性列表的表单',
    },
  },
  {
    name: "formkeydefinitionpackage",
    group: 1,
    item: {
      prop: "formkeydefinition",
      label: "选择表单",
    },
  },
  {
    name: "timeoutpackage",
    group: 1,
    item: {
      mold: "radio-group",
      prop: "timeout",
      label: "超时处理",
      options: [
        { value: "true", label: "设置" },
        { value: "false", label: "不设置" },
      ],
    },
  },
  {
    name: "timeouthandlerpackage",
    group: 1,
    item: {
      prop: "timeouthandler",
      label: "超时处理",
    },
  },
  {
    name: "canModifyAssigneeTaskIdpackage",
    group: 1,
    item: {
      prop: "canModifyAssigneeTaskId",
      label: "可修改完成人节点",
      tab: "advanced",
    },
  },
  {
    name: "notificationConfigpackage",
    group: 1,
    item: {
      prop: "notificationConfig",
      label: "推送通知",
      tab: "advanced",
    },
  },
  {
    name: "duedatedefinitionpackage",
    group: 1,
    item: {
      prop: "duedatedefinition",
      // type: "String",
      label: "到期的日期",
      // value: "",
      // description: "用户任务的到期日期",
      // popular: true,
    },
  },
  {
    name: "prioritydefinitionpackage",
    group: 1,
    item: {
      prop: "prioritydefinition",
      // type: "String",
      label: "优先级",
      // value: "",
      // description: "用户任务的优先级.",
      // popular: true,
      // inputTip: "1-100的整数",
      // valid: {
      //   reg: {
      //     exp: "^(1|([1-9]\\d{0,1})|100|\\s*)$",
      //     errInfo: "请输入1-100的整数",
      //   },
      // },
    },
  },
  {
    name: "expressiontypepackage",
    group: 1,
    item: {
      mold: "select",
      prop: "expressiontype",
      label: "实现类型",
      clearable: true,
      options: [
        {
          value: "servicetaskexpression",
          label: "表达式",
        },
        {
          value: "servicetaskclass",
          label: "类名",
        },
        {
          value: "servicetaskdelegateexpression",
          label: "代理的表达式",
        },
      ],
    },
  },
  {
    name: "servicetaskclasspackage",
    group: 1,
    item: {
      prop: "servicetaskclass",
      // type: "String",
      label: "类名",
      // value: "",
      // description: "实现服务任务逻辑的类.",
      // popular: true,
      // valid: {
      //   required: {
      //     errInfo: "字段不能为空",
      //   },
      // },
    },
  },
  {
    name: "servicetaskexpressionpackage",
    group: 1,
    item: {
      prop: "servicetaskexpression",
      // type: "String",
      label: "表达式",
      // value: "",
      // description: "定义服务任务逻辑的表达式.",
      // popular: true,
      // valid: {
      //   required: {
      //     errInfo: "字段不能为空",
      //   },
      // },
    },
  },
  {
    name: "servicetaskdelegateexpressionpackage",
    group: 1,
    item: {
      prop: "servicetaskdelegateexpression",
      // type: "String",
      label: "代理的表达式",
      // value: "",
      // description: "通过代理表达式定义任务服务逻辑",
      // popular: true,
      // valid: {
      //   required: {
      //     errInfo: "字段不能为空",
      //   },
      // },
    },
  },
  {
    name: "servicetaskfieldspackage",
    group: 1,
    item: {
      prop: "servicetaskfields",
      // type: "Complex",
      label: "流程变量",
      // value: "",
      // description: "字段扩展",
      // popular: true,
    },
  },
  {
    name: "servicetaskresultvariablepackage",
    group: 1,
    item: {
      prop: "servicetaskresultvariable",
      // type: "String",
      label: "结果值变量",
      // value: "",
      // description: "流程变量存储服务任务的执行结果.",
      // popular: true,
    },
  },
  {
    name: "scriptformatpackage",
    item: {
      prop: "scriptformat",
      // type: "String",
      label: "脚本格式",
      // value: "",
      // description: "脚本任务的脚本格式化.",
      // popular: true,
    },
  },
  {
    name: "timercycledefinitionpackage",
    group: 1,
    item: {
      prop: "timercycledefinition",
      // type: "String",
      label: "时间周期1",
      // value: "",
      // description: "定义ISO-8601时间周期.",
      // popular: true,
      // toolTip: "定义ISO-8601时间周期(e.g. R3/PT10H)",
    },
  },
  {
    name: "timerdatedefinitionpackage",
    group: 1,
    item: {
      prop: "timerdatedefinition",
      // type: "String",
      label: "时间周期2",
      // value: "",
      // description: "定义(ISO-8601格式标准)的定时器.",
      // popular: true,
      // toolTip: "定义ISO-8601格式标准的定时器",
    },
  },
  {
    name: "timerdurationdefinitionpackage",
    group: 1,
    item: {
      prop: "timerdurationdefinition",
      // type: "String",
      label: "持续的时间",
      // value: "",
      // description: "定义(ISO-8601)持续的定时器",
      // popular: true,
      // toolTip: "定义ISO-8601持续的定时器(e.g. PT5M)",
    },
  },
  {
    name: "timerenddatedefinitionpackage",
    group: 1,
    item: {
      prop: "timerenddatedefinition",
      // type: "String",
      label: "结束的时间格式",
      // value: "",
      // description: "定义带(ISO-8601 duration)定时器.",
      // popular: true,
      // toolTip: "定义带ISO-8601 duration定时器",
    },
  },
  {
    name: "cancelactivitypackage",
    group: 1,
    item: {
      prop: "cancelactivity",
      // type: "Boolean",
      label: "取消的活动",
      value: "true",
      // description: "活动允许取消",
      // popular: true,
      // refToView: ["frame", "frame2"],
    },
  },
  {
    name: "before_addsignpackage",
    group: 1,
    item: {
      prop: "before_addsign",
      label: "向前加签",
    },
  },
  {
    name: "form_permissionspackage",
    group: 1,
    item: {
      prop: "form_permissions",
      label: "数据权限",
    },
  },
  {
    name: "decideActIdpackage",
    item: {
      prop: "decideActId",
      label: "可决策节点",
      required: true,
      labelTips: "说明：选择可以决策流程走向的节点",
    },
  },
  {
    name: "defTgtActIdpackage",
    item: {
      prop: "defTgtActId",
      label: "选择默认走向",
    },
  },
];

// 表单项校验
function validate_solutionKey(rule, value, callback) {
  if (!value) {
    if (rule.required == true) {
      return callback(new Error(rule.error));
    } else {
      return callback();
    }
  }
  const reg = /^[a-zA-Z][a-zA-Z0-9_-]*$/;
  if (value == "" || value == undefined || value == null) {
    callback();
  } else {
    if (!reg.test(value)) {
      callback(new Error("英文字母开头，不能含中文"));
    } else {
      callback();
    }
  }
}
