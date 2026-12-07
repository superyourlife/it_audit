import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../utils";
export default {
  componentName: "KuiWfTimeSelect",
  label: "时间",
  icon: "material-kui-time",
  groupCode: "wfDataEnter",
  priority: 1,
  configure: {
    supports: {
      "v-if": true,
      events: ["blur", "focus", "clear", "change"],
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
      prop: "start",
      label: "开始时间",
      setter: "Input",
    },
    {
      prop: "end",
      label: "结束时间",
      setter: "Input",
    },
    {
      prop: "step",
      label: "间隔时间",
      setter: "Input",
    },
    {
      prop: "format",
      label: "时间格式",
      setter: "Input",
    },
    {
      prop: "editable",
      label: "是否可输入",
      setter: "Switch",
    },
  ],
  schema: {
    ...CommonDataEntryPropsDefaultValue,
    componentName: "KuiWfTimeSelect",
    props: {
      prop: "",
      label: "时间选择",
      placeholder: "请选择时间",
      width: "50%",
    },
  },
} as unknown as ComponentMetadata;
