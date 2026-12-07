/*
 * @Author: xiongfuquan
 * @Date: 2024-06-07 17:53:04
 * @LastEditors: luoguo
 * @LastEditTime: 2024-09-03 17:54:27
 * @Descripttion:
 */
import { defineComponent, reactive, onMounted, ref, watch } from "vue";
import TableAdd from "../table-add";
import TableDelete from "../table-delete";
import TablePreview from "../../../components/preview";
import ReportCopy from "../report-copy";

import { ElMessage } from "element-plus";

import { useI18n, usePageContext } from "@szkingdom.koca/template/hooks";
import { Plus, Export, DocumentDefault } from "@szkingdom.koca/icons-vue";
import { mergePdf, download, print, printPDFBuffer } from "../../utils/file";

import "./index.scss";

import { queryTableList } from "../../apis";
import ConfigExport from "../config-export";
import { usePermissionStoreWithOut } from "@szkingdom.koca/template/store";

export default defineComponent({
  components: {
    TableAdd,
    TableDelete,
    TablePreview,
    ReportCopy,
  },
  props: {
    groupId: {
      type: Number,
      default: -999,
    },
  },
  setup(props, ctx) {
    const tableHeight = ref(0);
    const { t } = useI18n();
    const { isAuth } = usePermissionStoreWithOut();

    const headerFormRef = ref<any>(null);

    onMounted(() => {
      let formHeight = 0;
      if (headerFormRef.value) {
        formHeight = headerFormRef.value.offsetHeight;
      }

      const { contentHeight } = usePageContext();
      tableHeight.value = contentHeight.value - formHeight - 68 - 48;
    });

    // 条件表
    const formState = reactive({
      filterModel: {
        keyword: "",
      },
      filterItems: [
        {
          prop: "keyword",
          label: t("manager.table.name"),
          clearable: true,
        },
      ],
      btns: [
        {
          key: "query",
          text: t("manager.table.queryBtn"),
          size: "small",
        },
      ],
    });

    // 列表
    const tableState = reactive({
      data: [],
      tableItems: [
        {
          label: "",
          type: "selection",
          width: 55,
        },
        {
          prop: "sheetName",
          label: t("manager.table.name"),
        },
        {
          prop: "sheetType",
          label: t("manager.table.sheetType"),
          formatter(row, col, value) {
            switch (value) {
              case "group":
                return t("manager.table.type.group");
              case "list":
                return t("manager.table.type.list");
              case "unknown":
                return t("manager.table.type.unknown");
              default:
                return t("manager.table.type.unknown");
            }
          },
        },
        {
          prop: "remark",
          label: t("manager.table.remark"),
        },
        {
          prop: "updateTime",
          label: t("manager.table.updateTime"),
          formatter: (row) => row.updatedAt || row.createdAt,
        },
        {
          type: "button",
          label: t("manager.table.operator"),
          width: "240px",
          btns: [
            {
              text: t("manager.table.design"),
              size: "small",
              disabled: !isAuth("13800010"),
              click(row) {
                window.open(
                  `/#/report-spreadsheet/views/designer/index?metalayout=fullcontent&reportId=${row.id}&reportName=${row.sheetName}`,
                  "_blank",
                );
              },
            },
            {
              text: t("manager.table.copy"),
              size: "small",
              disabled: !isAuth("13800010"),
              click(row) {
                copyReportRef.value?.open(row);
              },
            },
            {
              text: t("manager.table.preview"),
              size: "small",
              click(row) {
                currentPreviewId.value = row.id;
                previewVisible.value = true;
              },
            },
            {
              text: t("manager.table.edit"),
              size: "small",
              disabled: !isAuth("13800010"),
              click(row) {
                // if (pageDialogRef.value) pageDialogRef.value.open(props.groupId, row);
                pageAddRef.value?.open(props.groupId, row);
              },
            },
            {
              text: t("manager.table.delete"),
              size: "small",
              disabled: !isAuth("13800020"),
              click(row) {
                if (pageDeleteRef.value) pageDeleteRef.value.open(row);
              },
            },
            {
              text: t("manager.table.print"),
              size: "small",
              async click(row) {
                const idList = [row.id];
                const buffer = await print(idList);
                printPDFBuffer(buffer);
              },
            },
            {
              text: t("manager.table.export"),
              size: "small",
              async click(row) {
                const type = row.type == "list" ? "excel" : "pdf";
                const idList = [row.id];
                await download(idList, type);
              },
            },
            {
              text: t("manager.table.exportConfig"),
              size: "small",
              async click(row) {
                configExportRef.value!.open(row);
              },
            },

            {
              text: t("manager.table.copyPath"),
              size: "small",
              click(row) {
                copyRoute(row);
              },
            },
          ],
          maxBtnNum: 4,
        },
      ],
    });

    const copyRoute = (row) => {
      if (!row.id) {
        ElMessage({
          message: t("manager.table.noContent"),
          type: "error",
        });
        return;
      }
      const route = `/report-spreadsheet/views/renderer/index?reportId=${row.id}&metatitle=${row.sheetName}`;
      if (navigator.clipboard && window.isSecureContext) {
        // navigator clipboard 向剪贴板写文本
        ElMessage({
          message: t("manager.table.copyToClipboard"),
          type: "success",
        });
        return navigator.clipboard.writeText(route);
      } else {
        // 创建textarea
        const textArea = document.createElement("textarea");
        textArea.value = route;
        // 使textarea不在viewport，同时设置不可见
        document.body.appendChild(textArea);
        textArea.focus();
        textArea.select();
        ElMessage({
          message: t("manager.table.copyToClipboard"),
          type: "success",
        });
        return new Promise((res, rej) => {
          // 执行复制命令并移除文本框
          document.execCommand("copy") ? res() : rej();
          textArea.remove();
        });
      }
    };

    const pageAddRef = ref<any>(null);
    const pageDeleteRef = ref<any>(null);
    const pagePreviewRef = ref<any>(null);
    const previewVisible = ref(false);
    const configExportRef = ref<any>(null);
    const currentPreviewId = ref("");
    const copyReportRef = ref(null);

    // 初始化查询
    const defaultPageStateFactory = () => {
      return {
        page: 1,
        pageSize: 10,
        total: 100,
      };
    };
    const pageState = reactive(defaultPageStateFactory());

    const queryPageList = async () => {
      if (props.groupId == -999) return;
      const params = {
        groupId: props.groupId,
        pageNum: pageState.page,
        pageSize: pageState.pageSize,
        keyword: formState.filterModel.keyword,
      };
      try {
        const { data, total } = (await queryTableList(params)) as any;
        tableState.data = data;
        pageState.total = total;
      } catch (e) {}
    };
    queryPageList();

    const handleQuery = () => {
      pageState.page = 1;
      queryPageList();
    };

    const onPageChange = (e) => {
      queryPageList();
    };

    const onPageSizeChange = (e) => {
      pageState.page = 1;
      queryPageList();
    };

    const resetQuery = () => {
      formState.filterModel.keyword = "";
      pageState.page = 1;
    };

    const addComponent = () => {
      if (props.groupId == -999) {
        ElMessage.error(t("manager.table.noGroup"));
        return;
      }
      pageAddRef.value?.open(props.groupId);
    };

    const multiPrint = async () => {
      const selection = multipleSelection.value;
      if (selection.length == 0) {
        ElMessage.warning(t("manager.table.noPrintSheet"));
        return;
      }
      if (selection.some((report) => report.sheetType != "group")) {
        ElMessage.warning(t("manager.table.notSupportPrint"));
      }
      const list = selection.map((item) => item.id);
      const printPromises = list.map((id) => print([id]));
      // 等所有打印请求完成，拿到 Blob[]
      const blobs = await Promise.all(printPromises);
      const mergedPdf = await mergePdf(blobs);
      printPDFBuffer(mergedPdf);
    };

    const multiDownload = async (type) => {
      const selection = multipleSelection.value;
      if (selection.length == 0) {
        ElMessage.warning(t("manager.table.noExport"));
        return;
      }
      if (selection?.some((report) => report.sheetType != "group")) {
        ElMessage.warning(t("manager.table.notSupportExport"));
        return;
      }
      const list = selection.map((item) => item.id);
      await download(list, type);
    };

    const addSuccessHandler = async () => {
      resetQuery();
      queryPageList();
    };

    const multipleSelection = ref<any[]>([]);
    const handleSelectionChange = (val) => {
      multipleSelection.value = val;
    };

    watch(
      () => props.groupId,
      () => {
        resetQuery();
        queryPageList();
      },
    );

    const exportBtns = [
      { label: t("manager.export.xls"), value: "xls" },
      { label: t("manager.export.xlsx"), value: "xlsx" },
      { label: t("manager.export.pdfxls"), value: "pdfxls" },
      { label: t("manager.export.pdfxlsx"), value: "pdfxlsx" },
      { label: t("manager.export.pdf"), value: "pdf" },
      { label: t("manager.export.dbf"), value: "dbf" },
      { label: t("manager.export.txt"), value: "txt" },
      { label: t("manager.export.csv"), value: "csv" },
    ];

    const handleCommand = (command) => {
      multiDownload(command);
    };

    const btnFilter = (row, btn) => {
      return btn.text != t("manager.table.print") || row.sheetType !== "list";
    };

    return () => {
      const { filterModel, filterItems, btns } = formState;
      const { data, tableItems } = tableState;
      return (
        <kui-layout
          v-slots={{
            header() {
              return (
                <div class="header-container" ref={headerFormRef}>
                  <kui-form-page
                    model={filterModel}
                    items={filterItems}
                    btns={btns}
                    size="small"
                    onQuery={() => handleQuery()}
                  ></kui-form-page>
                </div>
              );
            },
          }}
        >
          <div style="padding: 0 20px">
            <div style="padding-bottom: 18px; padding-top: 6px;">
              <kui-button
                icon={Plus}
                onClick={addComponent}
                size="small"
                disabled={!isAuth("13800010")}
              >
                {t("manager.table.add")}
              </kui-button>
              <kui-dropdown items={exportBtns} onCommand={handleCommand}>
                <kui-button icon={Export} type="default" size="small" style="margin: 0 12px;">
                  {t("manager.table.batchExport")}
                </kui-button>
              </kui-dropdown>

              <kui-button icon={DocumentDefault} onClick={multiPrint} type="default" size="small">
                {t("manager.table.batchPrint")}
              </kui-button>
            </div>
            <kui-table
              data={data}
              items={tableItems}
              height={tableHeight.value}
              btn-filter={btnFilter}
              size="small"
              onSelectionChange={handleSelectionChange}
            ></kui-table>
            <div style="padding: 12px 0">
              <kui-pagination
                small
                background
                v-model:current-page={pageState.page}
                v-model:page-size={pageState.pageSize}
                layout="prev, pager, next, sizes, total"
                total={pageState.total}
                onCurrent-change={(e) => {
                  onPageChange(e);
                }}
                onSize-change={(e) => {
                  onPageSizeChange(e);
                }}
              />
            </div>
          </div>
          <table-add
            ref={pageAddRef}
            onConfirm={(isAdd) => {
              if (isAdd) {
                addSuccessHandler();
              } else {
                queryPageList();
              }
            }}
          ></table-add>
          <table-delete ref={pageDeleteRef} onDelete={queryPageList}></table-delete>
          <table-preview
            ref={pagePreviewRef}
            v-model={previewVisible.value}
            reportId={currentPreviewId.value}
            fullContent
          ></table-preview>
          <ConfigExport ref={configExportRef} />
          <report-copy
            ref={copyReportRef}
            onConfirm={() => {
              queryPageList();
            }}
          ></report-copy>
        </kui-layout>
      );
    };
  },
});
