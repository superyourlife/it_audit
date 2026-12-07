<!--
 * @Author: luoguo
 * @Date: 2024-10-24 16:50:11
 * @LastEditTime: 2025-07-02 16:07:21
 * @LastEditors: luoguo
 * @Description: 
-->
<template>
  <component :is="page" v-bind="params"></component>
</template>
<script lang="ts">
  import { defineAsyncComponent, onBeforeMount, defineComponent, ref } from "vue";
  import { PROCESS_MOBILE_CARD_LIST } from "./constants";

  export default defineComponent({
    name: "App",
    components: {
      [PROCESS_MOBILE_CARD_LIST.FLOW_MOBILE_FORM]: defineAsyncComponent(
        () => import("/@/projects/workflow-mobile/components/flow-mobile-form"),
      ),
      [PROCESS_MOBILE_CARD_LIST.FLOW_FORM]: defineAsyncComponent(
        () => import("/@/projects/workflow-mobile/components/flow-mobile-form"),
      ),
      [PROCESS_MOBILE_CARD_LIST.PROCESS_START]: defineAsyncComponent(
        () => import("/@/projects/workflow-mobile/components/process-detail-from-start"),
      ),
      [PROCESS_MOBILE_CARD_LIST.PROCESS_TODO]: defineAsyncComponent(
        () => import("/@/projects/workflow-mobile/components/process-detail-from-todo"),
      ),
      [PROCESS_MOBILE_CARD_LIST.PROCESS_APPLY]: defineAsyncComponent(
        () => import("/@/projects/workflow-mobile/components/process-detail-from-apply"),
      ),
      [PROCESS_MOBILE_CARD_LIST.PROCESS_HAVE_DONE]: defineAsyncComponent(
        () => import("/@/projects/workflow-mobile/components/process-detail-from-done"),
      ),
      [PROCESS_MOBILE_CARD_LIST.PROCESS_CC]: defineAsyncComponent(
        () => import("/@/projects/workflow-mobile/components/process-detail-from-cc"),
      ),
    },
    setup() {
      const page = ref<string>(PROCESS_MOBILE_CARD_LIST.FLOW_MOBILE_FORM);
      const params = ref({});

      onBeforeMount(() => {
        const search = new URLSearchParams(window.location.search);
        page.value = search.get("page") || PROCESS_MOBILE_CARD_LIST.FLOW_MOBILE_FORM;
        params.value = Object.fromEntries(search.entries());
      });

      return {
        page,
        params,
      };
    },
  });
</script>
