import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../../../../form-lib/config/index";
export default {
  componentName: "KuiWfAutocomplete",
  label: "建议输入框",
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
      prop: "minlength",
      label: "最小长度",
      setter: "Number",
    },
    {
      prop: "maxlength",
      label: "最大长度",
      setter: "Number",
    },
    {
      prop: "clearable",
      label: "可清空",
      setter: "Switch",
    },
    {
      prop: "suffixIcon",
      label: "后缀图标",
      setter: "IconPicker",
    },
    {
      prop: "prefixIcon",
      label: "前缀图标",
      setter: "IconPicker",
    },
    // {
    //   prop: "isLabelVisible",
    //   label: "是否显示标签",
    //   setter: "Switch",
    // }
  ],
  schema: {
    componentName: "KuiWfAutocomplete",
    props: {
      ...CommonDataEntryPropsDefaultValue,
      prop: "",
      label: "建议输入框",
      tips: "",
      placeholder: "请输入",
      width: "50%",
    },
  },
} as unknown as ComponentMetadata;
