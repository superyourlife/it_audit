<template>
  <page-wrapper fixed-height content-full-height>
    <section class="risk-page">
      <section class="query-panel">
        <div class="query-grid">
          <div class="field">
            <label>统计大类</label>
            <kui-select
                v-model="form.metricCategory"
                class="metric-category-selector"
                :disabled="loading || !form.batchId"
                aria-label="统计大类"
                placeholder="全部统计大类"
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
                :disabled="loading || !form.batchId"
                placeholder="全部（含下级）"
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
            <label>所属证监局</label>
            <kui-select
                v-model="form.regionCode"
                :clearable="!regionLocked"
                filterable
                :disabled="loading || !form.batchId || regionLocked"
                placeholder="全部"
            >
              <kui-option
                  v-for="region in detail.regions"
                  :key="region.id"
                  :label="region.name"
                  :value="region.id"
              />
            </kui-select>
          </div>
          <div v-if="!orgLocked" class="field">
            <label>机构名称</label>
            <kui-select
                v-model="form.runObjectId"
                clearable
                filterable
                :disabled="loading || !form.batchId"
                placeholder="全部"
            >
              <kui-option
                  v-for="item in institutionOptions"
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
            <kui-button type="primary" :disabled="loading || !form.batchId" @click="loadDetail()">查询</kui-button>
            <kui-button :disabled="loading || !form.batchId" @click="resetFilters">重置</kui-button>
          </div>
        </div>

      </section>

      <section v-loading="loading" class="table-panel">
        <template v-if="detail.mode && detail.metrics.length">
          <div class="risk-table-wrap" @scroll.passive="hideTooltip">
            <table v-for="group in groups" :key="group.key" class="risk-table">
              <caption>{{ group.title }}</caption>
              <colgroup>
                <col class="col-name" />
                <col class="col-result" />
                <col class="col-value" />
                <col class="col-calc" />
                <col class="col-compliance" />
              </colgroup>
              <thead>
              <tr>
                <th>指标名称</th>
                <th>指标结果</th>
                <th>合规取值</th>
                <th>计算方式</th>
                <th>合规要求</th>
              </tr>
              </thead>
              <tbody>
              <tr v-for="row in group.metrics" :key="row.modelMetricId">
                <td><div class="metric-title">{{ row.metricName }}<template v-if="row.displayUnit && !row.metricName.includes(row.displayUnit)">（{{ row.displayUnit }}）</template></div></td>
                <td class="result-cell">
                  <button
                      class="metric-result"
                      :class="`${row.view.kind}-result`"
                      type="button"
                      @mouseenter="showTooltip($event, row)"
                      @mouseleave="hideTooltip"
                      @focus="showTooltip($event, row)"
                      @blur="hideTooltip"
                  >
                    <template v-if="row.view.kind === 'missing'">
                      <span class="missing-text">{{ row.view.text }}</span>
                    </template>

                    <template v-else-if="row.view.kind === 'single'">
                      <strong>{{ row.view.text }}</strong>
                    </template>
                    <template v-else-if="row.view.kind === 'percentile'">
                        <span class="company-values">
                          <span>
                            <small>本机构值</small>
                            <strong>{{ row.view.current }}</strong>
                          </span>
                          <span class="percentile-label">
                            <small>行业百分位</small>
                            <b>{{ formatPercent(row.view.percentile) }}</b>
                          </span>
                        </span>
                      <span class="percentile-track" aria-hidden="true">
                          <i
                              class="percentile-fill"
                              :style="{ width: `${row.view.percentile ?? 0}%` }"></i>
                        </span>
                    </template>

                    <template v-else-if="row.view.kind === 'distribution'">
                      <span class="distribution-statistics">
                          <span
                              v-for="(label, index) in row.view.labels"
                              :key="index"
                              :class="{ 'median-statistic': index === 2 }"
                          >
                            <small>{{ STATISTIC_LABELS[index] }}</small>
                            <b>{{ label }}</b>
                          </span>
                        </span>
                      <svg
                          class="distribution-graphic"
                          viewBox="0 0 1000 28"
                          preserveAspectRatio="none"
                          aria-hidden="true"
                      >
                        <path
                            v-for="(point, index) in row.view.points"
                            :key="`leader-${index}`"
                            class="distribution-leader"
                            :d="`M${LABEL_ANCHORS[index]} 0V4L${point} 16`"
                        />
                        <rect x="0" y="16" width="1000" height="8" rx="3" fill="#edf2fb" />
                        <template v-if="!row.view.equal">
                          <rect
                              v-for="(color, index) in SEGMENT_COLORS"
                              :key="`segment-${index}`"
                              :x="row.view.points[index]"
                              y="16"
                              :width="row.view.points[index + 1] - row.view.points[index]"
                              height="8"
                              :fill="color"
                          />
                        </template>
                        <path
                            v-for="point in uniquePoints(row.view.points)"
                            :key="`tick-${point}`"
                            class="distribution-tick"
                            :class="{ 'median-tick': point === row.view.points[2] }"
                            :d="
                              point === row.view.points[2]
                                ? `M${point} 13V27`
                                : `M${point} 14V26`
                            "
                        />
                      </svg>
                      <span v-if="row.view.bins" class="bin-counts">
                          <span v-for="(count, index) in row.view.bins" :key="index">
                            第{{ index + 1 }}档 <b>{{ count }}</b> 家
                          </span>
                        </span>
                    </template>

                    <template v-else-if="row.view.kind === 'binary'">
                        <span v-if="row.view.current" class="result-overview">
                          <span class="value-label">本机构值</span>
                          <strong class="binary-value">{{ row.view.current }}</strong>
                          <span v-if="row.view.hasShare" class="binary-reference">全行业占比</span>
                        </span>
                      <span v-else class="company-values"><span>是：<b>{{ row.view.yes }}</b> 家</span><span>否：<b>{{ row.view.no }}</b> 家</span></span>
                      <template v-if="row.view.hasShare">
                          <span class="split-bar" aria-hidden="true">
                            <i class="split-yes" :style="{ width: `${row.view.yesPercent}%` }"></i>
                            <i class="split-no" :style="{ width: `${row.view.noPercent}%` }"></i>
                          </span>
                        <span class="split-labels">
                            <span>
                              <i class="yes-dot"></i>是 <b>{{ formatPercent(row.view.yesPercent) }}</b>
                            </span>
                            <span>
                              <i class="no-dot"></i>否 <b>{{ formatPercent(row.view.noPercent) }}</b>
                            </span>
                          </span>
                      </template>
                    </template>

                    <template v-else-if="row.view.kind === 'enum'">
                        <span class="distribution-label">
                          {{ detail.mode === "SINGLE" ? "本机构" : "当前范围" }}共
                          {{ row.view.total }} 个系统
                        </span>
                      <span class="split-bar" aria-hidden="true">
                          <i
                              v-for="(entry, index) in row.view.entries"
                              :key="entry.name"
                              :style="{ width: `${entry.percent}%`, background: enumColor(index) }"></i>
                        </span>
                      <span class="enum-labels">
                          <span v-for="(entry, index) in row.view.entries" :key="entry.name">
                            <i :style="{ background: enumColor(index) }"></i>{{ entry.name }}
                            <b>{{ entry.count }}</b>
                          </span>
                        </span>
                    </template>
                  </button>
                </td>
                <td><div class="cell-clamp" :title="row.complianceValue">{{ row.complianceValue || "—" }}</div></td>
                <td>
                  <div class="cell-clamp" :title="row.calcDesc || '—'">
                    {{ row.calcDesc || "—" }}
                  </div>
                </td>
                <td>
                  <div class="cell-clamp" :title="row.complianceRequirement || '—'">
                    {{ row.complianceRequirement || "—" }}
                  </div>
                </td>
              </tr>
              </tbody>
            </table>
          </div>
          <div class="table-foot">共 {{ detail.metrics.length }} 项机构风险指标 · {{ footSampleText }}<template v-if="sourceText"> · {{ sourceText }}</template></div>
        </template>
        <kui-empty v-else-if="!loading" :description="emptyDescription" />
      </section>
    </section>

    <Teleport to="body">
      <div v-if="tooltip.visible && tooltip.content" class="risk-tooltip" :style="tooltip.style" role="tooltip">
        <div class="tooltip-title">{{ tooltip.content.title }}</div>
        <div class="tooltip-sub">{{ tooltip.content.subtitle }}</div>
        <div v-if="tooltip.content.lines.length" class="tooltip-stats">
          <div v-for="line in tooltip.content.lines" :key="line.label" class="statistic-line">
            <span><i :class="{ 'neutral-dot': line.neutral }"></i>{{ line.label }}</span>
            <b>{{ line.value }}</b>
          </div>
        </div>
        <div class="tooltip-compliance">
          <span>合规取值</span>
          <p v-if="tooltip.content.compliance">{{ tooltip.content.compliance }}</p>
          <p v-else class="unconfigured">—</p>
        </div>
        <div v-if="tooltip.content.note" class="tooltip-note">{{ tooltip.content.note }}</div>
      </div>
    </Teleport>
  </page-wrapper>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from "vue";
import {
  queryInstitutionRiskDetail,
  queryModels,
  queryRunBatches,
} from "../model-management/api";
import { selectFirstSuccessfulBatch } from "../model-management/institution-risk-matrix";
import { createLatestRequestGuard } from "../model-management/run-object-query";
import type { RiskModel, TechRiskRunBatch } from "../model-management/types";
import {
  STATISTIC_LABELS,
  buildDetailQuery,
  emptyDetail,
  formatPercent,
  institutionTypeOptions,
  keepSelectedInstitution,
  metricGroups,
  tooltipContent,
  type DetailInstitution,
  type DetailMetric,
  type InstitutionRiskDetail,
  type TooltipContent,
} from "./detail-view";

/** 五个统计量标签的水平锚点，与 .distribution-statistics 的列宽比例 1 : 1.4 : 1.2 : 1.4 : 1 对应。 */
const LABEL_ANCHORS = [0.5, 1.7, 3, 4.3, 5.5].map((center) => (center / 6) * 1000);
const SEGMENT_COLORS = ["#dae3f6", "#adc6fa", "#7da5f7", "#4d84f4"];
const ENUM_COLORS = ["#3f68d8", "#6b8be8", "#8da9ec", "#b6c8f4", "#9fb7d9", "#c9d6ea", "#dfe6f1"];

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
// kui-select 对 modelValue 的任何变化（含代码回填）都会派发 change；
// 用 handled 值先于赋值同步，识别并跳过这些由程序赋值引发的重复处理。
const handledModelId = ref("");
const handledBatchId = ref("");
const requestGuard = createLatestRequestGuard();
const detail = reactive<InstitutionRiskDetail>(emptyDetail());
const tooltip = reactive<{
  visible: boolean;
  content?: TooltipContent;
  style: Record<string, string>;
}>({ visible: false, style: {} });

const regionLocked = computed(() => detail.accessScope === "REGION");
const orgLocked = computed(() => detail.accessScope === "ORG");
const typeOptions = computed(() => institutionTypeOptions(detail.institutionTypes));
const categoryOptions = computed(() => [
  { label: "全部统计大类", value: "" },
  ...detail.metricCategories.map((category) => ({ label: category, value: category })),
]);
const groups = computed(() => metricGroups(detail.metrics, detail.mode || "MULTI"));

// 首次查询返回当前账号可见的机构，使用同一批次的选项联动待查询条件。
const visibleInstitutions = ref<DetailInstitution[]>([]);
const institutionOptions = computed(() => {
  const parents = new Map(detail.institutionTypes.map((type) => [type.id, type.parentId]));
  return visibleInstitutions.value.filter((item) => {
    if (form.regionCode && item.regionCode !== form.regionCode) return false;
    if (!form.institutionTypeId) return true;
    let type = item.institutionTypeId;
    const visited = new Set<string>();
    while (type && !visited.has(type)) {
      if (type === form.institutionTypeId) return true;
      visited.add(type);
      type = parents.get(type);
    }
    return false;
  });
});
watch(() => [form.regionCode, form.institutionTypeId], () => {
  if (!orgLocked.value) form.runObjectId = keepSelectedInstitution(form.runObjectId, institutionOptions.value);
});
const footSampleText = computed(() =>
    detail.mode === "SINGLE"
        ? `全行业参照 ${detail.industryObjectCount ?? 0} 家样本机构`
        : `${detail.scopeObjectCount ?? 0} 家样本机构`,
);
const emptyDescription = computed(() => {
  if (!form.modelId) return "暂无可展示的模型";
  if (!batches.value.length) return "当前模型暂无成功的跑分批次";
  if (detail.mode && !detail.scopeObjectCount) return "当前筛选范围内没有机构，请调整筛选条件";
  return "当前批次没有配置在详情页展示的指标";
});

/** 模型和批次不提供选择：固定取第一个模型的最新成功批次，在结果区展示数据来源。 */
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
    handledBatchId.value = selectFirstSuccessfulBatch(loadedBatches);
    form.batchId = handledBatchId.value;
    if (form.batchId) await loadDetail(requestToken);
  } finally {
    if (requestGuard.isLatest(requestToken)) loading.value = false;
  }
}

async function loadDetail(requestToken = requestGuard.begin()): Promise<void> {
  if (!form.batchId) return;
  hideTooltip();
  loading.value = true;
  try {
    const data = (
        await queryInstitutionRiskDetail(
            buildDetailQuery(form.batchId, {
              metricCategory: form.metricCategory,
              institutionTypeId: form.institutionTypeId,
              regionCode: form.regionCode,
              runObjectId: form.runObjectId,
            }),
        )
    ).data;
    if (!requestGuard.isLatest(requestToken)) return;
    if (!form.institutionTypeId && (!form.regionCode || regionLocked.value)) {
      visibleInstitutions.value = data?.institutions || [];
    }
    Object.assign(detail, emptyDetail(), data || {});
    // 受限账号的辖区、机构由服务端锁定，回显到筛选框。
    form.metricCategory = detail.metricCategory || "";
    form.regionCode = detail.regionCode || "";
    form.runObjectId =
        detail.mode === "SINGLE"
            ? detail.runObjectId || ""
            : keepSelectedInstitution(form.runObjectId, detail.institutions);
  } finally {
    if (requestGuard.isLatest(requestToken)) loading.value = false;
  }
}

function resetFilters(): void {
  if (!form.batchId) return;
  clearFilters();
  void loadDetail();
}

function clearBatchResult(): void {
  form.batchId = "";
  handledBatchId.value = "";
  batches.value = [];
  visibleInstitutions.value = [];
  clearFilters();
  Object.assign(detail, emptyDetail());
}

function clearFilters(): void {
  form.metricCategory = "";
  form.institutionTypeId = "";
  form.regionCode = "";
  form.runObjectId = "";
  hideTooltip();
}

function institutionMeta(item: DetailInstitution): string {
  return [item.institutionTypeName, item.regionName].filter(Boolean).join(" · ");
}

function uniquePoints(points: number[]): number[] {
  return [...new Set(points)];
}

function enumColor(index: number): string {
  return ENUM_COLORS[index % ENUM_COLORS.length];
}

function showTooltip(event: Event, metric: DetailMetric): void {
  const target = event.currentTarget as HTMLElement | null;
  if (!target || !detail.mode) return;
  tooltip.content = tooltipContent(metric, detail.mode);
  const rect = target.getBoundingClientRect();
  const width = 370;
  const viewportWidth = document.documentElement.clientWidth;
  let left = rect.right + 12;
  if (left + width > viewportWidth - 12) left = rect.left - width - 12;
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
.risk-page { box-sizing: border-box; height: 100%; overflow: auto; padding: 0 10px 10px; color: #36373a; background: #f5f6f8; }
.query-panel { padding: 16px; background: #fff; }
.query-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)) auto; align-items: center; gap: 12px 24px; }
.field { display: grid; grid-template-columns: auto minmax(0, 1fr); align-items: center; gap: 8px; }
.field label { color: #5b5d62; font-size: 12px; white-space: nowrap; }
.actions { display: flex; justify-content: flex-end; gap: 12px; grid-column: -2 / -1; }
.option-name { float: left; }
.option-meta { float: right; margin-left: 16px; color: #909298; font-size: 12px; }
.table-panel { min-height: 300px; margin-top: 10px; padding: 12px 16px; background: #fff; }
.risk-table-wrap { overflow-x: auto; }
.risk-table { width: 100%; min-width: 900px; border-collapse: collapse; table-layout: fixed; font-size: 12px; }
.risk-table caption { box-sizing: border-box; height: 40px; padding: 10px; border: 1px solid #edf0f6; border-bottom: 0; background: #f8f8f8; font-size: 14px; font-weight: 600; text-align: left; }
.col-name { width: 17.5%; }
.col-result { width: 29.5%; }
.col-value { width: 11%; }
.col-calc, .col-compliance { width: 21%; }
.risk-table th, .risk-table td { box-sizing: border-box; border: 1px solid #edf0f6; padding: 8px 10px; text-align: left; vertical-align: middle; }
.risk-table th { height: 32px; padding-block: 4px; background: #f6f7f9; font-weight: 500; }
.risk-table td { height: 84px; line-height: 1.5; color: #5b5d62; }
.metric-title { color: #36373a; }
.cell-clamp { display: -webkit-box; overflow: hidden; -webkit-box-orient: vertical; -webkit-line-clamp: 3; white-space: pre-line; word-break: break-word; }
.table-foot { padding: 12px 18px 0; color: #91a0b5; font-size: 12px; }

.result-cell { padding: 9px 10px !important; vertical-align: middle !important; }
.metric-result { display: block; width: 100%; padding: 2px 0; border: 1px solid transparent; border-radius: 4px; color: #5b5d62; font: inherit; font-variant-numeric: tabular-nums; text-align: left; background: transparent; cursor: default; }
.metric-result:hover, .metric-result:focus-visible { border-color: #dce6fc; background: #f5f8ff; outline: none; }
.missing-text { color: #a2adbe; font-size: 12px; }
.distribution-statistics { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1.4fr) minmax(0, 1.2fr) minmax(0, 1.4fr) minmax(0, 1fr); margin-top: 4px; line-height: 1.5; text-align: center; }
.distribution-statistics > span { display: block; min-width: 0; }
.distribution-statistics small { display: block; color: #909298; font-size: 12px; white-space: nowrap; }
.distribution-statistics b { display: block; color: #36373a; font-size: 12px; font-weight: 500; white-space: nowrap; }
.distribution-statistics .median-statistic b { color: #3f68d8; font-weight: 600; }
.distribution-graphic { display: block; width: 100%; height: 28px; overflow: visible; fill: none; stroke: none; }
.distribution-leader { stroke: #d4deee; stroke-width: 1; vector-effect: non-scaling-stroke; }
.distribution-tick { stroke: #7891ca; stroke-width: 1; vector-effect: non-scaling-stroke; }
.distribution-tick.median-tick { stroke: #3f68d8; stroke-width: 2; }
.bin-counts { display: flex; justify-content: space-between; gap: 8px; margin-top: 6px; color: #5b5d62; font-size: 12px; }
.bin-counts b { color: #526b8d; font-weight: 500; }
.company-values, .result-overview { display: flex; align-items: baseline; justify-content: space-between; gap: 4px; margin-bottom: 10px; font-size: 12px; }
.company-values small, .value-label, .binary-reference, .distribution-label { color: #909298; font-size: 12px; }
.company-values strong, .company-values b, .binary-value { margin-left: 4px; color: #36373a; font-size: 14px; }
.percentile-label b { color: #3573f3; }
.percentile-track, .split-bar { display: flex; width: 100%; height: 8px; overflow: hidden; background: #e7e8e9; }
.percentile-fill, .split-yes, .yes-dot { background: #3573f3; }
.split-no, .no-dot { background: #e7e8e9; }
.result-overview { justify-content: flex-start; }
.binary-reference { margin-left: auto; }
.distribution-label { display: block; margin-bottom: 8px; }
.split-labels, .enum-labels { display: flex; justify-content: space-between; gap: 12px; margin-top: 8px; color: #5b5d62; font-size: 12px; line-height: 1.6; }
.enum-labels { flex-wrap: wrap; justify-content: flex-start; gap: 4px 12px; }
.split-labels > span, .enum-labels > span { display: flex; align-items: center; gap: 5px; white-space: nowrap; }
.split-labels b, .enum-labels b { margin-left: 2px; color: #627896; font-size: 11px; font-weight: 500; }
.split-labels i, .enum-labels i { display: inline-block; width: 6px; height: 6px; border-radius: 1px; }

.risk-tooltip { position: fixed; z-index: 3000; box-sizing: border-box; width: 370px; max-width: calc(100vw - 24px); padding: 17px 18px; border: 1px solid #dce5f1; border-radius: 5px; color: #64748d; font-size: 12px; background: #fff; box-shadow: 0 8px 28px #1d426a2b; pointer-events: none; }
.tooltip-title { margin-bottom: 4px; color: #314e72; font-size: 13px; font-weight: 600; line-height: 1.6; }
.tooltip-sub { padding-bottom: 12px; border-bottom: 1px solid #edf1f7; color: #98a6bb; font-size: 11px; }
.tooltip-stats { padding-top: 7px; }
.statistic-line { display: flex; align-items: center; justify-content: space-between; gap: 15px; padding: 6px 0; font-variant-numeric: tabular-nums; }
.statistic-line > span { display: flex; align-items: center; gap: 9px; }
.statistic-line i { flex: none; width: 5px; height: 5px; border-radius: 50%; background: #5576ed; }
.statistic-line i.neutral-dot { background: #bfcadc; }
.statistic-line b { color: #526985; font-size: 14px; font-weight: 600; white-space: nowrap; }
.tooltip-compliance { margin-top: 12px; padding-top: 12px; border-top: 1px solid #e7edf6; }
.tooltip-compliance > span { display: block; margin-bottom: 5px; color: #8e9eb5; font-size: 11px; }
.tooltip-compliance p { margin: 0; color: #405e85; font-size: 13px; line-height: 1.8; white-space: pre-line; overflow-wrap: anywhere; }
.tooltip-compliance p.unconfigured { color: #a2adbe; }
.tooltip-note { margin-top: 12px; padding-top: 10px; border-top: 1px solid #edf1f7; color: #9aa8bb; font-size: 10px; line-height: 1.8; }
@media (max-width: 1100px) { .query-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
@media (max-width: 600px) { .query-grid { grid-template-columns: minmax(0, 1fr); } }
</style>
