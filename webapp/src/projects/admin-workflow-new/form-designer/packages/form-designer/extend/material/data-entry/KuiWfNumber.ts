import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../../../../form-lib/config/index";
export default {
  componentName: "KuiWfNumber",
  label: "数值",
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
      setter: "Input",
    },
    {
      prop: "clearable",
      label: "可清空",
      setter: "Switch",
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
      prop: "controls",
      label: "使用控制按钮",
      defaultValue: true,
      setter: "Switch",
    },
    {
      prop: "controlsPosition",
      label: "控制按钮位置",
      setter: {
        element: "Radio",
        props: {
          options: [
            { label: "默认值", value: "" },
            { label: "右", value: "right" },
          ],
        },
      },
    },
    {
      prop: "step",
      label: "步长",
      defaultValue: 1,
      setter: "Number",
    },
    {
      prop: "stepStrictly",
      label: "严格步长",
      setter: "Switch",
      defaultValue: false,
    },
    {
      prop: "precision",
      label: "精度",
      setter: "Number",
    },
    {
      prop: "valueOnClear",
      label: "清空后的值",
      setter: "Number",
    },
    {
      prop: "textAlign",
      label: "文本对齐",
      defaultValue: "center",
      setter: {
        element: "Radio",
        props: {
          options: [
            { label: "左对齐", value: "left" },
            { label: "居中", value: "center" },
            { label: "右对齐", value: "right" },
          ],
        },
      },
    },
    // {
    //   prop: "isLabelVisible",
    //   label: "是否显示标签",
    //   setter: "Switch",
    // }
  ],
  schema: {
    componentName: "KuiWfNumber",
    props: {
      ...CommonDataEntryPropsDefaultValue,
      prop: "",
      label: "数值",
      tips: "",
      placeholder: "请输入",
      width: "50%",
      controls: true,
      controlsPosition: "right",
      textAlign: "left",
    },
  },
} as unknown as ComponentMetadata;
