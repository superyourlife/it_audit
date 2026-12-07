<template>
  <div class="metric-management-view">
    <header class="prototype-page-header">
      <div class="page-heading">
        <h2>指标管理</h2>
        <kui-tabs v-model="activePurposeTab" class="header-purpose-tabs">
          <kui-tab-pane label="跑分指标设置" name="score" />
          <kui-tab-pane label="统计指标设置" name="stat" />
        </kui-tabs>
      </div>
      <kui-button @click="emit('back')">返回领域</kui-button>
    </header>

    <div class="purpose-panel-host">
      <metric-purpose-panel
        v-show="activePurposeTab === 'score'"
        :domain-id="domainId"
        :metric-usage="1"
      />
      <metric-purpose-panel
        v-show="activePurposeTab === 'stat'"
        :domain-id="domainId"
        :metric-usage="2"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
  import { ref } from "vue";

  import MetricPurposePanel from "./MetricPurposePanel.vue";

  defineProps<{ domainId: string }>();
  const emit = defineEmits<{ (event: "back"): void }>();

  const activePurposeTab = ref<"score" | "stat">("score");
</script>

<style scoped>
  .metric-management-view {
    display: flex;
    height: 100%;
    min-height: 0;
    flex-direction: column;
  }

  .prototype-page-header {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    margin-bottom: 12px;
  }

  .prototype-page-header h2 {
    margin: 0;
    color: #202731;
    font-size: 18px;
    font-weight: 600;
  }

  .page-heading {
    min-width: 220px;
  }

  .header-purpose-tabs {
    width: 220px;
    margin-top: 4px;
  }

  :deep(.header-purpose-tabs .el-tabs__header) {
    margin: 0;
  }

  :deep(.header-purpose-tabs .el-tabs__content) {
    display: none;
  }

  .purpose-panel-host {
    min-height: 0;
    flex: 1;
  }

  .purpose-panel-host > * {
    height: 100%;
  }
</style>
