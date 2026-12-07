import { defineStore } from "pinia";
import { store, useAppStoreWithOut } from "..";

interface ToolbarState {
  toolbar: any;
  pdfPage: "origin" | "suitPage" | "suitWidth" | number;
}

const toolbarStoreId = `REPORT-SPREADSHEET-TOOLBAR`;

export const useToolbarStore = defineStore({
  id: toolbarStoreId,
  state: (): ToolbarState => ({
    toolbar: {},
    pdfPage: "origin",
  }),
  getters: {},
  actions: {
    setToolbar(toolbar = {}) {
      this.toolbar = toolbar;
    },
    setPdfPage(pdfPage) {
      this.pdfPage = pdfPage;
    },
    async pageChange(current) {
      console.log("pageNo", current);
      const appStore = useAppStoreWithOut();
      if (appStore.workbookConfig.type == "group") {
        appStore.setWorkbookData(appStore.workbookDataList[current - 1]);
      }
    },
  },
});

export function useToolbarStoreWithOut() {
  return useToolbarStore(store);
}

export type DictStoreType = ReturnType<typeof useToolbarStore>;
