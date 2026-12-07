import { defineAsyncComponent } from "vue";
import { PROCESS_CARD_LIST } from "../admin-workflow-new/views/run-management/const";

export const cardComponents = {
  [PROCESS_CARD_LIST.FLOW_CHART]: defineAsyncComponent(
    () => import("/@/projects/admin-workflow-new/workflow-base/components/FlowChart"),
  ),
  [PROCESS_CARD_LIST.FLOW_FORM]: defineAsyncComponent(
    () => import("/@/projects/admin-workflow-new/workflow-base/components/FlowForm.vue"),
  ),
  [PROCESS_CARD_LIST.FLOW_LOG]: defineAsyncComponent(
    () =>
      import(
        "/@/projects/admin-workflow-new/views/run-management/process-detail/components/process-log"
      ),
  ),
  [PROCESS_CARD_LIST.PROCESS_START]: defineAsyncComponent(
    () =>
      import(
        "/@/projects/admin-workflow-new/views/run-management/process-detail/ProcessDetailFromStart"
      ),
  ),
  [PROCESS_CARD_LIST.PROCESS_TODO]: defineAsyncComponent(
    () =>
      import(
        "/@/projects/admin-workflow-new/views/run-management/process-detail/ProcessDetailFromTodo"
      ),
  ),
  [PROCESS_CARD_LIST.PROCESS_DRAFT]: defineAsyncComponent(
    () =>
      import(
        "/@/projects/admin-workflow-new/views/run-management/process-detail/ProcessDetailFromDraft"
      ),
  ),
  [PROCESS_CARD_LIST.PROCESS_APPLY]: defineAsyncComponent(
    () =>
      import(
        "/@/projects/admin-workflow-new/views/run-management/process-detail/ProcessDetailFromApply"
      ),
  ),
  [PROCESS_CARD_LIST.PROCESS_HAVE_DONE]: defineAsyncComponent(
    () =>
      import(
        "/@/projects/admin-workflow-new/views/run-management/process-detail/ProcessDetailFromHaveDone"
      ),
  ),
  [PROCESS_CARD_LIST.PROCESS_CC]: defineAsyncComponent(
    () =>
      import(
        "/@/projects/admin-workflow-new/views/run-management/process-detail/ProcessDetailFromCc"
      ),
  ),
  [PROCESS_CARD_LIST.UPDATE_PROCESS_DATA]: defineAsyncComponent(
    () =>
      import(
        "/@/projects/admin-workflow-new/views/process-management/intervention/update-process-data"
      ),
  ),
  [PROCESS_CARD_LIST.PRINT_AND_EXPORT_PDF]: defineAsyncComponent(
    () =>
      import(
        "/@/projects/admin-workflow-new/views/run-management/process-detail/print-and-export-pdf/PrintAndExportPdf"
      ),
  ),
  [PROCESS_CARD_LIST.PROCESS_TODO_LIST]: defineAsyncComponent(
    () => import("/@/projects/admin-workflow-new/views/run-management/Backlog.vue"),
  ),
  [PROCESS_CARD_LIST.PROCESS_LAUNCH]: defineAsyncComponent(
    () => import("/@/projects/admin-workflow-new/views/run-management/Launch.vue"),
  ),
  [PROCESS_CARD_LIST.PROCESS_PROXY]: defineAsyncComponent(
    () =>
      import(
        "/@/projects/admin-workflow-new/views/process-management/process-proxy/ProcessProxy.vue"
      ),
  ),
  //我的发起
  [PROCESS_CARD_LIST.PROCESS_LAUNCHED]: defineAsyncComponent(
    () => import("/@/projects/admin-workflow-new/views/run-management/MyApplyList.vue"),
  ),
  //我的抄送
  [PROCESS_CARD_LIST.PROCESS_CC_LIST]: defineAsyncComponent(
    () => import("/@/projects/admin-workflow-new/views/run-management/MyDuplicate.vue"),
  ),
  //我的已办
  [PROCESS_CARD_LIST.PROCESS_HAVE_DONE_LIST]: defineAsyncComponent(
    () => import("/@/projects/admin-workflow-new/views/run-management/HaveDone.vue"),
  ),
};
