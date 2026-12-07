import { defineComponent, reactive, onMounted, ref, watch } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import TableAdd from "../table-add";
import TableDelete from "../table-delete";

import { ElMessage } from "element-plus";

import { usePageContext } from "@szkingdom.koca/template/hooks";
import { Plus } from "@szkingdom.koca/icons-vue";

import "./index.scss";

import { queryTableList } from "../../apis";

export default defineComponent({
  components: {
    TableAdd,
    TableDelete,
  },
  props: {
    groupId: {
      type: Number,
      default: -999,
    },
  },
  setup(props, ctx) {
    const { t } = useI18n();
    const tableHeight = ref(0);
    const headerFormRef = ref<any>(null);

    onMounted(() => {
      let formHeight = 0;
      if (headerFormRef.value) {
        formHeight = headerFormRef.value.offsetHeight;
      }

      const { contentHeight } = usePageContext();
      tableHeight.value = contentHeight.value - formHeight - 68 - 48;
    });

    const defaultFilterModelFactory = () => {
      return {
        keyword: "",
      };
    };

    // 条件表
    const formState = reactive({
      filterModel: defaultFilterModelFactory(),
      filterItems: [
        {
          prop: "keyword",
          label: t("reportDashboard.manage.rightContainer.name"),
        },
      ],
      btns: [
        // {
        //   key: "cancel",
        //   text: "xx",
        //   type: null,
        //   "is-test": true,
        //   "test-id": "cancel-drawer",
        // },
        {
          key: "query",
          text: t("reportDashboard.manage.rightContainer.query"),
          size: "small",
        },
      ],
    });

    // 列表
    const tableState = reactive({
      data: [],
      tableItems: [
        // {
        //   prop: "id",
        //   label: "表单ID",
        //   width: "100px",
        // },
        {
          prop: "name",
          label: t("reportDashboard.manage.rightContainer.tableName"),
        },
        {
          prop: "fixed",
          label: t("reportDashboard.manage.tableAdd.pageType"),
          renderCell: (row) => {
            if (row.fixed === "Y") {
              return `${t("reportDashboard.manage.tableAdd.dashboardPage")}(${row.width || 0} * ${row.height || 0})`;
            } else {
              return t("reportDashboard.manage.tableAdd.biPage");
            }
          },
        },
        {
          prop: "remark",
          label: t("reportDashboard.manage.rightContainer.remark"),
        },
        {
          prop: "updateTime",
          label: t("reportDashboard.manage.rightContainer.updateTime"),
          formatter: (row) => row.updatedAt || row.createdAt,
        },
        {
          type: "button",
          label: t("reportDashboard.manage.rightContainer.actions"),
          width: "240px",
          btns: [
            {
              text: t("reportDashboard.manage.rightContainer.design"),
              size: "small",
              click(row) {
                window.open(
                  `/#/report-dashboard/views/designer/index?metalayout=fullcontent&pageId=${row.id}&pageName=${row.name}`,
                  "_blank",
                );
              },
            },
            {
              text: t("reportDashboard.manage.rightContainer.edit"),
              size: "small",
              click(row) {
                // if (pageDialogRef.value) pageDialogRef.value.open(props.groupId, row);
                pageAddRef.value?.open(props.groupId, row);
              },
            },
            {
              text: t("reportDashboard.manage.rightContainer.delete"),
              size: "small",
              click(row) {
                if (pageDeleteRef.value) pageDeleteRef.value.open(row);
              },
            },
            {
              text: t("reportDashboard.manage.rightContainer.copyRoute"),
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
          message: t("reportDashboard.manage.rightContainer.noContentError"),
          type: "error",
        });
        return;
      }
      const route = `/report-dashboard/views/renderer/index?pageId=${row.id}&metatitle=${row.name}`;
      if (navigator.clipboard && window.isSecureContext) {
        // navigator clipboard 向剪贴板写文本
        ElMessage({
          message: t("reportDashboard.manage.rightContainer.copySuccess"),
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
          message: t("reportDashboard.manage.rightContainer.copySuccess"),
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
      formState.filterModel = defaultFilterModelFactory();
      pageState.page = 1;
    };

    const addComponent = () => {
      if (props.groupId == -999) {
        ElMessage.error(t("reportDashboard.manage.rightContainer.selectGroupError"));
        return;
      }
      // if (pageCreateRef.value) pageCreateRef.value.open(true, props.groupId);
      pageAddRef.value?.open(props.groupId);
    };

    const addSuccessHandler = async () => {
      resetQuery();
      pageState.page = 1;
      await queryPageList();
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
                    label-width={120}
                  ></kui-form-page>
                </div>
              );
            },
          }}
        >
          <div style="padding: 0 20px">
            <div style="padding-bottom: 18px; padding-top: 6px;">
              <kui-button icon={Plus} onClick={addComponent} size="small">
                {t("reportDashboard.manage.rightContainer.add")}
              </kui-button>
            </div>
            <kui-table
              data={data}
              items={tableItems}
              height={tableHeight.value}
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
        </kui-layout>
      );
    };
  },
});
