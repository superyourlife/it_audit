import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../../../../form-lib/config/index";

export default {
  componentName: "KuiWfRadio",
  label: "单选框",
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
      prop: "options",
      label: "选项列表",
      setter: "DataModel",
      supportVariable: true,
    },
    {
      prop: "dict",
      label: "字典",
      setter: "Input",
    },
    {
      prop: "labelKey",
      label: "labelKey",
      defaultValue: "label",
      setter: "Input",
    },
    {
      prop: "valueKey",
      label: "valueKey",
      defaultValue: "value",
      setter: "Input",
    },
  ],
  schema: {
    componentName: "KuiWfRadio",
    props: {
      ...CommonDataEntryPropsDefaultValue,
      prop: "",
      label: "单选框",
      tips: "",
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
      ],
    },
  },
} as unknown as ComponentMetadata;
