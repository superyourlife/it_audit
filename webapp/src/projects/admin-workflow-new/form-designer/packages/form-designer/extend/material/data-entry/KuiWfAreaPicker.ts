import { Menu } from "@element-plus/icons-vue";
import { Assets, ComponentMetadata } from "@szkingdom.koca/lowcode-engine";

const originalPropsMap = Assets.components.KuiCascader.props!.reduce((m, item) => {
  if (item.prop) {
    m[item.prop] = item;
  }
  return m;
}, {});

export default {
  componentName: "KuiWfAreaPicker",
  label: "地址选择器",
  icon: Menu,
  groupCode: "data",
  describe: "",
  priority: 1,
  configure: {
    supports: {
      "v-if": true,
      "v-show": true,
      "v-for": true,
      "v-model": true,
    },
  },
  props: [
    originalPropsMap["size"],
    {
      label: "类型",
      prop: "areaLevel",
      setter: {
        element: "Select",
        props: {
          options: [
            { label: "省", value: 1 },
            { label: "省 / 市", value: 2 },
            { label: "省 / 市 / 区", value: 3 },
          ],
        },
      },
    },
    originalPropsMap["placeholder"],
    originalPropsMap["disabled"],
    originalPropsMap["clearable"],
    {
      label: "多选",
      prop: "multiple",
      tip: "是否多选",
      setter: "Switch",
      supportVariable: true,
    },
    {
      label: "严格层级关系",
      prop: "checkStrictly",
      tip: "是否严格的遵守父子节点不互相关联",
      setter: "Switch",
      supportVariable: true,
    },
    // emitPath = false + lazyLoad 无法回填
    // {
    //   label: "路径数组",
    //   prop: "emitPath",
    //   tip: "在选中节点改变时，是否返回由该节点所在的各级菜单的值所组成的数组，若设置 false，则只返回该节点的值",
    //   setter: "Switch",
    //   supportVariable: true,
    // },
  ],
  schema: {
    componentName: "AreaPicker",
    props: {
      initCode: "./100000",
      areaLevel: 3,
      emitPath: true,
    },
  },
} as unknown as ComponentMetadata;
