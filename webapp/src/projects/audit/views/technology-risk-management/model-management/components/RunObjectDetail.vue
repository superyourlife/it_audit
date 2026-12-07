<template>
  <section v-loading="loading" class="page">
    <header>
      <kui-button type="text" @click="emit('back')">← 返回批次结果</kui-button
      ><span
        ><h2>对象得分明细</h2>
        <p>
          {{ detail?.objectName }}（{{ detail?.objectCode }}）· 批次 #{{
            batchId
          }}
        </p></span
      ><kui-button @click="exportRunObject(batchId, objectId)"
        >导出 Excel</kui-button
      >
    </header>
    <div class="summary">
      <strong
        >最终总分：<em class="score-badge final-score" :style="scoreBackgroundStyle(detail?.gradeColor)">{{ formatScore(detail?.finalScore) }}</em></strong
      ><strong>原始加权分：{{ formatScore(detail?.rawWeightedScore) }}</strong
      ><span v-if="detail?.rating" class="score-badge" :style="scoreBackgroundStyle(detail?.gradeColor)">{{ detail.rating }}</span
      ><kui-tag v-if="detail?.vetoFlag" type="danger">命中一票否决</kui-tag>
    </div>
    <kui-card
      ><template #header
        ><div class="detail-filters">
          <span>各指标得分树</span
          ><kui-input
            v-model="keyword"
            clearable
            placeholder="搜索指标名称/代码，结果保留所属分类路径"
          /></div
      ></template>
      <div class="tree">
        <div class="tree-row head">
          <span>分类 / 指标</span><span>原始值</span><span>得分</span
          ><span>权重</span><span>加权得分</span><span>规则说明</span>
        </div>
        <template v-for="row in rows" :key="row.key"
          ><button
            v-if="row.kind === 'category'"
            class="tree-row category"
            :style="{ '--depth': row.depth }"
            @click="toggle(row.key)"
          >
            <strong
              >{{ collapsed.has(row.key) ? "›" : "⌄" }}
              {{ row.name }}</strong
            ><span>{{ row.count }} 个指标</span><span /><span /><strong>{{
              formatNumber(row.weightedScore)
            }}</strong
            ><span />
          </button>
          <div
            v-else
            class="tree-row metric"
            :class="{ veto: row.score.vetoFlag, 'metric-failed': row.score.resultStatus === 'FAILED' }"
            :style="{ '--depth': row.depth }"
          >
            <span
              ><strong>{{ row.score.metricName }}</strong
              ><small>{{ row.score.metricCode }}</small></span
            ><span>{{ row.score.resultStatus === 'FAILED' ? '—' : formatValue(row.score.rawValue) }}</span
            ><span><b class="score-badge metric-score" :style="scoreBackgroundStyle(row.score.scoreColor)">{{ row.score.resultStatus === 'FAILED' ? '0' : formatNumber(row.score.score) }}</b></span
            ><span>{{ formatNumber(row.score.weight) }}</span
            ><strong>{{ formatNumber(row.score.weightedScore) }}</strong
            ><span>{{ row.score.resultStatus === 'FAILED' ? (row.score.ruleDescription || '指标计算失败') : readableRule(row.score) }}</span>
          </div></template
        ><kui-empty v-if="!rows.length" description="暂无匹配指标" /></div
    ></kui-card>
  </section>
</template>
<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { exportRunObject, queryRunObjectDetail } from "../api";
import type { TechRiskObjectDetail, TechRiskRunScore } from "../types";
import { scoreBackgroundStyle } from "../../score-color";
import { formatScore } from "../score-format";
interface ScoreTreeNode {
  key: string;
  name: string;
  children: ScoreTreeNode[];
  scores: TechRiskRunScore[];
}
type ScoreTreeRow =
  | {
      kind: "category";
      key: string;
      name: string;
      depth: number;
      count: number;
      weightedScore: number;
    }
  | { kind: "metric"; key: string; depth: number; score: TechRiskRunScore };
const props = defineProps<{ batchId: string; objectId: string }>();
const emit = defineEmits<{ back: [] }>();
const detail = ref<TechRiskObjectDetail>(),
  loading = ref(false),
  keyword = ref(""),
  collapsed = ref(new Set<string>());
const rows = computed<ScoreTreeRow[]>(() => flattenTree(buildTree(filteredScores())));
onMounted(async () => {
  loading.value = true;
  try {
    detail.value = (
      await queryRunObjectDetail(props.batchId, props.objectId)
    ).data;
  } finally {
    loading.value = false;
  }
});
function toggle(key: string): void {
  const next = new Set(collapsed.value);
  next.has(key) ? next.delete(key) : next.add(key);
  collapsed.value = next;
}
function filteredScores(): TechRiskRunScore[] {
  const source = detail.value?.scores || [];
  const text = keyword.value.trim().toLowerCase();
  return source.filter((item) => {
    if (!text) {
      return true;
    }
    return `${item.categoryName || ""} ${item.metricName} ${
      item.metricCode || ""
    }`
      .toLowerCase()
      .includes(text);
  });
}
function buildTree(scores: TechRiskRunScore[]): ScoreTreeNode[] {
  const roots: ScoreTreeNode[] = [];
  const index = new Map<string, ScoreTreeNode>();
  scores.forEach((score) => {
    const path = categoryPath(score.categoryName);
    let siblings = roots;
    let currentKey = "";
    path.forEach((name) => {
      currentKey = currentKey ? `${currentKey}/${name}` : name;
      let node = index.get(currentKey);
      if (!node) {
        node = { key: currentKey, name, children: [], scores: [] };
        index.set(currentKey, node);
        siblings.push(node);
      }
      siblings = node.children;
    });
    index.get(path.join("/"))?.scores.push(score);
  });
  return roots;
}
function flattenTree(nodes: ScoreTreeNode[], depth = 0): ScoreTreeRow[] {
  const result: ScoreTreeRow[] = [];
  nodes.forEach((node) => {
    result.push({
      kind: "category",
      key: node.key,
      name: node.name,
      depth,
      count: countScores(node),
      weightedScore: subtotal(node),
    });
    if (!collapsed.value.has(node.key)) {
      result.push(...flattenTree(node.children, depth + 1));
      node.scores.forEach((score) =>
        result.push({
          kind: "metric",
          key: score.id || `${node.key}/${score.metricCode}`,
          depth: depth + 1,
          score,
        })
      );
    }
  });
  return result;
}
function categoryPath(categoryName?: string): string[] {
  const parts = (categoryName || "未分类")
    .split(/\s*(?:\/|>|｜|\||-|—|–)\s*/)
    .map((item) => item.trim())
    .filter(Boolean);
  return parts.length ? parts : ["未分类"];
}
function countScores(node: ScoreTreeNode): number {
  return (
    node.scores.length +
    node.children.reduce((sum, child) => sum + countScores(child), 0)
  );
}
function subtotal(node: ScoreTreeNode): number {
  return (
    node.scores.reduce((sum, item) => sum + Number(item.weightedScore || 0), 0) +
    node.children.reduce((sum, child) => sum + subtotal(child), 0)
  );
}
function formatValue(value?: string): string {
  return value === undefined || value === null || value === "" ? "—" : value;
}
function formatNumber(value?: number | string): string {
  return formatScore(value);
}
function readableRule(score: TechRiskRunScore): string {
  const rule = (score.ruleDescription || "").trim();
  const suffix = `，得分 ${formatNumber(score.score)}`;
  if (!rule) {
    return "未记录命中规则";
  }
  if (rule === "EMPTY") {
    return `空值规则${suffix}`;
  }
  if (rule === "NO_MATCH") {
    return "未命中评分规则";
  }
  const range = readableRangeRule(rule);
  if (range) {
    return `${range}${suffix}`;
  }
  const [operator, ...rest] = rule.split(":");
  const value = rest.join(":");
  const operatorText: Record<string, string> = {
    EQ: "等于",
    EQUALS: "等于",
    NE: "不等于",
    NOT_EQUALS: "不等于",
    CONTAINS: "包含",
    NOT_CONTAINS: "不包含",
    STARTS_WITH: "开头是",
    ENDS_WITH: "结尾是",
    IS_NULL: "为空",
    NOT_NULL: "不为空",
  };
  const label = operatorText[operator.toUpperCase()];
  if (!label) {
    return `${rule}${suffix}`;
  }
  if (operator.toUpperCase() === "IS_NULL" || operator.toUpperCase() === "NOT_NULL") {
    return `${label}${suffix}`;
  }
  return `${label}“${value}”${suffix}`;
}
function readableRangeRule(rule: string): string {
  const matched = rule.match(/^([\[(])([^,]*),([^\])]*)([\])])$/);
  if (!matched) {
    return "";
  }
  const lowerInclusive = matched[1] === "[";
  const upperInclusive = matched[4] === "]";
  const lower = cleanBound(matched[2]);
  const upper = cleanBound(matched[3]);
  const parts: string[] = [];
  if (lower !== "-∞") {
    parts.push(`${lower} ${lowerInclusive ? "≤" : "<"} 原始值`);
  }
  if (upper !== "+∞") {
    parts.push(`原始值 ${upperInclusive ? "≤" : "<"} ${upper}`);
  }
  return parts.length ? parts.join("，") : "全部取值范围";
}
function cleanBound(value: string): string {
  const text = value.trim();
  if (text === "-∞" || text === "+∞") {
    return text;
  }
  return formatNumber(text);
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
  gap: 14px;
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
small {
  color: #7c8da0;
}
.summary {
  display: flex;
  gap: 24px;
  align-items: center;
  margin: 12px 0;
  padding: 14px 16px;
  border: 1px solid #dceaf9;
  border-radius: 4px;
  background: #f8fbff;
}
.summary em {
  font-size: 28px;
  font-style: normal;
}
.score-badge {
  display: inline-flex;
  min-width: 42px;
  min-height: 28px;
  padding: 3px 10px;
  border-radius: 4px;
  align-items: center;
  justify-content: center;
  background: #edf1f5;
  color: #344054;
}
.final-score { margin-left: 6px; }
.metric-score { font-weight: 600; }
.detail-filters {
  display: flex;
  align-items: center;
  gap: 14px;
}
.detail-filters span {
  margin-right: auto;
}
.detail-filters :deep(.kui-input) {
  width: 300px;
}
.tree-row {
  display: grid;
  grid-template-columns: minmax(280px, 2fr) 120px 80px 80px 110px minmax(
      220px,
      1.5fr
    );
  min-height: 42px;
  width: 100%;
  padding: 8px 10px;
  border: 0;
  border-bottom: 1px solid #dfe3e8;
  text-align: left;
  background: #fff;
  align-items: center;
  column-gap: 10px;
}
.tree {
  overflow: auto;
}
.head,
.category {
  background: #f2f5f8;
}
.category strong:first-child,
.metric span:first-child {
  padding-left: calc(var(--depth, 0) * 22px);
}
.metric span:first-child {
  min-width: 0;
}
.metric small {
  display: block;
}
.metric span {
  overflow-wrap: anywhere;
}
.veto {
  background: #fff3f3;
  color: #b43838;
}
.metric-failed {
  background: #fff8e6;
  color: #8a5a00;
}
</style>
