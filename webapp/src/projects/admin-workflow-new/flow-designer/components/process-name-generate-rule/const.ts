export const RULE_ITEMS = [
  {
    type: "FIXED",
    mold: "kui-input",
    typeName: "常量",
    defaultVal: "",
    icon: "kui-icon-const",
  },
  {
    type: "DATE_FORMAT",
    mold: "kui-select",
    typeName: "日期 / 时间",
    defaultVal: "yyyy年MM月dd日",
    props: {
      options: [
        { label: "yyyy年MM月dd日", value: "yyyy年MM月dd日" },
        { label: "yyyy/MM/dd", value: "yyyy/MM/dd" },
        { label: "yyyyMMdd", value: "yyyyMMdd" },
        { label: "yyyy.MM.dd", value: "yyyy.MM.dd" },
        { label: "yyyy-MM-dd", value: "yyyy-MM-dd" },
        { label: "HH时mm分ss秒", value: "HH时mm分ss秒" },
        { label: "HH:mm:ss", value: "HH:mm:ss" },
      ],
    },
    icon: "kui-icon-time",
  },
  {
    mold: "kui-select",
    type: "USER_NAME",
    typeName: "用户名",
    defaultVal: "STARTER",
    props: {
      options: [{ label: "发起人", value: "STARTER" }],
    },
    icon: "kui-icon-people",
  },
  {
    type: "PROC_DEF_INFO",
    mold: "kui-select",
    typeName: "流程定义信息",
    defaultVal: "PROC_DEF_NAME",
    props: {
      options: [
        { label: "流程定义名称", value: "PROC_DEF_NAME" },
        { label: "流程定义标识", value: "PROC_DEF_KEY" },
      ],
    },
    icon: "kui-icon-detail",
  },
  {
    type: "PROCESS_VARIABLE",
    aliasType: "PROCESS_INSTANCE_SEQ",
    mold: "div",
    typeName: "流水号",
    defaultVal: "processInstanceSeq",
    icon: "kui-icon-detail",
  },
  {
    type: "PROCESS_VARIABLE",
    mold: "kui-select",
    typeName: "流程变量",
    defaultVal: "",
    props: {
      options: [],
    },
    icon: "kui-icon-detail",
  },
];
