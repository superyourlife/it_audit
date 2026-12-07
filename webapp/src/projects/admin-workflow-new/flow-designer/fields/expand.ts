export default [
  // {
  //   name: "process_authorpackage",
  //   item: {
  //     prop: "process_author",
  //     label: "流程作者",
  //   },
  // },
  {
    name: "process_versionpackage",
    item: {
      prop: "process_version",
      // type: "String",
      label: "流程版本字符串(仅限于文档)",
      // value: "",
      // description: "文档的目的为版本标识",
      // popular: true,
    },
  },
  {
    name: "process_namespacepackage",
    item: {
      prop: "process_namespace",
      // type: "String",
      label: "目标命名空间",
      // value: "",
      // description: "流程定义的目标命名空间.",
      // popular: true,
    },
  },
  {
    name: "asynchronousdefinitionpackage",
    item: {
      mold: "radio-group",
      prop: "asynchronousdefinition",
      label: "异步",
      options: [
        { value: "true", label: "是" },
        { value: "false", label: "否" },
      ],
    },
  },
  {
    name: "exclusivedefinitionpackage",
    item: {
      mold: "radio-group",
      prop: "exclusivedefinition",
      label: "排它性",
      options: [
        { value: "true", label: "是" },
        { value: "false", label: "否" },
      ],
    },
  },
  {
    name: "eventlistenerspackage",
    item: {
      prop: "eventlisteners",
      // type: "multiplecomplex",
      label: "事件监听器",
      // value: "",
      // description: "监听Activiti引擎的任何发生的事件. 同样可能是任何抛出的信号、信息、出错的事件。",
      // popular: true,
    },
  },
  {
    name: "scripttextpackage",
    item: {
      prop: "scripttext",
      // type: "Text",
      label: "脚本",
      // value: "",
      // description: "脚本任务的脚本内容.",
      // popular: true,
    },
  },
  {
    name: "ruletask_rulespackage",
    item: {
      prop: "ruletask_rules",
      // type: "String",
      label: "规则",
      // value: "",
      // description: "规则任务的规则.",
      // popular: true,
    },
  },
  {
    name: "ruletask_variables_inputpackage",
    item: {
      prop: "ruletask_variables_input",
      // type: "String",
      label: "输入变量",
      // value: "",
      // description: "规则任务的输入变量.",
      // popular: true,
    },
  },
  {
    name: "ruletask_excludepackage",
    item: {
      prop: "ruletask_exclude",
      // type: "Boolean",
      label: "排除",
      // value: "false",
      // description: "使用作为排它性的规则属性",
      // popular: true,
    },
  },
  {
    name: "ruletask_resultpackage",
    item: {
      prop: "ruletask_result",
      // type: "String",
      label: "结果变量",
      // value: "",
      // description: "规则任务的结果变量",
      // popular: true,
    },
  },
  {
    name: "mailtasktopackage",
    item: {
      prop: "mailtaskto",
      // type: "Text",
      label: "发往",
      // value: "",
      // description: "接收者，格式为邮件。多个接收者请用逗号分割的列表来定义 ",
      // popular: true,
    },
  },
  {
    name: "mailtaskfrompackage",
    item: {
      prop: "mailtaskfrom",
      // type: "Text",
      label: "来自",
      // value: "",
      // description: "发送者的邮箱.若不提供，默认将使用配置中的来源地址.",
      // popular: true,
    },
  },
  {
    name: "mailtasksubjectpackage",
    item: {
      prop: "mailtasksubject",
      // type: "Text",
      label: "标题",
      // value: "",
      // description: "Email中的标题.",
      // popular: true,
    },
  },
  {
    name: "mailtaskccpackage",
    item: {
      prop: "mailtaskcc",
      // type: "Text",
      label: "抄送",
      // value: "",
      // description: "抄送的Email地址，多个接收者请用逗号分隔开。",
      // popular: true,
    },
  },
  {
    name: "mailtaskbccpackage",
    item: {
      prop: "mailtaskbcc",
      // type: "Text",
      label: "暗抄送",
      // value: "",
      // description: "暗抄送的Email地址. 多个接收者请用逗号分隔开",
      // popular: true,
    },
  },
  {
    name: "mailtasktextpackage",
    item: {
      prop: "mailtasktext",
      // type: "Text",
      label: "内容",
      // value: "",
      // description:
      //   "Email中的内容, 案例一需要发送纯文件的邮件. 可使用Html格式的邮件进行发送，若邮件的接收的客户端不支持这种格式，客户端可转为纯文本的邮件",
      // popular: true,
    },
  },
  {
    name: "mailtaskhtmlpackage",
    item: {
      prop: "mailtaskhtml",
      // type: "Text",
      label: "Html",
      // value: "",
      // description: "HTML中的一片段作为邮件的内容.",
      // popular: true,
    },
  },
  {
    name: "mailtaskcharsetpackage",
    item: {
      prop: "mailtaskcharset",
      // type: "String",
      label: "字符类型",
      // value: "",
      // description: "对于很多非英语语言来说，允许更改邮件的编码设置是必要的 ",
      // popular: true,
    },
  },
  {
    name: "callactivitycalledelementpackage",
    item: {
      prop: "callactivitycalledelement",
      label: "调用流程",
    },
  },
  {
    name: "callactivityinparameterspackage",
    item: {
      prop: "callactivityinparameters",
      // type: "Complex",
      label: "输入参数",
      // value: "",
      // description: "定义输入参数",
      // popular: true,
    },
  },
  {
    name: "callactivityoutparameterspackage",
    item: {
      prop: "callactivityoutparameters",
      // type: "Complex",
      label: "输出参数",
      // value: "",
      // description: "输出参数的定义",
      // popular: true,
    },
  },
  {
    name: "cameltaskcamelcontextpackage",
    item: {
      prop: "cameltaskcamelcontext",
      // type: "String",
      label: "Camel 上下文",
      // value: "",
      // description: "可选的Camel 上下文定义,若为空，则使用系统缺省的.",
      // popular: true,
    },
  },
  {
    name: "muletaskendpointurlpackage",
    item: {
      prop: "muletaskendpointurl",
      // type: "String",
      label: "端点URL",
      // value: "",
      // description: "发送消息到Mule的必须的端点URL",
      // popular: true,
    },
  },
  {
    name: "muletasklanguagepackage",
    item: {
      prop: "muletasklanguage",
      // type: "String",
      label: "语言",
      // value: "",
      // description: "必须的语言定义来解析装载的表达式，如JUEL.",
      // popular: true,
    },
  },
  {
    name: "muletaskpayloadexpressionpackage",
    item: {
      prop: "muletaskpayloadexpression",
      // type: "String",
      label: "装载的表达式",
      // value: "",
      // description: "发送至Mule的必须执行的消息定义",
      // popular: true,
    },
  },
  {
    name: "muletaskresultvariablepackage",
    item: {
      prop: "muletaskresultvariable",
      // type: "String",
      label: "结果的变量",
      // value: "",
      // description: "可选的装载返回的结果的变量",
      // popular: true,
    },
  },
  {
    name: "conditionsequenceflowpackage",
    item: {
      prop: "conditionsequenceflow",
      label: "el表达式",
    },
  },
  {
    name: "conditionSettingspackage",
    item: {
      prop: "conditionSettings",
      label: "跳转条件",
    },
  },
  {
    name: "defaultflowpackage",
    item: {
      mold: "checkbox",
      prop: "defaultflow",
      label: "默认跳线",
      labelTips: "条件不匹配时跳到该条线",
    },
  },
  {
    name: "conditionalflowpackage",
    item: {
      prop: "conditionalflow",
      // type: "Boolean",
      label: "条件的跳线",
      // value: "false",
      // description: "定义条件的跳线",
      // popular: true,
    },
  },

  {
    name: "messagerefpackage",
    item: {
      prop: "messageref",
      // type: "String",
      label: "消息引用",
      // value: "",
      // description: "Define the message name.",
      // popular: true,
    },
  },
  {
    name: "signalrefpackage",
    item: {
      prop: "signalref",
      // type: "String",
      label: "信号引用",
      // value: "",
      // description: "定义信号的名称.",
      // popular: true,
    },
  },
  {
    name: "errorrefpackage",
    item: {
      prop: "errorref",
      // type: "String",
      label: "错误引用",
      // value: "",
      // description: "定义错误.",
      // popular: true,
    },
  },

  {
    name: "initiatorpackage",
    item: {
      prop: "initiator",
      label: "初始化器",
      // description: '流程定义的初始初始化器',
    },
  },
  {
    name: "textpackage",
    item: {
      prop: "text",
      // type: "String",
      label: "Text",
      // value: "",
      // description: "文本注释",
      // popular: true,
      // refToView: "text",
    },
  },

  /* ----- */

  {
    name: "multiinstance_typepackage",
    item: {
      prop: "multiinstance_type",
      // type: "kisbpm-multiinstance",
      label: "多实例类型",
      // value: "None",
      // description: "通过不同的循环类型，重复的活动执行(并行、串行)可显示",
      // popular: true,
      // refToView: "multiinstance",
      // selectOptions: [
      //   {
      //     key: "None",
      //     value: "无",
      //   },
      //   {
      //     key: "Parallel",
      //     value: "并行",
      //   },
      //   {
      //     key: "Sequential",
      //     value: "串行",
      //   },
      // ],
      // hideProperties: {
      //   None: [
      //     "multiinstance_cardinality",
      //     "multiinstance_collection",
      //     "multiinstance_variable",
      //     "multiinstance_condition",
      //   ],
      // },
    },
  },
  {
    name: "multiinstance_cardinalitypackage",
    item: {
      prop: "multiinstance_cardinality",
      // type: "String",
      label: "基数",
      // value: "",
      // description: "定义多实例的基数.",
      // popular: true,
    },
  },
  {
    name: "multiinstance_collectionpackage",
    item: {
      prop: "multiinstance_collection",
      // type: "String",
      label: "集合",
      // value: "",
      // description: "定义多实例的集合.",
      // popular: true,
    },
  },
  {
    name: "multiinstance_variablepackage",
    item: {
      prop: "multiinstance_variable",
      // type: "String",
      label: "变量",
      // value: "",
      // description: "为多实例定义变量元素",
      // popular: true,
    },
  },
  {
    name: "multiinstance_conditionpackage",
    item: {
      prop: "multiinstance_condition",
      // type: "String",
      label: "完成条件",
      // value: "",
      // description: "定义多实例的完成条件.",
      // popular: true,
    },
  },
  {
    name: "isforcompensationpackage",
    item: {
      prop: "isforcompensation",
      // type: "Boolean",
      label: "作为修正",
      // value: "false",
      // description: "标识当前活动为修正执行活动。",
      // popular: true,
      // refToView: "compensation",
    },
  },
  {
    name: "sequencefloworderpackage",
    item: {
      prop: "sequencefloworder",
      // type: "Complex",
      label: "流程顺序",
      // value: "",
      // description: "流程跳出线的顺序",
      // popular: true,
    },
  },
  {
    name: "signaldefinitionspackage",
    item: {
      prop: "signaldefinitions",
      // type: "multiplecomplex",
      label: "信号定义",
      // value: "",
      // description: "信号定义",
      // popular: true,
    },
  },
  {
    name: "messagedefinitionspackage",
    item: {
      prop: "messagedefinitions",
      label: "消息定义",
    },
  },
  {
    name: "istransactionpackage",
    item: {
      prop: "istransaction",
      // type: "Boolean",
      label: "作为子流程的事务",
      // value: "false",
      // description: "标识子流程作为事务类型",
      // popular: true,
      // refToView: "border",
    },
  },
];
