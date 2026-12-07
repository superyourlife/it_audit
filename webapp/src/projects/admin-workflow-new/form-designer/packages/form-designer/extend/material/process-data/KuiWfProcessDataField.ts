import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
export default {
  componentName: "KuiWfProcessDataField",
  label: "流程数据字段",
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
      prop: "field",
      label: "字段",
      setter: {
        element: "Select",
        props: {
          clearable: true,
          filterable: true,
          allowCreate: true,
          options: [
            { label: "流程编号", value: "processInstanceSeq" },
            { label: "创建人编号", value: "starter" },
            { label: "创建人名字", value: "starterName" },
            { label: "创建时间", value: "createTime" },
          ],
        },
      },
    },
    {
      prop: "label",
      label: "标签",
      setter: {
        defaultValue: "流程数据",
        element: "Input",
      },
    },
    {
      prop: "width",
      label: "宽度",
      defaultValue: "50%",
      setter: {
        element: "WidthSetter",
      },
    },
    {
      prop: "labelWidth",
      label: "标签宽度",
      setter: "Number",
    },
    {
      prop: "tips",
      label: "提示",
      setter: "Input",
    },
  ],
  schema: {
    componentName: "KuiWfProcessDataField",
    props: {
      label: "流程数据",
      field: "processInstanceSeq",
    },
  },
} as unknown as ComponentMetadata;
