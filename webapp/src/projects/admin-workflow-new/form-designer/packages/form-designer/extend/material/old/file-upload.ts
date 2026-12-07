import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";

export default {
  componentName: "FileUpload",
  label: "附件上传",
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
    {
      prop: "title",
      label: "按钮内容",
      setter: "Input",
    },
    {
      prop: "tip",
      label: "提示文字",
      setter: "Input",
    },
    {
      prop: "multiple",
      label: "多选",
      setter: "Switch",
    },
    {
      prop: "limit",
      label: "最大上传文件数量",
      setter: "Input",
    },
    {
      prop: "accept",
      label: "接受上传的文件类型",
      setter: "Input",
    },
    {
      prop: "contractUrl",
      label: "自动抓取合同url",
      setter: "Input",
      supportVariable: true,
    },
  ],
  schema: {
    componentName: "FileUpload",
    props: {
      title: "附件上传",
      multiple: false,
      limit: 3,
    },
  },
} as unknown as ComponentMetadata;
