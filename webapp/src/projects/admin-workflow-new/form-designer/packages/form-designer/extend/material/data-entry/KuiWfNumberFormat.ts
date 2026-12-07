import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../../../../form-lib/config/index";
export default {
  componentName: "KuiWfNumberFormat",
  label: "数值格式化",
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
      prop: "type",
      label: "格式化类型",
      defaultValue: "thousands",
      setter: {
        element: "Radio",
        props: {
          options: [
            { label: "无", value: "normal" },
            { label: "千分位", value: "thousands" },
            { label: "百分比", value: "hundredRatio" },
            { label: "千分比", value: "thousandRatio" },
          ],
        },
      },
    },
    {
      prop: "min",
      label: "最小值",
      setter: "Number",
    },
    {
      prop: "max",
      label: "最大值",
      setter: "Number",
    },
    {
      prop: "precision",
      label: "精度",
      setter: "Number",
    },
    {
      prop: "padZero",
      label: "补零",
      tip: "精度不足时是否补零",
      setter: "Switch",
    },
    {
      prop: "showChineseNum",
      label: "显示中文数字",
      setter: "Switch",
    },
    {
      prop: "showChineseNumTooltip",
      label: "中文数字提示",
      setter: "Switch",
    },
    {
      prop: "colorList",
      label: "设置数值范围内颜色",
      setter: "DataModel",
      supportVariable: true,
    },
    {
      prop: "textAlign",
      label: "文本对齐",
      defaultValue: "left",
      setter: {
        element: "Radio",
        props: {
          options: [
            { label: "左对齐", value: "left" },
            { label: "右对齐", value: "right" },
          ],
        },
      },
    },
  ],
  schema: {
    componentName: "KuiWfNumberFormat",
    props: {
      ...CommonDataEntryPropsDefaultValue,
      prop: "",
      label: "数值格式化",
      tips: "",
      placeholder: "请输入",
      width: "50%",
    },
  },
} as unknown as ComponentMetadata;
