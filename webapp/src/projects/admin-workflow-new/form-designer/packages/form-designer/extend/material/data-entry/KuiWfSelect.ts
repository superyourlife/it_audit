import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../../../../form-lib/config/index";
export default {
  componentName: "KuiWfSelect",
  label: "下拉框",
  icon: Menu,
  groupCode: "wfDataEnter",
  priority: 1,
  configure: {
    supports: {
      "v-if": true,
      events: ["blur", "focus", "input", "clear", "change"],
      ref: true,
    },
    advanced: {
      callbacks: {
        onNodeInitBefore: dataEnteryOnNodeInitBefore,
        onDelete: dataEnteryOnNodeDelete,
      },
    },
  },
  props: [
    ...CommonDataEntryPropsSetter,
    {
      prop: "placeholder",
      label: "占位符",
      setter: {
        element: "Input",
        defaultValue: "请输入",
      },
    },
    {
      prop: "clearable",
      label: "可清空",
      setter: "Switch",
    },
    {
      prop: "options",
      label: "选项",
      supportVariable: true,
      setter: "DataModel",
    },
    {
      prop: "labelKey",
      label: "labelKey",
      setter: "Input",
    },
    {
      prop: "valueKey",
      label: "valueKey",
      setter: "Input",
    },
    {
      prop: "dict",
      label: "字典",
      setter: "Input",
    },
    {
      prop: "filterable",
      label: "可搜索",
      setter: "Switch",
    },
    {
      prop: "autoSelect",
      label: "自动选择",
      setter: "Switch",
    },
    {
      prop: "fitInputWidth",
      label: "下拉框宽度对齐输入框",
      setter: "Switch",
    },
    {
      prop: "allowCreate",
      label: "允许创建",
      setter: "Switch",
    },
    {
      prop: "remote",
      label: "远程搜索",
      setter: "Switch",
    },
    {
      prop: "remoteMethod",
      label: "远程搜索方法",
      setter: "Function",
    },
    {
      prop: "remoteDelay",
      label: "远程搜索延迟",
      setter: "Number",
    },
    {
      prop: "noMatchText",
      label: "无匹配提示",
      setter: "Input",
    },
    {
      prop: "noDataText",
      label: "无数据提示",
      setter: "Input",
    },
    {
      prop: "useVirtual",
      label: "大数据下拉框",
      setter: "Switch",
    },
    {
      prop: "formatSelectOption",
      label: "格式化选项",
      setter: "Function",
    },
  ],
  schema: {
    componentName: "KuiWfSelect",
    props: {
      ...CommonDataEntryPropsDefaultValue,
      prop: "",
      label: "下拉框",
      tips: "",
      placeholder: "请选择",
      width: "50%",
      options: [
        {
          label: "选项1",
          value: "1",
        },
        {
          label: "选项2",
          value: "2",
        },
        {
          label: "选项3",
          value: "3",
        },
      ],
    },
  },
} as unknown as ComponentMetadata;
