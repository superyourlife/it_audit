export const FormProps = {
  labelWidth: {
    type: Number,
    default: 120,
  },
};

export const KuiWfFormItemProps = {
  label: {
    type: String,
    default: "请输入",
  },
  hideLabel: {
    type: Boolean,
    default: false,
  },
  prop: {
    type: String,
    default: "",
  },
  width: {
    type: String,
    default: "50%",
  },
  labelWidth: {
    type: Number,
  },
  required: {
    type: Boolean,
    default: false,
  },
  disabled: {
    type: Boolean,
    default: false,
  },
};

export const CommonDataEntryProps = {
  ...KuiWfFormItemProps,
  tips: {
    type: String,
    default: "",
  },
};

export const CommonDataEntryFormItemPropKeys = ["label", "prop", "width", "labelWidth"];

export const OnlyFormItemPropKeys = ["label", "width", "labelWidth"];

// 表单输入控件和FormItem都有的属性
export const CommonDataEntryPropKeys = ["prop"];

export const CommonDataEntryPropsDefaultValue = {
  label: "请输入",
  prop: "",
  tips: "",
  width: "50%",
  required: false,
  disabled: false,
  // labelWidth: 120,
};

export const CommonDataEntryPropsSetter = [
  {
    prop: "label",
    label: "标签名",
    setter: "Input",
  },
  {
    prop: "hideLabel",
    label: "隐藏标签",
    setter: {
      element: "Switch",
    },
  },
  {
    prop: "prop",
    label: "字段",
    setter: "PropInput",
  },
  {
    prop: "tips",
    label: "提示",
    setter: "Input",
  },
  {
    prop: "width",
    label: "宽度",
    setter: {
      element: "WidthSetter",
      defaultValue: "50%",
    },
  },
  {
    prop: "labelWidth",
    label: "标签宽度",
    setter: "Number",
  },
  {
    prop: "required",
    label: "必填",
    setter: {
      element: "Switch",
    },
    supportVariable: true,
  },
  {
    prop: "disabled",
    label: "只读",
    setter: {
      element: "Switch",
    },
    supportVariable: true,
  },
];


export const CommonSubFieldsPropsSetter = {
  label: "自定义子字段",
  prop: "subFields",
  setter: {
    element: "JsonEditor",
  },
}
