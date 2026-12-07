import { defineComponent, getCurrentInstance } from "vue";
import { useQueryData } from "/@/projects/admin-workflow-new/views/run-management/hooks/useQueryData";
import ProcessDetailCom from "/@/projects/admin-workflow-new/views/run-management/process-detail/components/process-detail-com/index";
import ApiList from "/@/projects/admin-workflow-new/url.config";
import { PROCESS_CARD_LIST } from "/@/projects/admin-workflow-new/views/run-management/const";
import InterventionCard from "../components/intervention-card";
import { pick } from "lodash-es";
import { refreshListPage } from "/@/projects/admin-workflow-new/views/run-management/hooks/useProcessDetail";
import s from "./index.module.scss";
export default defineComponent({
  name: "UpdateProcessData",
  components: {
    ProcessDetailCom,
    InterventionCard,
  },
  setup() {
    const { $http, $message } = getCurrentInstance()?.proxy!;
    const processDetailComRef = ref(null);
    const dialogVisible = ref(false);
    const interventionCardRef = ref(null);
    const { title, processInstanceId, id } = useQueryData();

    const btns = [
      {
        text: "提交",
        click: () => {
          dialogVisible.value = true;
        },
      },
    ];

    async function handleSubmit() {
      const { formDatas } = await processDetailComRef.value?.getFormData();
      const formModel = interventionCardRef.value?.getFormModel();
      const params = {
        processInstanceId: processInstanceId.value,
        operationType: "saveVariable",
        ...pick(formModel, ["notificationTypes", "notificationCode"]),
        variable: formDatas,
      };
      await $http.post(ApiList.intervene, params);
      $message.success("操作成功");
      refreshListPage(PROCESS_CARD_LIST.UPDATE_PROCESS_DATA);
    }

    return () => (
      <>
        <process-detail-com
          ref={processDetailComRef}
          title={title.value}
          show-process-table={false}
          show-process-log={false}
          btns={btns}
          form-read-only={false}
          process-instance-id={processInstanceId.value}
          formQueryParams={{
            url: ApiList.processInstanceDetail,
            processStatus: PROCESS_CARD_LIST.UPDATE_PROCESS_DATA,
            processInstanceId: processInstanceId.value,
          }}
          ignoreFormPermissions={true}
        ></process-detail-com>
        <kui-dialog
          v-model={dialogVisible.value}
          title="流程数据修改"
          ok-callback={handleSubmit}
          class={s["update-process-data-dialog"]}
        >
          <interventionCard
            ref={interventionCardRef}
            operation="modifyProcessData"
            showCurrentNode={false}
          />
        </kui-dialog>
      </>
    );
  },
});
