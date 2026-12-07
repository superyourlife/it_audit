import { defineStore } from "pinia";
import { store } from "..";
import { IKocaWorkbookData } from "/@/projects/report-spreadsheet/types/sheet";
import { cloneDeep } from "lodash-es";
import { useToolbarStoreWithOut } from "./Toolbar";
import { exportFile, queryReportMeta, queryReportParams, queryReportSchema } from "../../apis";
import { ElMessage } from "element-plus";
import { convertTime } from "../../utils/time";
import { presetMeta, transParamValue } from "../../utils";

interface AppState {
  reportId: string; // 报表id
  previewId: string; // 预览id
  workbookData: IKocaWorkbookData | null;
  pdfUrl: string;
  workbookConfig: any;
  sheetStyle: any;
  formSchema: any;
  formState: Record<string, any>; // 报表参数
  loading: boolean; // 报表加载状态
  panes?: Array<{
    name: string;
    label: string;
  }>;
  activePdf?: string;
  pageNum: number;
  total: number;
  pageSize: number;
  timeout?: number; // 定时刷新
}

const appStoreId = `REPORT-SPREADSHEET-RENDERER`;

export const useAppStore = defineStore({
  id: appStoreId,
  state: (): AppState => ({
    reportId: "",
    previewId: "",
    workbookData: null,
    pdfUrl: "",
    workbookConfig: {},
    sheetStyle: {
      width: "",
      margin: 0,
      maxWidth: "100%",
    },
    formSchema: "",
    formState: {},
    loading: false,
    panes: [],
    activePdf: "",
    pageNum: 1,
    total: 0,
    pageSize: 0,
  }),
  getters: {
    showPagi(): boolean {
      return this.total > 0 && this.pageSize > 0;
    },
    totalPage(): number {
      if (!this.total || !this.pageSize) return 1;
      return Math.ceil(this.total / this.pageSize);
    },
    mode(): string {
      return this.workbookConfig?.mode;
    },
    isPdf(): boolean {
      return this.mode == "pdf";
    },
    isMultiplePdf(): boolean {
      return (
        this.workbookData?.sheetOrder?.length > 1 &&
        !this.workbookConfig?.export?.pdf?.combineSheets
      );
    },
    showForm(): boolean {
      return !!this.workbookConfig?.showForm;
    },
    showFooter(): boolean {
      return this.workbookData?.sheetOrder.length > 1;
    },
    refresh(): boolean {
      return this.workbookConfig?.refresh !== "none";
    },
  },
  actions: {
    setReportId(id) {
      this.reportId = id;
      this.setWorkbookData(null);
    },
    setWorkbookData(data) {
      this.workbookData = data;
    },
    setPreviewId(id) {
      this.previewId = id;
    },
    setPdfUrl(url) {
      this.pdfUrl = url;
    },
    setWorkbookConfig(config) {
      this.workbookConfig = config;
      if (config.position == "left") {
        this.setSheetMargin(0);
      } else {
        this.setSheetMargin("0 auto");
      }
    },
    toggleWorkbookMode() {
      this.workbookConfig.mode = this.workbookConfig.mode == "pdf" ? "excel" : "pdf";
      if (this.isPdf) {
        this.getPDFUrl();
      }
    },
    setWorkbookMode(mode) {
      this.workbookConfig.mode = mode;
      if (this.isPdf) {
        this.getPDFUrl();
      }
    },
    setSheetMargin(margin) {
      this.sheetStyle.margin = margin;
    },
    setSheetWidth(width) {
      this.sheetStyle.width = width;
    },
    setFormSchema(schema) {
      this.formSchema = schema;
    },
    updateFormState(state) {
      for (const key in state) {
        this.formState[key] = state[key];
      }
      this.setPageNum(1);
    },
    setPageNum(pageNum) {
      this.pageNum = pageNum;
    },
    setFormState(state) {
      this.formState = state;
    },
    async queryReport(params?) {
      const { data } = await queryReportSchema(this.reportId, {
        ...this.formState,
        pageSize: this.workbookConfig?.remotePagi || 20,
        pageNum: this.pageNum || 1,
        ...params,
      });
      // const data = workbook;
      if (!data) {
        ElMessage.error("报表还未设计，无法预览！");
        return;
      }
      this.setPreviewId(data.previewId);
      this.setWorkbookData(presetMeta(data));
      this.total = data.custom.total;
      if (data.sheetOrder.length == 1) {
        // 单sheet页，设置宽度
        for (const sheet in data.sheets) {
          this.setSheetWidth(data.sheets[sheet].custom.totalColWidth + 15 + "px"); //默认第一页，15： 竖向滚动条宽度
          break;
        }
      } else {
        // 多sheet页，宽度设置为100%， 居中失效
        this.setSheetWidth("100%");
      }

      if (this.isMultiplePdf) {
        this.panes = this.workbookData?.sheetOrder.map((key) => {
          return {
            name: key,
            label: this.workbookData!.sheets[key].name,
          };
        });
        this.activePdf = this.workbookData?.sheetOrder[0];
      }

      if (this.isPdf) {
        this.getPDFUrl();
      }
      if (this.refresh) {
        this.timeout = setTimeout(() => {
          this.queryReport();
        }, convertTime(this.workbookConfig.refresh));
      }
    },
    async initApp(urlParams) {
      this.setReportId(urlParams.reportId);
      await this.initState(urlParams);
      this.setPdfUrl("");
      this.initMeta(urlParams.reportId);
    },
    pageChange(v) {
      this.pageNum = v;
      this.queryReport();
    },
    async initMeta(reportId) {
      const { data } = await queryReportMeta(reportId);
      if (!data) {
        ElMessage.error("报表还未设计，无法预览！");
        return;
      }
      const custom: any = data.custom;
      const schema = custom?.formSchema;
      if (schema) {
        this.setFormSchema(JSON.parse(schema)); // 只在初始化时设置查询表单元数据，后续操作不应修改
        delete custom.formSchema; // 避免重复保存
      } else {
        this.setFormSchema("");
      }
      this.setWorkbookConfig(cloneDeep(custom));
      this.pageSize = this.workbookConfig?.remotePagi;
      useToolbarStoreWithOut().setToolbar(cloneDeep(custom?.toolbar));
      if (custom.autoQuery) {
        this.queryReport();
      }
    },
    async initState(urlParams) {
      const { data } = await queryReportParams(urlParams.reportId);
      const state = data?.reduce((res, param) => {
        res[param.code] = transParamValue(param);
        return res;
      }, {});
      this.setFormState({ ...urlParams, ...state });
    },
    async getPDFUrl(params?) {
      try {
        this.loading = true;
        const r: any = await exportFile(
          this.reportId,
          {
            exportType: "pdf",
            param: { ...this.formState, ...params, pageSize: this.pageSize, pageNum: this.pageNum },
            sheetId: this.activePdf,
            previewId: this.previewId,
            preview: true, // 预览态，水印和加密单独处理
          },
          { config: { responseType: "blob" } },
        );
        const blob = new Blob([r.response.data], { type: "application/pdf" });
        this.setPdfUrl(URL.createObjectURL(blob));
      } finally {
        this.loading = false;
      }
    },

    destroy() {
      this.timeout && clearTimeout(this.timeout);
    },
  },
});

export function useAppStoreWithOut() {
  return useAppStore(store);
}

export type DictStoreType = ReturnType<typeof useAppStore>;
