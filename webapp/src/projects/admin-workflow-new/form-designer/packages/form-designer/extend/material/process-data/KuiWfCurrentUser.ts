import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";

export default {
  componentName: "CurrentUser",
  label: "当前用户",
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
  props: [],
  schema: {
    componentName: "CurrentUser",
  },
} as unknown as ComponentMetadata;
