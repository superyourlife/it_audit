/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-06-04 14:40:42
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-07-29 10:36:14
 * @Description:
 * @FilePath: /web/src/projects/admin-workflow-new/views/run-management/hooks/useQueryData.ts
 */
import { PROCESS_CARD_LIST } from "../const";
export const useQueryData = () => {
  const search = new URLSearchParams(window.location.href.split("?")[1]);
  const page = ref<PROCESS_CARD_LIST>(search.get("page") as PROCESS_CARD_LIST);
  const processDefinitionId = ref(search.get("processDefinitionId"));
  const title = ref(search.get("title"));
  const draftId = ref(search.get("draftId"));
  const processInstanceId = ref(search.get("processInstanceId"));
  const id = ref(search.get("id"));
  const activityId = ref(search.get("activityId"));
  const solutionKey = ref(search.get("solutionKey"));
  const formId = ref(search.get("formId"));

  // 支持多租户
  const tenantId = ref(search.get("tenantId"));

  return {
    page,
    processDefinitionId,
    title,
    draftId,
    processInstanceId,
    id,
    activityId,
    solutionKey,
    formId,
    tenantId,
  };
};
