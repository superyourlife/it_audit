import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";

export default {
  componentName: "FormWrapper",
  label: "自定义表单",
  icon: Menu,
  groupCode: "data",
  describe: "",
  priority: 1,
  configure: {
    component: {
      isContainer: true,
      isForm: true,
    },
    supports: {
      ref: true,
    },
  },
  props: [
    // {
    //   prop: "model",
    //   label: "绑定对象",
    //   setter: {
    //     element: "DataModel",
    //     props: {
    //       readonly: true,
    //     },
    //   },
    // },
    {
      prop: "title",
      label: "标题",
      setter: "Input",
    },
    {
      prop: "labelWidth",
      label: "标签宽度",
      setter: "Number",
    },
  ],
  schema: {
    componentName: "FormWrapper",
    props: {
      title: "请输入标题",
      model: {},
      labelWidth: 120,
    },
    children: [],
    ref: "formWrapperRef",
  },
} as unknown as ComponentMetadata;
