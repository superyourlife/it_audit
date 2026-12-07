import { getOpenDialogServiceIns } from "/@/projects/report-spreadsheet/components/toolbar/custom/openDialog/service";

const modules: any = import.meta.glob("./**/*.tsx", { eager: true });

const serviceIns = getOpenDialogServiceIns();

for (const path in modules) {
  const item = modules[path].default || {};
  serviceIns.registerComponent(item.name, item.component, item.label);
}
