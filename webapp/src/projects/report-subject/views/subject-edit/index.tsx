import { ArrowLeft, Plus } from "@szkingdom.koca/icons-vue";
import { defineComponent, ref } from "vue";
import { SubjectGraph, EditableComponent, DataPreview, FieldsList, ParamsConfigue, SvgIcon } from "../../components";
import QuerySql from "./query-sql/index";
import QueryBex from "./query-bex/index";
import QueryProcedure from "./query-procedure/index";
import QueryTable from "./query-table/index";
import Subject from "./model/Subject";
import SubjectContextProvider from "./subject-context-provider";
import Settings from "./settings";
import { QueryInfosMap, QueryType } from "../../constants";
import "./index.scss";
import * as services from "../../service";
import { ElMessage } from "element-plus";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "SubjectEdit",
  emits: ["success"],
  setup(_, { emit, expose }) {
    const { t } = useI18n();
    const dataPreviewRef = ref();
    const paramsConfigueRef = ref();
    const settingRef = ref();
    const dialogVisible = ref(false);
    const subjectInstance = ref();
    const groupId = ref();
    const isEdit = ref(false);
    const renderKey = ref(Math.random());

    const activeTab = ref("dataPreview");
    const panes = [
      {
        name: "dataPreview",
        label: t("reportSubject.subjectEdit.tabs.dataPreview"),
      },
      {
        name: "structPreview",
        label: t("reportSubject.subjectEdit.tabs.structPreview"),
        lazy: true,
      },
      {
        name: "paramsConfigue",
        label: t("reportSubject.subjectEdit.tabs.paramsConfigue"),
        lazy: true,
      },
      {
        name: "settings",
        label: t("reportSubject.subjectEdit.tabs.settings"),
        lazy: false,
      },
    ];

    const items = Object.values(QueryInfosMap).map((i) => ({
      ...i,
      label: t(i.label),
      icon: <SvgIcon name={i.icon} />,
    }));

    const handleTitleChange = (val) => {
      if (val) {
        subjectInstance.value.subjectName = val;
      }
    };

    const onCreateQuery = (type = QueryType.SQL) => {
      const query = subjectInstance.value.createQuery({
        nodeName: t("reportSubject.subjectEdit.defaultQueryName"),
        nodeType: type,
      });

      subjectInstance.value.setRenderNodeList([query.data]);
      subjectInstance.value.setActiveQuery(query.data.id);
    };

    const onCancel = () => {
      onClose();
    };

    const onSave = async () => {
      try {
        await paramsConfigueRef.value?.valid();
      } catch (error) {
        ElMessage.warning(t("reportSubject.subjectEdit.validateParamsFailed"));
        activeTab.value = "paramsConfigue";
        return Promise.reject();
      }

      const form = subjectInstance.value.trans2SaveOrPreviewForm();

      const payload = settingRef.value.processData(form);

      const id = await services.saveSubject({
        ...payload,
        groupId: groupId.value, // groupId仅用于新建
      });
      ElMessage.success(t("reportSubject.subjectEdit.saveSuccess"));

      const data = await services.querySubjectDetail(id);

      emit("success");
      reloadSubject(data);
      renderKey.value = Math.random();
      reloadPreviewData();
    };

    const onSaveWithClose = async () => {
      await onSave();

      onClose();
    };

    const onClose = () => {
      dialogVisible.value = false;
      subjectInstance.value = null;
      activeTab.value = "dataPreview";
    };

    const startQueryEdit = (id) => {
      subjectInstance.value.setActiveQuery(id);
    };

    const createSubject = (parentGroupId) => {
      groupId.value = parentGroupId;
      reloadSubject();
      subjectInstance.value.subjectName = t("reportSubject.subjectEdit.defaultSubjectName");
      dialogVisible.value = true;
      isEdit.value = false;
    };

    const editSubject = async (id) => {
      const data = await services.querySubjectDetail(id);
      reloadSubject(data);
      dialogVisible.value = true;
      isEdit.value = true;
    };

    const reloadPreviewData = () => {
      dataPreviewRef.value?.loadData();
    };

    const reloadSubject = (data?) => {
      subjectInstance.value = new Subject();
      subjectInstance.value.init(data);
    };

    expose({
      createSubject,
      editSubject,
    });

    return () => {
      return (
        subjectInstance.value && (
          <SubjectContextProvider context={{ subjectInstance }}>
            <kui-dialog
              v-model={dialogVisible.value}
              modal={false}
              fullcontent
              showHeaderBack
              showClose={false}
              destroy-on-close
              class='rs-subject-edit'
              onClose={onClose}
            >
              {{
                header() {
                  return (
                    <div class='header'>
                      <div
                        class='back'
                        onClick={onClose}
                      >
                        <kui-icon size={12}>
                          <ArrowLeft />
                        </kui-icon>
                        <span>{t("reportSubject.subjectEdit.headerBack")}</span>
                      </div>
                      <EditableComponent
                        value={subjectInstance.value.subjectName}
                        maxlength={32}
                        onChange={handleTitleChange}
                      >
                        <div class='label'>{subjectInstance.value.subjectName}</div>
                      </EditableComponent>
                    </div>
                  );
                },
                default() {
                  return (
                    <div key={renderKey.value}>
                      {subjectInstance.value.isCrossDs && (
                        <kui-alert
                          title={t("reportSubject.subjectEdit.crossDsAlert")}
                          type='warning'
                          closable={false}
                          show-icon
                        />
                      )}

                      <div class='graph-area'>
                        {subjectInstance.value.isEmpty ? (
                          <kui-empty
                            image={true}
                            empty-text={t("reportSubject.subjectEdit.emptyAddQuery")}
                          >
                            <kui-dropdown
                              split-button
                              type='primary'
                              items={items}
                              onClick={() => onCreateQuery()}
                              onCommand={onCreateQuery}
                            >
                              <kui-icon size={12}>
                                <Plus />
                              </kui-icon>
                              {t("reportSubject.subjectEdit.addNow")}
                            </kui-dropdown>
                          </kui-empty>
                        ) : (
                          <SubjectGraph
                            onNodeDbclick={startQueryEdit}
                            onNodeMove={startQueryEdit}
                          />
                        )}
                      </div>

                      <kui-tabs
                        v-model={activeTab.value}
                        panes={panes}
                      >
                        {{
                          dataPreview() {
                            const innerLoadMethod = async ({ total }) => {
                              const form = subjectInstance.value.trans2SaveOrPreviewForm();
                              const data = await services.previewSubject({
                                ...form,
                                rows: total,
                              });

                              return data;
                            };

                            return (
                              <DataPreview
                                ref={dataPreviewRef}
                                autoLoad={isEdit.value}
                                loadData={innerLoadMethod}
                              />
                            );
                          },
                          structPreview() {
                            return <FieldsList />;
                          },
                          paramsConfigue() {
                            return <ParamsConfigue ref={paramsConfigueRef} />;
                          },
                          settings() {
                            return <Settings ref={settingRef} />;
                          },
                        }}
                      </kui-tabs>

                      {(function renderQueryDrawers() {
                        const query = subjectInstance?.value?.activeQuery;

                        const compsMap = {
                          [QueryType.SQL]: QuerySql,
                          [QueryType.BEX]: QueryBex,
                          [QueryType.PROCEDURE]: QueryProcedure,
                          [QueryType.TABLE]: QueryTable,
                        };
                        const QueryComp = compsMap[query?.type];

                        return (
                          QueryComp && (
                            <QueryComp
                              detail={query!.data}
                              onUpdate={reloadPreviewData}
                            />
                          )
                        );
                      })()}
                    </div>
                  );
                },
                footer() {
                  return (
                    <div>
                      <kui-button onClick={onCancel}>{t("reportSubject.subjectEdit.cancel")}</kui-button>
                      <kui-button onClick={onSave}>{t("reportSubject.subjectEdit.save")}</kui-button>
                      <kui-button
                        type='default'
                        onClick={onSaveWithClose}
                      >
                        {t("reportSubject.subjectEdit.saveAndClose")}
                      </kui-button>
                    </div>
                  );
                },
              }}
            </kui-dialog>
          </SubjectContextProvider>
        )
      );
    };
  },
});
