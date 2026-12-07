import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../utils";
export default {
  componentName: "KuiWfTreeSelect",
  label: "树形下拉框",
  icon: "material-kui-treeselect",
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
        defaultValue: "请输入",
      },
    },
    {
      prop: "clearable",
      label: "可清空",
      setter: "Switch",
    },
    {
      prop: "multiple",
      label: "是否多选",
      setter: "Switch",
    },
    {
      prop: "checkAll",
      label: "全选",
      setter: "Switch",
    },
    {
      prop: "collapseTags",
      label: "折叠",
      setter: "Switch",
    },
    {
      prop: "adaptiveTags",
      label: "自适应",
      setter: "Switch",
    },
    {
      prop: "data",
      label: "选项",
      supportVariable: true,
      setter: "DataModel",
    },
    {
      prop: "labelKey",
      label: "labelKey",
      setter: "Input",
    },
    {
      prop: "valueKey",
      label: "valueKey",
      setter: "Input",
    },
    {
      prop: "showCheckbox",
      label: "显示复选框",
      setter: "Switch",
    },
    {
      prop: "checkStrictly",
      label: "父子节点不关联",
      setter: "Switch",
    },
    {
      prop: "filterable",
      label: "可搜索",
      setter: "Switch",
    },
  ],
  schema: {
    ...CommonDataEntryPropsDefaultValue,
    componentName: "KuiWfTreeSelect",
    props: {
      prop: "",
      label: "树形下拉框",
      tips: "",
      placeholder: "请选择",
      width: "50%",
      data: [
        {
          value: "1",
          label: "Level one 1",
          children: [
            {
              value: "1-1",
              label: "Level two 1-1",
              children: [
                {
                  value: "1-1-1",
                  label: "Level three 1-1-1",
                },
              ],
            },
          ],
        },
        {
          value: "2",
          label: "Level one 2",
          children: [
            {
              value: "2-1",
              label: "Level two 2-1",
              children: [
                {
                  value: "2-1-1",
                  label: "Level three 2-1-1",
                },
              ],
            },
            {
              value: "2-2",
              label: "Level two 2-2",
              children: [
                {
                  value: "2-2-1",
                  label: "Level three 2-2-1",
                },
              ],
            },
          ],
        },
        {
          value: "3",
          label: "Level one 3",
          children: [
            {
              value: "3-1",
              label: "Level two 3-1",
              children: [
                {
                  value: "3-1-1",
                  label: "Level three 3-1-1",
                },
              ],
            },
            {
              value: "3-2",
              label: "Level two 3-2",
              children: [
                {
                  value: "3-2-1",
                  label: "Level three 3-2-1",
                },
              ],
            },
          ],
        },
      ],
    },
  },
} as unknown as ComponentMetadata;
