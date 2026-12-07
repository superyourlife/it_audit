/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-07-29 18:00:23
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-07-29 18:05:53
 * @Description:
 * @FilePath: /web/src/projects/admin-workflow-new/workflow-base/components/use-node-detail.ts
 */
import { createPopperFn } from "./use-popper";
import { createVNode, render } from "vue";
import NodeDetail from "./NodeDetail.vue";

export function useNodeDetail() {
  const targetRef = ref();
  if (!getCurrentInstance()) {
    throw new Error("useNodeDetail() can only be used inside setup() or functional components!");
  }
  const instance = getCurrentInstance();

  function createNodeDetail(data, e: MouseEvent) {
    const vm = createVNode(NodeDetail, data, null);
    const container = document.createElement("div");
    vm.appContext = instance?.appContext;
    render(vm, container);
    const value = e.target as HTMLElement;
    targetRef.value = value;
    createPopperFn(value, container.firstElementChild, {
      placement: "right",
      strategy: "fixed",
      class: "node-detail-popper",
    });
  }

  return {
    createNodeDetail,
    targetRef,
  };
}
