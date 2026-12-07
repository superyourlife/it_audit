import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../../../../form-lib/config/index";
export default {
  componentName: "KuiWfRichtext",
  label: "富文本",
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
    // ...CommonDataEntryPropsSetter.filter((item) => !["width", "labelWidth"].includes(item.prop)),
    ...CommonDataEntryPropsSetter,
    {
      prop: "scriptSrc",
      label: "脚本路径",
      tip: "本地静态加载TinyMCE的路径",
      setter: "Input",
    },
    {
      prop: "config",
      label: "配置对象",
      setter: "DataModel",
      supportVariable: true,
      tip: "富文本编辑器配置对象，详情可以查看koca组件文档",
    },
    {
      prop: "height",
      label: "高度",
      setter: "Number",
    },
  ],
  schema: {
    componentName: "KuiWfRichtext",
    props: {
      ...CommonDataEntryPropsDefaultValue,
      labelWidth: 0,
      label: "",
      prop: "",
      tips: "请输入您的内容......",
      width: "100%",
      height: 400,
    },
  },
} as unknown as ComponentMetadata;
