import { defineComponent, defineAsyncComponent, getCurrentInstance, onMounted } from "vue";
import "./index.scss";
import { formTitleIcon, processStatusIcon } from "/@/projects/admin-workflow-new/assets/icons";
import { useQueryData } from "../../../hooks/useQueryData";
import { PROCESS_CARD_LIST } from "../../../const";
import ApiList from "/@/projects/admin-workflow-new/url.config";
import { omit, pick } from "lodash-es";
import { FORM_DATA_KEY } from "/@/projects/admin-workflow-new/constants/storage";
import { Tooltip } from "@szkingdom.koca/ui";
import { FormDetail } from "/@/projects/admin-workflow-new/form-designer";
import { useProcessDetail } from "../../../hooks/useProcessDetail";
export default defineComponent({
  name: "ProcessDetailCom",
  emits: ["form-mounted"],
  directives: {
    Tooltip,
  },
  components: {
    ProcessLog: defineAsyncComponent(() => import("../process-log")),
    FlowChart: defineAsyncComponent(
      () => import("/@/projects/admin-workflow-new/workflow-base/components/FlowChart"),
    ),
    AttachmentList: defineAsyncComponent(
      () => import("/@/projects/admin-workflow-new/workflow-base/components/AttachmentList.vue"),
    ),
    FormDetail,
    InterventionCard: defineAsyncComponent(
      () =>
        import(
          "/@/projects/admin-workflow-new/views/process-management/intervention/components/intervention-card/index.tsx"
        ),
    ),
  },
  props: {
    title: String,
    id: String,
    processInstanceId: String,
    processDefinitionId: String,
    processDefinitionKey: String,
    btns: {
      type: Array,
      default: () => [],
    },
    defaultTab: {
      type: String,
      default: "form",
    },
    showProcessTable: {
      type: Boolean,
      default: true,
    },
    formGlobalContent: {
      type: Object,
      default: () => ({}),
    },
    showProcessLog: {
      type: Boolean,
      default: true,
    },
    showProcessStatus: {
      type: Boolean,
      default: false,
    },
    formQueryParams: {
      type: Object,
      default: () => {},
    },
    formReadOnly: {
      type: Boolean,
      default: true,
    },
    /**
     * 忽略流程表单的权限
     * 更改流程数据表单使用
     */
    ignoreFormPermissions: {
      type: Boolean,
      default: false,
    },
    /**
     * 缓存中的表单数据
     */
    formDatasCache: {
      type: Object,
      default: () => null,
    },
    useSaveForm: {
      type: Boolean,
      default: false,
    },
    usePrint: {
      type: Boolean,
      default: false,
    },
  },
  setup(props, { slots, expose, emit }) {
    const { page } = useQueryData();
    const formDetailRef = ref();
    const formInfo = ref({});
    const formDatas = ref({});
    const isIframe = ref(false);
    const formLoading = ref(false);
    const { $http, $message } = getCurrentInstance()?.proxy!;
    // 流程的信息，传递到表单的流程系统控件的信息
    const processInfo = ref(null);

    const statusColorMap = {
      completed: {
        color: "#50bc19",
        text: "完成",
      },
      running: {
        color: "var(--kui-color-primary)",
        text: "运行中",
      },
      end: {
        color: "#526685",
        text: "终止",
      },
      pending: {
        color: "var(--kui-color-warning)",
        text: "挂起",
      },
    };

    const activeTab = ref(props.defaultTab);

    const panes: any = ref([
      {
        name: "graph",
        label: "流程图",
        lazy: true,
        getNode: () => <flow-chart show-legend url={getFlowChartUrl()}></flow-chart>,
      },
      {
        name: "attachment",
        label: "附件列表",
        lazy: true,
        getNode: () => <attachment-list />,
      },
    ]);

    const moreBtns = computed(() => {
      const btns: {
        label: string;
        value: string;
      }[] = [];
      if (props.useSaveForm && formInfo.value.formId) {
        btns.push({
          label: "保存表单数据",
          value: "save",
        });
      }
      if (props.usePrint) {
        btns.push({
          label: "打印",
          value: "print",
        });
      }

      return btns;
    });
    const { gotoCardPage } = useProcessDetail();

    const dialogVisible = ref(false);
    const interventionCardRef = ref(null);
    function handlePrint() {
      gotoCardPage(
        {
          formId: formInfo.value?.formId,
          processInstanceId: props.processInstanceId,
          id: props.id,
          processInstanceSeq: processInfo.value?.processInstanceSeq,
          starter: processInfo.value?.starterName,
          processDefinitionKey: props.processDefinitionKey,
          processDefinitionId: props.processDefinitionId,
        },
        PROCESS_CARD_LIST.PRINT_AND_EXPORT_PDF,
      );
    }

    function handleCommand(val) {
      switch (val) {
        case "print":
          handlePrint();
          break;
        case "save":
          dialogVisible.value = true;
          break;
      }
    }

    const processInstanceStatus = computed(() => processInfo.value?.processInstanceInfo?.status);

    const showProcessStatus = computed(
      () => processInstanceStatus.value && props.showProcessStatus,
    );

    const processTitle = computed(() => props.title || formInfo.value?.processInstanceName);

    async function handleModifySubmit() {
      const formDatas = await formDetailRef.value?.getData(false);
      const formModel = interventionCardRef.value?.getFormModel();
      const params = {
        processInstanceId: props.processInstanceId,
        operationType: "saveVariable",
        ...pick(formModel, ["notificationTypes", "notificationCode"]),
        variable: formDatas,
      };
      await $http.post(ApiList.intervene, params);
      dialogVisible.value = false;
      $message.success("操作成功");
    }

    const getPanesSlots = () => {
      props.showProcessLog &&
        panes.value.unshift({
          name: "log",
          label: "流程记录",
          lazy: true,
          getNode: () => <process-log process-instance-id={props.processInstanceId}></process-log>,
        });
      formInfo.value.formId &&
        panes.value.unshift({
          name: "form",
          label: "流程表单",
          lazy: true,
          getNode: () => (
            <div class="form-wrapper">
              {formLoading.value ? null : (
                <form-detail
                  ref={formDetailRef}
                  global-content={props.formGlobalContent}
                  form-read-only={props.formReadOnly}
                  formId={formInfo.value?.formId}
                  formInfo={formInfo.value}
                  form-datas={formDatas.value}
                  processInfo={processInfo.value}
                  ignore-form-permissions={props.ignoreFormPermissions}
                  onUpdateProcessBtns={updateProcessBtns}
                  onFormMounted={onFormMounted}
                ></form-detail>
              )}
              <kui-dialog
                v-model={dialogVisible.value}
                title="流程数据修改"
                ok-callback={handleModifySubmit}
              >
                <interventionCard
                  ref={interventionCardRef}
                  operation="modifyProcessData"
                  showCurrentNode={false}
                />
              </kui-dialog>
            </div>
          ),
        });
      activeTab.value = panes.value[0].name;
    };

    function updateProcessBtns() {
      isIframe.value = true;
    }

    function serializeParams(params) {
      return Object.keys(params)
        .map((key) => `${encodeURIComponent(key)}=${encodeURIComponent(params[key])}`)
        .join("&");
    }

    function getFlowChartUrl() {
      const flag = [PROCESS_CARD_LIST.PROCESS_START, PROCESS_CARD_LIST.PROCESS_DRAFT].includes(
        page.value,
      );
      const url = flag ? ApiList.processDefinition : ApiList.getTaskGraphData;
      const params = flag
        ? formatQueryParams(pick(props, ["processDefinitionKey", "processDefinitionId"]))
        : {
            processInstanceId: props.processInstanceId || formInfo.value?.processInstanceId,
          };
      return `${url}?${serializeParams(params)}`;
    }

    /**
     * 获取不同状态的按钮的回调数据
     */
    const getFormData = async (isNeedValidate = true) => {
      let formDatas = {};
      // 获取外部传入的额外数据
      switch (props.formQueryParams.processStatus) {
        case PROCESS_CARD_LIST.PROCESS_HAVE_DONE:
        case PROCESS_CARD_LIST.PROCESS_APPLY:
          return {
            formInfo: formInfo.value,
          };
        case PROCESS_CARD_LIST.PROCESS_DRAFT:
        case PROCESS_CARD_LIST.PROCESS_START:
        case PROCESS_CARD_LIST.UPDATE_PROCESS_DATA:
          // 草稿表单和发起表单需要全部表单项数据
          formDatas = await formDetailRef.value?.getData(isNeedValidate, false, false);
          const _formDatas = getExtraFormData();
          return {
            formDatas: Object.assign({}, _formDatas, formDatas),
            formInfo: formInfo.value,
          };
        case PROCESS_CARD_LIST.PROCESS_TODO:
          return {
            formDatas: await formDetailRef.value?.getData(isNeedValidate),
            formInfo: formInfo.value,
          };
        default:
          return {};
      }
    };

    /**
     * 获取额外的表单数据
     */
    function getExtraFormData() {
      return window[FORM_DATA_KEY] || {};
    }

    /**
     * 更新表单数据
     * @param data 表单数据
     */
    function updateFormData(data) {
      formDetailRef.value?.updateFormData(data);
    }

    async function getFormInfo() {
      const { url } = props.formQueryParams!;
      const params = omit(props.formQueryParams, ["url", "processStatus"]);
      const { data } = await $http.get(url, params);
      formInfo.value = data;
      formDatas.value = props.formDatasCache ?? { ...getExtraFormData(), ...data.formDatas };
      // processInstanceStatus.value = data?.processInstanceInfo?.status;
    }

    /**
     * 当表单为草稿表单时，formDatas需要重新获取
     * @param params
     */
    async function getDraftFormDatas() {
      if (props.formDatasCache) {
        formDatas.value = props.formDatasCache;
        return;
      }
      const draftQuery = props.formQueryParams?.draftQuery;
      if (draftQuery) {
        const { url } = draftQuery!;
        const { data } = await $http.get(url, omit(draftQuery, ["url"]));
        formDatas.value = { ...getExtraFormData(), ...data.formDatas };
      }
    }

    onMounted(async () => {
      formLoading.value = true;
      // 当表单在流程运行显示时需要获取表单信息
      if (props.formQueryParams?.processStatus) {
        await getFormInfo();
        if (!formInfo.value.formId) {
          // 当没有formId时也需要向外发送form渲染事件
          emit("form-mounted");
        }
        getPanesSlots();
      }
      if (props.formQueryParams?.processStatus === PROCESS_CARD_LIST.PROCESS_DRAFT) {
        await getDraftFormDatas();
      }
      await getProcessInfo();
      formLoading.value = false;
    });

    function onFormMounted() {
      emit("form-mounted");
    }

    const formatQueryParams = (queryParams) => {
      return Object.entries(queryParams).reduce((acc, [key, value]) => {
        if (value !== undefined) {
          acc[key] = value;
        }
        return acc;
      }, {});
    };

    async function getProcessInfo() {
      const queryParams = pick(props, [
        "processDefinitionKey",
        "processDefinitionId",
        "processInstanceId",
      ]);
      const newQueryParams: any = formatQueryParams(queryParams);
      // 兼容url 地址中processInstanceId为空的情况
      if (
        !newQueryParams.processInstanceId &&
        props.formQueryParams?.processStatus === PROCESS_CARD_LIST.PROCESS_TODO
      ) {
        newQueryParams.processInstanceId = formInfo.value?.processInstanceId;
      }
      const [res1, res2] = await Promise.all([
        $http?.get(ApiList.processSysForm, newQueryParams),
        newQueryParams.processInstanceId &&
          $http?.get(ApiList.processInstanceDetail, {
            processInstanceId: newQueryParams.processInstanceId,
          }),
      ]);
      processInfo.value = Object.assign({}, res1.data, res2?.data || {});
    }

    expose({
      formInfo,
      getFormData,
      updateFormData,
      beforeSubmit: async (context) => {
        return await formDetailRef.value?.beforeSubmit(context);
      },
      afterSubmit: async (context) => {
        return await formDetailRef.value?.afterSubmit(context);
      },
    });

    return () => {
      const renderContent = () => (
        <div class={["content-wrapper"]}>
          <kui-scrollbar>
            <div v-loading={formLoading.value} class="process-wrapper" ref="processWrapperRef">
              <kui-tabs v-model={activeTab.value}>
                {panes.value.map((item) => (
                  <kui-tab-pane name={item.name} label={item.label} lazy={item.lazy}>
                    {item.getNode()}
                  </kui-tab-pane>
                ))}
              </kui-tabs>
            </div>
            {showProcessStatus.value ? (
              <div class={["process-status", `is-${processInstanceStatus.value}`]}>
                <kui-icon size="100">
                  <kui-svg-icon
                    color={statusColorMap[processInstanceStatus.value]?.color}
                    data={processStatusIcon}
                    original
                  ></kui-svg-icon>
                </kui-icon>
                <div class="status-text">{statusColorMap[processInstanceStatus.value]?.text}</div>
              </div>
            ) : null}
          </kui-scrollbar>
        </div>
      );
      return (
        <div class={"process-detail"}>
          <div class="header">
            <div class="header-icon">
              <kui-svg-icon data={formTitleIcon} width="20px" height="20px" color="#fff" />
            </div>
            <div class="header-center">
              <div class="title" v-tooltip={{ content: processTitle.value }}>
                {processTitle.value}
              </div>
              <kui-tabs v-if={panes.value.length} v-model={activeTab.value} panes={panes.value} />
            </div>
            {props.id && (
              <div class="process-no">
                <span>流程编号：</span>
                <span>{props.id}</span>
              </div>
            )}

            {
              <div class="btn-space">
                {slots.headerBtnLeft?.()}
                {isIframe.value ? null : formLoading.value ? (
                  <kui-spin />
                ) : (
                  <div style={{ marginRight: "10px" }}>
                    {props.btns.map((btn) => {
                      return btn.customRender ? (
                        btn.customRender()
                      ) : (
                        <kui-button {...btn} onClick={btn.click}></kui-button>
                      );
                    })}
                  </div>
                )}
                {!!moreBtns.value.length ? (
                  <kui-dropdown items={moreBtns.value} onCommand={handleCommand}>
                    <kui-button icon="kui-icon-more" type={null}></kui-button>
                  </kui-dropdown>
                ) : null}
                {/* {slots.headerBtnRight?.()} */}
              </div>
            }
          </div>
          <div class={"main"}>
            {renderContent()}
            {slots.aside?.()}
          </div>
        </div>
      );
    };
  },
});
