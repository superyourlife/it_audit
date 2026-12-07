import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../../../../form-lib/config/index";
export default {
  componentName: "KuiWfTime",
  label: "时间",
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
        defaultValue: "请选择时间",
      },
    },
    {
      prop: "clearable",
      label: "可清空",
      setter: "Switch",
    },
    {
      prop: "startPlaceholder",
      label: "开始占位符",
      setter: "Input",
    },
    {
      prop: "endPlaceholder",
      label: "结束占位符",
      setter: "Input",
    },
    {
      prop: "unlinkPanels",
      label: "不关联面板",
      setter: "Switch",
    },
    {
      prop: "isRange",
      label: "是否为时间范围",
      setter: "Switch",
    },
    {
      prop: "prefixIcon",
      label: "前缀图标",
      setter: "IconPicker",
    },
  ],
  schema: {
    ...CommonDataEntryPropsDefaultValue,
    componentName: "KuiWfTime",
    props: {
      prop: "",
      label: "时间",
      tips: "",
      placeholder: "请输入",
      width: "50%",
    },
  },
} as unknown as ComponentMetadata;
