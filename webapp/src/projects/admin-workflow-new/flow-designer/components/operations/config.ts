import NodeSelector from "../node-selector";
export const OperationSettingMap = {
  complete: {
    label: "批准",
    prop: "complete",
    hideCheckbox: true,
  },
  veto: {
    label: "否决",
    prop: "veto",
  },
  cc: {
    label: "抄送",
    prop: "cc",
    operation_setting: [
      {
        mold: "select",
        prop: "ccMode",
        label: "抄送模式",
        options: [
          { value: "auto", label: "自动" },
          { value: "manual", label: "手动" },
        ],
      },
      {
        mold: "user_scope",
        prop: "cc_user_scope",
      },
    ],
  },
  assist: {
    label: "协助",
    prop: "assist",
    operation_setting: [
      {
        mold: "user_scope",
        prop: "assist_user_scope",
      },
    ],
  },
  handover: {
    label: "移交",
    prop: "handover",
    operation_setting: [
      {
        mold: "user_scope",
        prop: "handover_user_scope",
      },
    ],
  },
  rollback: {
    label: "退回",
    prop: "rollback",
    operation_setting: [
      {
        mold: "select",
        prop: "rollback",
        label: "退回",
        options: [
          { value: "rollback2draft", label: "退回到起草节点" },
          { value: "rollback2last", label: "退回到上个节点" },
          { value: "rollback2InputActivity", label: "退回到自定义节点" },
          // { value: "rollback2InputActivity", label: "退回到自定义节点" },
          // { value: "rollback2SpecificActivity", label: "退回到指定节点" },
        ],
      },
    ],
  },
  countersign: {
    label: "会签",
    prop: "countersign",
    operation_setting: [
      {
        prop: "countersign",
        label: "会签",
        mold: "select",
        options: [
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

      {
        prop: "countersign_min_complete_number",
        label: "最少完成人数",
        placeholder: "请输入最少完成人数",
        clearable: true,
        mold: "input",
      },
      {
        prop: "countersign_custom_expression",
        label: "自定义表达式",
        placeholder: "请输入自定义表达式",
        clearable: true,
        mold: "input",
      },
    ],
    hideExtCfg: true,
  },
  revoke: {
    prop: "revoke",
    label: "撤回",
    operation_setting: [
      {
        mold: "checkbox",
        prop: "revokeToCurrent",
        label: "当前节点可撤回",
        isExtCfg: true,
      },
    ],
  },
  reject: {
    prop: "reject",
    label: "驳回",
    operation_setting: [
      {
        mold: "select",
        prop: "rejectTo",
        label: "驳回",
        options: [
          { value: "rejectToScope", label: "限定范围" },
          { value: "rejectToDraft", label: "驳回到起草节点" },
        ],
        isExtCfg: true,
      },
      {
        prop: "rejectToActivityIds",
        label: "驳回",
        custom: true,
        render: (h, { index, currentNodeId }, model) => {
          if (model[index].rejectTo !== "rejectToScope") return null;
          return h(NodeSelector, {
            modelValue: model[index].rejectToActivityIds,
            "onUpdate:modelValue": (val) => {
              model[index].rejectToActivityIds = val;
            },
            type: "previous",
            includeTypeList: ["NODE-MANUAL", "NODE-DRAFT"],
            includeStart: true,
            current: currentNodeId,
            style: {
              width: "160px",
            },
          });
        },
      },
      {
        prop: "enableReturn",
        label: "返回设置",
        mold: "checkbox",
        isExtCfg: true,
      },
      {
        mold: "select",
        prop: "reject",
        label: "驳回",
        options: [
          { value: "submitInOrder", label: "重新按顺序走流程" },
          { value: "submit2OriginActivity", label: "跳转到驳回节点" },
          { value: "submit2InputActivity", label: "自定义跳转节点" },
        ],
      },
      {
        prop: "specificActivityIds",
        label: "可驳回的节点",
        custom: true,
        render: (h, { index, currentNodeId }, model) => {
          if (model[index].reject !== "submit2InputActivity") return null;
          return h(NodeSelector, {
            modelValue: model[index].specificActivityIds,
            "onUpdate:modelValue": (val) => {
              model[index].specificActivityIds = val;
            },
            type: "all",
            includeTypeList: ["NODE-MANUAL"],
            includeStart: false,
            current: currentNodeId,
            style: {
              width: "160px",
            },
          });
        },
      },
    ],
  },
  beforeAddSign: {
    prop: "beforeAddSign",
    label: "向前加签",
    user_scope: true,
    extCfgProp: "beforeAddSign",
    operation_setting: [
      {
        mold: "user_scope",
        label: "选择向前加签人",
        prop: "before_addsign_user_scope",
      },
    ],
  },
  freeFlow: {
    prop: "freeFlow",
    label: "自定义节点",
    hideCommentSetting: true,
  },
  jump: {
    prop: "jump",
    label: "自由跳转",
    operation_setting: [
      {
        prop: "specificActivityId",
        render: (h, { index, currentNodeId }, model) => {
          return h(NodeSelector, {
            modelValue: model[index].specificActivityId,
            "onUpdate:modelValue": (val) => {
              model[index].specificActivityId = val;
            },
            type: "next",
            includeTypeList: ["NODE-MANUAL"],
            includeStart: false,
            current: currentNodeId,
            multiple: false,
            style: {
              width: "160px",
            },
          });
        },
      },
    ],
    defaultShow: false, // 是否默认显示
  },
  afterAddSign: {
    prop: "afterAddSign",
    label: "向后加签",
    // 是否在表格中默认平铺显示出来
    isAdditional: true,
    user_scope: true,
    extCfgProp: "afterAddSign",
    operation_setting: [
      {
        mold: "user_scope",
        label: "选择向后加签人",
        prop: "after_addsign_user_scope",
      },
    ],
  },
};

export const OperationSettingArr = Object.keys(OperationSettingMap).map((key) => {
  return {
    prop: key,
    ...OperationSettingMap[key],
  };
});

export const OPERATION_DEFAULT_VALUE = {
  rollback: "rollback2last",
  countersign: "oneVoteNo",
  reject: "submitInOrder",
};

export const OperationType = [
  "complete",
  "veto",
  "cc",
  "assist",
  "handover",
  "rollback",
  "countersign",
  "revoke",
  "reject",
  "beforeAddSign",
  "freeFlow",
] as const;

export const defaultShowOperationType = ["complete", "veto"];

export const DEFAULT_EXT_ITEM_VALUE = {
  defMsg: "",
  msgOp: "required",
  alias: "",
};

export const msgOpOptions = [
  { label: "必填", value: "required" },
  { label: "选填", value: "optional" },
  { label: "跳过", value: "skip" },
];

export interface OpItem {
  type: (typeof OperationType)[number]; //转换为字符串字面量联合类型
  order: number; // 顺序
  label: string; // 操作名称
  alias: string; // 操作别名
  msgOp: (typeof msgOpOptions)[number]["value"]; // 是否必填
  defMsg: string;
  reject?: string; // 驳回
  rejectTo?: string; // 驳回到
  specificActivityIds?: string[]; // 驱回限定范围
  enableReturn?: boolean; // 驳回的返回设置 仅用于前端显示
  userScope?: boolean;
  operation_setting?: []; // 操作设置 中间参数
  countersign?: string;
  countersignGroup?: ""; // 会签相关数据
  countersignMinCompleteNumber?: ""; //
  countersignCustomExpression?: "";
  revokeToCurrent?: boolean; // 当前节点可撤回
  ccMode?: "auto" | "manual"; // 抄送模式
}
