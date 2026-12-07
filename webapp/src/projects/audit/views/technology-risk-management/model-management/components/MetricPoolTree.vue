<template>
  <aside class="pool">
    <header class="pool-title"><strong>指标池 · 指标类型树</strong></header>
    <div class="pool-search"><kui-input v-model="keyword" clearable placeholder="搜索指标名称/代码" /></div>
    <kui-empty v-if="!visibleTree.length" description="当前领域暂无可用指标" />
    <div v-else class="tree" data-testid="metric-pool-tree">
      <div class="all-row">
        <label><input ref="allCheckbox" type="checkbox" :checked="allState === 'checked'" @change="toggleAll(($event.target as HTMLInputElement).checked)"><strong>全部指标</strong></label>
      </div>
      <metric-tree-node v-for="node in visibleTree" :key="node.id" :node="node" :depth="1" :expanded-ids="expandedIds" :selected-ids="selectedIds" @expand="toggleExpand" @toggle-metric="toggleMetric" @toggle-category="toggleCategory" />
    </div>
  </aside>
</template>
<script setup lang="ts">
import { computed, nextTick, onMounted, ref, watch } from 'vue';
import type { TechRiskModelMetricDraft } from '../types';
import { buildMetricTree, filterMetricTree, type MetricTreeNode, type MetricTreeType } from '../metric-tree';
import MetricTreeNodeComponent from './MetricTreeNode.vue';

const props = defineProps<{ metrics: TechRiskModelMetricDraft[]; metricTypes: MetricTreeType[]; selectedIds: string[] }>();
const emit = defineEmits<{ toggle: [metric: TechRiskModelMetricDraft] }>();
const keyword = ref('');
const expanded = ref(new Set<string>());
const allCheckbox = ref<HTMLInputElement>();
const tree = computed(() => buildMetricTree(props.metricTypes, props.metrics));
const visibleTree = computed(() => filterMetricTree(tree.value, keyword.value));

const MetricTreeNode = MetricTreeNodeComponent;
const expandedIds = computed(() => [...expanded.value]);
const allMetricIds = computed(() => props.metrics.map((metric) => metric.metricId));
const allState = computed<'empty' | 'checked' | 'indeterminate'>(() => {
  const count = allMetricIds.value.filter((id) => props.selectedIds.includes(id)).length;
  if (!count) return 'empty';
  return count === allMetricIds.value.length ? 'checked' : 'indeterminate';
});

watch(allState, async (state) => { await nextTick(); if (allCheckbox.value) allCheckbox.value.indeterminate = state === 'indeterminate'; }, { immediate: true });

onMounted(() => { props.metricTypes.forEach((type) => expanded.value.add(type.id)); });
function toggleExpand(id: string): void { const next = new Set(expanded.value); next.has(id) ? next.delete(id) : next.add(id); expanded.value = next; }
function toggleMetric(metric: TechRiskModelMetricDraft): void { emit('toggle', metric); }
function collectMetrics(node: MetricTreeNode): TechRiskModelMetricDraft[] { return node.metric ? [node.metric] : node.children.flatMap(collectMetrics); }
function setMetrics(metrics: TechRiskModelMetricDraft[], checked: boolean): void { metrics.forEach((metric) => { if (props.selectedIds.includes(metric.metricId) !== checked) emit('toggle', metric); }); }
function toggleCategory(node: MetricTreeNode, checked: boolean): void { setMetrics(collectMetrics(node), checked); }
function toggleAll(checked: boolean): void { setMetrics(props.metrics, checked); }
</script>
<style scoped>
.pool{align-self:start;min-height:560px;border:1px solid #d9e2ed;border-radius:3px;background:#fff;box-shadow:0 1px 3px rgba(26,47,71,.08);overflow:hidden}.pool-title{height:46px;display:flex;align-items:center;padding:0 16px;border-bottom:1px solid #e2e8f0;font-size:15px}.pool-search{padding:14px 14px 8px}.pool-search :deep(.kui-input){width:100%}.pool-search :deep(.kui-input__wrapper){width:100%}.tree{padding:2px 14px 18px;font-size:14px}.all-row{min-height:33px;display:flex;align-items:center;padding:0 6px;border-radius:3px;color:#526174}.all-row:hover{background:#edf5ff;color:#1768b5}.all-row label{display:flex;align-items:center;gap:7px;cursor:pointer}.all-row input{accent-color:#1677dc}
</style>
