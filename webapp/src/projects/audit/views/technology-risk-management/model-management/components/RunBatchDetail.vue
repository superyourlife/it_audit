<template>
  <section v-loading="loading" class="page">
    <header>
      <kui-button type="text" @click="emit('back')">← 返回运行批次</kui-button
      ><span
        ><h2>批次结果</h2>
        <p>
          运行批次 #{{ batchId }} · {{ detail?.modelName }}
          {{ detail?.versionNo }} · {{ detail?.gmtCreated }}
        </p></span
      ><kui-button @click="exportRunBatch(batchId)">导出 Excel</kui-button
      ><kui-button @click="rerun">重新运行</kui-button>
    </header>
    <kui-tabs v-model="activeResultTab" class="result-tabs">
      <kui-tab-pane label="跑分结果" name="score">
    <kui-alert
      v-if="detail?.status === 'PARTIAL_SUCCESS' && detail.errorSummary"
      type="warning"
      :closable="false"
      class="run-error-summary"
    >
      <div>本次运行存在指标错误，失败指标按 0 分处理，其他指标正常计分。</div>
      <pre>{{ detail.errorSummary }}</pre>
    </kui-alert>
    <div class="stats">
      <kui-card
        ><span>评估机构</span><strong>{{ detail?.objectCount || 0 }}</strong
        ><small>家</small></kui-card
      ><kui-card
        ><span>平均分</span
        ><strong>{{ formatScore(detail?.averageScore) }}</strong></kui-card
      ><kui-card
        ><span>最高 / 最低</span
        ><strong
          >{{ formatScore(detail?.maxScore) }} / {{ formatScore(detail?.minScore) }}</strong
        ></kui-card
      ><kui-card class="danger"
        ><span>命中一票否决</span><strong>{{ detail?.vetoCount || 0 }}</strong
        ><small>家</small></kui-card
      >
    </div>
    <div class="two-column">
      <kui-card
        ><template #header>评级分布</template>
        <div class="rating-list">
          <div
            v-for="item in detail?.ratingDistribution || []"
            :key="item.rating"
          >
            <span>{{ item.rating }}</span>
            <div class="rating-bar">
              <i :style="{ width: ratingWidth(item.objectCount), ...scoreBackgroundStyle(item.colorValue) }" />
            </div>
            <strong>{{ item.objectCount }}家</strong>
          </div>
          <kui-empty
            v-if="!detail?.ratingDistribution?.length"
            description="暂无评级分布"
          /></div
      ></kui-card>
      <kui-card
        ><template #header>批次信息</template>
        <div class="batch-info">
          <div>
            <span>时间策略</span
            ><strong>{{ detail?.timeStrategyName || "—" }}</strong>
          </div>
          <div>
            <span>触发方式</span
            ><strong>{{ triggerLabel(detail?.triggerType) }}</strong>
          </div>
          <div>
            <span>运行时长</span
            ><strong>{{ formatDuration(detail?.durationSeconds) }}</strong>
          </div>
          <div>
            <span>模型快照</span><strong>{{ detail?.versionNo || "—" }}</strong>
          </div>
        </div></kui-card
      >
    </div>
    <kui-card
      ><template #header
        ><div class="filters">
          <span>机构得分列表</span
          ><kui-input
            v-model="keyword"
            clearable
            placeholder="机构名称/编码"
            @keyup.enter="search"
          /><kui-select v-model="vetoFlag" placeholder="命中否决" clearable>
            <kui-option label="全部" value="" />
            <kui-option label="命中" :value="true" />
            <kui-option label="未命中" :value="false" />
          </kui-select>
          <kui-select
            v-model="ratings"
            multiple
            collapse-tags
            clearable
            placeholder="评级（多选）"
          >
            <kui-option
              v-for="segment in detail?.ratingSegments || []"
              :key="segment.gradeName"
              :label="segment.gradeName"
              :value="segment.gradeName"
            />
          </kui-select>
          <kui-button type="primary" :loading="objectLoading" @click="search">查询</kui-button>
        </div></template
      ><kui-table v-loading="objectLoading" :data="objects"
        ><kui-table-column label="排名" width="70"
          ><template #default="{ $index }">{{
            runObjectRank(pageNum, pageSize, $index)
          }}</template></kui-table-column
        ><kui-table-column
          prop="objectName"
          label="机构名称"
        /><kui-table-column prop="objectCode" label="代码" /><kui-table-column label="最终总分"
          ><template #default="{ row }"><span class="score-badge" :style="scoreBackgroundStyle(row.gradeColor)">{{ formatScore(row.finalScore) }}</span></template
        ></kui-table-column><kui-table-column label="评级"
          ><template #default="{ row }"><span class="score-badge" :style="scoreBackgroundStyle(row.gradeColor)">{{ row.rating || '—' }}</span></template
        ></kui-table-column><kui-table-column label="原始加权分"
          ><template #default="{ row }">{{ formatScore(row.rawWeightedScore) }}</template
        ></kui-table-column><kui-table-column label="否决情况"
          ><template #default="{ row }"
            ><kui-tag v-if="row.vetoFlag" type="danger">一票否决</kui-tag
            ><span v-else>否</span></template
          ></kui-table-column
        ><kui-table-column label="操作"
          ><template #default="{ row }"
            ><kui-button
              type="text"
              @click="emit('object', batchId, row.objectId)"
              >查看明细</kui-button
            ></template
          ></kui-table-column
        ></kui-table>
        <kui-pagination
          :current-page="pageNum"
          :page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          class="pagination"
          @update:page-size="handleSizeChange"
          @update:current-page="handlePageChange"
        />
    </kui-card>
      </kui-tab-pane>
      <kui-tab-pane label="统计结果" name="statistics">
        <run-statistics-result :batch-id="batchId" />
      </kui-tab-pane>
    </kui-tabs>
  </section>
</template>
<script setup lang="ts">
import { onMounted, ref } from "vue";
import { exportRunBatch, queryRunBatchDetail, queryRunObjectPage } from "../api";
import type { TechRiskBatchDetail, TechRiskRerunPayload, TechRiskRunObject } from "../types";
import { scoreBackgroundStyle } from "../../score-color";
import { formatScore } from "../score-format";
import { buildRunObjectPageQuery, createLatestRequestGuard, runObjectRank, snapshotRunObjectFilters, type RunObjectFilters, type RunObjectVetoFilter } from "../run-object-query";
import RunStatisticsResult from './RunStatisticsResult.vue';
const props = defineProps<{ batchId: string }>();
const emit = defineEmits<{
  back: [];
  object: [batchId: string, objectId: string];
  rerun: [payload: TechRiskRerunPayload];
}>();
const detail = ref<TechRiskBatchDetail>();
const activeResultTab = ref<'score' | 'statistics'>('score');
const keyword = ref("");
const vetoFlag = ref<RunObjectVetoFilter>("");
const ratings = ref<string[]>([]);
const loading = ref(false);
const objectLoading = ref(false);
const objects = ref<TechRiskRunObject[]>([]);
const pageNum = ref(1);
const pageSize = ref(10);
const total = ref(0);
const appliedFilters = ref<RunObjectFilters>({ keyword: "", vetoFlag: "", ratings: [] });
const requestGuard = createLatestRequestGuard();
onMounted(async () => {
  loading.value = true;
  try {
    detail.value = (await queryRunBatchDetail({ batchId: props.batchId, includeObjects: false })).data;
    await loadObjects();
  } finally {
    loading.value = false;
  }
});
async function loadObjects(): Promise<void> {
  const requestToken = requestGuard.begin();
  objectLoading.value = true;
  try {
    const response = await queryRunObjectPage(buildRunObjectPageQuery(
      props.batchId,
      appliedFilters.value,
      pageNum.value,
      pageSize.value,
    ));
    if (requestGuard.isLatest(requestToken)) {
      objects.value = response.data || [];
      total.value = response.total || 0;
    }
  } finally {
    if (requestGuard.isLatest(requestToken)) objectLoading.value = false;
  }
}
function search(): void {
  pageNum.value = 1;
  appliedFilters.value = snapshotRunObjectFilters({ keyword: keyword.value, vetoFlag: vetoFlag.value, ratings: ratings.value });
  void loadObjects();
}
function handleSizeChange(size: number): void {
  pageSize.value = size;
  pageNum.value = 1;
  void loadObjects();
}
function handlePageChange(page: number): void {
  pageNum.value = page;
  void loadObjects();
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
function formatDuration(seconds?: number): string {
  if (seconds == null) return "—";
  return `${Math.floor(seconds / 60)}分${seconds % 60}秒`;
}
function ratingWidth(count: number): string {
  const maximum = Math.max(
    ...(detail.value?.ratingDistribution || []).map((item) => item.objectCount),
    1
  );
  return `${Math.round((count / maximum) * 100)}%`;
}
function rerun(): void {
  if (detail.value)
    emit("rerun", {
      modelId: detail.value.modelId,
      timeStrategyId: detail.value.timeStrategyId,
      scopeId: detail.value.scopeId,
      scope: {
        ...detail.value.scope,
        categoryIds: [...detail.value.scope.categoryIds],
        sceneIds: [...detail.value.scope.sceneIds],
      },
    });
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
  gap: 12px;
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
  color: #606b7a;
}
.result-tabs { margin-top: 12px; }
.stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin: 0 0 14px;
}
.run-error-summary {
  margin: 14px 0;
}
.run-error-summary pre {
  margin: 6px 0 0;
  white-space: pre-wrap;
  word-break: break-word;
}
.stats strong {
  display: inline-block;
  margin-top: 7px;
  font-size: 22px;
}
.stats small {
  margin-left: 4px;
}
.stats :deep(.kui-card__body) {
  border-left: 3px solid #2a60a2;
}
.stats .danger :deep(.kui-card__body) {
  border-left-color: #dc4b4b;
}
.two-column {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 14px;
}
.rating-list,
.batch-info {
  display: grid;
  gap: 10px;
}
.rating-list div,
.batch-info div {
  display: flex;
  justify-content: space-between;
}
.rating-list > div {
  align-items: center;
  gap: 10px;
}
.rating-list > div > span {
  width: 90px;
}
.rating-bar {
  flex: 1;
  height: 10px;
  overflow: hidden;
  border-radius: 4px;
  background: #edf0f4;
}
.rating-bar i {
  display: block;
  height: 100%;
  background: #2a60a2;
}
.score-badge {
  display: inline-flex;
  min-width: 48px;
  padding: 4px 10px;
  border-radius: 4px;
  align-items: center;
  justify-content: center;
  background: #edf1f5;
  color: #344054;
}
.batch-info span {
  color: #7c8da0;
}
.filters {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 14px;
}
.filters > span {
  margin-right: auto;
}
.filters :deep(.kui-input),
.filters :deep(.kui-select) {
  width: 180px;
}
.pagination {
  margin-top: 14px;
  justify-content: flex-end;
}
@media (max-width: 900px) {
  .stats,
  .two-column {
    grid-template-columns: 1fr 1fr;
  }
}
</style>
