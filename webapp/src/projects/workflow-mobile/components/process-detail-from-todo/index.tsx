import { defineComponent, getCurrentInstance } from "vue";
import { useQueryData } from "/@/projects/admin-workflow-new/views/run-management/hooks/useQueryData";
import ApiList from "/@/projects/admin-workflow-new/url.config";
import { PROCESS_CARD_LIST } from "/@/projects/admin-workflow-new/views/run-management/const";
import { refreshListPage } from "/@/projects/admin-workflow-new/views/run-management/hooks/useProcessDetail";
import {
  OPERATION_CONFIG,
  OPERATION_SET,
  OPERATION_KET_SET,
} from "/@/projects/admin-workflow-new/views/run-management/process-detail/config";
import { useFormDataTempStore } from "/@/projects/admin-workflow-new/views/run-management/hooks/useFormDataTempStore";
import type { FormInfo } from "/@/projects/admin-workflow-new/views/run-management/types/Process";
import ApproveDialog from "/@/projects/admin-workflow-new/views/run-management/process-detail/components/approve-dialog/ApproveDialog";
import AttachmentUpload from "/@/projects/admin-workflow-new/views/run-management/process-detail/components/attachment-upload/AttachmentUpload";
import ProcessDetailCom from "../process-detail-com";

import "./index.scss";

/**
 * 更多操作的弹出框
 * 1. 根据配置，设置哪些操作可以显示在外部，更多操作面板中显示当前流程的全部操作
 * 2. 如果当前流程包含更多的操作，则显示更多操作按钮，点击更多操作按钮，弹出弹框，展示全部操作
 * 3. 如果点击外部的操作，打开弹窗，但是不再显示操作这一项
 */
export default defineComponent({
  name: "ProcessDetailFromTodo",
  components: { ProcessDetailCom, ApproveDialog, AttachmentUpload },
  setup() {
    const { $http, $message, $confirm } = getCurrentInstance()?.proxy!;
    const { title, processInstanceId, id } = useQueryData();
    const processDetailComRef = ref(null);
    const formInfo = ref<FormInfo>(null as unknown as FormInfo);
    const formDatas = ref<Record<string, any> | null>(null);

    const { formDatasCache, beforeSubmit } = useFormDataTempStore({
      getFormData: async () => {
        const data = await processDetailComRef.value?.getFormData(false);
        return data?.formDatas;
      },
      updateFormData: (data) => {
        processDetailComRef.value?.updateFormData(data);
      },
      cacheKey: `todo-${id.value}`!,
    });

    // 待办页面可以直接操作的按钮
    const btns = computed(() => {
      if (!formInfo.value) return [];
      const unionOps = formInfo.value.activityConfig?.unionOps || [];
      return unionOps
        .filter((op) => OPERATION_CONFIG.externalOperateKeys.includes(op.type))
        .map((btn: any) => {
          const findBtnConfig = OPERATION_SET.find((item) => item.key === btn.type);
          const btnText = getBtnText(btn);
          return {
            ...findBtnConfig,
            text: btnText,
            click: () => handleOpenApproveDialog(btn.type + ":" + (btn.order || "0")),
          };
        })
        .reverse();
    });
    // 更多操作的按钮
    const moreBtn = computed(() => {
      // 判断是否需要展示更多操作按钮
      let showMore = !!OPERATION_KET_SET.filter(
        (key) => !OPERATION_CONFIG.externalOperateKeys.includes(key),
      ).find((key) => formInfo.value?.[key]);
      if (!showMore) {
        // 修改节点完成人触发按钮 内置于【更多审批】中
        if (
          formInfo.value?.modifyTask?.canModifyTask &&
          formInfo.value?.modifyTask?.taskConfigs?.length
        ) {
          showMore = true;
        }
      }
      // 当 props.formInfo.activityConfig.unionOps（审批操作存放的位置） 存在时
      if (!showMore && formInfo.value?.activityConfig?.unionOps?.length) {
        const restOpts = formInfo.value.activityConfig.unionOps.filter((opt) => {
          return !OPERATION_CONFIG.externalOperateKeys.includes(opt.type);
        });
        showMore = restOpts.length > 0;
      }
      const btn = [{ text: "更多审批", type: "", click: () => handleOpenApproveDialog() }];
      return showMore ? btn : [];
    });

    function getBtnText(btn) {
      if (btn.alias) {
        return btn.alias;
      }
      if (btn.type === "complete" && formInfo.value?.startFlag) {
        return "提交";
      }
      const findBtnConfig = OPERATION_SET.find((item) => item.key === btn.type);
      return findBtnConfig?.text;
    }

    async function handleStart() {
      $confirm("确认提交吗", "提示", {
        type: "warning",
      })
        .then(async () => {
          await processDetailComRef.value?.beforeSubmit(formInfo.value);
          beforeSubmit(true);
          await getFormData();
          const { processDefinitionInfo, activityId, businessKey } = formInfo.value!;
          const params = {
            specificBizDataMap: {
              bizKey: businessKey,
              bizType: processDefinitionInfo?.processDefinitionKey,
              activityId,
              comment: "",
            },
            variable: Object.assign({}, formInfo.value?.formDatas, formDatas.value ?? {}),
          };
          await $http.post(ApiList.completeTask, params);
          $message.success("提交成功");
          await processDetailComRef.value?.afterSubmit(formInfo.value);
          refreshListPage(PROCESS_CARD_LIST.PROCESS_TODO);
        })
        .catch(() => {});
    }

    async function getFormData(isNeedValidate = true) {
      const data = await processDetailComRef.value?.getFormData(isNeedValidate);
      if (data) {
        formInfo.value = data?.formInfo;
        formDatas.value = data?.formDatas;
      }
      return data;
    }

    async function onFormMounted() {
      formInfo.value = processDetailComRef.value?.formInfo;
    }

    const approveDialogRef = ref(null);
    const operationType = ref("");
    function handleOpenApproveDialog(type = "") {
      if (formInfo.value.startFlag && type.startsWith("complete")) {
        handleStart();
        return;
      }
      operationType.value = type;
      nextTick(() => {
        approveDialogRef.value?.open();
      });
    }

    async function handleFormBeforeSubmit() {
      await processDetailComRef.value?.beforeSubmit(formInfo.value);
    }

    async function handleFormAfterSubmit() {
      await processDetailComRef.value?.afterSubmit(formInfo.value);
    }

    return () => (
      <div class="process-detail-from-todo">
        <process-detail-com
          ref={processDetailComRef}
          title={title.value}
          process-instance-id={processInstanceId.value}
          onFormMounted={onFormMounted}
          formQueryParams={{
            url: ApiList.taskFormDetail,
            processStatus: PROCESS_CARD_LIST.PROCESS_TODO,
            taskId: id.value,
          }}
          btns={[...moreBtn.value, ...btns.value]}
          form-read-only={false}
          form-datas-cache={formDatasCache.value}
          use-print
          use-save-form
          id={id.value}
          showProcessLog={true}
        >
          {{
            headerBtnLeft:
              formInfo.value && !formInfo.value.startFlag
                ? () => (
                    <div class="file-upload">
                      <AttachmentUpload form-info={formInfo.value} />
                    </div>
                  )
                : null,
          }}
        </process-detail-com>
        {formInfo.value ? (
          <ApproveDialog
            ref={approveDialogRef}
            operation-type={operationType.value}
            form-info={formInfo.value}
            get-form-data={getFormData}
            onSubmit={() => {
              beforeSubmit(true);
            }}
            before-submit={handleFormBeforeSubmit}
            after-submit={handleFormAfterSubmit}
            isMobile
          />
        ) : null}
      </div>
    );
  },
});
