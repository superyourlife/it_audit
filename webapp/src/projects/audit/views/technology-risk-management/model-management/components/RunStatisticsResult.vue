<template>
  <section v-loading="loading" class="statistics-result">
    <div class="selectors">
      <label
        >汇总策略
        <kui-select
          v-model="selectedStrategyId"
          :disabled="!strategies.length"
          placeholder="请选择汇总策略"
          @change="handleStrategyChange"
        >
          <kui-option
            v-for="item in strategies"
            :key="item.id"
            :label="item.strategyName"
            :value="item.id"
          />
        </kui-select>
      </label>
      <label
        >汇总分组
        <kui-select
          v-model="selectedGroupId"
          :disabled="!groups.length"
          placeholder="请选择汇总分组"
          @change="handleGroupChange"
        >
          <kui-option
            v-for="item in groups"
            :key="item.id"
            :label="`${item.groupName}（${item.memberCount ?? 0} 个对象）`"
            :value="item.id"
          />
        </kui-select>
      </label>
      <label
        >对象
        <kui-input
          v-model="objectKeyword"
          clearable
          placeholder="输入对象名称或代码"
          @input="scheduleObjectSearch"
          @keyup.enter="searchObjects"
          @clear="searchObjects"
        />
      </label>
    </div>
    <kui-alert
      v-if="loadError || selectedStrategy?.errorMessage || selectedGroup?.errorMessage"
      type="warning"
      :closable="false"
      class="diagnostic-alert"
      >{{ loadError || selectedStrategy?.errorMessage || selectedGroup?.errorMessage }}</kui-alert
    >
    <div class="metric-cards">
      <kui-card v-for="metric in metrics" :key="metric.modelMetricId || metric.metricCode"
        ><span>{{ metric.metricName }}</span
        ><strong>{{ formatStatisticValue(metric) }}</strong
        ><small v-if="metric.resultStatus !== 'SUCCESS'">{{
          metric.errorMessage || "统计失败"
        }}</small></kui-card
      >
    </div>
    <kui-empty
      v-if="!loading && selectedStrategyId && !selectedGroupId"
      description="请选择汇总分组"
    />
    <kui-empty
      v-if="!loading && selectedGroupId && !metrics.length"
      description="暂无已持久化统计结果"
    />
    <kui-card v-if="selectedGroupId" class="drill-card"
      ><template #header>对象明细（{{ organizationRows.length }} / {{ objectTotal }}）</template>
      <kui-table v-if="organizationRows.length" :data="organizationRows"
        ><kui-table-column prop="objectName" label="对象名称" min-width="180" /><kui-table-column
          prop="objectCode"
          label="对象编码"
          width="140"
        /><kui-table-column prop="regionName" label="所属证监局" min-width="160" /><kui-table-column
          label="指标结果"
          min-width="320"
          ><template #default="{ row }"
            ><div
              v-for="metric in row.metrics"
              :key="metric.modelMetricId || metric.metricCode"
              class="metric-cell"
              ><span>{{ metric.metricName || metric.metricCode || "未生成对象级明细" }}</span
              ><strong>{{ formatStatisticValue(metric) }}</strong
              ><small v-if="metric.resultStatus !== 'SUCCESS'">{{
                metric.errorMessage ||
                (metric.metricName || metric.metricCode
                  ? "统计失败（未返回具体原因）"
                  : "未生成对象级明细")
              }}</small></div
            ></template
          ></kui-table-column
        ></kui-table
      >
      <kui-empty v-else description="该汇总分组没有匹配的对象" />
      <kui-pagination
        v-if="objectTotal"
        :current-page="objectPage"
        :page-size="objectPageSize"
        :page-sizes="[10, 20, 50]"
        :total="objectTotal"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @update:page-size="handleObjectPageSizeChange"
        @update:current-page="handleObjectPageChange"
      />
    </kui-card>
  </section>
</template>
<script setup lang="ts">
  import { computed, onMounted, ref, watch } from "vue";
  import {
    queryRunStatisticsGroupObjects,
    queryRunStatisticsGroups,
    queryRunStatisticsResults,
    queryRunStatisticsStrategies,
  } from "../api";
  import {
    createStatisticsSelection,
    formatStatisticValue,
    groupStatisticsSnapshotObjects,
    selectStatisticsGroup,
    selectStatisticsStrategy,
  } from "../statistics-result";
  import type {
    TechRiskStatisticsGroup,
    TechRiskStatisticsGroupObject,
    TechRiskStatisticsMetric,
    TechRiskStatisticsStrategy,
  } from "../types";
  const props = defineProps<{ batchId: string }>();
  const loading = ref(false),
    loadError = ref(""),
    strategies = ref<TechRiskStatisticsStrategy[]>([]),
    groups = ref<TechRiskStatisticsGroup[]>([]),
    metrics = ref<TechRiskStatisticsMetric[]>([]),
    objects = ref<TechRiskStatisticsGroupObject[]>([]),
    selection = ref(createStatisticsSelection());
  const objectKeyword = ref(""),
    objectPage = ref(1),
    objectPageSize = ref(10),
    objectTotal = ref(0);
  let requestSequence = 0;
  let objectSearchTimer: ReturnType<typeof setTimeout> | undefined;
  const selectedStrategyId = computed({
    get: () => selection.value.strategyId,
    set: (value: string) => {
      selection.value.strategyId = value;
    },
  });
  const selectedGroupId = computed({
    get: () => selection.value.groupId,
    set: (value: string) => {
      selection.value.groupId = value;
    },
  });
  const selectedStrategy = computed(() =>
    strategies.value.find((item) => item.id === selection.value.strategyId),
  );
  const selectedGroup = computed(() =>
    groups.value.find((item) => item.id === selection.value.groupId),
  );
  const organizationRows = computed(() => groupStatisticsSnapshotObjects(objects.value));
  function requestErrorMessage(error: unknown): string {
    if (typeof error === "object" && error !== null) {
      const responseError = error as { msg?: unknown; message?: unknown };
      if (typeof responseError.msg === "string" && responseError.msg) return responseError.msg;
      if (typeof responseError.message === "string" && responseError.message)
        return responseError.message;
    }
    return "统计结果加载失败，请稍后重试";
  }
  async function loadStrategies(): Promise<void> {
    const sequence = ++requestSequence;
    loading.value = true;
    loadError.value = "";
    strategies.value = [];
    groups.value = [];
    metrics.value = [];
    objects.value = [];
    objectKeyword.value = "";
    objectPage.value = 1;
    selection.value = createStatisticsSelection();
    try {
      const response = await queryRunStatisticsStrategies(props.batchId);
      if (sequence !== requestSequence) return;
      strategies.value = response.data || [];
      selection.value = selectStatisticsStrategy(strategies.value);
      if (selection.value.strategyId) await loadGroups(sequence);
    } catch (error: unknown) {
      if (sequence === requestSequence) loadError.value = requestErrorMessage(error);
    } finally {
      if (sequence === requestSequence) loading.value = false;
    }
  }
  async function loadGroups(sequence = requestSequence): Promise<void> {
    if (!selection.value.strategyId) return;
    groups.value = [];
    metrics.value = [];
    objects.value = [];
    objectKeyword.value = "";
    objectPage.value = 1;
    selection.value.groupId = "";
    const response = await queryRunStatisticsGroups(props.batchId, selection.value.strategyId);
    if (sequence !== requestSequence) return;
    groups.value = response.data || [];
    selection.value.groupId = selectStatisticsGroup(groups.value);
    if (selection.value.groupId) await loadSnapshot(sequence);
  }
  async function loadSnapshot(sequence = requestSequence): Promise<void> {
    if (!selection.value.strategyId || !selection.value.groupId) return;
    const [resultResponse, objectResponse] = await Promise.all([
      queryRunStatisticsResults(props.batchId, selection.value.strategyId, selection.value.groupId),
      queryRunStatisticsGroupObjects({
        batchId: props.batchId,
        strategyId: selection.value.strategyId,
        groupId: selection.value.groupId,
        keyword: objectKeyword.value,
        pageNum: objectPage.value,
        pageSize: objectPageSize.value,
      }),
    ]);
    if (sequence !== requestSequence) return;
    metrics.value = resultResponse.data || [];
    objects.value = objectResponse.data || [];
    objectTotal.value = objectResponse.total || 0;
  }
  async function handleStrategyChange(): Promise<void> {
    const sequence = ++requestSequence;
    loading.value = true;
    loadError.value = "";
    try {
      await loadGroups(sequence);
    } catch (error: unknown) {
      if (sequence === requestSequence) loadError.value = requestErrorMessage(error);
    } finally {
      if (sequence === requestSequence) loading.value = false;
    }
  }
  async function handleGroupChange(): Promise<void> {
    const sequence = requestSequence;
    loading.value = true;
    loadError.value = "";
    try {
      await loadSnapshot(sequence);
    } catch (error: unknown) {
      if (sequence === requestSequence) loadError.value = requestErrorMessage(error);
    } finally {
      if (sequence === requestSequence) loading.value = false;
    }
  }
  function handleObjectPageSizeChange(size: number): void {
    objectPageSize.value = size;
    objectPage.value = 1;
    void loadSnapshot();
  }
  function searchObjects(): void {
    if (objectSearchTimer) clearTimeout(objectSearchTimer);
    objectPage.value = 1;
    void loadSnapshot();
  }
  function scheduleObjectSearch(): void {
    if (objectSearchTimer) clearTimeout(objectSearchTimer);
    objectSearchTimer = setTimeout(searchObjects, 300);
  }
  function handleObjectPageChange(page: number): void {
    objectPage.value = page;
    void loadSnapshot();
  }
  onMounted(loadStrategies);
  watch(
    () => props.batchId,
    () => void loadStrategies(),
  );
</script>
<style scoped>
  .statistics-result {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  .selectors {
    display: flex;
    gap: 16px;
    flex-wrap: wrap;
    padding: 12px;
    background: #fff;
    border: 1px solid #dfe6ee;
  }
  .selectors label {
    display: flex;
    align-items: center;
    gap: 8px;
    min-width: 280px;
    color: #475467;
  }
  .selectors :deep(.kui-select) {
    flex: 1;
  }
  .diagnostic-alert {
    white-space: pre-wrap;
    word-break: break-word;
  }
  .metric-cards {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
    gap: 12px;
  }
  .metric-cards span,
  .metric-cards small {
    display: block;
    color: #667085;
  }
  .metric-cards strong {
    display: block;
    margin-top: 8px;
    font-size: 24px;
  }
  .metric-cell {
    display: grid;
    grid-template-columns: minmax(140px, 1fr) auto;
    gap: 8px;
    padding: 4px 0;
  }
  .metric-cell small {
    grid-column: 1/-1;
    color: #d92e20;
    white-space: pre-wrap;
    word-break: break-word;
  }
  .drill-card {
    margin-top: 4px;
  }
  .pagination {
    margin-top: 12px;
    justify-content: flex-end;
  }
</style>
