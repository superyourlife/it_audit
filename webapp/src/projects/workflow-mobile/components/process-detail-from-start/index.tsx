/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-06-04 14:40:42
 * @LastEditors: luoguo
 * @LastEditTime: 2025-07-02 15:32:11
 * @Description:
 * @FilePath: /web/src/projects/admin-workflow-new/views/run-management/process-detail/ProcessDetailFromStart.tsx
 */
import { defineComponent } from "vue";
import ProcessDetailCom from "../process-detail-com";
import { useQueryData } from "/@/projects/admin-workflow-new/views/run-management/hooks/useQueryData";
import ApiList from "/@/projects/admin-workflow-new/url.config";
import { PROCESS_CARD_LIST } from "/@/projects/admin-workflow-new/views/run-management/const";
import { refreshListPage } from "/@/projects/admin-workflow-new/views/run-management/hooks/useProcessDetail";
import Decision from "/@/projects/admin-workflow-new/views/run-management/process-detail/components/decision/Decision";
import ModifyTaskAssignee from "/@/projects/admin-workflow-new/views/run-management/process-detail/components/modify-task-assignee/ModifyTaskAssignee";
import { useOperation } from "/@/projects/admin-workflow-new/views/run-management/process-detail/hooks/useOperation";
import { useFormDataTempStore } from "/@/projects/admin-workflow-new/views/run-management/hooks/useFormDataTempStore";
export default defineComponent({
  name: "ProcessDetailFromStart",
  components: { ProcessDetailCom, Decision, ModifyTaskAssignee },
  setup() {
    const { $http, $message } = getCurrentInstance()?.proxy!;
    const { title, solutionKey } = useQueryData();
    const { formDatasCache, beforeSubmit } = useFormDataTempStore({
      getFormData: async () => {
        const data = await processDetailComRef.value?.getFormData(false);
        return data?.formDatas;
      },
      updateFormData: (data) => {
        processDetailComRef.value?.updateFormData(data);
      },
      cacheKey: `start-${solutionKey.value}`!,
    });

    const processDetailComRef = ref(null);
    const formRef = ref(null);
    const decisionRef = ref(null);
    const loading = ref(false);

    const formInfo = ref();
    const formDatas = ref();

    const { handleChangeTaskAssignee } = useOperation();

    const dialogVisible = ref(false);

    function validateDecisions(rule, value, callback) {
      const valid = decisionRef.value?.validate();
      if (!valid) {
        callback(new Error("请选择流程走向"));
        return;
      }
      callback();
    }

    const haveDecideActivity = computed(
      () => formInfo.value?.activityConfig?.decideActivities.length > 0,
    );

    const canModifyTaskAssignee = computed(() => formInfo.value.modifyTask.canModifyTask);

    const formModel = ref({
      decisions: [],
      modifyTaskAssignee: [],
    });

    const formItems = computed(() => {
      const items: any[] = [];
      if (haveDecideActivity.value) {
        items.push({
          label: "选择流程走向",
          prop: "decisions",
          rules: [{ validator: validateDecisions, trigger: "blur" }],
          required: true,
        });
      }
      if (canModifyTaskAssignee.value) {
        items.push({
          label: "修改节点处理人",
          prop: "modifyTaskAssignee",
          width: "100%",
        });
      }
      return items;
    });

    const btns = [
      {
        text: "暂存",
        type: null,
        click: handleSave,
      },
      {
        text: "提交",
        click: handleSubmit,
      },
    ];

    /**
     * 暂存
     */
    async function handleSave() {
      await getFormData(false);
      const { formId, formType, processDefinitionId } = formInfo.value;
      const params = {
        processDefinitionId,
        formDatas: formDatas.value,
        formId,
        formType,
      };
      beforeSubmit();
      loading.value = true;

      await $http.post(ApiList.saveProcessDraft, params);
      loading.value = false;
      $message.success("暂存成功");
    }

    const allTaskList = ref([]);
    // 获取所有任务节点
    async function getAllUserTask() {
      const { data } = await $http?.get(ApiList.getAllUserTask, {
        procDefId: formInfo.value?.processDefinitionId,
      });
      allTaskList.value = data;
    }

    /**
     * 提交流程
     * 提交流程需要判断：如果包含人工分支的选择或者修改节点完成人，需要弹窗
     */
    async function handleSubmit() {
      await getFormData();
      // 如果需要选择下一个节点或者修改节点处理人，打开弹窗
      if (formItems.value.length) {
        await getAllUserTask();
        dialogVisible.value = true;
        return;
      }
      handleStart();
    }

    /**
     * 发起流程的接口参数包含流程走向的字段
     * 如果可以修改节点处理人，需要调用修改节点处理人的接口changeAssignee，需要在发起之后获取到流程实例ID后调用
     */
    async function handleStart() {
      await processDetailComRef.value?.beforeSubmit(formInfo.value);
      const params = {
        specificBizDataMap: {
          bizType: solutionKey.value,
        },
        variable: formDatas.value,
      };
      if (haveDecideActivity.value) {
        params.decisions = formModel.value.decisions;
      }
      try {
        loading.value = true;
        beforeSubmit(true);
        const { data } = await $http.post(ApiList.startProcessByForm, params);
        if (canModifyTaskAssignee.value) {
          await handleChangeAssignee(data);
        }
        loading.value = false;
        $message.success("提交成功");
        await processDetailComRef.value?.afterSubmit(formInfo.value);
        refreshListPage(PROCESS_CARD_LIST.PROCESS_START);
      } catch (e) {
        loading.value = false;
      }
    }

    /**
     * 【修改节点处理人】，【修改流程走向】弹窗的确认提交
     */
    async function handleConfirmSubmit() {
      await formRef.value?.validate();
      handleStart();
    }

    async function handleChangeAssignee(data) {
      const params = formModel.value.modifyTaskAssignee.map((item) => ({
        newAssignee: item.assignee,
        targetTaskActivityId: item.activityId,
        processInstanceId: data.processInstanceId,
        procDefId: formInfo.value.processDefinitionId,
        currentActivityId: formInfo.value.activityId,
      }));
      await handleChangeTaskAssignee(params);
    }

    function handleCancelSubmit() {
      dialogVisible.value = false;
    }

    async function getFormData(isNeedValidate = true) {
      const data = await processDetailComRef.value?.getFormData(isNeedValidate);
      if (data) {
        formInfo.value = data?.formInfo;
        formDatas.value = data?.formDatas;
      }
    }

    return () => (
      <div v-loading={loading.value}>
        <process-detail-com
          ref={processDetailComRef}
          title={title.value}
          show-process-table={false}
          show-process-log={false}
          form-datas-cache={formDatasCache.value}
          btns={btns}
          form-read-only={false}
          formQueryParams={{
            url: ApiList.processFormDetail,
            processStatus: PROCESS_CARD_LIST.PROCESS_START,
            processDefinitionKey: solutionKey.value,
          }}
          processDefinitionKey={solutionKey.value}
        ></process-detail-com>
        <kui-dialog
          v-model={dialogVisible.value}
          v-loading={!allTaskList.value.length}
          title="提交"
          ok-callback={handleConfirmSubmit}
          cancel-callback={handleCancelSubmit}
        >
          <kui-form
            ref={formRef}
            items={formItems.value}
            model={formModel.value}
            inline={false}
            label-width={120}
          >
            {{
              decisions: () => (
                <Decision
                  ref={decisionRef}
                  v-model={formModel.value.decisions}
                  allTaskList={allTaskList.value}
                  form-info={formInfo.value}
                />
              ),
              modifyTaskAssignee: () => (
                <ModifyTaskAssignee
                  v-model={formModel.value.modifyTaskAssignee}
                  allTaskList={allTaskList.value}
                  formInfo={formInfo.value}
                />
              ),
            }}
          </kui-form>
        </kui-dialog>
      </div>
    );
  },
});
