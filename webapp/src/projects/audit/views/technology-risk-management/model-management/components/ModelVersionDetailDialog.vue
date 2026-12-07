<template>
  <kui-dialog
    :model-value="visible"
    title="版本完整配置"
    width="94%"
    top="3vh"
    :show-footer="false"
    append-to-body
    @close="close"
  >
    <section v-if="detail" class="version-detail">
      <header class="detail-heading">
        <div
          ><h3>{{ detail.modelName }} · {{ detail.versionNo }}</h3
          ><p>已发布版本为不可变快照，以下模型基本信息和指标配置仅供查看。</p></div
        >
        <span class="spacer" />
        <kui-button type="primary" @click="emit('clone', detail.versionId)"
          >基于此版本创建草稿</kui-button
        >
        <kui-button @click="close">关闭</kui-button>
      </header>
      <kui-card class="basic-card">
        <kui-descriptions :column="3" border>
          <kui-descriptions-item label="模型名称">{{ detail.modelName }}</kui-descriptions-item>
          <kui-descriptions-item label="所属领域">{{
            detail.domainName || detail.domainId
          }}</kui-descriptions-item>
          <kui-descriptions-item label="版本状态">{{
            versionStateName(detail.versionState as any)
          }}</kui-descriptions-item>
          <kui-descriptions-item label="模型说明" :span="2">{{
            detail.modelDesc || "—"
          }}</kui-descriptions-item>
          <kui-descriptions-item label="评级标准">{{
            detail.ratingStandardName || "不评级"
          }}</kui-descriptions-item>
          <kui-descriptions-item label="数据时间策略">{{
            detail.timeStrategyName || detail.timeStrategyId
          }}</kui-descriptions-item>
          <kui-descriptions-item label="版本号">{{ detail.versionNo }}</kui-descriptions-item>
          <kui-descriptions-item label="版本号名称">{{
            detail.versionName || "—"
          }}</kui-descriptions-item>
        </kui-descriptions>
      </kui-card>
      <h3 class="section-title">汇总策略设置</h3>
      <div v-if="detail.summaryStrategies?.length" class="strategy-list"
        ><kui-tag v-for="(strategy, index) in detail.summaryStrategies" :key="strategy.id"
          >{{ index + 1 }}. {{ strategy.strategyName }}</kui-tag
        ></div
      >
      <p v-else class="empty-tip">未配置汇总策略</p>
      <h3 class="section-title">指标配置</h3>
      <kui-tabs v-model="activePurposeTab"
        ><kui-tab-pane label="跑分指标设置" name="score"
          ><metric-rule-editor
            :metrics="scoreMetrics"
            :validated="detail.validated"
            :total-score="detail.totalScore"
            readonly /></kui-tab-pane
        ><kui-tab-pane label="统计指标设置" name="stat"
          ><stat-metric-editor :metrics="statMetrics" readonly /></kui-tab-pane
      ></kui-tabs>
    </section>
  </kui-dialog>
</template>

<script setup lang="ts">
  import type { TechRiskModelVersionDetail } from "../types";
  import { versionStateName } from "../version-history";
  import MetricRuleEditor from "./MetricRuleEditor.vue";
  import StatMetricEditor from "./StatMetricEditor.vue";
  import { computed, ref } from "vue";

  const props = defineProps<{ visible: boolean; detail?: TechRiskModelVersionDetail }>();
  const emit = defineEmits<{ close: []; clone: [versionId: string] }>();
  const activePurposeTab = ref<"score" | "stat">("score");
  const scoreMetrics = computed(() =>
    (props.detail?.metrics || []).filter((metric) => metric.metricUsage === 1),
  );
  const statMetrics = computed(() =>
    (props.detail?.metrics || []).filter((metric) => metric.metricUsage === 2),
  );
  function close(): void {
    emit("close");
  }
</script>

<style scoped>
  .version-detail {
    max-height: 84vh;
    overflow: auto;
    padding: 0 4px 16px;
  }
  .detail-heading {
    position: sticky;
    z-index: 4;
    top: 0;
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 4px 0 12px;
    background: #fff;
  }
  .detail-heading h3,
  .detail-heading p {
    margin: 0;
  }
  .detail-heading p {
    margin-top: 5px;
    color: #68788b;
  }
  .spacer {
    flex: 1;
  }
  .basic-card {
    margin-bottom: 14px;
  }
  .section-title {
    margin: 0 0 10px;
    color: #28394b;
  }
  .strategy-list {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-bottom: 14px;
  }
  .empty-tip {
    margin: 0 0 14px;
    color: #68788b;
  }
</style>
