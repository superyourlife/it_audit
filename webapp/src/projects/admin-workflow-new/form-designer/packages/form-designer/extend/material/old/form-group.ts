import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";

export default {
  componentName: "FormGroup",
  label: "表单分组（旧）",
  icon: Menu,
  groupCode: "basic",
  describe: "",
  priority: 1,
  configure: {
    component: {
      isContainer: true,
      containerPlaceholder: "拖入表单元素组件",
      nestingRule: {
        parentWhitelist: ["KuiWfFormWrapper", "FormWrapper", "KuiWfDialog"],
      },
    },
    supports: {
      "v-if": true,
      "v-show": true,
      "v-for": true,
    },
  },
  props: [
    {
      prop: "title",
      label: "分组名称",
      setter: "Input",
    },
    {
      prop: "closable",
      label: "可折叠",
      setter: "Switch",
    },
  ],
  schema: {
    componentName: "FormGroup",
    props: {
      title: "分组名称",
      closable: false,
    },
  },
} as unknown as ComponentMetadata;
