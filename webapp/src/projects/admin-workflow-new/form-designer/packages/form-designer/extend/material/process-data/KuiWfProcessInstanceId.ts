import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
export default {
  componentName: "KuiWfProcessInstanceId",
  label: "流程实例ID",
  icon: Menu,
  groupCode: "wfDataEnter",
  priority: 1,
  configure: {
    supports: {
      "v-if": true,
    }
  },
  props: [
    {
      prop: "width",
      label: "宽度",
      defaultValue: "50%",
      setter: {
        element: "WidthSetter",
      },
    },
    {
      prop: "label",
      label: "标签",
      defaultValue: "流程ID",
      setter: {
        element: "Input",
      },
    },
  ],
  schema: {
    componentName: "KuiWfProcessInstanceId",
    props: {},
  },
} as unknown as ComponentMetadata;
