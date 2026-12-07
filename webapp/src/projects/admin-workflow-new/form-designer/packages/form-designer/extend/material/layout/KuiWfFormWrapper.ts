import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";

export default {
  componentName: "KuiWfFormWrapper",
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
    {
      prop: "title",
      label: "标题",
      setter: "Input",
    },
    {
      prop: "headerVisible",
      label: "显示标题",
      setter: "Switch",
    },
    {
      prop: "labelWidth",
      label: "标签宽度",
      setter: "Number",
    },
    {
      prop: "linkageRules",
      label: "表单联动规则",
      setter: "LinkageRulesSetter",
    },
    {
      prop: "padding",
      label: "内边距",
      setter: "StyleNumberSetter",
    },
    {
      prop: "beforeSubmit",
      label: "提交前事件",
      setter: {
        element: "Function",
        props: {
          parameter: [
            {
              paramName: "context",
              paramType: "object",
              paramStruct: {
                type: "object",
                value: {},
              },
            },
          ],
        },
      },
    },
    {
      prop: "afterSubmit",
      label: "提交后事件",
      setter: {
        element: "Function",
        props: {
          parameter: [
            {
              paramName: "context",
              paramType: "object",
              paramStruct: {
                type: "object",
                value: {},
              },
            },
          ],
        },
      },
    },
  ],
  schema: {
    componentName: "KuiWfFormWrapper",
    props: {
      title: "请输入标题",
      model: {},
      headerVisible: true,
      labelWidth: 120,
      padding: "24 40 24 40",
      linkageRules: [],
    },
    children: [],
    ref: "formWrapperRef",
  },
} as unknown as ComponentMetadata;
