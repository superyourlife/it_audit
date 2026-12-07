import { defineComponent, onMounted } from "vue";
import { ElMessage } from "element-plus";
import SubjectTree from "./subject-tree";
import { NodeTypes } from "./subject-tree/types";
import "./index.scss";
import { ICommandService, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { queryDataSubjectFieldList, queryDataSubjectParamList } from "../../apis";
import { useItemRender, useSysParams } from "../../hooks/param";
import { isBind } from "../../utils/param";
import { useI18n } from "@szkingdom.koca/template/hooks";
import SortConfig from "./sort-config";
import { cloneDeep } from "lodash-es";
import { useReportParam } from "../../hooks/useReportParam";
import { useUniver } from "/@/projects/report-spreadsheet/hooks";
import { KuiMessageBox } from "@szkingdom.koca/ui";
import { renderRefs } from "../../utils/workbook";
import { DataSubjectParamMutation } from "../../sheet/plugins/toolsReLayout/commands/dataSubjectParam.ts";

export default defineComponent({
  name: "SubjectPane",
  setup(_, { expose }) {
    const selectNode = ref<any>(null);
    const selectedList = ref<any[]>([]); // 数据主题列表
    const selectVisible = ref(false);
    const univer = useUniver();
    // const reportParamList = ref([]); //报表参数列表
    const { sysParamList } = useSysParams();
    const { reportParamList, updateReportParamList } = useReportParam(univer);
    const { t } = useI18n();

    const { renderItem } = useItemRender();

    const treeData = computed(() => {
      return [
        reportParamList.value.length > 0 && {
          name: t("attr.dataSubject.reportParam"),
          code: "reportParam",
          children: reportParamList.value,
        },
        sysParamList.value.length > 0 && {
          name: t("attr.dataSubject.systemParam"),
          code: "sysParam",
          children: sysParamList.value,
        },
      ].filter(Boolean);
    });

    const beforeClose = () => {
      selectNode.value = null;
    };

    const init = () => {
      const injector = univer.value.__getInjector();
      const univerInstanceService = injector.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const custom = target.workbook.getCustomMetadata();
      selectedList.value = custom?.dataSubject || [];
    };

    const getReportType = () => {
      const injector = univer.value.__getInjector();
      const univerInstanceService = injector.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const custom = target.workbook.getCustomMetadata();
      return custom?.type;
    };

    const setDataSubject = () => {
      const injector = univer.value.__getInjector();
      const univerInstanceService = injector.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const custom = target.workbook.getCustomMetadata();
      target.workbook.setCustomMetadata({
        ...custom,
        dataSubject: selectedList.value,
      });
    };

    watch(
      () => univer.value,
      (val) => {
        if (val) {
          init();
        }
      },
    );

    onMounted(async () => {
      if (univer.value) {
        init();
      }
    });

    const confirmSelect = () => {
      if (!selectNode.value) {
        ElMessage.warning(t("attr.dataSubject.noSelect"));
        return;
      }

      if (selectedList.value.some((item) => item.id === selectNode.value.id)) {
        ElMessage.warning(t("attr.dataSubject.duplicateData"));
        return;
      }

      selectedList.value.push(selectNode.value);
      selectVisible.value = false;
      setDataSubject();
    };

    const onNodeClick = (item) => {
      if (item.type === NodeTypes.SUBJECT) {
        selectNode.value = {
          id: item.id,
          subjectName: item.subjectName,
          params: [],
          type: NodeTypes.SUBJECT,
        };
      }
    };

    const onRemoveSubject = (id) => {
      const injector = univer.value.__getInjector();
      const univerInstanceService = injector.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const custom = target.workbook.getCustomMetadata();
      const itemRefs = custom?.dataSubjectRefs;
      if (itemRefs?.[id]?.length > 0) {
        KuiMessageBox.alert(
          renderRefs(itemRefs[id], t("attr.dataSubject.refHeader")),
          t("attr.dataSubject.tipTitle"),
          {
            type: "warning",
            dangerouslyUseHTMLString: true,
          },
        );
      } else {
        KuiMessageBox.confirm(t("attr.dataSubject.removeTips"), t("attr.dataSubject.tipTitle"), {
          type: "warning",
        }).then((val) => {
          if (val) {
            const index = selectedList.value.findIndex((data) => data.id == id);
            selectedList.value.splice(index, 1);
          }
        });
      }
    };
    const add = () => {
      const type = getReportType();
      if (type == "list" && selectedList.value.length > 0) {
        ElMessage.warning(t("attr.dataSubject.only"));
      } else {
        selectVisible.value = true;
      }
    };

    expose({
      add,
    });
    const state = reactive<any>({
      configureParamsVisible: false,
      configureParamsFormItems: [],
      configureParamsFormModel: {},
      sort: [],
      fieldList: [],
      configSortVisible: false,
    });

    const onConfigureParams = async (nodeData) => {
      selectNode.value = nodeData;
      nodeData.params.forEach((p) => {
        state.configureParamsFormModel[p.code] = p.v;
      });
      updateReportParamList();
      const { data } = await queryDataSubjectParamList(nodeData.id);

      const paramList = data.filter((item) => item.isSystemParam !== "TRUE");
      if (paramList.length == 0) {
        ElMessage.info(t("attr.dataSubject.noParam"));
        return;
      }

      state.configureParamsFormItems = paramList.map((item) => ({
        ...item,
        label: item.description || item.paramName,
        prop: item.paramName,
        required: !!item.required,
        rules: [{ valid: "length[1,32]" }],
        bind: isBind(state.configureParamsFormModel[item.paramName]),
      }));

      state.configureParamsVisible = true;
    };
    const onConfigureSort = async (nodeData) => {
      selectNode.value = nodeData;
      state.sort = cloneDeep(selectNode.value.sort || []);
      const { data } = await queryDataSubjectFieldList({
        id: nodeData.id,
      });
      state.fieldList = data;
      state.configSortVisible = true;
    };

    const configForm = ref();
    const confirmConfig = () => {
      configForm.value.validate((flag) => {
        if (flag) {
          const data = Object.entries(toRaw(state.configureParamsFormModel)).map(([key, value]) => {
            return {
              code: key,
              v: value,
            };
          });
          selectNode.value.params = data;
          state.configureParamsVisible = false;
          const injector = univer.value.__getInjector();
          const commandService = injector.get(ICommandService);
          commandService.executeCommand(DataSubjectParamMutation.id); // 执行修改，触发事件监听，收集依赖
        }
      });
    };

    const confirmSort = () => {
      selectNode.value.sort = state.sort;
      state.configSortVisible = false;
    };

    return () => {
      return (
        <div class="subject-panel">
          <SubjectTree
            type="subject-field"
            data={selectedList.value}
            draggable={true}
            onConfigureParams={onConfigureParams}
            onConfigure-sort={onConfigureSort}
            onRemoveSubject={onRemoveSubject}
          />

          <kui-dialog
            v-model={selectVisible.value}
            width="500px"
            title={t("attr.dataSubject.dialogTitle")}
            ok-callback={confirmSelect}
            before-close={beforeClose}
            destroy-on-close
          >
            <div class="add-subject-main">
              <div style="height: 400px;">
                <SubjectTree type="group-subject" onNodeClick={onNodeClick} />
              </div>
              {selectNode.value && (
                <div class="selected-subject">
                  {t("attr.dataSubject.current")}
                  {selectNode.value.subjectName}
                </div>
              )}
            </div>
          </kui-dialog>

          <kui-dialog
            v-model={state.configureParamsVisible}
            width="600px"
            title={t("attr.dataSubject.configParamTitle")}
            ok-callback={confirmConfig}
            before-close={beforeClose}
            destroy-on-close
          >
            <kui-form
              labelWidth="160"
              ref={configForm}
              model={state.configureParamsFormModel}
              width="100%"
              col-num={1}
              item-width="100%"
            >
              {state.configureParamsFormItems.map((item) => {
                return (
                  <kui-form-item
                    prop={item.prop}
                    label={item.label}
                    rules={item.rules}
                    required={item.required}
                  >
                    {renderItem(item, state.configureParamsFormModel, treeData.value, configForm)}
                  </kui-form-item>
                );
              })}
            </kui-form>
          </kui-dialog>
          <kui-dialog
            v-model={state.configSortVisible}
            width="600px"
            title={t("attr.dataSubject.configSortTitle")}
            ok-callback={confirmSort}
            before-clost={beforeClose}
            destroy-on-close
          >
            <SortConfig sort={state.sort} fieldList={state.fieldList} />
          </kui-dialog>
        </div>
      );
    };
  }
});
