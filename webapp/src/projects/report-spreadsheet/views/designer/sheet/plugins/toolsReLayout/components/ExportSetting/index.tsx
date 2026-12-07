import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent, toRaw, reactive } from "vue";
import { BooleanNumber, ICommandService, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";
import DialogFooter from "/@/projects/report-spreadsheet/views/designer/components/dialogFooter";
import {
  ExportSettingMutation,
  UNIVER_SHEET_EXPORT_SETTING_DIALOG_ID,
} from "../../commands/exportsetting";
import "./index.scss";
import Common from "./common";
import Excel from "./excel";
import Pdf from "./pdf";
import Dbf from "./dbf";
import Wps from "./wps";
import Txt from "./txt";
import Csv from "./csv";
import { decrypt_ECB, encrypt_ECB } from "@szkingdom.koca/template/utils";

export default defineComponent({
  name: "ExportSetting",
  props: ["accessor"],
  setup(props) {
    const { t } = useI18n();
    const reportName = inject("reportName");
    const state = reactive({
      model: {
        common: {
          watermark: false,
          passwordEnabled: false,
          password: "",
          name: "",
          withParam: false,
          paramList: [],
        },
        excel: {
          xls: false,
          xlsx: false,
          block: false,
          blockSize: 10000,
        },
        pdf: {
          enabled: false,
          combineSheets: false,
          lightFont: "",
          boldFont: "",
        },
        dbf: false,
        wps: false,
        txt: {
          enabled: false,
          separator: "",
        },
        csv: false,
      },
      active: "common",
      type: "",
      params: [],
    });
    const panes = computed(() =>
      [
        {
          label: t("menu.export.common.label"),
          name: "common",
        },
        {
          label: t("menu.export.excel.label"),
          name: "excel",
        },
        state.type == "group" && {
          label: t("menu.export.pdf.label"),
          name: "pdf",
        },
        {
          label: t("menu.export.dbf.label"),
          name: "dbf",
        },
        // {
        //   label: t("menu.export.wps.label"),
        //   name: "wps",
        // },
        {
          label: t("menu.export.txt.label"),
          name: "txt",
        },
        {
          label: t("menu.export.csv.label"),
          name: "csv",
        },
      ].filter(Boolean),
    );
    onMounted(() => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const custom = target.workbook.getCustomMetadata();
      if (custom?.export) {
        state.model = {
          ...custom.export,
          common: {
            ...custom.export.common,
            password: decrypt_ECB(custom.export.common.password, ""),
            name: custom.export.common.name || `"${reportName}"`,
          },
          pdf: {
            enabled:
              typeof custom.export.pdf == "boolean"
                ? custom.export.pdf
                : custom.export.pdf?.enabled,
            combineSheets: custom.export.pdf?.combineSheets,
            lightFont: custom.export.pdf?.lightFont,
            boldFont: custom.export.pdf?.boldFont,
          },
        };
      }
      if (custom?.params) {
        state.params = custom.params.filter((param) => param.showInForm == BooleanNumber.TRUE);
      }
      state.type = custom?.type;
    });
    const handleOk = () => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const commandService = accessor.get(ICommandService);
      const custom = target.workbook.getCustomMetadata();
      target.workbook.setCustomMetadata({
        ...custom,
        export: {
          ...toRaw({
            ...state.model,
            common: {
              ...state.model.common,
              password: encrypt_ECB(state.model.common.password, ""),
            },
          }),
        },
      });
      commandService.executeCommand(ExportSettingMutation.id);
      handleCancel();
    };
    const handleCancel = () => {
      props.accessor.get(IDialogService).close(UNIVER_SHEET_EXPORT_SETTING_DIALOG_ID);
    };
    return () => {
      return (
        <div class="export-setting">
          <kui-tabs
            v-model={state.active}
            panes={panes.value}
            type="segement"
            size="small"
            v-slots={{
              common() {
                return <Common model={state.model.common} paramList={state.params} />;
              },
              excel() {
                return <Excel model={state.model.excel} />;
              },
              pdf() {
                return <Pdf model={state.model.pdf} />;
              },
              dbf() {
                return <Dbf v-model={state.model.dbf} />;
              },
              wps() {
                return <Wps v-model={state.model.wps} />;
              },
              txt() {
                return <Txt model={state.model.txt} />;
              },
              csv() {
                return <Csv v-model={state.model.csv} />;
              },
            }}
          ></kui-tabs>
          <DialogFooter okCallback={handleOk} cancelCallback={handleCancel} />
        </div>
      );
    };
  },
});
