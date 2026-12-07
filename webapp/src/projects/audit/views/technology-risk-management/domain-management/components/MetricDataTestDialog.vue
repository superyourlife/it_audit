<template>
  <kui-dialog
    :model-value="modelValue"
    title="数据获取测试"
    width="960px"
    :loading="loading"
    :close-on-click-modal="!loading"
    :show-ok-btn="false"
    :show-cancel-btn="false"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <p class="test-tip">
      请选择当前领域的启用对象和时间策略。只有取得非空且类型正确的真实值，指标才会变为正常。
    </p>
    <kui-form label-position="top" class="test-form">
      <kui-form-item label="领域对象" required>
        <kui-select
          v-model="objectId"
          :options="objectOptions"
          value-key="value"
          label-key="label"
          filterable
          remote
          :remote-method="searchObjects"
          :remote-delay="300"
          :loading="objectLoading"
          @visible-change="handleObjectVisibleChange"
          placeholder="请选择领域对象"
          style="width: 100%"
        />
      </kui-form-item>
      <kui-form-item label="时间策略" required>
        <kui-select
          v-model="timeStrategyId"
          :options="timeStrategyOptions"
          value-key="value"
          label-key="label"
          filterable
          placeholder="请选择时间策略"
          style="width: 100%"
        />
      </kui-form-item>
    </kui-form>
    <div class="selected-title">已选指标（{{ rows.length }}）</div>
    <kui-table :data="rows" max-height="360" border>
      <kui-table-column prop="metricCode" label="指标代码" min-width="150" />
      <kui-table-column prop="metricName" label="指标名称" min-width="180" />
      <kui-table-column label="状态" width="90">
        <template #default="scope">
          <kui-tag :type="metricStatus(scope.row).tagType">
            {{ metricStatus(scope.row).text }}
          </kui-tag>
        </template>
      </kui-table-column>
      <kui-table-column label="获取值" min-width="220" show-overflow-tooltip>
        <template #default="scope">
          <span v-if="scope.row.rawValue !== undefined">{{ scope.row.rawValue }}</span>
          <span v-else class="empty-value">--</span>
          <small v-if="scope.row.valueDescription" class="value-description">
            {{ scope.row.valueDescription }}
          </small>
          <small v-if="scope.row.errorMessage" class="error-message">
            {{ scope.row.errorMessage }}
          </small>
          <div
            v-for="purpose in purposeViews(scope.row)"
            :key="purpose.purpose"
            class="purpose-result"
          >
            <div class="purpose-result-head">
              <span>{{ purpose.label }}</span>
              <kui-tag :type="purpose.success ? 'success' : 'danger'" size="small">
                {{ purpose.success ? "通过" : "失败" }}
              </kui-tag>
            </div>
            <div>处理类：{{ purpose.handlerCode || "--" }}</div>
            <div>原始值：{{ purpose.rawValue ?? "--" }}</div>
            <div v-if="purpose.detail">{{ purpose.detail }}</div>
            <small v-if="purpose.errorMessage" class="error-message">{{
              purpose.errorMessage
            }}</small>
          </div>
        </template>
      </kui-table-column>
    </kui-table>
    <template #footer>
      <kui-button :disabled="loading" @click="emit('update:modelValue', false)">关闭</kui-button>
      <kui-button type="primary" :loading="loading" @click="runTest">开始测试</kui-button>
    </template>
  </kui-dialog>
</template>

<script setup lang="ts">
  import { computed, ref, watch } from "vue";
  import { ElMessage } from "element-plus";

  import { queryObjectPage } from "../api/object";
  import { testMetricDataBatch, type TechRiskMetric } from "../api/metric";
  import { queryTimeStrategies } from "../api/time-strategy";
  import { buildActiveObjectPageQuery } from "../../model-management/object-query";
  import {
    buildMetricDataTestRows,
    buildMetricPurposeViews,
    canRunMetricDataTest,
    mergeMetricDataTestResults,
    metricStatus,
    type MetricDataTestRow,
  } from "../metric-verification-view";

  const props = defineProps<{
    modelValue: boolean;
    domainId: string;
    metrics: TechRiskMetric[];
  }>();
  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "verified"): void;
  }>();

  const loading = ref(false);
  const objectId = ref("");
  const objectKeyword = ref("");
  const objectLoading = ref(false);
  let objectRequestSequence = 0;
  const timeStrategyId = ref("");
  const objects = ref<Array<{ id: string; objectName: string; objectCode: string }>>([]);
  const strategies = ref<Array<{ id: string; strategyName: string }>>([]);
  const rows = ref<MetricDataTestRow[]>([]);
  const objectOptions = computed(() =>
    objects.value.map((item) => ({
      value: item.id,
      label: `${item.objectName}（${item.objectCode}）`,
    })),
  );
  const timeStrategyOptions = computed(() =>
    strategies.value.map((item) => ({
      value: item.id,
      label: item.strategyName,
    })),
  );
  function purposeViews(row: MetricDataTestRow) {
    return buildMetricPurposeViews(row.purposeResults || []);
  }

  async function searchObjects(keyword = ""): Promise<void> {
    const requestSequence = ++objectRequestSequence;
    objectKeyword.value = keyword;
    objectLoading.value = true;
    try {
      const response = await queryObjectPage(buildActiveObjectPageQuery(props.domainId, keyword));
      if (requestSequence !== objectRequestSequence) return;
      objects.value = response.data || [];
    } finally {
      if (requestSequence === objectRequestSequence) objectLoading.value = false;
    }
  }

  function handleObjectVisibleChange(visible: boolean): void {
    if (visible && !objects.value.length) void searchObjects(objectKeyword.value);
  }

  async function loadOptions(): Promise<void> {
    loading.value = true;
    try {
      const [, strategyResponse] = await Promise.all([
        searchObjects(),
        queryTimeStrategies({ domainId: props.domainId, state: "1" }),
      ]);
      strategies.value = strategyResponse.data || [];
    } finally {
      loading.value = false;
    }
  }

  async function runTest(): Promise<void> {
    if (!rows.value.length || !canRunMetricDataTest(objectId.value, timeStrategyId.value)) {
      ElMessage.warning("请选择领域对象和时间策略");
      return;
    }
    loading.value = true;
    try {
      const response = await testMetricDataBatch({
        domainId: props.domainId,
        objectId: objectId.value,
        timeStrategyId: timeStrategyId.value,
        metrics: rows.value.map((item) => ({
          metricId: item.metricId,
          revision: item.revision,
        })),
      });
      rows.value = mergeMetricDataTestResults(rows.value, response.data?.results || []);
      const successCount = rows.value.filter((item) => item.success).length;
      ElMessage.success(`批量测试完成，${successCount}个指标通过验证`);
      emit("verified");
    } finally {
      loading.value = false;
    }
  }

  watch(
    () => props.modelValue,
    (visible) => {
      if (!visible) return;
      objectId.value = "";
      timeStrategyId.value = "";
      rows.value = buildMetricDataTestRows(props.metrics);
      loadOptions();
    },
  );
</script>

<style scoped>
  .test-tip {
    margin: 0 0 16px;
    color: #66717e;
    line-height: 1.7;
  }
  .test-form {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 0 20px;
  }
  .selected-title {
    margin: 4px 0 10px;
    color: #303844;
    font-weight: 600;
  }
  .empty-value {
    color: #9aa4b0;
  }
  .error-message {
    display: block;
    margin-top: 3px;
    color: #d64a4a;
  }
  .purpose-result {
    margin-top: 8px;
    padding: 8px;
    border: 1px solid #e7eaf0;
    border-radius: 4px;
    line-height: 1.6;
  }
  .purpose-result-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-weight: 600;
  }
</style>
