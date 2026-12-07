import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata } from "@szkingdom.koca/lowcode-engine";
import {
  dataEnteryOnNodeInitBefore,
  dataEnteryOnNodeDelete,
  CommonDataEntryPropsDefaultValue,
  CommonDataEntryPropsSetter,
} from "../../../../form-lib/config/index";
export default {
  componentName: "KuiWfAvatar",
  label: "头像上传",
  icon: Menu,
  groupCode: "wfDataEnter",
  priority: 1,
  configure: {
    supports: {
      "v-if": true,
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
      label: "头像上传地址",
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
      label: "最大头像大小(MB)",
      prop: "maxSize",
      setter: "Number",
    },
    {
      label: "最小头像大小(MB)",
      prop: "minSize",
      setter: "Number",
    },
    ...CommonDataEntryPropsSetter,
  ],
  schema: {
    componentName: "KuiWfAvatar",
    props: {
      ...CommonDataEntryPropsDefaultValue,
      label: "头像",
      accept: ".png,.jpg,.jpeg",
    },
  },
} as unknown as ComponentMetadata;
