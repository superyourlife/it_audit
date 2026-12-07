import { defineComponent, ref, unref } from "vue";
import { ElMessage } from "element-plus";
import { CommonQueryDrawer } from "/@/projects/report-subject/components";
import MainTop from "./main-top";
import MainBottom from "./main-bottom";
import QueryContextProvider from "../query-context-provider";
import ServiceList from "./service-list";
import { useSubjectContext } from "../subject-context-provider";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "QueryBex",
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

    const checBeforeClose = () => {
      const bexDetail = detail.value!.bexDetail;
      return bexDetail.api;
    };

    const handleExcute = async () => {
      try {
        await mainTopRef.value?.valid();

        await mainBottomRef.value?.loadPreviewData();

        mainBottomRef.value?.changePane("dataPreview");
      } catch (error: any) {
        ElMessage.warning(t("reportSubject.queryBex.validateFailed"));
      }
    };

    const handleSave = async () => {
      try {
        await handleExcute();

        queryInstance.value?.handleSave();
        emit("update");
      } catch (error) {}
    };

    return () => {
      const bexDetail: Record<string, any> = detail.value!.bexDetail;

      return (
        <QueryContextProvider
          context={{
            queryInstance: queryInstance.value,
            bexDetail: bexDetail,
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
              class="rs-query-bex"
              aside-width="270px"
              is-block
              main-not-block
              is-part
            >
              {{
                aside() {
                  return <ServiceList v-model={bexDetail.serviceCode} />;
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
