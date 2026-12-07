import { Component } from "vue";
import departmentSelect from "./department-select";

// 拓展查询控件的可选表单组件：
const extendFormConfig: { label: string; value: string; comp: Component }[] = [
  { label: "部门选择器", value: "department-select", comp: departmentSelect },
];

export const extendFormOptions = extendFormConfig.map((i) => ({ label: i.label, value: i.value }));

// 需要全局注册组件并且以kui-作为组件前缀
export default function install(app) {
  extendFormConfig.forEach((i) => {
    app.component(`kui-${i.value}`, i.comp);
  });
}
