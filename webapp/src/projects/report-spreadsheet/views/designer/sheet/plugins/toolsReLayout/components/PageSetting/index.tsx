import { defineComponent, ref, provide } from "vue";
import { merge } from "lodash-es";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";
import DialogFooter from "/@/projects/report-spreadsheet/views/designer/components/dialogFooter";
import PageHeader from "./PageHeader.tsx";

const defaultModelFactory = () => ({
  header: {
    default: {},
    first: {},
    last: {},
    odd: {},
    even: {},
  },
  footer: {
    default: {},
    first: {},
    last: {},
    odd: {},
    even: {},
  },
});

export default defineComponent({
  name: "PageSetting",
  props: ["accessor"],
  setup(props, { attrs }) {
    const target: any = getSheetCommandTarget(props.accessor.get(IUniverInstanceService));
    const custom = target.worksheet.getCustomMetadata();
    const model = ref<any>(
      merge(defaultModelFactory(), {
        header: custom.page.header || {},
        footer: custom.page.footer || {},
      }),
    );
    const curTab = ref("page-header");
    const { t } = useI18n();
    const panes = [
      {
        name: "page-header",
        label: t("menu.page.header"),
      },
      {
        name: "page-footer",
        label: t("menu.page.footer"),
      },
    ];

    const handleOk = () => {
      custom.page.header = model.value.header;
      custom.page.footer = model.value.footer;
      target.worksheet.setCustomMetadata(custom);
      handleCancel();
    };

    const handleCancel = () => {
      props.accessor.get(IDialogService).close("UNIVER_SHEET_PAGE_HEADER_DIALOG_ID");
    };

    provide("target", target);

    return () => {
      return (
        <>
          <kui-tabs v-model={curTab.value} panes={panes} height="400px">
            {{
              "page-header": () => <PageHeader v-model={model.value.header} />,
              "page-footer": () => <PageHeader v-model={model.value.footer} />,
            }}
          </kui-tabs>
          <DialogFooter okCallback={handleOk} cancelCallback={handleCancel} />
        </>
      );
    };
  },
});
