<template>
  <div :class="['tree-node-wrap', `depth-${depth}`]">
    <div v-if="node.kind === 'type'" class="type-row">
      <button type="button" class="expand" :aria-label="expanded ? '折叠分类' : '展开分类'" @click="emit('expand', node.id)">
        {{ expanded ? '▾' : '▸' }}
      </button>
      <label class="type-check">
        <input
          ref="categoryCheckbox"
          type="checkbox"
          :checked="selectionState === 'checked'"
          @change="emit('toggle-category', node, ($event.target as HTMLInputElement).checked)"
        >
        <strong>{{ node.label }}</strong>
      </label>
    </div>
    <label v-else :class="['metric-leaf', selectedIds.includes(node.metric!.metricId) && 'selected']">
      <input type="checkbox" :checked="selectedIds.includes(node.metric!.metricId)" @change="emit('toggle-metric', node.metric!)">
      <span>{{ node.label }}</span>
      <small>{{ node.code }}</small>
    </label>
    <div v-if="node.kind === 'type'" v-show="expanded" class="children">
      <metric-tree-node
        v-for="child in node.children"
        :key="child.id"
        :node="child"
        :depth="depth + 1"
        :expanded-ids="expandedIds"
        :selected-ids="selectedIds"
        @expand="emit('expand', $event)"
        @toggle-metric="emit('toggle-metric', $event)"
        @toggle-category="(childNode, checked) => emit('toggle-category', childNode, checked)"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, ref, watch } from 'vue';
import type { TechRiskModelMetricDraft } from '../types';
import type { MetricTreeNode } from '../metric-tree';

const props = defineProps<{ node: MetricTreeNode; depth: number; expandedIds: string[]; selectedIds: string[] }>();
const emit = defineEmits<{
  expand: [id: string];
  'toggle-metric': [metric: TechRiskModelMetricDraft];
  'toggle-category': [node: MetricTreeNode, checked: boolean];
}>();
const categoryCheckbox = ref<HTMLInputElement>();
const expanded = computed(() => props.expandedIds.includes(props.node.id));
const metricIds = computed(() => collectMetricIds(props.node));
const selectionState = computed<'empty' | 'checked' | 'indeterminate'>(() => {
  const selectedCount = metricIds.value.filter((id) => props.selectedIds.includes(id)).length;
  if (!selectedCount) return 'empty';
  return selectedCount === metricIds.value.length ? 'checked' : 'indeterminate';
});

watch(selectionState, async (state) => {
  await nextTick();
  if (categoryCheckbox.value) categoryCheckbox.value.indeterminate = state === 'indeterminate';
}, { immediate: true });

function collectMetricIds(node: MetricTreeNode): string[] {
  if (node.metric) return [node.metric.metricId];
  return node.children.flatMap(collectMetricIds);
}
</script>

<style scoped>
.tree-node-wrap{font-size:14px}.type-row{display:flex;align-items:center;min-height:31px;border-radius:3px;color:#526174}.type-row:hover{background:#edf5ff;color:#1768b5}.expand{width:24px;height:28px;padding:0;border:0;background:transparent;color:inherit;cursor:pointer}.type-check{display:flex;align-items:center;gap:6px;min-width:0;flex:1;cursor:pointer}.type-check strong{overflow:hidden;text-overflow:ellipsis;white-space:nowrap}.depth-0>.type-row .type-check,.depth-1>.type-row .type-check{font-weight:600}.children{margin-left:16px;border-left:1px solid #edf1f5;padding-left:4px}.metric-leaf{display:grid;grid-template-columns:18px minmax(0,1fr) minmax(0,1fr);align-items:center;gap:5px;min-height:38px;padding:0 7px;border-bottom:1px dashed #dfe6ee;border-radius:3px;color:#3d4c5f;cursor:pointer}.metric-leaf:hover{background:#f7faff}.metric-leaf.selected{color:#164f89;background:#eaf4ff}.metric-leaf span,.metric-leaf small{min-width:0;overflow-wrap:anywhere}.metric-leaf small{color:#637287;font-size:12px;white-space:normal}.metric-leaf input,.type-check input{accent-color:#1677dc}
</style>
