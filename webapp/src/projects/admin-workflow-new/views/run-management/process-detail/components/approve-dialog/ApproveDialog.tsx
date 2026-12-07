import { defineComponent, type PropType, getCurrentInstance } from "vue";
import styles from "./ApproveDialog.module.scss";
import ApproveOpinion from "../approve-opinion/ApproveOpinion";
import UserSelector from "/@/projects/admin-workflow-new/flow-designer/components/user-selector";
import UserScopeSelector from "../user-scope-selector/UserScopeSelector";
import type { FormInfo } from "../../../types/Process";
import { OPERATION_SET } from "../../config";
import { OPERATION_ITEM_MAP, OPERATION_LABEL_SUFFIX, MSG_OP } from "./config";
import { isFunction, pick, isString } from "lodash-es";
import ApiList from "/@/projects/admin-workflow-new/url.config";
import { useOperation, type OperationResult } from "../../hooks/useOperation";
import { refreshListPage } from "../../../hooks/useProcessDetail";
import { PROCESS_CARD_LIST } from "../../../const";
import ModifyTaskAssignee from "../modify-task-assignee/ModifyTaskAssignee";
import Decision from "../decision/Decision";
import { useUserScope } from "./use-user-scope";
type OperationType =
  | "complete"
  | "canComplete"
  | "veto"
  | "assist"
  | "handover"
  | "rejectStrategy"
  | "rollbackStrategy"
  | "reject"
  | "rollback"
  | "beforeAddSign"
  | "afterAddSign"
  | "cc"
  | "freeFlow"
  | "canFreeFlow"
  | "jump"
  | "modifyTaskAssignee";

export default defineComponent({
  name: "ApproveDialog",
  components: {
    ApproveOpinion,
    UserSelector,
    UserScopeSelector,
    ModifyTaskAssignee,
    Decision,
  },
  props: {
    operationType: {
      type: String as PropType<OperationType>,
      default: "",
    },
    formInfo: {
      type: Object as PropType<FormInfo>,
      required: true,
    },
    getFormData: {
      type: Function,
      default: undefined,
    },
    beforeSubmit: {
      type: Function,
      default: undefined,
    },
    afterSubmit: {
      type: Function,
      default: undefined,
    },
    isMobile: {
      type: Boolean,
      default: false,
    },
  },
  emits: ["submit"],
  setup(props, { expose, emit }) {
    const {
      handleApprove,
      handleVeto,
      handleHandover,
      handleAssist,
      handleRollback,
      handleReject,
      handleBeforeAddSign,
      handleCc,
      handleCanFreeFlow,
      handleChangeTaskAssignee,
      handleJump,
      handleAfterAddSign,
    } = useOperation();
    const { $http, $message, $confirm } = getCurrentInstance()?.proxy!;
    const dialogVisible = ref(false);

    const rejectNodesScopeMap = ref({});

    const taskId = computed(() => props.formInfo.id);

    const extCfg = computed(() => props.formInfo.activityConfig.extCfg);

    const unionOps = computed(() => props.formInfo?.activityConfig?.unionOps);

    const hasDecision = computed(() => !!props.formInfo.activityConfig.decideActivities.length);

    // 修改节点处理人
    const modifyNodeHandlerOpt = computed(() => {
      if (props.formInfo.modifyTask.canModifyTask && props.formInfo.modifyTask.taskConfigs.length) {
        return [
          {
            label: "修改节点处理人",
            value: "modifyTaskAssignee",
          },
        ];
      }
      return [];
    });

    // 默认选中批准
    const operationType = ref("complete");
    const realOperationType = computed(() => operationType.value?.split(":")[0]);
    const operationOrder = computed(() => Number(operationType.value?.split(":")[1] || "0"));
    // 获取当前operation 的回退策略
    const getRollbackStrategy = computed(() => {
      return unionOps.value.find((item) => item.order === operationOrder.value)?.rollback;
    });

    const unionOpt = computed(() => {
      if (operationOrder.value !== null && operationOrder.value !== undefined) {
        return unionOps.value.find((item) => item.order === operationOrder.value);
      }
      return [];
    });
    // 可操作的选项
    const operationOpts = computed(() => {
      // 是否按排序取数据
      let res = [];
      res = unionOps.value.map((opt) => {
        return {
          order: opt.order,
          label: getBtnText(opt),
          type: opt.type,
          value: opt.type + ":" + opt.order,
        };
      });

      res = [...res, ...modifyNodeHandlerOpt.value];
      operationType.value = res[0]?.value;
      return res;
    });

    const showOperationType = computed<Boolean>(() => !props.operationType);

    const { userScopeMap, userScopeQueryType } = useUserScope(props, operationOpts);

    const formModel = ref({
      decisions: [],
      handler: "",
      finisher: [],
      // 移交-完成人
      delegateUserId: "",
      // 协助-完成人
      assistant: "",
      // 审批意见
      comment: "",
      // 抄送意见
      ccComment: "",
      // 自定义节点-节点名称
      newActivityName: "",
      // 自定义节点-处理人
      assignee: [],
      node: "",
      // 抄送人
      ccUserIds: [],
      // 向前加签-完成人
      signUsers: [],
      approveNode: "",
      // 退回到自定义节点
      desActivityId: "",
      // 驳回到自定义节点
      rejectSubmitActId: "",
      // 驳回节点
      rejectToActId: "",
      // 修改节点处理人
      modifyTaskAssignee: [],
    });

    const decisionRef = ref(null);

    const allTaskList = ref([]);
    function validateDecisions(rule, value, callback) {
      const valid = decisionRef.value?.validate();
      if (!valid) {
        callback(new Error("请选择流程走向"));
        return;
      }
      callback();
    }

    const formItems = ref([
      {
        label: "选择驳回到的节点",
        prop: "rejectToActId",
        required: true,
        mold: "select",
        moldProps: {
          options: [],
        },
      },
      {
        label: "选择流程走向",
        prop: "decisions",
        rules: [{ validator: validateDecisions, trigger: "blur" }],
        required: true,
      },
      {
        label: "修改节点",
        prop: "node",
      },
      // 自定义节点-节点名称
      {
        label: "节点名称",
        prop: "newActivityName",
        width: "100%",
        required: true,
      },
      // 自定义节点-处理人
      {
        label: "处理人",
        prop: "assignee",
        required: true,
      },
      {
        label: "处理人",
        prop: "handler",
        required: true,
      },
      // 向前加签
      {
        label: "完成人（可多选）",
        prop: "finisher",
        required: true,
      },
      // 退回到自定义节点
      {
        mold: "select",
        label: "选择退回的节点",
        prop: "desActivityId",
        width: "100%",
        required: true,
        moldProps: {
          options: [],
          clearable: true,
        },
      },
      // 退回到自定义节点
      {
        mold: "select",
        label: "返回节点",
        prop: "rejectSubmitActId",
        width: "100%",
        required: true,
        moldProps: {
          options: [],
          clearable: true,
        },
      },
      {
        label: "抄送对象",
        prop: "ccUserIds",
        required: true,
      },
      // 移交-完成人
      {
        label: "完成人（单选）",
        prop: "delegateUserId",
        required: true,
      },
      // 协助-完成人
      {
        label: "完成人（单选）",
        prop: "assistant",
        required: true,
      },
      // 向前加签
      {
        label: "完成人（可多选）",
        prop: "signUsers",
      },
      // 修改节点处理人
      {
        label: "修改节点处理人",
        prop: "approveNode",
      },
      {
        label: "审批意见",
        prop: "comment",
        required: true,
      },
      {
        label: "抄送意见",
        prop: "ccComment",
      },
      {
        label: "修改节点处理人",
        prop: "modifyTaskAssignee",
      },
    ]);

    /**
     * 通过 btn 或者 btnKey 获取操作别名
     * @param btn 操作按钮或者操作按钮的key
     * @returns
     */
    function getBtnText(btn) {
      if (btn.alias) {
        return btn.alias;
      }
      if (btn.type === "complete" && props.formInfo?.startFlag) {
        return "提交";
      }
      const findBtnConfig = OPERATION_SET.find((item) => item.key === btn.type);
      let suffix = "";
      if (OPERATION_LABEL_SUFFIX[btn[btn.type]]) {
        suffix = OPERATION_LABEL_SUFFIX[btn[btn.type]];
      }
      return suffix ? findBtnConfig?.text + "-" + suffix : findBtnConfig?.text;
    }

    const open = () => {
      // 先判断是否可以跳过意见，直接提交
      if (props.operationType) {
        operationType.value = props.operationType;
      }
      if (unionOpt.value?.msgOp === MSG_OP.SKIP) {
        const operationText = getBtnText({ type: realOperationType.value });
        formModel.value.comment = unionOpt.value?.defMsg;
        $confirm(`确认【${operationText}】`, "提示", { type: "warning" }).then(() => {
          handleSubmit({ skip: true });
        });
        return;
      }
      dialogVisible.value = true;
      nextTick(() => {
        handleChangeOperationType(operationType.value);
      });
    };

    const formRef = ref(null);

    async function updateFormItemsWhenReject(showFieldKey, scopeKey, data) {
      if (
        unionOpt.value.reject === "submit2InputActivity" ||
        unionOpt.value.rejectTo === "rejectToScope"
      ) {
        let scope = []; // 空集时不做筛选
        if (unionOpt.value) {
          scope = unionOpt.value[scopeKey];
        }
        const filterData = scope.length
          ? data.filter((item) => scope.includes(item.activityId))
          : data;
        formItems.value.find((item) => item.prop === showFieldKey).moldProps.options =
          filterData.map((item) => ({
            label: item.activityName,
            value: item.activityId,
          }));
        // 如果只有一个节点，直接选中
        if (filterData.length === 1) {
          formModel.value[showFieldKey] = filterData[0].activityId;
        }
        formRef.value?.showFields([showFieldKey]);
      }
    }
    async function handleChangeOperationType(val) {
      // 获取真实的operationType : 后为版本
      const realVal = val.split(":")[0];
      formRef.value?.hideFields();
      formRef.value?.showFields(OPERATION_ITEM_MAP[realVal]);
      if (realVal === "complete" && hasDecision.value) {
        formRef.value?.showFields(["decisions"]);
      }
      formRef.value?.clearValidate();
      // 退回时，退回自定义节点时，需要显示选择节点
      if (realVal === "rollback" && unionOpt.value.rollback === "rollback2InputActivity") {
        await getRollbackProcessList();
        formRef.value?.showFields(["desActivityId"]);
      } else if (realVal === "reject") {
        if (unionOpt.value.reject === "submit2InputActivity") {
          // 驳回时，驳回自定义节点时，需要显示选择节点
          // data 为key-value 形式，key为order
          const data = rejectNodesScopeMap.value[operationOrder.value]; // 此处不直接用allTaskList，因为当流程设计自定义节点未配时，驳回节点只能使用历史人工节点
          updateFormItemsWhenReject("rejectSubmitActId", "specificActivityIds", data);
        }
        if (unionOpt.value.rejectTo === "rejectToScope") {
          // 当驳回限定节点范围时, 且该范围大于1时，需要显示驳回节点
          updateFormItemsWhenReject("rejectToActId", "rejectToActivityIds", allTaskList.value);
        }
      }
      handleSetCommentItem(realVal);
    }

    function handleSetCommentItem(val: string) {
      val = val;
      const commentKey = val === "cc" ? "ccComment" : "comment";
      let required = extCfg.value[val]?.msgOp === MSG_OP.REQUIRED;
      if (operationOrder.value) {
        required = unionOpt.value?.msgOp === MSG_OP.REQUIRED;
      }
      formModel.value[commentKey] = unionOpt.value?.defMsg;
      formItems.value.find((item) => {
        if (item.prop === commentKey) {
          item.required = required;
          return true;
        }
      });
    }

    // 获取可退回的节点
    async function getRollbackProcessList() {
      const { data } = await $http.get(ApiList.rollbackProcessList, {
        taskId: taskId.value,
      });
      let scope = []; // 空集时不做筛选
      if (unionOpt.value) {
        scope = unionOpt.value.specificActivityIds;
      }
      const filterData = scope.length
        ? data.filter((item) => scope.includes(item.activityId))
        : data;
      formItems.value.find((item) => item.prop === "desActivityId").moldProps.options =
        filterData.map((item) => ({
          label: item.activityName,
          value: item.activityId,
        }));
      // 如果只有一个节点，直接选中
      if (filterData.length === 1) {
        formModel.value.desActivityId = filterData[0].activityId;
      }
    }

    // 获取可驳回的节点
    async function getRejectProcessList() {
      const { data } = await $http.get(ApiList.rejectProcessList, {
        taskId: taskId.value,
      });
      rejectNodesScopeMap.value = data;
    }

    // 获取所有任务节点
    async function getAllUserTask() {
      const { data } = await $http?.get(ApiList.getAllUserTask, {
        procDefId: props.formInfo.processDefinitionInfo.processDefinitionId,
      });
      allTaskList.value = data;
    }

    async function getFormDatas(isNeedValidate = true) {
      if (isFunction(props.getFormData)) {
        const { formDatas } = await props.getFormData(isNeedValidate)!;
        return formDatas;
      }
      return {};
    }

    /**
     * 因为 UserSelector 组件返回的数据是 [{name: zhangsan, id: zhangsan}]
     * @param value
     * @returns
     */
    function formatUserSelectorValue(value, isArray = true) {
      if (Array.isArray(value)) {
        const res = value.map((item) => (isString(item) ? item : item.id));
        return isArray ? res : res.join(",");
      }
      return isString(value) ? value : value.id;
    }

    const dialogLoading = ref(false);
    // 点击确认按钮
    async function handleSubmit(...args) {
      dialogLoading.value = true;
      handleConfirm(...args)
        .then(async () => {
          $message.success("操作成功");
          await props.afterSubmit?.();
          // 提交后触发事件
          refreshListPage(
            PROCESS_CARD_LIST.PROCESS_TODO,
            !["cc", "modifyTaskAssignee"].includes(realOperationType.value),
          );
        })
        .catch((err) => {
          // 用户取消二次确认弹窗时静默处理（$confirm cancel 不是 Error 实例）
          if (err instanceof Error) {
            $message.error(err.message ?? "操作失败");
          }
        })
        .finally(() => {
          dialogLoading.value = false;
        });
    }

    /**
     * 处理操作请求结果：
     * - detail.type === "reject"：展示 detail.content 消息后终止
     * - detail.type === "confirm"：弹二次确认弹窗，用户确认后携带 requestCount:2 重试
     * - success：正常通过
     * retryFn 接收 extra 参数（如 { requestCount: 2 }）并合并到请求体中
     */
    async function handleOperationResult(
      result: OperationResult,
      retryFn: (extra?: Record<string, any>) => Promise<OperationResult>,
    ): Promise<void> {
      if (result.success) return;
      const detail = result.detail;
      if (detail && typeof detail === "object") {
        if (detail.type === "reject") {
          // 展示终止原因后中断
          throw new Error(detail.content || "操作被终止");
        }
        if (detail.type === "confirm") {
          // 二次确认弹窗
          await $confirm(detail.content, detail.title, { type: "warning" });
          // 用户确认后，携带 requestCount:2 重试
          const retryResult = await retryFn({ requestCount: 2 });
          await handleOperationResult(retryResult, retryFn);
          return;
        }
      }
      // 其他异常（普通 msg 错误）—— 抛出以中断后续逻辑
      throw new Error(result.msg ?? "操作失败");
    }

    async function handleConfirm(config: { skip?: boolean } = {}): Promise<void> {
      const type = realOperationType.value;
      // 提交前触发事件
      emit("submit");
      const { skip } = config;
      // 审批表单校验
      !skip && (await formRef.value?.validate());
      await props.beforeSubmit?.();
      const {
        processDefinitionInfo,
        activityId,
        businessKey,
        processInstanceId,
        id,
        rollbackStrategy,
        rejectStrategy,
      } = props.formInfo;
      const bizType = processDefinitionInfo?.processDefinitionKey;
      let params: any = {
        taskId: id,
        specificBizDataMap: {
          bizKey: businessKey,
          bizType,
          activityId,
          comment: formModel.value.comment,
        },
        variable: null,
      };
      params.operationOrder = operationOrder.value;
      switch (type) {
        // 批准
        case "complete":
        case "jump":
          params.variable = await getFormDatas(true);
          params.decisions = formModel.value.decisions;
          if (type === "jump") {
            await handleOperationResult(await handleJump(params), (extra) => handleJump({ ...params, specificBizDataMap: { ...params.specificBizDataMap, ...extra } }));
          } else {
            await handleOperationResult(await handleApprove(params), (extra) => handleApprove({ ...params, specificBizDataMap: { ...params.specificBizDataMap, ...extra } }));
          }
          break;
        // 否决
        case "veto":
          params = {
            processInstanceId,
            comment: formModel.value.comment,
            taskId: id,
            operationOrder: operationOrder.value,
          };
          await handleOperationResult(await handleVeto(params), (extra) => handleVeto({ ...params, specificBizDataMap: { ...params.specificBizDataMap, ...extra } }));
          break;
        // 移交
        case "handover":
          params = {
            taskId: id,
            specificBizDataMap: {
              bizKey: businessKey,
              bizType,
              activityId,
              comment: formModel.value.comment,
              assignUserId: formatUserSelectorValue(formModel.value.delegateUserId, false),
            },
            operationOrder: operationOrder.value,
          };
          await handleOperationResult(await handleHandover(params), (extra) => handleHandover({ ...params, specificBizDataMap: { ...params.specificBizDataMap, ...extra } }));
          break;
        // 协助
        case "assist":
          params = {
            taskId: id,
            operationOrder: operationOrder.value,
            assistant: formatUserSelectorValue(formModel.value.assistant, false),
            ...pick(formModel.value, ["comment"]),
          };
          await handleOperationResult(await handleAssist(params), (extra) => handleAssist({ ...params, specificBizDataMap: { ...params.specificBizDataMap, ...extra } }));
          break;
        // 退回
        case "rollback":
          params.variable = await getFormDatas(false);
          if (getRollbackStrategy.value === "rollback2InputActivity") {
            params.specificBizDataMap.desActivityId = formModel.value.desActivityId;
          }
          await handleOperationResult(await handleRollback(params), (extra) => handleRollback({ ...params, specificBizDataMap: { ...params.specificBizDataMap, ...extra } }));
          break;
        // 驳回
        case "reject":
          params.variable = await getFormDatas(false);
          if (unionOpt.value.reject === "submit2InputActivity") {
            params.specificBizDataMap.rejectSubmitActId = formModel.value.rejectSubmitActId;
          }
          if (unionOpt.value.rejectTo === "rejectToScope") {
            params.specificBizDataMap.rejectToActId = formModel.value.rejectToActId;
          }
          await handleOperationResult(await handleReject(params), (extra) => handleReject({ ...params, specificBizDataMap: { ...params.specificBizDataMap, ...extra } }));
          break;
        // 抄送
        case "cc":
          params = {
            taskId: id,
            operationOrder: operationOrder.value,
            ccUserIds: formatUserSelectorValue(formModel.value.ccUserIds),
            ...pick(formModel.value, ["ccComment"]),
          };
          await handleOperationResult(await handleCc(params), (extra) => handleCc({ ...params, specificBizDataMap: { ...params.specificBizDataMap, ...extra } }));
          break;
        // 向前加签
        case "beforeAddSign":
          const signUsers = formatUserSelectorValue(formModel.value.signUsers)?.map((user) => ({
            assignee: user,
            candidateGroups: [],
            candidateUsers: [],
          }));
          params = {
            taskId: id,
            msg: formModel.value.comment,
            signUsers,
            operationOrder: operationOrder.value,
          };
          await handleOperationResult(await handleBeforeAddSign(params), (extra) => handleBeforeAddSign({ ...params, specificBizDataMap: { ...params.specificBizDataMap, ...extra } }));
          break;
        // 向后加签
        case "afterAddSign":
          const afterSignUsers = formatUserSelectorValue(formModel.value.signUsers)?.map(
            (user) => ({
              assignee: user,
              candidateGroups: [],
            }),
          );
          params = {
            taskId: id,
            msg: formModel.value.comment,
            signUsers: afterSignUsers,
            operationOrder: operationOrder.value,
          };
          await handleOperationResult(await handleAfterAddSign(params), (extra) => handleAfterAddSign({ ...params, specificBizDataMap: { ...params.specificBizDataMap, ...extra } }));
          break;
        // 自定义节点（自由流）
        case "freeFlow":
          params = {
            taskId: id,
            assignee: formModel.value.assignee[0].id,
            newActivityName: formModel.value.newActivityName,
            operationOrder: operationOrder.value,
          };
          await handleOperationResult(await handleCanFreeFlow(params), (extra) => handleCanFreeFlow({ ...params, specificBizDataMap: { ...params.specificBizDataMap, ...extra } }));
          break;
        case "modifyTaskAssignee":
          params = formModel.value.modifyTaskAssignee.map((item) => ({
            newAssignee: item.assignee,
            targetTaskActivityId: item.activityId,
            processInstanceId: props.formInfo.processInstanceId,
            currentTaskId: taskId.value,
            operationOrder: operationOrder.value,
            taskId: id,
          }));
          await handleOperationResult(await handleChangeTaskAssignee(params), (extra) => handleChangeTaskAssignee(params.map((item) => ({ ...item, specificBizDataMap: { ...item.specificBizDataMap, ...extra } }))));
          // 更改节点处理人成功后，需要重新拉取全部任务
          await getAllUserTask();
          break;
        default:
          $message.error("操作类型错误");
          return;
      }
    }

    onMounted(async () => {
      // 如果是退回到自定义节点，需要获取可退回的节点
      const promiseList: Promise<void>[] = [];
      // 获取可退回的节点
      const isNeedRollbackNodes = unionOps.value.some(
        (item) => item.rollback === "rollback2InputActivity",
      );
      const isNeedRejectNodes = unionOps.value.some(
        (item) => item.reject === "submit2InputActivity",
      );
      if (isNeedRollbackNodes) {
        promiseList.push(getRollbackProcessList());
      }
      // 如果是驳回到自定义节点，需要获取可驳回的节点
      if (isNeedRejectNodes) {
        promiseList.push(getRejectProcessList());
      }
      // 如果包含修改节点处理人
      if (
        modifyNodeHandlerOpt.value.length ||
        unionOps.value.some((item) => item.rejectTo === "rejectToScope")
      ) {
        promiseList.push(getAllUserTask());
      }
      await Promise.all(promiseList);
    });

    expose({
      open,
    });

    return () => (
      <kui-dialog
        class={styles[props.isMobile ? "approve-dialog-mobile" : "approve-dialog"]}
        title="流程审批"
        width={props.isMobile ? "85%" : "50%"}
        v-model={dialogVisible.value}
        ok-callback={handleSubmit}
        loading={dialogLoading.value}
      >
        {showOperationType.value ? (
          <div class={styles.operate}>
            <label class="el-form-item__label">
              <span class="kui-form-item__label_inner">操作</span>
            </label>
            <kui-radio-group
              v-model={operationType.value}
              options={operationOpts.value}
              border
              onChange={handleChangeOperationType}
            ></kui-radio-group>
          </div>
        ) : null}
        <kui-form ref={formRef} label-width="100%" items={formItems.value} model={formModel.value}>
          {{
            decisions: () => (
              <Decision
                ref={decisionRef}
                v-model={formModel.value.decisions}
                form-info={props.formInfo}
                allTaskList={allTaskList.value}
              />
            ),
            comment: () => (
              <ApproveOpinion v-model={formModel.value.comment} type={realOperationType.value} />
            ),
            ccComment: () => (
              <ApproveOpinion v-model={formModel.value.ccComment} type={realOperationType.value} />
            ),
            // 协助-完成人（单选）
            assistant: () =>
              userScopeMap.value[operationOrder.value || "assist"]?.length ? (
                <UserScopeSelector
                  v-model={formModel.value.assistant}
                  data={userScopeMap.value[operationOrder.value || "assist"]}
                  maxHeight="240px"
                />
              ) : (
                <UserSelector
                  v-model={formModel.value.assistant}
                  filterTabPane={(pane) => pane.name === "u"}
                  max={1}
                />
              ),
            // 移交-完成人（单选）
            delegateUserId: () =>
              userScopeMap.value[operationOrder.value || "handover"]?.length ? (
                <UserScopeSelector
                  v-model={formModel.value.delegateUserId}
                  data={userScopeMap.value[operationOrder.value || "handover"]}
                />
              ) : (
                <UserSelector
                  v-model={formModel.value.delegateUserId}
                  filterTabPane={(pane) => pane.name === "u"}
                  max={1}
                />
              ),
            ccUserIds: () =>
              userScopeMap.value[operationOrder.value || "cc"]?.length ? (
                <UserScopeSelector
                  v-model={formModel.value.ccUserIds}
                  data={userScopeMap.value[operationOrder.value || "cc"]}
                  multiple
                />
              ) : (
                <UserSelector
                  v-model={formModel.value.ccUserIds}
                  filterTabPane={(pane) => pane.name === "u"}
                  multiple
                />
              ),
            // 向前加签-完成人（多选）
            signUsers: () =>
              userScopeMap.value[operationOrder.value || "beforeAddSign"]?.length ? (
                <UserScopeSelector
                  v-model={formModel.value.signUsers}
                  data={userScopeMap.value[operationOrder.value || "beforeAddSign"]}
                  multiple
                />
              ) : (
                <UserSelector
                  v-model={formModel.value.signUsers}
                  filterTabPane={(pane) => pane.name === "u"}
                  multiple
                />
              ),
            assignee: () => (
              <UserSelector
                v-model={formModel.value.assignee}
                filterTabPane={(pane) => pane.name === "u"}
                max={1}
              />
            ),
            modifyTaskAssignee: allTaskList.value.length
              ? () => (
                  <ModifyTaskAssignee
                    v-model={formModel.value.modifyTaskAssignee}
                    allTaskList={allTaskList.value}
                    formInfo={props.formInfo}
                  />
                )
              : null,
          }}
        </kui-form>
      </kui-dialog>
    );
  },
});
