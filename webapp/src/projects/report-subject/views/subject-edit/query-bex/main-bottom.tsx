import { defineComponent, ref, computed, unref } from "vue";
import {
  DataPreview,
  RelationsConfigue,
} from "/@/projects/report-subject/components";
import { useQueryContext } from "../query-context-provider";
import { useSubjectContext } from "../subject-context-provider";
import { pick } from "lodash-es";
import * as service from "@/projects/report-subject/service";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "MainBottom",
  setup(_, { expose }) {
    const { t } = useI18n();
    const { queryInstance } = useQueryContext();
    const { subjectInstance } = useSubjectContext();

    const dataPreviewRef = ref();
    const activeTab = ref("");
    const panes = computed(() => {
      return [
        {
          name: "dataPreview",
          label: t("reportSubject.queryBex.tabs.dataPreview"),
        },
        !queryInstance.isRoot && {
          name: "relationsConfigue",
          label: t("reportSubject.queryBex.tabs.relations"),
          lazy: true,
        },
      ].filter(Boolean);
    });

    const loadData = async ({ total }) => {
      const config = {
        ...pick(queryInstance.data, ["bexDetail"]).bexDetail,
        ...pick(unref(subjectInstance), ["customParams"]),
        rows: total,
      };

      const data = await service.previewBex(config);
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

    return () => {
      return (
        <kui-tabs v-model={activeTab.value} panes={panes.value} class="bottom">
          {{
            dataPreview() {
              return (
                <DataPreview
                  ref={dataPreviewRef}
                  loadData={loadData}
                  beforeLoadTip={t("reportSubject.queryBex.beforeLoadTip")}
                  onLoad={(data) => queryInstance.setPreviewData(data)}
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
