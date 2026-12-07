/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-05-27 14:14:09
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-07-30 16:37:40
 * @Description:
 * @FilePath: /web/src/projects/admin-workflow-new/views/run-management/process-detail/ProcessDetailFromDraft.tsx
 */
import { defineComponent } from "vue";
import { PROCESS_CARD_LIST } from "../const";
import { useQueryData } from "../hooks/useQueryData";
import ProcessDetailCom from "./components/process-detail-com";
import ApiList from "/@/projects/admin-workflow-new/url.config";
import { refreshListPage } from "../hooks/useProcessDetail";
import { useFormDataTempStore } from "../hooks/useFormDataTempStore";
export default defineComponent({
  name: "ProcessDetailFromDraft",
  components: { ProcessDetailCom },
  setup() {
    const { $http, $message, $confirm } = getCurrentInstance()?.proxy!;
    const processDetailComRef = ref();
    const { title, processDefinitionId, draftId } = useQueryData();

    const { formDatasCache, beforeSubmit } = useFormDataTempStore({
      getFormData: async () => {
        const data = await processDetailComRef.value?.getFormData(false);
        return data?.formDatas;
      },
      updateFormData: (data) => {
        processDetailComRef.value?.updateFormData(data);
      },
      cacheKey: `${draftId.value}`!,
    });

    const btns = reactive([
      {
        text: "暂存",
        type: null,
        click: handleSave,
      },
      {
        text: "提交",
        click: handleSubmit,
      },
    ]);

    async function getParams() {
      const { formDatas } = await processDetailComRef.value?.getFormData();
      const params = {
        specificBizDataMap: {
          procDefId: processDefinitionId.value,
        },
        variable: formDatas,
      };
      return params;
    }

    async function handleSave() {
      beforeSubmit();
      const { formDatas, formInfo } = await processDetailComRef.value?.getFormData();
      const params = {
        processDefinitionId: processDefinitionId.value,
        formDatas: formDatas,
        formId: formInfo.formId,
        formType: formInfo.formType,
        draftId: draftId.value,
      };
      await $http.post(ApiList.saveProcessDraft, params);
      $message.success("暂存成功");
    }

    async function handleSubmit() {
      const params = await getParams();
      $confirm("提交成功后是否移除该条草稿？", "提示", {
        confirmButtonText: "提交并移除",
        distinguishCancelAndClose: true,
        cancelButtonText: "仅提交",
        type: "info",
      })
        .then(async () => {
          const { formInfo } = await processDetailComRef.value?.getFormData();
          await processDetailComRef.value?.beforeSubmit(formInfo);
          beforeSubmit(true);
          await $http.post(ApiList.startProcessByForm, params);
          $message.success("提交成功");
          await $http.post(ApiList.deleteDraft, [draftId.value]);
          await processDetailComRef.value?.afterSubmit(formInfo);
          refreshListPage(PROCESS_CARD_LIST.PROCESS_DRAFT);
        })
        .catch(async (action) => {
          if (action === "cancel") {
            await $http.post(ApiList.startProcessByForm, params);
            $message.success("提交成功");
            refreshListPage(PROCESS_CARD_LIST.PROCESS_DRAFT);
          }
        });
    }

    return () => (
      <process-detail-com
        ref={processDetailComRef}
        title={title.value}
        show-process-table={false}
        btns={btns}
        processDefinitionId={processDefinitionId.value}
        formQueryParams={{
          url: ApiList.processFormDetail,
          draftQuery: {
            url: ApiList.draftDetail,
            draftId: decodeURI(draftId.value),
          },
          processStatus: PROCESS_CARD_LIST.PROCESS_DRAFT,
          processDefinitionId: processDefinitionId.value,
        }}
        form-read-only={false}
        show-process-log={false}
        form-datas-cache={formDatasCache.value}
      ></process-detail-com>
    );
  },
});
