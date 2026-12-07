<template>
  <page-wrapper fixed-height content-full-height>
    <section class="overall-page">
      <section class="query-panel">
        <div class="query-grid">
          <div v-if="!orgLocked" class="field">
            <label>所属证监局</label>
            <kui-select
                v-model="form.regionCode"
                :clearable="!regionLocked"
                filterable
                :disabled="!form.batchId || regionLocked"
                placeholder="全部证监局"
                @change="handleScopeChange"
            >
              <kui-option
                  v-for="region in detail.regions"
                  :key="region.id"
                  :label="region.name"
                  :value="region.id"
              />
            </kui-select>
          </div>
          <div class="field">
            <label>统计大类</label>
            <kui-select
                v-model="form.metricCategory"
                class="metric-category-selector"
                :disabled="!form.batchId"
                aria-label="统计大类"
                placeholder="全部统计大类"
                @change="hideTooltip"
            >
              <kui-option
                  v-for="category in categoryOptions"
                  :key="category.value || 'ALL'"
                  :label="category.label"
                  :value="category.value"
              />
            </kui-select>
          </div>
          <div v-if="!orgLocked" class="field">
            <label>机构类型</label>
            <kui-select
                v-model="form.institutionTypeId"
                clearable
                :disabled="!form.batchId"
                placeholder="全部机构类型（含下级）"
                @change="handleScopeChange"
            >
              <kui-option
                  v-for="type in typeOptions"
                  :key="type.id"
                  :label="type.label"
                  :value="type.id"
              />
            </kui-select>
          </div>
          <div v-if="!orgLocked" class="field">
            <label>机构</label>
            <kui-select
                v-model="form.runObjectId"
                clearable
                filterable
                :disabled="!form.batchId"
                placeholder="不选则汇总当前范围全部机构"
                @change="handleInstitutionChange"
            >
              <kui-option
                  v-for="item in detail.institutions"
                  :key="item.runObjectId"
                  :label="item.objectName"
                  :value="item.runObjectId"
              >
                <span class="option-name">{{ item.objectName }}</span>
                <span class="option-meta">{{ institutionMeta(item) }}</span>
              </kui-option>
            </kui-select>
          </div>
          <div class="actions">
            <kui-button :disabled="!form.batchId" @click="resetFilters">重置</kui-button>
          </div>
        </div>
      </section>

      <section v-loading="loading" class="table-panel">
        <div class="section-head">
          <h2 class="section-title">
            行业关键指标明细表<span class="record-count">{{ rows.length }} 项指标</span>
          </h2>
          <span class="section-note">{{ scopeText }}</span>
        </div>
        <kui-alert v-if="error" class="load-error" type="warning" :closable="false">{{ error }}</kui-alert>
        <template v-if="detail.mode && rows.length">
          <div class="industry-table-wrap" @scroll.passive="hideTooltip">
            <table class="industry-table">
              <colgroup>
                <col class="col-category" />
                <col class="col-name" />
                <col class="col-result" />
              </colgroup>
              <thead>
              <tr>
                <th scope="col">统计大类</th>
                <th scope="col">统计项</th>
                <th scope="col">统计结果</th>
              </tr>
              </thead>
              <tbody>
              <tr
                  v-for="row in rows"
                  :key="row.modelMetricId"
                  :class="{ 'category-start': row.categoryStart }"
              >
                <td class="industry-category">{{ row.categoryStart ? row.categoryName || "—" : "" }}</td>
                <td>
                  <div class="indicator-name">{{ row.metricName }}</div>
                  <div v-if="row.metricDesc" class="indicator-desc">{{ row.metricDesc }}</div>
                </td>
                <td class="result-cell">
                  <button
                      class="industry-value"
                      :class="`${row.view.kind}-value`"
                      type="button"
                      @mouseenter="showTooltip($event, row)"
                      @mouseleave="hideTooltip"
                      @focus="showTooltip($event, row)"
                      @blur="hideTooltip"
                  >
                    <template v-if="row.view.kind === 'value'">
                      {{ row.view.value }}<span v-if="row.view.unit" class="unit">{{ row.view.unit }}</span>
                    </template>
                    <span v-else-if="row.view.kind === 'flag'" :class="row.view.yes ? 'flag-yes' : 'flag-no'">{{
                        row.view.text
                      }}</span>
                    <span v-else :class="row.view.failed ? 'failed-text' : 'missing-text'">{{
                        row.view.text
                      }}</span>
                  </button>
                </td>
              </tr>
              </tbody>
            </table>
          </div>
          <div class="table-foot">
            <span>共 {{ rows.length }} 项行业关键指标 · {{ sampleText }}</span>
            <span v-if="sourceText">{{ sourceText }}</span>
          </div>
        </template>
        <kui-empty v-else-if="!loading && !error" :description="emptyDescription" />
      </section>
    </section>

    <Teleport to="body">
      <div
          v-if="tooltip.visible && tooltip.content"
          class="overall-tooltip"
          :style="tooltip.style"
          role="tooltip"
      >
        <div class="tooltip-title">{{ tooltip.content.title }}</div>
        <div class="tooltip-sub">{{ tooltip.content.subtitle }}</div>
        <div v-if="tooltip.content.lines.length" class="tooltip-stats">
          <div v-for="line in tooltip.content.lines" :key="line.label" class="statistic-line">
            <span><i :class="{ 'neutral-dot': line.neutral }" />{{ line.label }}</span>
            <b>{{ line.value }}</b>
          </div>
        </div>
        <div v-if="tooltip.content.reason" class="tooltip-reason">{{ tooltip.content.reason }}</div>
        <div class="tooltip-block">
          <span>计算方式</span>
          <p v-if="tooltip.content.calcDesc">{{ tooltip.content.calcDesc }}</p>
          <p v-else class="unconfigured">原表未填写</p>
        </div>
        <div class="tooltip-block">
          <span>合规要求</span>
          <p v-if="tooltip.content.compliance">{{ tooltip.content.compliance }}</p>
          <p v-else class="unconfigured">原表未填写</p>
        </div>
      </div>
    </Teleport>
  </page-wrapper>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, reactive, ref } from "vue";
import { queryModels, queryOverallRisk, queryRunBatches } from "../model-management/api";
import { selectFirstSuccessfulBatch } from "../model-management/institution-risk-matrix";
import { createLatestRequestGuard } from "../model-management/run-object-query";
import type { RiskModel, TechRiskRunBatch } from "../model-management/types";
import {
  institutionTypeOptions,
  keepSelectedInstitution,
  type DetailInstitution,
} from "../institution-risk/detail-view";
import {
  buildOverallQuery,
  emptyOverall,
  filterByCategory,
  overallResultView,
  overallRows,
  overallScopeText,
  overallTooltip,
  type OverallResultView,
  type OverallRisk,
  type OverallRiskMetric,
  type OverallTooltip,
} from "./overall-view";

const form = reactive({
  modelId: "",
  batchId: "",
  metricCategory: "",
  institutionTypeId: "",
  regionCode: "",
  runObjectId: "",
});
const batches = ref<TechRiskRunBatch[]>([]);
const modelOptions = ref<RiskModel[]>([]);
const loading = ref(false);
const error = ref("");
// kui-select 对 modelValue 的任何变化（含代码回填）都会派发 change；
// 用 handled 值先于赋值同步，识别并跳过这些由程序赋值引发的重复处理。
const handledModelId = ref("");
const requestGuard = createLatestRequestGuard();
const detail = reactive<OverallRisk>(emptyOverall());
const tooltip = reactive<{
  visible: boolean;
  content?: OverallTooltip;
  style: Record<string, string>;
}>({ visible: false, style: {} });

const regionLocked = computed(() => detail.accessScope === "REGION");
const orgLocked = computed(() => detail.accessScope === "ORG");
const typeOptions = computed(() => institutionTypeOptions(detail.institutionTypes));
const categoryOptions = computed(() => [
  { label: "全部统计大类", value: "" },
  ...detail.metricCategories.map((category) => ({ label: category, value: category })),
]);
/** 统计大类只在前端过滤展示行，切换不重新查询。 */
const rows = computed(() =>
    overallRows(filterByCategory(detail.metrics, form.metricCategory)).map((metric) => ({
      ...metric,
      view: overallResultView(metric, detail.mode || "MULTI") as OverallResultView,
    })),
);
const scopeText = computed(() => {
  if (!detail.mode) return "";
  const typeName = typeOptions.value.find((type) => type.id === detail.institutionTypeId)?.name;
  return overallScopeText(detail, typeName);
});
const sampleText = computed(() =>
    detail.mode === "SINGLE"
        ? institutionMeta(detail.selectedObject) || "单机构"
        : `${detail.scopeObjectCount ?? 0} 家机构参与统计`,
);
const emptyDescription = computed(() => {
  if (!form.modelId) return "暂无可展示的模型";
  if (!batches.value.length) return "当前模型暂无成功的跑分批次";
  if (detail.mode === "MULTI" && !detail.scopeObjectCount)
    return "当前筛选范围内没有机构，请调整所属证监局或机构类型";
  if (form.metricCategory && detail.metrics.length) return "该统计大类下暂无行业关键指标";
  return "当前批次没有配置在整体风险情况展示的指标";
});

/** 模型和批次不提供选择：固定取第一个模型的最新成功批次，在表格底部展示数据来源。 */
const sourceText = computed(() => {
  const batch = batches.value.find((item) => item.id === form.batchId);
  if (!batch) return "";
  const model = modelOptions.value.find((item) => item.id === form.modelId);
  return `数据来源：${model?.name || batch.modelName || ""} · ${batchLabel(batch)}`;
});

onMounted(async () => {
  window.addEventListener("resize", hideTooltip);
  window.addEventListener("scroll", hideTooltip, { passive: true });
  modelOptions.value = (await queryModels({ state: "ALL" })).data || [];
  form.modelId = modelOptions.value[0]?.id || "";
  if (form.modelId) await handleModelChange();
});

onBeforeUnmount(() => {
  window.removeEventListener("resize", hideTooltip);
  window.removeEventListener("scroll", hideTooltip);
});

async function handleModelChange(): Promise<void> {
  if (handledModelId.value === form.modelId) return;
  handledModelId.value = form.modelId;
  const requestToken = requestGuard.begin();
  clearBatchResult();
  if (!form.modelId) return;
  loading.value = true;
  try {
    const loadedBatches =
        (await queryRunBatches({ modelId: form.modelId, status: "SUCCESS" })).data || [];
    if (!requestGuard.isLatest(requestToken)) return;
    batches.value = loadedBatches;
    form.batchId = selectFirstSuccessfulBatch(loadedBatches);
    if (form.batchId) await loadOverall(requestToken);
  } finally {
    if (requestGuard.isLatest(requestToken)) loading.value = false;
  }
}

/** 证监局、机构类型可同时生效（服务端按任意组合重算）；切换范围时清掉已选机构，回到汇总。 */
function handleScopeChange(): void {
  form.runObjectId = "";
  void loadOverall();
}

/** 选择机构进入单机构模式，清空机构回到当前范围汇总。 */
function handleInstitutionChange(): void {
  void loadOverall();
}

async function loadOverall(requestToken = requestGuard.begin()): Promise<void> {
  if (!form.batchId) return;
  hideTooltip();
  loading.value = true;
  error.value = "";
  try {
    const data = (
        await queryOverallRisk(
            buildOverallQuery(form.batchId, {
              regionCode: form.regionCode,
              institutionTypeId: form.institutionTypeId,
              runObjectId: form.runObjectId,
            }),
        )
    ).data;
    if (!requestGuard.isLatest(requestToken)) return;
    Object.assign(detail, emptyOverall(), data || {});
    // 受限账号的辖区、机构由服务端锁定，回显到筛选框。
    form.regionCode = detail.regionCode || "";
    form.institutionTypeId = detail.institutionTypeId || "";
    form.runObjectId =
        detail.mode === "SINGLE"
            ? detail.runObjectId || ""
            : keepSelectedInstitution(form.runObjectId, detail.institutions);
    if (form.metricCategory && !detail.metricCategories.includes(form.metricCategory))
      form.metricCategory = "";
  } catch (e: any) {
    if (!requestGuard.isLatest(requestToken)) return;
    Object.assign(detail, emptyOverall());
    error.value = e?.msg || e?.message || "行业关键指标查询失败，请稍后重试";
  } finally {
    if (requestGuard.isLatest(requestToken)) loading.value = false;
  }
}

function resetFilters(): void {
  if (!form.batchId) return;
  clearFilters();
  void loadOverall();
}

function clearBatchResult(): void {
  form.batchId = "";
  batches.value = [];
  error.value = "";
  clearFilters();
  Object.assign(detail, emptyOverall());
}

function clearFilters(): void {
  form.metricCategory = "";
  form.institutionTypeId = "";
  form.regionCode = "";
  form.runObjectId = "";
  hideTooltip();
}

function institutionMeta(item: DetailInstitution | undefined): string {
  if (!item) return "";
  return [item.institutionTypeName, item.regionName].filter(Boolean).join(" · ");
}

function showTooltip(event: Event, metric: OverallRiskMetric): void {
  const target = event.currentTarget as HTMLElement | null;
  if (!target || !detail.mode) return;
  tooltip.content = overallTooltip(metric, detail.mode);
  const rect = target.getBoundingClientRect();
  const width = 380;
  const viewportWidth = document.documentElement.clientWidth;
  let left = rect.left - width - 12;
  if (left < 12) left = rect.right + 12;
  left = Math.max(12, Math.min(left, viewportWidth - width - 12));
  tooltip.style = { left: `${left}px`, top: `${Math.max(12, rect.top - 18)}px` };
  tooltip.visible = true;
}

function hideTooltip(): void {
  tooltip.visible = false;
}

function batchLabel(batch: TechRiskRunBatch): string {
  return `${batch.gmtCreated || batch.id}${batch.versionNo ? ` · ${batch.versionNo}` : ""}`;
}
</script>

<style scoped>
.overall-page { box-sizing: border-box; height: 100%; overflow: auto; padding: 18px 20px 20px; color: #27384c; background: #f5f7fa; }
.query-panel { padding: 18px; background: #fff; border: 1px solid #e1e7ef; }
.query-grid { display: grid; grid-template-columns: repeat(4, minmax(200px, 1fr)); gap: 14px 18px; }
.field { display: grid; grid-template-columns: 82px minmax(0, 1fr); align-items: center; gap: 10px; }
.field label { color: #405269; text-align: right; }
.actions { display: flex; justify-content: flex-end; gap: 10px; grid-column: -2 / -1; }
.option-name { float: left; }
.option-meta { float: right; margin-left: 16px; color: #9aa7b6; font-size: 12px; }
.table-panel { min-height: 300px; margin-top: 14px; background: #fff; border: 1px solid #e1e7ef; }

.section-head { display: flex; align-items: center; justify-content: space-between; gap: 16px; height: 60px; margin: 0 22px; border-bottom: 1px solid #edf1f7; }
.section-title { display: flex; align-items: center; gap: 10px; margin: 0; font-size: 16px; font-weight: 600; white-space: nowrap; }
.section-title::before { width: 3px; height: 17px; border-radius: 2px; background: #2e7dec; content: ""; }
.record-count { margin-left: 2px; color: #9aa8bb; font-size: 12px; font-weight: 400; }
.section-note { max-width: 50%; overflow: hidden; color: #98a5b7; font-size: 12px; text-overflow: ellipsis; white-space: nowrap; }
.load-error { margin: 14px 22px 0; }

.industry-table-wrap { overflow: auto; max-height: calc(100vh - 330px); padding: 0 22px; }
.industry-table { width: 100%; border-collapse: collapse; table-layout: fixed; }
.col-category { width: 148px; }
.col-result { width: 210px; }
.industry-table th { position: sticky; top: 0; z-index: 1; height: 39px; padding: 0 13px; border-bottom: 1px solid #edf1f6; color: #9ba8ba; font-size: 12px; font-weight: 400; text-align: left; background: #fff; }
.industry-table th:last-child { text-align: right; }
.industry-table td { height: 69px; padding: 12px 13px; border-bottom: 1px solid #edf1f6; vertical-align: middle; }
.industry-table tbody tr:hover td { background: #f7faff; }
.industry-table tbody tr:last-child td { border-bottom: 0; }
.industry-table tr.category-start:not(:first-child) td { border-top: 1px solid #dce7f5; }
.industry-category { color: #8b9bb0; font-size: 13px; }
.indicator-name { color: #27384c; font-size: 14px; font-weight: 600; line-height: 1.6; }
.indicator-desc { margin-top: 3px; color: #9aa8bb; font-size: 12px; line-height: 1.5; }
.result-cell { padding: 6px 8px !important; }
.industry-value { display: block; width: 100%; padding: 8px 6px; border: 1px solid transparent; border-radius: 4px; color: #2469cf; font: inherit; font-size: 21px; font-variant-numeric: tabular-nums; font-weight: 600; text-align: right; white-space: nowrap; background: transparent; cursor: default; }
.industry-value:hover, .industry-value:focus-visible { border-color: #dce6fc; background: #f5f8ff; outline: none; }
.industry-value .unit { margin-left: 5px; font-size: 14px; font-weight: 500; }
.flag-yes { color: #2469cf; font-size: 18px; }
.flag-no { color: #7b8ba2; font-size: 18px; }
.missing-text { color: #a2adbe; font-size: 15px; font-weight: 500; }
.failed-text { color: #d92e20; font-size: 14px; font-weight: 500; }
.table-foot { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 12px; padding: 13px 22px; border-top: 1px solid #edf1f6; color: #96a4b7; font-size: 12px; }

.overall-tooltip { position: fixed; z-index: 3000; box-sizing: border-box; width: 380px; max-width: calc(100vw - 24px); padding: 17px 18px; border: 1px solid #dce5f1; border-radius: 5px; color: #64748d; font-size: 12px; background: #fff; box-shadow: 0 8px 28px #1d426a2b; pointer-events: none; }
.tooltip-title { margin-bottom: 4px; color: #314e72; font-size: 13px; font-weight: 600; line-height: 1.6; }
.tooltip-sub { padding-bottom: 12px; border-bottom: 1px solid #edf1f7; color: #98a6bb; font-size: 11px; }
.tooltip-stats { padding-top: 7px; }
.statistic-line { display: flex; align-items: center; justify-content: space-between; gap: 15px; padding: 6px 0; font-variant-numeric: tabular-nums; }
.statistic-line > span { display: flex; align-items: center; gap: 9px; }
.statistic-line i { flex: none; width: 5px; height: 5px; border-radius: 50%; background: #5576ed; }
.statistic-line i.neutral-dot { background: #bfcadc; }
.statistic-line b { color: #526985; font-size: 14px; font-weight: 600; white-space: nowrap; }
.tooltip-reason { margin-top: 10px; padding: 8px 10px; border-radius: 3px; color: #8a6d3b; line-height: 1.7; background: #fdf8ec; }
.tooltip-block { margin-top: 12px; padding-top: 12px; border-top: 1px solid #e7edf6; }
.tooltip-block > span { display: block; margin-bottom: 5px; color: #8e9eb5; font-size: 11px; }
.tooltip-block p { display: -webkit-box; overflow: hidden; margin: 0; color: #405e85; font-size: 12px; line-height: 1.8; white-space: pre-line; overflow-wrap: anywhere; -webkit-box-orient: vertical; -webkit-line-clamp: 8; }
.tooltip-block p.unconfigured { color: #a2adbe; }
@media (max-width: 1100px) {
  .query-grid { grid-template-columns: repeat(2, minmax(240px, 1fr)); }
  .col-category { width: 116px; }
  .col-result { width: 175px; }
  .industry-value { font-size: 18px; }
}
</style>
