import { Menu } from "@element-plus/icons-vue";
import { Assets, ComponentMetadata } from "@szkingdom.koca/lowcode-engine";

const originalPropsMap = Assets.components.KuiTreeSelect.props!.reduce((m, item) => {
  if (item.prop) {
    m[item.prop] = item;
  }
  return m;
}, {});

const originalSelectPropsMap = Assets.components.KuiSelect.props!.reduce((m, item) => {
  if (item.prop) {
    m[item.prop] = item;
  }
  return m;
}, {});

export default {
  componentName: "DepartmentPicker",
  label: "部门选择器",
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
    originalPropsMap["width"],
    originalPropsMap["disabled"],
    originalPropsMap["placeholder"],
    originalPropsMap["clearable"],
    originalSelectPropsMap["multiple"],
    originalSelectPropsMap["multiple-limit"],
    originalSelectPropsMap["collapse-tags"],
    originalPropsMap["show-checkbox"],
    originalPropsMap["check-on-click-node"],
    originalPropsMap["check-strictly"],
    originalPropsMap["default-checked-keys"],
    originalPropsMap["render-after-expand"],
  ],
  schema: {
    componentName: "DepartmentPicker",
  },
} as unknown as ComponentMetadata;
