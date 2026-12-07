import { defineComponent, ref, unref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  CommonQueryDrawer,
  DataSourceSelect,
  TableSelect,
} from "/@/projects/report-subject/components";
import MainTop from "./main-top";
import MainBottom from "./main-bottom";
import QueryContextProvider from "../query-context-provider";
import { useSubjectContext } from "../subject-context-provider";
import * as service from "../../../service";
import "./index.scss";
import { FieldCategory } from "@/projects/report-subject/constants";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "QueryTable",
  emits: ["update"],
  setup(_, { emit }) {
    const { t } = useI18n();
    const { subjectInstance } = useSubjectContext();
    const mainTopRef = ref();
    const mainBottomRef = ref();
    const drawerVisible = ref(true);
    const queryInstance = computed(() => {
      return unref(subjectInstance)?.activeQuery;
    });
    const curQueryId = computed(() => {
      return queryInstance.value?.data.id;
    });
    const detail = computed(() => {
      return queryInstance.value?.data;
    });
    const tableDetail = computed(() => {
      return detail.value?.tableDetail;
    });

    const handleTitleChange = (val) => {
      if (val) {
        detail.value!.nodeName = val;
      }
    };

    const checBeforeClose = () => {
      return tableDetail.value.tableId;
    };

    const validBeforeExcute = () => {
      const { tableId } = tableDetail.value;

      if (!tableId) {
        ElMessage.warning(t("reportSubject.queryTable.selectTable"));
        return false;
      }

      return true;
    };

    const handleExcute = () => {
      if (!validBeforeExcute()) return;

      mainBottomRef.value?.loadPreviewData();
      mainBottomRef.value?.changePane("dataPreview");
    };

    const handleSave = async () => {
      if (!validBeforeExcute()) return;

      try {
        if (!queryInstance.value?.hasPreview) {
          await mainBottomRef.value?.loadPreviewData();
        }

        queryInstance.value?.handleSave(detail.value?.tableDetail.fields);
        emit("update");
      } catch (error) {}
    };

    const beforeDatasouceChange = async () => {
      try {
        await ElMessageBox.confirm(
          t("reportSubject.queryTable.confirmChangeDsContent"),
          t("reportSubject.queryTable.confirmChangeDsTitle"),
          {
            confirmButtonText: t("reportSubject.common.confirm"),
            cancelButtonText: t("reportSubject.common.cancel"),
            type: "warning",
          }
        );
        return true;
      } catch (error) {
        return false;
      }
    };
    const beforeTableChange = async () => {
      try {
        await ElMessageBox.confirm(
          t("reportSubject.queryTable.confirmChangeTableContent"),
          t("reportSubject.queryTable.confirmChangeTableTitle"),
          {
            confirmButtonText: t("reportSubject.common.confirm"),
            cancelButtonText: t("reportSubject.common.cancel"),
            type: "warning",
          }
        );
        return true;
      } catch (error) {
        return false;
      }
    };

    /**
     * 表字段转换为查询字段
     * @param tableFields
     * @returns
     */
    const normalizeTableFields = (tableFields) => {
      return tableFields.map((item) => {
        const { fieldName, fieldType, subjectFieldType, chineseName } = item;

        return {
          fieldCategory: FieldCategory.METRIC,
          fieldName,
          fieldType: subjectFieldType,
          fieldFormat: "",
          sourceNodeId: curQueryId.value,
          sourceFieldName: fieldName,
          sourceFieldType: fieldType,
          remark: chineseName,
          isShow: "1",
        };
      });
    };

    /**
     * 和主题下字段配置进行合并
     * @param fields 当前查询里的字段
     */
    const mergeWithSubjectFields = (fields) => {
      const fieldsMap = new Map();
      fields.forEach((item) => {
        fieldsMap.set(item.sourceFieldName, item);
      });

      const subjectFields = unref(subjectInstance)?.fields || [];
      subjectFields.forEach((item) => {
        if (
          item.sourceNodeId === curQueryId.value &&
          fieldsMap.has(item.sourceFieldName)
        ) {
          Object.assign(fieldsMap.get(item.sourceFieldName), item);
        }
      });

      return fields;
    };

    const handleTableChange = async (tableId, isFirst) => {
      const data = await service.queryFieldList(tableId);

      const normalizeFields = normalizeTableFields(data);
      tableDetail.value.fields = mergeWithSubjectFields(normalizeFields);

      if (!isFirst) {
        tableDetail.value.conditions = "";
      }
    };

    watch(
      () => detail.value?.tableDetail?.tableId,
      (nv, ov) => {
        nv && handleTableChange(nv, !ov);
      },
      {
        immediate: true,
      }
    );

    return () => {
      const tableDetail: Record<string, any> = detail.value!.tableDetail;

      return (
        <QueryContextProvider
          context={{
            queryInstance: queryInstance.value,
            detail: detail.value!,
          }}
        >
          <CommonQueryDrawer
            v-model={drawerVisible.value}
            title={detail.value!.nodeName}
            beforeClose={checBeforeClose}
            onExcute={handleExcute}
            onSave={handleSave}
            onTitleChange={handleTitleChange}
          >
            <kui-layout
              class="rs-query-table"
              aside-width="270px"
              is-block
              main-not-block
              is-part
            >
              {{
                aside() {
                  return (
                    <>
                      <DataSourceSelect
                        v-model={tableDetail.dataSourceId}
                        beforeNodeSelect={beforeDatasouceChange}
                      />
                      <TableSelect
                        dsId={tableDetail.dataSourceId}
                        v-model={tableDetail.tableId}
                        showOnlyTable={true}
                        enableDbClick={false}
                        beforeNodeSelect={beforeTableChange}
                      />
                    </>
                  );
                },
                default() {
                  return (
                    <kui-layout
                      height="100%"
                      main-height="400px"
                      main-not-block
                      footer-not-block
                      is-block
                    >
                      {{
                        default() {
                          return <MainTop ref={mainTopRef} />;
                        },
                        footer() {
                          return <MainBottom ref={mainBottomRef} />;
                        },
                      }}
                    </kui-layout>
                  );
                },
              }}
            </kui-layout>
          </CommonQueryDrawer>
        </QueryContextProvider>
      );
    };
  },
});
