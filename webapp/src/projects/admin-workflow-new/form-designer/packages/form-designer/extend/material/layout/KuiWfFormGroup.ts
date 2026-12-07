import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";

export default {
  componentName: "KuiWfFormGroup",
  label: "表单分组",
  icon: Menu,
  groupCode: "basic",
  describe: "",
  priority: 1,
  configure: {
    supports: {
      "v-if": true,
      // "v-show": true,
      // "v-for": true,
    },
    component: {
      isContainer: true,
      containerPlaceholder: "拖入表单元素组件",
      nestingRule: {
        parentWhitelist: [
          "FormWrapper",
          "KuiWfDialog",
          "KuiWfFormWrapper",
          "KuiTabPane",
          // 临时处理，为了支持 KuiWfSectionContainer 中可以拖入分组组件
          "LcDiv",
        ],
      },
    },
  },
  props: [
    {
      prop: "title",
      label: "分组标题",
      setter: "Input",
    },
    {
      prop: "description",
      label: "分组描述",
      setter: "Input",
      supportVariable: true,
      tip: "支持HTML标签",
    },
    {
      prop: "closable",
      label: "可折叠",
      setter: "Switch",
    },
  ],
  schema: {
    componentName: "KuiWfFormGroup",
    props: {
      title: "分组名称",
      closable: false,
    },
  },
} as unknown as ComponentMetadata;
