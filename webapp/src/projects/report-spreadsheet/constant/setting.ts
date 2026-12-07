import { useI18n } from "@szkingdom.koca/template/hooks";

export const presetReportType = [
  {
    label: "reportType.list",
    value: "list",
    icon: "List",
  },
  {
    label: "reportType.group",
    value: "group",
    icon: "Group",
  },
];

export const dateFormatOptions = [
  "yyyy-MM-dd",
  "yyyyMMdd",
  "yyyy/MM/dd",
  "yyyy年MM月dd日",
  "yyyy-MM",
  "yyyy/MM",
  "yyyy年MM月",
  "yyyy",
].map((i) => ({ label: i, value: i }));

const { t } = useI18n();
export const toolbarItems = [
  {
    function: "Pagi",
    config: {
      first: true,
      pre: true,
      jumper: true,
      next: true,
      last: true,
      total: true,
    },
  },
  {
    function: "Export",
    label: t("menu.toolbar.export.label"),
    icon: "kui-icon-export",
  },
  {
    function: "Print",
    label: t("menu.toolbar.print"),
    icon: "kui-icon-document",
  },
  {
    function: "ModeSwitch",
    label: t("menu.toolbar.modeSwitch"),
    icon: "kui-icon-refresh",
  },
  {
    function: "Custom",
    label: t("menu.toolbar.custom"),
    icon: "kui-icon-setting",
    config: {},
  },
];
