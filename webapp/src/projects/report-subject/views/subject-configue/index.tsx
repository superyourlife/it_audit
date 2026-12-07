import { defineComponent, ref, onMounted } from "vue";
import { DataPreview, FieldsListOuter } from "../../components";
import ColumnConfigure from "./column-configure";
import RowConfigure from "./row-configure";
import { Face } from "@szkingdom.koca/icons-vue";
import "./index.scss";
import { previewSubjectById, updateCache, cleanCache, queryAllParams } from "../../service";
import { queryBaseInfos } from "../../service/subject-permission";
import { ElMessage } from "element-plus";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "SubjectConfigue",
  props: ["detail"],
  emits: ["update:detail"],
  setup(props, { emit, expose }) {
    const { t } = useI18n();
    const activeTab = ref("dataPreview");
    const previewData = ref();
    const dataPreviewRef = ref();
    const panes = [
      {
        name: "dataPreview",
        label: t("reportSubject.subjectConfigue.tabs.dataPreview"),
      },
      {
        name: "structPreview",
        label: t("reportSubject.subjectConfigue.tabs.structPreview"),
        lazy: true,
      },
      {
        name: "rowConfigure",
        label: t("reportSubject.subjectConfigue.tabs.rowConfigure"),
        lazy: true,
      },
      {
        name: "columnConfigue",
        label: t("reportSubject.subjectConfigue.tabs.columnConfigue"),
        lazy: true,
      },
    ];

    const loadData = async ({ total }) => {
      const data = await previewSubjectById({
        id: props.detail.id,
        rows: total,
      });
      return data;
    };

    const cacheFlag = ref(props.detail?.cacheFlag || "0");
    const baseInfos = ref();
    const allParams = ref([]);

    const onToggleCache = async (val) => {
      try {
        await updateCache({
          id: props.detail.id,
          cacheFlag: val,
        });
        ElMessage.success(
          val === "1"
            ? t("reportSubject.subjectConfigue.toggleCacheSuccessOn")
            : t("reportSubject.subjectConfigue.toggleCacheSuccessOff")
        );

        // 因为一开始的值来自树，此处不想去重新加载树更新
        props.detail.cacheFlag = val;
      } catch (error) {
        cacheFlag.value = val === "1" ? "0" : "1";
      }
    };

    const onCleanCache = async () => {
      await cleanCache(props.detail.id);
      ElMessage.success(t("reportSubject.subjectConfigue.clearCacheSuccess"));
    };

    const handleEmitDetail = (data) => {
      emit("update:detail", data);
    };

    onMounted(async () => {
      baseInfos.value = await queryBaseInfos();
      // systemParams.value = await querySystemParamList();
      allParams.value = await queryAllParams(props.detail.id);
    });

    provide("BASE_INFOS", baseInfos);
    provide("PARAMS", allParams);
    provide("PREVIEW_DATA", previewData);

    expose({
      refresh() {
        dataPreviewRef.value?.loadData();
      },
    });

    return () => {
      return (
        <kui-tabs
          v-model={activeTab.value}
          panes={panes}
          class="rs-subject-configure"
          height="100%"
        >
          {{
            dataPreview() {
              return (
                <DataPreview
                  ref={dataPreviewRef}
                  autoLoad
                  loadData={loadData}
                  onLoad={(data) => (previewData.value = data)}
                >
                  {{
                    toolbar() {
                      return (
                        <div class={["cache-area", cacheFlag.value === "1" && "cache-open"]}>
                          <kui-switch
                            v-model={cacheFlag.value}
                            inline-prompt
                            active-text={t("reportSubject.subjectConfigue.cacheOn")}
                            inactive-text={t("reportSubject.subjectConfigue.cacheOff")}
                            active-value="1"
                            inactive-value="0"
                            onChange={onToggleCache}
                          />
                          <div class="tip">{t("reportSubject.subjectConfigue.cacheLabel")}</div>
                          {cacheFlag.value === "1" && (
                            <kui-button
                              type="text"
                              icon={Face}
                              onClick={onCleanCache}
                            >
                              {t("reportSubject.subjectConfigue.clearCache")}
                            </kui-button>
                          )}
                        </div>
                      );
                    },
                  }}
                </DataPreview>
              );
            },
            structPreview() {
              return <FieldsListOuter />;
            },
            rowConfigure() {
              return (
                <RowConfigure
                  detail={props.detail}
                  onUpdate:detail={handleEmitDetail}
                />
              );
            },
            columnConfigue() {
              return (
                <ColumnConfigure
                  detail={props.detail}
                  onUpdate:detail={handleEmitDetail}
                />
              );
            },
          }}
        </kui-tabs>
      );
    };
  },
});
