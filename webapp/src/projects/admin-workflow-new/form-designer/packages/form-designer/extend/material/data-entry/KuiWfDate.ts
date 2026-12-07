import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../../../../form-lib/config/index";
export default {
  componentName: "KuiWfDate",
  label: "日期",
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
        defaultValue: "请选择日期",
      },
    },
    {
      prop: "type",
      label: "类型",
      setter: {
        element: "Select",
        props: {
          options: [
            { label: "年份", value: "year" },
            { label: "月份", value: "month" },
            { label: "日期", value: "date" },
            { label: "星期", value: "week" },
            { label: "日期时间", value: "datetime" },
            { label: "日期时间范围选择", value: "datetimerange" },
            { label: "日期范围选择", value: "daterange" },
            { label: "月份范围选择", value: "monthrange" },
          ],
        },
      },
    },
    {
      prop: "clearable",
      label: "可清空",
      setter: "Switch",
    },
    {
      prop: "startPlaceholder",
      label: "开始日期占位符",
      setter: {
        element: "Input",
        defaultValue: "开始日期",
      },
    },
    {
      prop: "endPlaceholder",
      label: "结束日期占位符",
      setter: {
        element: "Input",
        defaultValue: "结束日期",
      },
    },
    {
      prop: "format",
      label: "显示格式",
      defaultValue: "YYYY-MM-DD",
      setter: {
        element: "Input",
      },
    },
    {
      prop: "valueFormat",
      label: "绑定值格式",
      defaultValue: "YYYYMMDD",
      setter: {
        element: "Input",
      },
    },
    {
      prop: "unlinkPanels",
      label: "不关联面板",
      setter: "Switch",
    },
    {
      prop: "prefixIcon",
      label: "前缀图标",
      setter: {
        element: "IconPicker",
      },
    },
    {
      prop: "max",
      label: "最大值",
      setter: "Number",
    },
    {
      prop: "min",
      label: "最小值",
      setter: "Number",
    },
    {
      prop: "disabledDate",
      label: "禁用日期",
      setter: "MethodSelect",
    },
  ],
  schema: {
    componentName: "KuiWfDate",
    props: {
      ...CommonDataEntryPropsDefaultValue,
      prop: "",
      label: "日期",
      tips: "",
      placeholder: "请输入",
      width: "50%",
    },
  },
} as unknown as ComponentMetadata;
