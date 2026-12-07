import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../../../../form-lib/config/index";
export default {
  componentName: "KuiWfTextarea",
  label: "多行文本",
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
      },
    },
    {
      prop: "maxlength",
      label: "最大长度",
      setter: "Number",
    },
    {
      prop: "rows",
      label: "行数",
      defaultValue: 2,
      setter: {
        element: "Number",
        min: 2,
      },
    },
    // {
    //   prop: "showWordLimit",
    //   label: "显示字数限制",
    //   defaultValue: true,
    //   setter: {
    //     element: "Switch",
    //   },
    // },
    // {
    //   prop: "isLabelVisible",
    //   label: "是否显示标签",
    //   setter: "Switch",
    // }
  ],
  schema: {
    ...CommonDataEntryPropsDefaultValue,
    componentName: "KuiWfTextarea",
    props: {
      prop: "",
      label: "多行文本",
      tips: "",
      placeholder: "请输入",
      width: "50%",
      rows: 2,
    },
  },
} as unknown as ComponentMetadata;
