/*
 * @Author: luoguo
 * @Date: 2024-09-25 10:35:14
 * @LastEditTime: 2025-07-01 14:01:29
 * @LastEditors: luoguo
 * @Description:
 */

import { cloneDeep } from "lodash-es";
import { extendMobileComponentsMap } from "/@/projects/admin-workflow-new/form-extends";

const extendComponentsTransMap = {};
Object.keys(extendMobileComponentsMap).forEach((key) => {
  const name = key.endsWith("Mobile")
    ? key.replace(/(.*)(Mobile)/, (_, before, match) => before)
    : key;
  extendComponentsTransMap[name] = key;
});

export const transComponentsMap = {
  KuiWfFormWrapper: "KuiWfmFormWrapper",
  KuiWfFormGroup: "KuiWfmFormGroup",
  KuiFormItem: "KuiWfmFormItem",
  FormRow: "KuiWfmFormItem",
  KuiButton: "KuiWfmButton",
  KuiWfSwitch: "KuiWfmSwitch",
  KuiWfInput: "KuiWfmInput",
  KuiWfTextarea: "KuiWfmTextarea",
  KuiWfRadio: "KuiWfmSelect",
  KuiWfSelect: "KuiWfmSelect",
  KuiWfCheckbox: "KuiWfmSelectMultiple",
  KuiWfSelectMultiple: "KuiWfmSelectMultiple",
  KuiWfTime: "KuiWfmTime",
  KuiWfDate: "KuiWfmDate",
  LcLayout: "KuiWfmFormItem",
  LcDiv: "KuiWfmFormItem",
  LcBlock: "KuiWfmBlock",
  KuiTableEdit: "KuiWfmTableEdit",
  KuiTabs: "KuiWfmTabs",
  KuiTabPane: "KuiWfmTab",
  KuiWfUpload: "KuiWfmUpload",
  FileUpload: "KuiWfmFileUpload",
  KuiWfNumber: "KuiWfmNumber",
  KuiWfNumberFormat: "KuiWfmNumberFormat",
  KuiWfAvatar: "KuiWfmAvatar",
  KuiWfRichtext: "KuiWfmRichtext",
  KuiWfTreeSelect: "KuiWfmTreeSelect",
  KuiWfTreeSelectMultiple: "KuiWfmTreeSelectMultiple",
  KuiWfCascader: "KuiWfmCascader",
  KuiWfProcessDataField: "KuiWfmProcessDataField",
  KuiWfDialog: "KuiWfmDialog",
  ...extendComponentsTransMap,
};

export function replaceComponent(schema, componentName, newComponentName) {
  if (schema.componentName == componentName) {
    schema.componentName = newComponentName;
  }
  schema.children?.forEach((child) => {
    replaceComponent(child, componentName, newComponentName);
  });
}

export function replaceComponentsName(schema) {
  if (schema && schema.componentName) {
    schema.componentName = transComponentsMap[schema.componentName] || schema.componentName;
  }
  if (schema && schema.children) {
    schema.children.forEach((child) => replaceComponentsName(child));
  }
}

export function flattenChildren(obj) {
  if (!obj || typeof obj !== "object") return;

  if (Array.isArray(obj.children)) {
    obj.children = obj.children.map((child) => {
      // 如果是 LcBlock 节点，进行平铺处理
      if (child.componentName === "LcBlock") {
        child.children = flattenAndFilterChildren(child.children);
      } else {
        flattenChildren(child);
      }
      return child;
    });
  }
}

// 递归处理，将非 LcBlock 和 LcLayout 的子节点平铺到 LcBlock 下一级
export function flattenAndFilterChildren(children) {
  let flattenedChildren: any[] = [];

  if (Array.isArray(children)) {
    children.forEach((child) => {
      if (child.componentName === "LcLayout" || child.componentName === "LcBlock") {
        // 如果是 LcLayout 或 LcBlock，递归处理它的 children
        if (child.children) {
          flattenedChildren.push(...flattenAndFilterChildren(child.children));
        }
      } else {
        // 非 LcLayout 和 LcBlock 节点保留
        flattenedChildren.push(child);
      }
    });
  }

  return flattenedChildren;
}

function lcDivCompatible(schema) {
  if (schema.children && Array.isArray(schema.children)) {
    schema.children.forEach((child) => {
      if (child.componentName === "LcDiv") {
        if (child.props && child.props.__Init && child.props.__Init.type == "JSExpression") {
          if (!child.props.__Init.value) {
            child.props.__Init.value = "() => {}";
          }
        }
      }
      lcDivCompatible(child);
    });
  }
}

export function transSchemaToMobileH5(schema, headerVisible = true) {
  const mobileSchema = cloneDeep(schema);
  const formWrapper = mobileSchema.children.find(
    (child) => child.componentName === "KuiWfFormWrapper",
  );
  formWrapper.props.headerVisible = headerVisible;
  lcDivCompatible(mobileSchema);
  flattenChildren(mobileSchema);
  replaceComponentsName(mobileSchema);
  return mobileSchema;
}
