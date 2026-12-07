import { Menu } from "@element-plus/icons-vue";
import { ComponentMetadata, Utils } from "@szkingdom.koca/lowcode-engine";
import {
  getFormModelKey,
} from "../../../../form-lib/utils";
export default {
  componentName: "KuiWfDialog",
  label: "表单弹窗",
  icon: Menu,
  groupCode: "basic",
  describe: "",
  priority: 1,
  configure: {
    supports: {
      "v-if": true,
      "v-model": true,
    },
    component: {
      isContainer: true,
      isModal: true,
      containerPlaceholder: "拖入组件到这里",
      nestingRule: {
        parentWhitelist: ["FormWrapper", "KuiWfFormWrapper"],
      },
    },
    advanced: {
      callbacks: {
        onNodeInitBefore(schema, parent, node: any, isDragScene) {
          if (!isDragScene) return schema;
          setTimeout(() => {
            const key = node.document.setState(node.id, {}, true);
            const res = Utils.createModelPageStateRelatObj(key);
            node.props.propsValue.model = res;
            // node.mergeProps({ model: res });
          });
          return schema;
        },
        onDelete(_, node) {
          const modelKey = node.props.propsValue.model;
          const key = getFormModelKey(node);
          node.document.setState(key, undefined, true);
          const propList = modelKey.value
            .replace("$page.state.", "")
            .split("."); // eg: form.prop_xxx
          // 维护state结构
          let head = { value: node.document.schema.state };
          for (let i = 0; i < propList.length - 1; i++) {
            head = head.value[propList[i]];
          }
          delete head.value[propList[propList.length - 1]];
        },
        onNodeInitEnd() {
          const entry = (this as any).settingEntry;
          if (!entry.code["v-model"]) {
            const name = (this as any).document.setState("dialog", false);
            entry.code["v-model"] = Utils.createModelPageStateRelatObj(name);
          }
        },
      },
    },
  },
  props: [
    {
      prop: "model",
      label: "表单数据",
      supportVariable: true,
      setter: "DataModel",
    },
    {
      prop: "title",
      label: "弹出框标题",
      supportVariable: true,
      setter: "Input",
    },
    {
      prop: "labelWidth",
      label: "标签宽度",
      defaultValue: 120,
      setter: "Number",
    },
    {
      prop: "showClose",
      label: "显示关闭按钮",
      defaultValue: true,
      setter: "Switch",
    },
    {
      prop: "showCancelBtn",
      type: "boolean",
      label: "显示取消按钮",
      defaultValue: true,
      setter: "Switch",
    },
    {
      prop: "showOkBtn",
      type: "boolean",
      label: "显示确定按钮",
      defaultValue: true,
      setter: "Switch",
    },
    {
      prop: "showFooter",
      type: "boolean",
      label: "显示底部",
      defaultValue: true,
      setter: "Switch",
    },
    {
      prop: "okCallback",
      label: "确定回调",
      setter: "Function",
    },
    {
      prop: "cancelCallback",
      label: "取消回调",
      setter: "Function",
    },
    {
      prop: "okBtnProps",
      label: "确定按钮属性",
      setter: "DataModel",
    },
    {
      prop: "cancelBtnProps",
      label: "取消按钮属性",
      setter: "DataModel",
    },
  ],
  schema: {
    componentName: "KuiWfDialog",
    props: {
      title: "请输入标题",
      okBtnProps: { text: "确定" },
      cancelBtnProps: { text: "取消", type: "default" },
      labelWidth: 120,
    },
  },
} as unknown as ComponentMetadata;
