/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-05-27 14:14:09
 * @LastEditors: luoguo
 * @LastEditTime: 2025-06-23 15:55:01
 * @Description:
 * @FilePath: /web/src/projects/admin-workflow-new/views/run-management/process-detail/ProcessDetailFromHaveDone.tsx
 */
import { defineComponent } from "vue";
import ProcessDetailCom from "../process-detail-com";
import { useQueryData } from "/@/projects/admin-workflow-new/views/run-management/hooks/useQueryData";
import ApiList from "/@/projects/admin-workflow-new/url.config";
import { PROCESS_CARD_LIST } from "/@/projects/admin-workflow-new/views/run-management/const";
import { refreshListPage } from "/@/projects/admin-workflow-new/views/run-management/hooks/useProcessDetail";

export default defineComponent({
  name: "ProcessDetailFromHaveDone",
  components: { ProcessDetailCom },
  setup() {
    const { $http, $message, $confirm } = getCurrentInstance()?.proxy!;
    const processDetailComRef = ref();
    const { title, processInstanceId, activityId } = useQueryData();
    const formInfo = ref(null);

    const revokeAlias = computed(() => formInfo.value?.alias?.revokeAlias || "撤回");

    const btns = computed(() => {
      if (!formInfo.value?.canRevocation) {
        return [];
      }
      return [
        {
          key: "canRevocation",
          text: revokeAlias.value,
          icon: "kui-icon-return",
          click: handleRecall,
          aliasKey: "",
        },
      ];
    });

    function handleRecall() {
      $confirm(`确认${revokeAlias.value}吗`, "提示", {
        type: "warning",
      })
        .then(async (_) => {
          const { businessKey, processDefinitionInfo } = formInfo.value;
          const params = {
            specificBizDataMap: {
              bizKey: businessKey,
              bizType: processDefinitionInfo.processDefinitionKey,
            },
          };
          await $http.post(ApiList.recallTask, params);
          $message.success(`${revokeAlias.value}成功`);
          // emitter.emit("workflow:draft");
          refreshListPage(PROCESS_CARD_LIST.PROCESS_HAVE_DONE);
        })
        .catch((_) => {});
    }

    async function onFormMounted() {
      const data = await processDetailComRef.value?.getFormData();
      if (data) {
        formInfo.value = data?.formInfo;
      }
    }

    return () => {
      return (
        <process-detail-com
          ref={processDetailComRef}
          title={title.value}
          process-instance-id={processInstanceId.value}
          formQueryParams={{
            url: ApiList.processInstanceDetail,
            processStatus: PROCESS_CARD_LIST.PROCESS_HAVE_DONE,
            processInstanceId: processInstanceId.value,
            activityId: activityId.value,
          }}
          onFormMounted={onFormMounted}
          btns={btns.value}
          show-process-status={true}
          use-print
          showProcessLog={true}
        />
      );
    };
  },
});
