import { defineComponent, ref, unref } from "vue";
import { useQueryContext } from "../query-context-provider";
import { pick } from "lodash-es";
import {
  ConditionQuery,
  DataPreview,
  RelationsConfigue,
} from "/@/projects/report-subject/components";
import { useSubjectContext } from "../subject-context-provider";
import * as service from "@/projects/report-subject/service";
import { transToBackendShape } from "@/projects/report-subject/components/condition-query";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "MainBottom",
  setup(_, { expose }) {
    const { t } = useI18n();
    const { queryInstance, detail } = useQueryContext();
    const { subjectInstance } = useSubjectContext();

    const dataPreviewRef = ref();
    const activeTab = ref("dataPreview");
    const panes = computed(() => {
      return [
        {
          name: "dataPreview",
          label: t("reportSubject.queryTable.tabs.dataPreview"),
        },
        !queryInstance.isRoot && {
          name: "relationsConfigue",
          label: t("reportSubject.queryTable.tabs.relations"),
          lazy: true,
        },
        {
          name: "conditionQuery",
          label: t("reportSubject.queryTable.tabs.conditionQuery"),
          lazy: true,
        },
      ].filter(Boolean);
    });

    const loadData = async ({ total }) => {
      const config = {
        ...pick(queryInstance.data, ["tableDetail"]).tableDetail,
        ...pick(unref(subjectInstance), ["customParams"]),
        rows: total,
      };

      config.conditions = JSON.stringify(
        transToBackendShape(
          config.conditions[0],
          unref(subjectInstance)?.allParams
        )
      );

      const data = await service.previewTable(config);
      return queryInstance.shapePreviewData(data);
    };

    expose({
      loadPreviewData: async () => {
        await dataPreviewRef.value?.loadData();
      },
      changePane: (tab) => {
        activeTab.value = tab;
      },
    });

    provide(
      "PARAMS",
      computed(() => unref(subjectInstance)?.allParams || [])
    );

    provide(
      "DICTS",
      computed(() => unref(subjectInstance)?.dicts || {})
    );

    return () => {
      return (
        <kui-tabs v-model={activeTab.value} panes={panes.value} class="bottom">
          {{
            dataPreview() {
              return (
                <DataPreview
                  ref={dataPreviewRef}
                  data={queryInstance.previewData}
                  loadData={loadData}
                  beforeLoadTip={t("reportSubject.queryTable.beforeLoadTip")}
                  onLoad={(data) => queryInstance.setPreviewData(data)}
                />
              );
            },
            relationsConfigue() {
              return <RelationsConfigue />;
            },
            conditionQuery() {
              return (
                <ConditionQuery
                  v-model={detail.tableDetail.conditions}
                  fields={
                    queryInstance.data?.tableDetail?.fields ||
                    queryInstance.previewData?.fields ||
                    []
                  }
                  labelKey="sourceFieldName"
                  valueKey="sourceFieldName"
                />
              );
            },
          }}
        </kui-tabs>
      );
    };
  },
});
