import { defineComponent, ref, computed, unref } from "vue";
import { DataPreview, RelationsConfigue } from "/@/projects/report-subject/components";
import { useQueryContext } from "../query-context-provider";
import { useSubjectContext } from "../subject-context-provider";
import { pick } from "lodash-es";
import * as service from "@/projects/report-subject/service";
import { ElMessage } from "element-plus";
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
          label: t("reportSubject.queryProcedure.tabs.dataPreview"),
        },
        !queryInstance.isRoot && {
          name: "relationsConfigue",
          label: t("reportSubject.queryProcedure.tabs.relations"),
          lazy: true,
        },
      ].filter(Boolean);
    });

    const loadData = async ({ total }) => {
      const config = {
        ...pick(queryInstance.data, ["procedureDetail"]).procedureDetail,
        ...pick(unref(subjectInstance), ["customParams"]),
        rows: total,
      };

      // 验证存储过程入参是否有空值
      if (config.params && Array.isArray(config.params)) {
        for (const param of config.params) {
          if (param.paramName === undefined) {
            ElMessage.error(t("reportSubject.queryProcedure.paramEmptyErr"));
            return new Promise(() => {}); // 返回空对象，不发送请求
          }
        }
      }

      const data = await service.previewProcedure(config);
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
                  beforeLoadTip={t("reportSubject.queryProcedure.beforeLoadTip")}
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
