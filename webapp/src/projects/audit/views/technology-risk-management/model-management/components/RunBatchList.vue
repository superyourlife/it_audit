<template>
  <section class="page">
    <header>
      <kui-button type="text" @click="emit('back')">← 返回模型管理</kui-button>
      <span
        ><h2>运行结果</h2>
        <p>支持按领域、模型和版本组合筛选</p></span
      >
    </header>

    <div class="filters">
      <kui-input
        v-model="filter.keyword"
        clearable
        placeholder="模型名称/编码（模糊查询）"
      />
      <kui-select
        v-model="filter.domainId"
        clearable
        placeholder="全部领域"
        @change="handleDomainChange"
      >
        <kui-option
          v-for="domain in domains"
          :key="domain.id"
          :label="domain.domainName"
          :value="domain.id"
        />
      </kui-select>
      <kui-select
        v-model="filter.modelId"
        clearable
        filterable
        :loading="modelsLoading"
        :disabled="modelsLoading"
        placeholder="全部模型"
        @change="handleModelChange"
      >
        <kui-option
          v-for="model in models"
          :key="model.id"
          :label="`${model.name}（${model.code}）`"
          :value="model.id"
        />
      </kui-select>
      <kui-select
        v-model="filter.versionId"
        clearable
        filterable
        :loading="versionsLoading"
        :disabled="!filter.modelId || versionsLoading"
        placeholder="全部版本"
      >
        <kui-option
          v-for="version in versions"
          :key="version.id"
          :label="version.versionNo"
          :value="version.id"
        />
      </kui-select>
      <kui-select v-model="filter.status" clearable placeholder="全部状态">
        <kui-option label="成功" value="SUCCESS" />
        <kui-option label="部分成功" value="PARTIAL_SUCCESS" />
        <kui-option label="失败" value="FAILED" />
        <kui-option label="运行中" value="RUNNING" />
      </kui-select>
      <kui-button type="primary" @click="search">查询</kui-button>
      <kui-button @click="reset">重置</kui-button>
    </div>

    <div class="stats">
      <kui-card
        ><span>总运行次数</span><strong>{{ stats.total }}</strong
        ><small>次</small></kui-card
      >
      <kui-card class="success"
        ><span>成功</span><strong>{{ stats.success }}</strong
        ><small>次</small></kui-card
      >
      <kui-card class="failed"
        ><span>失败</span><strong>{{ stats.failed }}</strong
        ><small>次</small></kui-card
      >
      <kui-card class="running"
        ><span>运行中</span><strong>{{ stats.running }}</strong
        ><small>次</small></kui-card
      >
    </div>

    <div v-loading="loading" class="panel">
      <kui-table v-if="rows.length" :data="rows">
        <kui-table-column label="批次ID" width="120"
          ><template #default="{ row }"
            >#{{ row.id }}</template
          ></kui-table-column
        >
        <kui-table-column label="模型名称" min-width="240"
          ><template #default="{ row }"
            ><strong>{{ row.modelName }}</strong
            ><small>{{ row.modelCode }} · {{ row.versionNo }}</small></template
          ></kui-table-column
        >
        <kui-table-column prop="domainName" label="所属领域" min-width="150" />
        <kui-table-column label="触发方式"
          ><template #default="{ row }">{{
            triggerLabel(row.triggerType)
          }}</template></kui-table-column
        >
        <kui-table-column label="执行人"
          ><template #default="{ row }">{{
            executorLabel(row)
          }}</template></kui-table-column
        >
        <kui-table-column prop="timeStrategyName" label="时间策略" />
        <kui-table-column prop="objectCount" label="对象数" width="90" />
        <kui-table-column label="状态" width="130"
          ><template #default="{ row }"
            ><span v-if="isActive(row.status)" class="running-state"
              ><i />{{ statusLabel[row.status]
              }}{{
                row.status !== "PENDING" ? ` ${row.progress || 0}%` : ""
              }}</span
            ><kui-tag v-else :type="tagType(row.status)">{{
              statusLabel[row.status]
            }}</kui-tag></template
          ></kui-table-column
        >
        <kui-table-column prop="gmtCreated" label="执行时间" width="170" />
        <kui-table-column label="操作" width="180">
          <template #default="{ row }">
            <kui-button
              v-if="row.status === 'SUCCESS' || row.status === 'PARTIAL_SUCCESS'"
              type="text"
              @click="emit('detail', row.id)"
              >查看结果</kui-button
            >
            <kui-button
              v-else-if="row.status === 'FAILED'"
              type="text"
              @click="showError(row)"
              >查看错误日志</kui-button
            >
            <template v-else-if="isActive(row.status)">
              <kui-button type="text" @click="showProgress(row.id)"
                >查看进度</kui-button
              >
              <kui-button
                v-if="row.status !== 'TERMINATING'"
                type="text"
                class="danger"
                :loading="terminatingId === row.id"
                @click="terminate(row.id)"
                >终止</kui-button
              >
            </template>
            <span v-else>客户手动终止</span>
          </template>
        </kui-table-column>
      </kui-table>
      <kui-empty v-else-if="!loading" description="暂无符合条件的运行结果" />
      <kui-pagination
        v-if="total > 0"
        :current-page="pageNum"
        :page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @update:page-size="handleSizeChange"
        @update:current-page="handlePageChange"
      />
    </div>

    <run-error-dialog
      :visible="errorVisible"
      :batch="selected"
      @close="errorVisible = false"
    />
    <run-progress-dialog
      :visible="progressVisible"
      :batch-id="progressBatchId"
      @close="progressVisible = false"
      @terminated="load"
    />
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, watch } from "vue";
import {
  queryModelDomains,
  queryModels,
  queryModelVersions,
  queryRunBatchPage,
  queryRunStats,
  terminateRun,
} from "../api";
import type {
  TechRiskDomainOption,
  TechRiskModelVersion,
  TechRiskRunBatch,
  TechRiskRunFilter,
  TechRiskRunStats,
  RiskModel,
} from "../types";
import RunErrorDialog from "./RunErrorDialog.vue";
import RunProgressDialog from "./RunProgressDialog.vue";
import {
  createLatestRequestGuard,
  createRunBatchFilter,
} from "../model-management-state";
import { createRunBatchPageQuery } from "../run-batch-page-query";

const props = defineProps<{
  domainId?: string;
  modelId?: string;
  scheduleId?: string;
}>();
const emit = defineEmits<{ back: []; detail: [batchId: string] }>();
const filter = reactive<TechRiskRunFilter>(
  createRunBatchFilter(props.modelId, props.domainId, props.scheduleId)
);
const rows = ref<TechRiskRunBatch[]>([]);
const domains = ref<TechRiskDomainOption[]>([]);
const models = ref<RiskModel[]>([]);
const versions = ref<TechRiskModelVersion[]>([]);
const modelsLoading = ref(false);
const versionsLoading = ref(false);
const modelOptionsRequest = createLatestRequestGuard();
const versionOptionsRequest = createLatestRequestGuard();
const batchRequest = createLatestRequestGuard();
const appliedFilter = ref<TechRiskRunFilter>({ ...filter });
const pageNum = ref(1);
const pageSize = ref(10);
const total = ref(0);
const stats = reactive<TechRiskRunStats>({
  total: 0,
  success: 0,
  failed: 0,
  running: 0,
});
const loading = ref(false);
const errorVisible = ref(false);
const progressVisible = ref(false);
const progressBatchId = ref("");
const terminatingId = ref("");
const selected = ref<TechRiskRunBatch>();
const statusLabel = {
  SUCCESS: "成功",
  PARTIAL_SUCCESS: "部分成功",
  FAILED: "失败",
  PENDING: "待执行",
  RUNNING: "运行中",
  TERMINATING: "终止中",
  TERMINATED: "手动终止",
};

onMounted(async () => {
  await loadFilterOptions();
  await load();
});

watch(
  () => [props.modelId, props.domainId, props.scheduleId],
  async () => {
    Object.assign(
      filter,
      createRunBatchFilter(props.modelId, props.domainId, props.scheduleId)
    );
    appliedFilter.value = { ...filter };
    pageNum.value = 1;
    await loadFilterOptions();
    await load();
  }
);

async function loadFilterOptions(): Promise<void> {
  const [domainResult] = await Promise.all([
    queryModelDomains(),
    loadModels(filter.domainId),
    loadVersions(filter.modelId),
  ]);
  domains.value = domainResult.data || [];
}

async function loadModels(domainId?: string): Promise<void> {
  const requestId = modelOptionsRequest.next();
  models.value = [];
  modelsLoading.value = true;
  try {
    const result = await queryModels({ domainId, state: "ALL" });
    if (modelOptionsRequest.isCurrent(requestId) && filter.domainId === domainId) {
      models.value = result.data || [];
    }
  } finally {
    if (modelOptionsRequest.isCurrent(requestId)) modelsLoading.value = false;
  }
}

async function loadVersions(modelId?: string): Promise<void> {
  const requestId = versionOptionsRequest.next();
  versions.value = [];
  versionsLoading.value = Boolean(modelId);
  try {
    const result = modelId ? await queryModelVersions(modelId) : undefined;
    if (versionOptionsRequest.isCurrent(requestId) && filter.modelId === modelId) {
      versions.value = result?.data || [];
    }
  } finally {
    if (versionOptionsRequest.isCurrent(requestId)) versionsLoading.value = false;
  }
}

async function handleDomainChange(): Promise<void> {
  filter.modelId = undefined;
  filter.versionId = undefined;
  await Promise.all([loadModels(filter.domainId), loadVersions(undefined)]);
}

async function handleModelChange(): Promise<void> {
  filter.versionId = undefined;
  await loadVersions(filter.modelId);
}

async function load(): Promise<void> {
  const requestId = batchRequest.next();
  loading.value = true;
  try {
    const [list, result] = await Promise.all([
      queryRunBatchPage(createRunBatchPageQuery(
        appliedFilter.value,
        pageNum.value,
        pageSize.value
      )),
      queryRunStats(appliedFilter.value),
    ]);
    if (batchRequest.isCurrent(requestId)) {
      rows.value = list.data || [];
      total.value = list.total || 0;
      Object.assign(stats, result.data || {});
    }
  } finally {
    if (batchRequest.isCurrent(requestId)) loading.value = false;
  }
}

function search(): void {
  appliedFilter.value = { ...filter };
  pageNum.value = 1;
  void load();
}

function handleSizeChange(size: number): void {
  pageSize.value = size;
  pageNum.value = 1;
  void load();
}

function handlePageChange(page: number): void {
  pageNum.value = page;
  void load();
}

async function reset(): Promise<void> {
  Object.assign(filter, {
    keyword: undefined,
    status: undefined,
    ...createRunBatchFilter(props.modelId, props.domainId, props.scheduleId),
  });
  appliedFilter.value = { ...filter };
  pageNum.value = 1;
  await loadFilterOptions();
  await load();
}

function showError(row: TechRiskRunBatch): void {
  selected.value = row;
  errorVisible.value = true;
}
function showProgress(id: string): void {
  progressBatchId.value = id;
  progressVisible.value = true;
}
function isActive(status: string): boolean {
  return ["PENDING", "RUNNING", "TERMINATING"].includes(status);
}
function triggerLabel(trigger?: string): string {
  return (
    (
      { MANUAL: "手动执行", TRIAL: "手动试跑", SCHEDULE: "定时任务" } as Record<
        string,
        string
      >
    )[trigger || ""] ||
    trigger ||
    "—"
  );
}
function executorLabel(row: TechRiskRunBatch): string {
  return ["MANUAL", "TRIAL"].includes(row.triggerType || "")
    ? row.executeUserNo || "—"
    : "系统调度";
}
async function terminate(id: string): Promise<void> {
  terminatingId.value = id;
  try {
    await terminateRun(id);
    await load();
  } finally {
    terminatingId.value = "";
  }
}
function tagType(status: string): string {
  return status === "SUCCESS"
    ? "success"
    : status === "PARTIAL_SUCCESS"
    ? "warning"
    : status === "FAILED"
    ? "danger"
    : isActive(status)
    ? "info"
    : "warning";
}
</script>

<style scoped>
.page {
  height: 100%;
  overflow: auto;
  padding: 0 16px 16px;
  background: #f3f5f8;
}
.page header {
  display: flex;
  align-items: center;
  gap: 16px;
}
.page header span {
  flex: 1;
}
.page h2 {
  margin: 0 0 5px;
  font-size: 18px;
  font-weight: 600;
  color: #202731;
}
.page p {
  margin: 0;
  font-size: 12px;
}
.page p,
.page small {
  color: #7c8da0;
}
.filters {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 12px 0 10px;
  padding: 12px 14px;
  border: 1px solid #dfe3e8;
  border-radius: 4px;
  background: #fff;
}
.filters > :first-child {
  width: 260px;
}
.filters > :nth-child(2),
.filters > :nth-child(3) {
  width: 180px;
}
.filters > :nth-child(4),
.filters > :nth-child(5) {
  width: 150px;
}
.stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 14px;
}
.stats :deep(.kui-card__body) {
  position: relative;
  display: block;
  border-left: 3px solid #2a60a2;
}
.stats strong {
  display: inline-block;
  margin-top: 7px;
  font-size: 26px;
}
.stats .success :deep(.kui-card__body) {
  border-color: #3c8c73;
}
.stats .failed :deep(.kui-card__body) {
  border-color: #d64545;
}
.stats .running :deep(.kui-card__body) {
  border-color: #3b82c4;
}
.panel {
  padding: 16px;
  background: #fff;
}
.panel small {
  display: block;
}
.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.danger {
  color: #d64545;
}
.running-state {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: #3b82c4;
  white-space: nowrap;
}
.running-state i {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #3b82c4;
  animation: running-pulse 1.2s infinite;
}
@keyframes running-pulse {
  50% {
    box-shadow: 0 0 0 5px rgba(59, 130, 196, 0.15);
  }
}
@media (max-width: 1100px) {
  .filters {
    flex-wrap: wrap;
  }
  .stats {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
