import { defineComponent, ref, unref } from "vue";
import { ElMessage } from "element-plus";
import { CommonQueryDrawer, DataSourceSelect, TableSelect } from "/@/projects/report-subject/components";
import MainTop from "./main-top";
import MainBottom from "./main-bottom";
import QueryContextProvider from "../query-context-provider";
import { useSubjectContext } from "../subject-context-provider";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "QueryProcedure",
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
    const detail = computed(() => {
      return queryInstance.value?.data;
    });

    const handleTitleChange = (val) => {
      if (val) {
        detail.value!.nodeName = val;
      }
    };

    const validBeforeExcute = () => {
      if (!detail.value!.procedureDetail.dataSourceId) {
        ElMessage.warning(t("reportSubject.queryProcedure.dsEmpty"));
        return false;
      }

      if (!detail.value!.procedureDetail.procedureName) {
        ElMessage.warning(t("reportSubject.queryProcedure.procedureNameEmpty"));
        return false;
      }

      if (!detail.value!.procedureDetail.resultType) {
        ElMessage.warning(t("reportSubject.queryProcedure.resultEmpty"));
        return false;
      }

      return true;
    };

    const checBeforeClose = () => {
      return detail.value!.procedureDetail.dataSourceId;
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

        queryInstance.value?.handleSave();
        emit("update");
      } catch (error) {}
    };

    return () => {
      const procedureDetail: Record<string, any> = detail.value!.procedureDetail;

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
              class='rs-query-sql'
              aside-width='270px'
              is-block
              main-not-block
              is-part
            >
              {{
                aside() {
                  return (
                    <>
                      <DataSourceSelect v-model={procedureDetail.dataSourceId} />
                      <TableSelect
                        dsId={procedureDetail.dataSourceId}
                        enableDbClick={false}
                      />
                    </>
                  );
                },
                default() {
                  return (
                    <kui-layout
                      height='100%'
                      main-height='400px'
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
