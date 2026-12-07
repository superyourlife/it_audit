import { defineComponent, ref, computed, unref } from "vue";
import { DataPreview, RelationsConfigue } from "/@/projects/report-subject/components";
import { useQueryContext } from "../query-context-provider";
import { useSubjectContext } from "../subject-context-provider";
import { pick } from "lodash-es";
import * as service from "@/projects/report-subject/service";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "MainBottom",
  emits: ["fields-empty"],
  setup(_, { emit, expose }) {
    const { t } = useI18n();
    const { queryInstance } = useQueryContext();
    const { subjectInstance } = useSubjectContext();

    const dataPreviewRef = ref();
    const activeTab = ref("");
    const tableHeight = ref(0);
    const panes = computed(() => {
      return [
        {
          name: "dataPreview",
          label: t("reportSubject.querySql.tabs.dataPreview"),
        },
        !queryInstance.isRoot && {
          name: "relationsConfigue",
          label: t("reportSubject.querySql.tabs.relations"),
          lazy: true,
        },
      ].filter(Boolean);
    });

    const loadData = async ({ total }) => {
      const form = {
        ...pick(queryInstance.data, ["sqlDetail"]).sqlDetail,
        ...pick(unref(subjectInstance), ["customParams"]),
        rows: total,
      };

      const data = await service.previewSql(form);

      return queryInstance.shapePreviewData(data);
    };

    const handleFieldsEmpty = (flag: boolean) => {
      emit("fields-empty", flag);
    };

    const getTableHeight = () => {
      const tabsContent = document.querySelector(".rs-query-sql .bottom .el-tabs__content");
      if (tabsContent) {
        return tabsContent.clientHeight - 80;
      }
      return 0;
    };

    onMounted(() => {
      nextTick(() => {
        tableHeight.value = getTableHeight();
      });
    });

    expose({
      loadPreviewData: async () => {
        await dataPreviewRef.value?.loadData();
      },
      changePane: (tab) => {
        activeTab.value = tab;
      },
      clearPreviewData: () => {
        dataPreviewRef.value?.clearData();
        queryInstance.clearPreviewData();
      },
    });

    return () => {
      return (
        <kui-tabs
          v-model={activeTab.value}
          panes={panes.value}
          class='bottom'
        >
          {{
            dataPreview() {
              return (
                <DataPreview
                  ref={dataPreviewRef}
                  data={queryInstance.previewData}
                  loadData={loadData}
                  tableHeight={tableHeight.value}
                  beforeLoadTip={t("reportSubject.querySql.beforeLoadTip")}
                  onLoad={(data) => queryInstance.setPreviewData(data)}
                  onFieldsEmpty={handleFieldsEmpty}
                />
              );
            },
            relationsConfigue() {
              return <RelationsConfigue />;
            },
          }}
        </kui-tabs>
      );
    };
  },
});
