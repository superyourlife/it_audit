import { useI18n } from "vue-i18n";
import { defineComponent } from "vue";
import { useAppStoreWithOut } from "/@/projects/report-renderer/store";
import { exportFile } from "/@/projects/report-renderer/apis";

export default defineComponent({
  name: "Export",
  props: {
    item: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const { t } = useI18n();
    const appStore = useAppStoreWithOut();

    const options = computed(() => {
      const e = appStore.workbookConfig?.export;
      return [
        e?.excel?.xls && {
          label: t("menu.toolbar.export.xls"),
          value: "xls",
        },
        appStore.showPagi &&
          e?.excel?.xls && {
            label: t("menu.toolbar.export.xls_cur"),
            value: "xls-cur",
          },
        e?.excel?.xlsx && {
          label: t("menu.toolbar.export.xlsx"),
          value: "xlsx",
        },
        appStore.showPagi &&
          e?.excel?.xlsx && {
            label: t("menu.toolbar.export.xlsx_cur"),
            value: "xlsx-cur",
          },
        appStore.workbookConfig.type == "group" &&
          e?.excel?.xlspdf && {
            label: t("menu.toolbar.export.xlspdf"),
            value: "xlspdf",
          },
        appStore.workbookConfig.type == "group" &&
          e?.excel?.xlsxpdf && {
            label: t("menu.toolbar.export.xlsxpdf"),
            value: "xlsxpdf",
          },
        appStore.workbookConfig.type == "group" &&
          e?.pdf?.enabled && {
            label: t("menu.toolbar.export.pdf"),
            value: "pdf",
          },
        appStore.showPagi &&
          appStore.workbookConfig.type == "group" &&
          e?.excel?.xlspdf && {
            label: t("menu.toolbar.export.xlspdf_cur"),
            value: "xlspdf-cur",
          },
        appStore.showPagi &&
          appStore.workbookConfig.type == "group" &&
          e?.excel?.xlsxpdf && {
            label: t("menu.toolbar.export.xlsxpdf_cur"),
            value: "xlsxpdf-cur",
          },
        appStore.showPagi &&
          appStore.workbookConfig.type == "group" &&
          e?.pdf?.enabled && {
            label: t("menu.toolbar.export.pdf_cur"),
            value: "pdf-cur",
          },
        e?.dbf && {
          label: t("menu.toolbar.export.dbf"),
          value: "dbf",
        },
        appStore.showPagi &&
          e?.dbf && {
            label: t("menu.toolbar.export.dbf_cur"),
            value: "dbf-cur",
          },
        // e?.wps && {
        //   label: t("menu.toolbar.export.wps"),
        //   value: "wps",
        // },
        e?.txt.enabled && {
          label: t("menu.toolbar.export.txt"),
          value: "txt",
        },
        appStore.showPagi &&
          e?.txt.enabled && {
            label: t("menu.toolbar.export.txt_cur"),
            value: "txt-cur",
          },
        e?.csv && {
          label: t("menu.toolbar.export.csv"),
          value: "csv",
        },
        appStore.showPagi &&
          e?.csv && {
            label: t("menu.toolbar.export.csv_cur"),
            value: "csv-cur",
          },
      ].filter(Boolean);
    });

    const handleCommand = async (cmd) => {
      let type = cmd;
      let param: any = {};
      if (cmd.endsWith("-cur")) {
        type = cmd.slice(0, -4);
        param = {
          pageSize: appStore.pageSize,
          pageNum: appStore.pageNum,
        };
      }
      await exportFile(
        appStore.reportId,
        {
          exportType: type,
          param: {
            ...appStore.formState,
            ...param,
          },
          previewId: appStore.previewId,
        },
        { downloadFile: true },
      );
    };

    return () => {
      const { item } = props;
      return (
        <kui-dropdown items={options.value} onCommand={handleCommand}>
          <div class="tool-item">
            {item.icon && <i class={item.icon} style="margin-right:4px;" />}
            {item.label && <span>{item.label}</span>}
            <i class="kui-icon-arrow-down" style="margin-left: 4px;"></i>
          </div>
        </kui-dropdown>
      );
    };
  },
});
