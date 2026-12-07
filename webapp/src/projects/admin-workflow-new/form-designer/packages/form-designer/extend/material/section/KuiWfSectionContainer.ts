import { ComponentMetadata } from "@jzlc/types";
import { SectionOnNodeDelete } from "../../../../form-lib/config";

export default {
  componentName: "KuiWfSectionContainer",
  label: "表单区块",
  icon: "material-lc-div",
  groupCode: "basic",
  groupName: "",
  describe: "",
  priority: 4,
  configure: {
    component: {
      isContainer: true,
    },
    supports: {
      "v-if": true,
      "v-show": true,
      "v-for": true,
    },
    advanced: {
      callbacks: {
        onDelete: SectionOnNodeDelete,
      },
    },
  },
  props: [
    {
      prop: "label",
      label: "区块名称",
      setter: "Input",
    },
    {
      prop: "prop",
      label: "区块标识",
      setter: "Input",
    },
    // {
    //   prop: "description",
    //   label: "分组描述",
    //   setter: "Input",
    //   supportVariable: true,
    //   tip: "支持HTML标签",
    // },
    {
      prop: "closable",
      label: "可折叠",
      setter: "Switch",
    },
    {
      label: "初始化事件",
      prop: "Init",
      setter: "InlineFunction",
      supportVariable: false,
    },
  ],
  schema: {
    componentName: "KuiWfSectionContainer",
    props: {
      label: "表单区块",
      closable: true,
    },
  },
} as ComponentMetadata;
