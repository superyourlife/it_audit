import { Menu } from "@element-plus/icons-vue";
import { Assets, ComponentMetadata } from "@szkingdom.koca/lowcode-engine";

const originalPropsMap = Assets.components.KuiUSelect.props!.reduce((m, item) => {
  if (item.prop) {
    m[item.prop] = item;
  }
  return m;
}, {});

export default {
  componentName: "KuiWfStaffPicker",
  label: "人员选择器",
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
    originalPropsMap["disabled"],
    originalPropsMap["multiple"],
    originalPropsMap["collapse-tags"],
    originalPropsMap["eager"],
  ],
  schema: {
    componentName: "StaffPicker",
    props: {
      eager: true,
    },
  },
} as unknown as ComponentMetadata;
