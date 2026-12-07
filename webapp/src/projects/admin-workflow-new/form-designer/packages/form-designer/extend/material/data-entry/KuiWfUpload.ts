import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../../../../form-lib/config/index";
export default {
  componentName: "KuiWfUpload",
  label: "文件上传",
  icon: Menu,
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
    {
      label: "文件上传地址",
      prop: "uploadUrl",
      setter: "Input",
    },
    {
      label: "上传成功的回调",
      prop: "successCallback",
      supportVariable: true,
      setter: "Function",
      tip: "入参：上传方法的response；出参：一个对象，包含code和url（如果有），如果返回false，中止后续逻辑",
    },
    {
      label: "自定义下载方法",
      prop: "customDownload",
      supportVariable: true,
      setter: "Function",
      tip: "入参：文件信息对象，包含code和url；出参：无",
    },
    {
      label: "最大允许上传个数",
      prop: "limit",
      setter: "Number",
    },
    {
      prop: "multiple",
      label: "是否支持多选",
      setter: "Switch",
    },
    {
      prop: "drag",
      label: "是否支持拖拽上传",
      setter: "Switch",
    },
    {
      prop: "accept",
      label: "接受上传的文件类型",
      setter: "Input",
    },
    {
      label: "最大文件大小(MB)",
      prop: "maxSize",
      setter: "Number",
    },
    {
      label: "最小文件大小(MB)",
      prop: "minSize",
      setter: "Number",
    },
    ...CommonDataEntryPropsSetter,
  ],
  schema: {
    componentName: "KuiWfUpload",
    props: {
      ...CommonDataEntryPropsDefaultValue,
      prop: "",
      label: "文件上传",
      width: "50%",
    },
  },
} as unknown as ComponentMetadata;
