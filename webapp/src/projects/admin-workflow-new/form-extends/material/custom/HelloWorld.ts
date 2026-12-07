import { CommonDataEntryPropsSetter, dataEnteryOnNodeDelete, dataEnteryOnNodeInitBefore } from "@/projects/admin-workflow-new/form-designer/packages/form-lib/config";
import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";

export default {
  componentName: "HelloWorld",
  label: "Hello World",
  icon: Menu,
  groupCode: "custom",
  groupName: "自定义组件",
  groupIndex: 0, // 分组顺序
  describe: "",
  priority: 1,
  configure: {
    supports: {
      "v-if": true,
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
  ],
  schema: {
    componentName: "HelloWorld",
    props: {
      prop: "starInfo",
    },

  },
} as unknown as ComponentMetadata;
