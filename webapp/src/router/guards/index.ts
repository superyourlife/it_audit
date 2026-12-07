import { BASE_LOGIN } from "@szkingdom.koca/template/constants";
import { useAppFlowStoreWithOut } from "/@/projects/admin-workflow-new/store/flow";

export function createFlowStateRouter(router) {
  const flowStore = useAppFlowStoreWithOut();
  router.beforeEach(async (to, from, next) => {
    if (!to.fullPath.startsWith(BASE_LOGIN) && to.fullPath.startsWith("/admin-workflow-new")) {
      if (!flowStore.flowDictInit) {
        await flowStore.initFlowDict();
      }
    }
    next();
  });
}
