import { ENGINE_VERSION } from "/@/projects/report-spreadsheet/constant/version";
import { v4 as uuidv4 } from "uuid";
import config from "../../../../../../package.json";
import { useI18n } from "@szkingdom.koca/template/hooks";

console.log(config);
const sheetId = uuidv4();

export default (reportId) => {
  const appVersion = config.dependencies["@univerjs/presets"].replace(/^[\^~]/, "");
  const { t } = useI18n();
  return {
    id: reportId,
    sheetOrder: [sheetId],
    name: "",
    appVersion,
    locale: "zhCN",
    styles: {},
    sheets: {
      [sheetId]: {
        hidden: 0,
        columnHeader: {
          hidden: 0,
          height: 20,
        },
        custom: {
          page: {
            break: 1,
            order: "rowFirst",
            orientation: "v",
          },
        },
        columnCount: 20,
        cellData: {},
        tabColor: "",
        scrollTop: 0,
        mergeData: [],
        freeze: {
          ySplit: 0,
          startRow: -1,
          startColumn: -1,
          xSplit: 0,
        },
        defaultRowHeight: 24,
        defaultColumnWidth: 88,
        showGridlines: 1,
        name: "Sheet1",
        rowData: {},
        columnData: {},
        rightToLeft: 0,
        id: sheetId,
        rowCount: 50,
        scrollLeft: 0,
        zoomRatio: 1,
        rowHeader: {
          hidden: 0,
          width: 46,
        },
        defaultStyle: {
          vt: 2,
        },
      },
    },
    resources: [
      {
        name: "SHEET_RANGE_PROTECTION_PLUGIN",
        data: "",
      },
      {
        name: "SHEET_AuthzIoMockService_PLUGIN",
        data: "{}",
      },
      {
        name: "SHEET_WORKSHEET_PROTECTION_PLUGIN",
        data: "{}",
      },
      {
        name: "SHEET_WORKSHEET_PROTECTION_POINT_PLUGIN",
        data: "{}",
      },
      {
        name: "SHEET_DRAWING_PLUGIN",
        data: "{}",
      },
      {
        name: "SHEET_DEFINED_NAME_PLUGIN",
        data: "{}",
      },
      {
        name: "SHEET_RANGE_THEME_MODEL_PLUGIN",
        data: "{}",
      },
    ],
    custom: {
      toolbar: {
        position: "t",
        items: [
          {
            function: "Pagi",
            icon: "",
            label: "",
            tips: "",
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
            icon: "kui-icon-export",
            label: t("menu.toolbar.export.label"),
          },
          {
            function: "Print",
            icon: "kui-icon-document",
            label: t("menu.toolbar.print"),
          },
          {
            function: "ModeSwitch",
            icon: "kui-icon-refresh",
            label: t("menu.toolbar.modeSwitch"),
          },
        ],
      },
      dataSubject: [],
      type: "group",
      mode: "pdf",
      position: "left",
      refresh: "none",
      autoQuery: 1,
      showForm: 1,
      export: {
        common: {
          watermark: false,
          passwordEnabled: false,
          password: "",
        },
        excel: {
          xls: true,
          xlsx: true,
          block: false,
          blockSize: 10000,
        },
        pdf: {
          enabled: true,
          combineSheets: false,
        },
        dbf: false,
        wps: false,
        txt: {
          enabled: false,
          separator: "",
        },
        csv: false,
      },
      engineVersion: ENGINE_VERSION,
    },
  };
};
