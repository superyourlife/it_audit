import { defineComponent } from "vue";
import { useAppStoreWithOut } from "/@/projects/report-renderer/store";
import { exportFile } from "/@/projects/report-renderer/apis";
import { printPDFBuffer } from "/@/projects/report-spreadsheet/views/template-manage/utils/print";
import { mergePdf } from "/@/projects/report-spreadsheet/views/template-manage/utils/file";

export default defineComponent({
  name: "Print",
  props: {
    item: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const appStore = useAppStoreWithOut();

    const multiPrint = async () => {
      const list = appStore.panes?.map((i) => i.name);
      const printPromises = list!.map(async (id) => {
        const { response } = await exportFile(
          appStore.reportId,
          {
            exportType: "pdf",
            param: {
              ...appStore.formState,
              pageSize: appStore.pageSize,
              pageNum: appStore.pageNum,
            },
            previewId: appStore.previewId,
            sheetId: id,
            preview: true,
          },
          {
            config: {
              responseType: "arraybuffer",
            },
          },
        );
        return response.data;
      });
      // 等所有打印请求完成，拿到 Blob[]
      const blobs = await Promise.all(printPromises);
      const mergedPdf = await mergePdf(blobs);
      printPDFBuffer(mergedPdf);
    };

    const singlePrint = async () => {
      const r = await exportFile(
        appStore.reportId,
        {
          exportType: "pdf",
          param: { ...appStore.formState, pageSize: appStore.pageSize, pageNum: appStore.pageNum },
          previewId: appStore.previewId,
          sheetId: appStore.activePdf,
          preview: true,
        },
        { config: { responseType: "blob" } },
      );
      printPDFBuffer(r.response.data);
    };

    const print = async () => {
      if (appStore.activePdf) {
        multiPrint();
      } else {
        singlePrint();
      }
    };

    return () => {
      const { item } = props;

      return (
        <div class="print tool-item" onClick={print}>
          {item.icon && <i class={item.icon} style="margin-right:4px;" />}
          {item.label && <span>{item.label}</span>}
        </div>
      );
    };
  },
});
