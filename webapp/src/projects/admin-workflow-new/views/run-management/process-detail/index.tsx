/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-05-27 18:16:32
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-07-29 10:35:25
 * @Description:
 * @FilePath: /web/src/projects/admin-workflow-new/views/run-management/process-detail/index.tsx
 */
import { defineComponent, defineAsyncComponent } from "vue";
import { useQueryData } from "../hooks/useQueryData";
import { PROCESS_CARD_LIST } from "../const";
export default defineComponent({
  name: "ProcessDetail",
  components: {
    [PROCESS_CARD_LIST.PROCESS_START]: defineAsyncComponent(
      () => import("./ProcessDetailFromStart"),
    ),
    [PROCESS_CARD_LIST.PROCESS_TODO]: defineAsyncComponent(() => import("./ProcessDetailFromTodo")),
    [PROCESS_CARD_LIST.PROCESS_DRAFT]: defineAsyncComponent(
      () => import("./ProcessDetailFromDraft"),
    ),
    [PROCESS_CARD_LIST.PROCESS_APPLY]: defineAsyncComponent(
      () => import("./ProcessDetailFromApply"),
    ),
    [PROCESS_CARD_LIST.PROCESS_HAVE_DONE]: defineAsyncComponent(
      () => import("./ProcessDetailFromHaveDone"),
    ),
    [PROCESS_CARD_LIST.PROCESS_CC]: defineAsyncComponent(() => import("./ProcessDetailFromCc")),
    ProcessDetailFromStart: defineAsyncComponent(() => import("./ProcessDetailFromStart")),
    ProcessDetailFromDraft: defineAsyncComponent(() => import("./ProcessDetailFromDraft")),
    ProcessDetailFromApply: defineAsyncComponent(() => import("./ProcessDetailFromApply")),
    ProcessDetailFromHaveDone: defineAsyncComponent(() => import("./ProcessDetailFromHaveDone")),
    ProcessDetailFromTodo: defineAsyncComponent(() => import("./ProcessDetailFromTodo/index")),
    ProcessDetailFromCc: defineAsyncComponent(() => import("./ProcessDetailFromCc")),
  },
  setup() {
    const { page } = useQueryData();

    return () => <component is={page.value || PROCESS_CARD_LIST.PROCESS_START} />;
  },
});
