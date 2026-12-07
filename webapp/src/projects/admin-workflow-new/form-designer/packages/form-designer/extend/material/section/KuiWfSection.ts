import { ComponentMetadata } from "@jzlc/types";

export default {
  componentName: "KuiWfSection",
  label: "区块容器",
  icon: "material-lc-div",
  groupCode: "basic",
  groupName: "",
  describe: "",
  priority: 4,
  configure: {
    component: {
      isContainer: false,
    },
    supports: {
      "v-if": true,
      "v-show": true,
      "v-for": false,
    },
  },
  props: [],
  schema: {
    componentName: "KuiWfSection",
    componentMetaFrom: "KuiWfSection",
    props: {},
  },
} as ComponentMetadata;
