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
      events: [
        {
          name: "submit",
          description: "提交时",
        },
        {
          name: "reset",
          description: "重置时",
        },
      ],
    },
  },
  props: [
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
      prop: "isCollapsed",
      label: "是否折叠",
      setter: "Switch",
      defaultValue: true,
    },
    {
      prop: "beforeSubmit",
      label: "提交前处理",
      setter: {
        element: "Function",
        props: {
          parameter: [
            {
              paramName: "payload",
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
      prop: "size",
      label: "组件尺寸",
      setter: {
        element: "Select",
        props: {
          options: [
            {
              label: "小",
              value: "small",
            },
            {
              label: "中",
              value: "default",
            },
            {
              label: "大",
              value: "large",
            },
          ],
        },
      }
    },
  ],
  schema: {
    componentName: "KuiWfFormWrapper",
    props: {
      model: {},
      labelWidth: 120,
      padding: "24 40 24 40",
      linkageRules: [],
      size: "small",
      isCollapsed: true,
    },
    children: [],
    ref: "formWrapperRef",
  },
} as unknown as ComponentMetadata;
