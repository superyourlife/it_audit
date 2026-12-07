import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../../../../form-lib/config/index";
export default {
  componentName: "KuiWfSwitch",
  label: "开关",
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
      prop: "activeIcon",
      label: "开关打开图标",
      setter: "IconPicker",
    },
    {
      prop: "inactiveIcon",
      label: "开关关闭图标",
      setter: "IconPicker",
    },
    {
      prop: "activeText",
      label: "开关打开文字",
      setter: "Input",
    },
    {
      prop: "inactiveText",
      label: "开关关闭文字",
      setter: "Input",
    },
    {
      prop: "activeValue",
      label: "开关打开值",
      setter: "Input",
    },
    {
      prop: "inactiveValue",
      label: "开关关闭值",
      setter: "Input",
    },
    {
      prop: "activeColor",
      label: "开关打开颜色",
      setter: "Input",
    },
    {
      prop: "inactiveColor",
      label: "开关关闭颜色",
      setter: "Input",
    },
  ],
  schema: {
    ...CommonDataEntryPropsDefaultValue,
    componentName: "KuiWfSwitch",
    props: {
      prop: "",
      label: "开关",
      tips: "",
      width: "50%",
    },
  },
} as unknown as ComponentMetadata;
