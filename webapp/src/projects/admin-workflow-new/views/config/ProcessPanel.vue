<!--
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2023-10-19 16:16:08
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-06-22 10:08:24
 * @Description: 
 * @FilePath: /admin-workflow-new/src/projects/admin-workflow-new/views/config/ProcessPanel.vue
-->
<template>
  <process-design-dialog
    :show-properties-panel="showPropertiesPanel"
    :show-stencil="showStencil"
    :readonly="readonly"
    :query-url="queryUrl"
    :save-url="saveUrl"
    :publish-url="publishUrl"
    :name="solutionName"
    :solutionId="solutionId"
  />
</template>
<script lang="ts" setup>
import { computed } from "vue";
import { useRouter } from "vue-router";
import ProcessDesignDialog from "/@/projects/admin-workflow-new/flow-designer/index.vue";
import apiList from "/@/projects/admin-workflow-new/url.config";

import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
const { getApiPrefix } = useRootSetting();
const moduleName = getApiPrefix.value.WORKFLOW_URL_PREFIX || "workflow/";

const { currentRoute } = useRouter();

const { query } = currentRoute.value;
const showPropertiesPanel = JSON.parse(query.showPropertiesPanel);
const showStencil = JSON.parse(query.showStencil);
const readonly = JSON.parse(query.readonly);
const { from, solutionId, solutionName, solutionKey, version} = query;

const queryUrl = computed(() => {
  if (from === "template") {
    return `${moduleName}model/${solutionId}/result/json`;
  }
  if(version){
    return `${apiList.solutionInstDetail}?solutionKey=${solutionKey}&version=${version}`
  }
  return `${moduleName}processDef/solutionDetailResult?solutionId=${solutionId}`;
});

const saveUrl = computed(() => {
  if (from === "template") {
    return `${moduleName}model/${solutionId}/save`;
  }
  return `${moduleName}processDef/${solutionId}/save`;
});

const publishUrl = apiList.publishProSolution;
</script>
