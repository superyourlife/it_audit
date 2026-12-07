import { Assets } from "@szkingdom.koca/lowcode-engine";

export const COMP_NAME_FORM_WRAPPER = ["KuiWfFormWrapper", "FormWrapper", "KuiForm"];

export const WF_FORM_WRAPPER = "KuiWfFormWrapper";

export const FORM_WRAPPER = "FormWrapper";

// Form组件名称
export const COMP_NAME_FORM = "KuiForm";

// FormItem组件名称
export const COMP_NAME_FORM_ITEM = "KuiFormItem";

// SubForm组件名称
export const COMP_NAME_SUB_FORM = "KuiTableEdit";

// 页面组件名称
export const COMP_NAME_PAGE = "kui-b-page";

export const COMP_NAME_SECTION = "KuiWfSectionContainer";

export const FORM_CONTAINER_COMPONENTS = ["KuiWfFormWrapper", "KuiWfDialog", "FormWrapper"];

// FormItem组件下支持的全部组件
export const FORM_COMPONENTS = [
  // basic
  "KuiForm",
  "KuiDate",
  "KuiSlider",
  "KuiAutocomplete",
  "KuiCascader",
  "KuiCheckbox",
  "KuiCheckboxGroup",
  "KuiInput",
  "KuiNumber",
  "KuiNumberFormat",
  "KuiRadio",
  "KuiRadioGroup",
  "KuiRange",
  "KuiSelect",
  "KuiSwitch",
  "KuiTableEdit",
  "KuiTextarea",
  "KuiTime",
  "KuiTimeSelect",
  "KuiTreeSelect",
  "KuiUSelect",
  "KuiUpload",
  // business
  "FileUpload",
  "CurrentUser",
  "DepartmentPicker",
  "AreaPicker",
  "StaffPicker",
  "WfTable",
];

// 支持配置 disabled 属性的组件集合，将FormItem视为可禁用的
export const canEditableCompSet = new Set([COMP_NAME_FORM_ITEM]);

// 支持配置 required 属性的组件集合
export const canSetRequiredCompSet = new Set();

Object.keys(Assets.components).forEach((key) => {
  if (Assets.components[key].props?.find((i) => i.prop === "disabled")) {
    canEditableCompSet.add(key);
  }
  if (Assets.components[key].props?.find((i) => i.prop === "required")) {
    canSetRequiredCompSet.add(key);
  }
});

// workflow拓展属性名称：prop值
export const WORKFLOW_PROP = "_p";

// workflow拓展属性名称：label值
export const WORKFLOW_LABEL_PROP = "_pl";
// export const WORKFLOW_LABEL_PROP = "label";

// workflow拓展属性名称：数据类型
export const WORKFLOW_DATA_TYPE = "_pd";

// 布局 layout
export const layoutComSet = new Set([
  "KuiWfFormGroup",
  "FormGroup",
  "KuiWfDialog",
  "KuiTabs",
  "KuiTabPane",
]);

// 数据录入 entry
export const WfDataEntryComSet = new Set([
  "KuiWfInput",
  "KuiWfTextarea",
  "KuiWfRadio",
  "KuiWfCheckbox",
  "KuiWfNumber",
  "KuiWfNumberFormat",
  "KuiWfDate",
  "KuiWfTime",
  "KuiWfTimeSelect",
  "KuiWfSwitch",
  "KuiWfSelect",
  "KuiWfSelectMultiple",
  "KuiWfTreeSelect",
  "KuiWfTreeSelectMultiple",
  "KuiWfCascader",
  "KuiWfRichtext",
  "KuiWfUpload",
  "KuiWfAvatar",
  // "KuiWfAutocomplete",
]);

// 流程数据字段
export const WfProcessDataFieldComSet = new Set([
  // "KuiWfProcessInstanceId",
  // "KuiWfProcessStartUser",
  // "KuiWfProcessStartTime",
  "KuiWfProcessDataField",
]);

export const WfProComponents = new Set(["KuiTableEdit", "KuiWfSectionContainer"]);

// 数据录入 entry
export const enterComSet = new Set([
  "KuiInput",
  "KuiTextarea",
  "KuiSelect",
  // "KuiRadio",
  "KuiRadioGroup",
  // "KuiCheckbox",
  "KuiCheckboxGroup",
  "KuiSwitch",
  "KuiSlide",
  "KuiNumberFormat",
  "KuiDate",
  "KuiTime",
  "KuiWfTimeSelect",
  "KuiTreeSelect",
  "KuiCascader",
  // "KuiRange",
  "KuiAutocomplete",
  // "KuiJsonEditor",
  "FileUpload",
]);

// 数据展示 display
export const displayComSet = new Set(["WfTable"]);

// 常用
export const commonCompSet = new Set([
  "KuiButton",
  "LcText",
  "KuiIcon",
  "LcDiv",
  "LcLayout",
  "KuiDialog",
  "KuiForm",
  "AreaPicker",
  "CurrentUser",
  "DepartmentPicker",
  "StaffPicker",
  "KuiUSelect",
  // "FormRow",
  "KuiWfFormWrapper",
  "KuiTree",
]);

// 过期的控件，为了兼容旧表单
export const deprecatedCompSet = new Set(["FormWrapper", "FormGroup"]);
