import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../../../../form-lib/config/index";
export default {
  componentName: "KuiWfInput",
  label: "单行文本",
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
      prop: "maxlength",
      label: "最大长度",
      setter: "Number",
    },
    {
      prop: "clearable",
      label: "可清空",
      defaultValue: true,
      setter: "Switch",
    },
    {
      prop: "suffixIcon",
      label: "后缀图标",
      supportVariable: true,
      setter: "IconPicker",
    },
    {
      prop: "prefixIcon",
      label: "前缀图标",
      supportVariable: true,
      setter: "IconPicker",
    },
    // {
    //   prop: "isLabelVisible",
    //   label: "是否显示标签",
    //   setter: "Switch",
    // }
  ],
  schema: {
    componentName: "KuiWfInput",
    props: {
      ...CommonDataEntryPropsDefaultValue,
      prop: "",
      label: "单行文本",
      tips: "",
      placeholder: "请输入",
      width: "50%",
      clearable: true,
    },
  },
} as unknown as ComponentMetadata;
