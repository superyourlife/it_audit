<template>
  <section class="stat-editor" :aria-readonly="readonly">
    <kui-empty v-if="!metrics.length" description="请从左侧指标树选择指标" />
    <section v-for="group in groups" :key="group.name" class="group">
      <div class="group-heading"
        ><div class="type-title"
          ><strong>{{ group.name }}</strong
          ><kui-button
            class="collapse-button group-collapse"
            type="text"
            size="small"
            :aria-label="isGroupOpen(group.name) ? `收起${group.name}` : `展开${group.name}`"
            :aria-expanded="isGroupOpen(group.name)"
            :aria-controls="groupRegionId(group.name)"
            @click="toggleGroup(group.name)"
            >{{ isGroupOpen(group.name) ? "收起" : "展开" }}</kui-button
          ></div
        ><span
          >{{ group.children.reduce((sum, child) => sum + child.metrics.length, 0) }} 个指标</span
        ></div
      >
      <div :id="groupRegionId(group.name)" v-show="isGroupOpen(group.name)">
        <div v-for="child in group.children" :key="child.name" class="child-group">
          <div class="child-heading"
            ><div class="type-title"
              ><strong>{{ child.name }}</strong
              ><kui-button
                class="collapse-button child-collapse"
                type="text"
                size="small"
                :aria-label="
                  isChildOpen(group.name, child.name) ? `收起${child.name}` : `展开${child.name}`
                "
                :aria-expanded="isChildOpen(group.name, child.name)"
                :aria-controls="childRegionId(group.name, child.name)"
                @click="toggleChild(group.name, child.name)"
                >{{ isChildOpen(group.name, child.name) ? "收起" : "展开" }}</kui-button
              ></div
            ><span>{{ child.metrics.length }} 个指标</span></div
          >
          <div
            :id="childRegionId(group.name, child.name)"
            v-show="isChildOpen(group.name, child.name)"
          >
            <article
              v-for="metric in child.metrics"
              :key="`${metric.metricId}-${metric.metricUsage}`"
              class="metric-row"
              :data-metric-id="metric.metricId"
            >
              <div class="metric-info"
                ><strong>{{ metric.metricName }}</strong
                ><small>{{ metric.metricCode }}</small></div
              >
              <label class="field-control"
                ><span class="field-label">统计方式</span
                ><kui-select
                  v-model="metric.statAggType"
                  :disabled="readonly"
                  @change="changed"
                  class="control"
                  ><kui-option label="求和" value="SUM" /><kui-option
                    label="去重计数（各机构累加）"
                    value="DISTINCT_COUNT" /><kui-option
                    label="跨机构去重计数"
                    value="UNION_DISTINCT" /><kui-option
                    label="最大值"
                    value="MAX" /><kui-option label="最小值" value="MIN" /><kui-option
                    label="中位数"
                    value="MEDIAN" /><kui-option label="匹配计数" value="MATCH_COUNT" /><kui-option
                    label="比例"
                    value="RATIO" /><kui-option label="数平均" value="AVERAGE" /><kui-option
                    label="大基数平均"
                    value="WEIGHTED_AVERAGE" /></kui-select
              ></label>
              <label class="field-control"
                ><span class="field-label">展示单位 <small>可选</small></span
                ><kui-input
                  v-model="metric.displayUnit"
                  :disabled="readonly"
                  placeholder="如：%、万元"
                  @change="changed"
                  class="control"
              /></label>
              <label class="field-control scale-control"
                ><span class="field-label">小数位数</span
                ><kui-input-number
                  v-model="metric.decimalScale"
                  :disabled="readonly"
                  :min="0"
                  :max="8"
                  :step="1"
                  @change="changed"
                  class="control"
              /></label>
              <kui-button
                v-if="!readonly"
                class="remove-button"
                type="danger"
                plain
                size="small"
                @click="emit('remove', metric.metricId, 2)"
                >移除</kui-button
              >
            </article>
          </div>
        </div>
      </div>
    </section>
  </section>
</template>
<script setup lang="ts">
  import { computed, ref } from "vue";
  import type { TechRiskModelMetricDraft } from "../types";
  import { groupSelectedMetrics } from "../metric-rule-view";

  const props = withDefaults(
    defineProps<{ metrics: TechRiskModelMetricDraft[]; readonly?: boolean }>(),
    { readonly: false },
  );
  const emit = defineEmits<{ remove: [metricId: string, metricUsage: 2]; change: [] }>();
  const groups = computed(() => groupSelectedMetrics(props.metrics));
  const collapsedGroups = ref(new Set<string>());
  const collapsedChildren = ref(new Set<string>());
  function childKey(groupName: string, childName: string): string {
    return `${groupName}/${childName}`;
  }
  function regionId(parts: string[]): string {
    return `stat-metric-${parts.map((part) => encodeURIComponent(part)).join("-")}`;
  }
  function groupRegionId(groupName: string): string {
    return regionId(["group", groupName]);
  }
  function childRegionId(groupName: string, childName: string): string {
    return regionId(["child", groupName, childName]);
  }
  function isGroupOpen(name: string): boolean {
    return !collapsedGroups.value.has(name);
  }
  function isChildOpen(groupName: string, childName: string): boolean {
    return !collapsedChildren.value.has(childKey(groupName, childName));
  }
  function toggleGroup(name: string): void {
    const next = new Set(collapsedGroups.value);
    next.has(name) ? next.delete(name) : next.add(name);
    collapsedGroups.value = next;
  }
  function toggleChild(groupName: string, childName: string): void {
    const key = childKey(groupName, childName);
    const next = new Set(collapsedChildren.value);
    next.has(key) ? next.delete(key) : next.add(key);
    collapsedChildren.value = next;
  }
  function changed(): void {
    emit("change");
  }
</script>
<style scoped>
  .stat-editor {
    min-width: 0;
  }
  .group {
    margin-bottom: 14px;
    border: 1px solid #d7e1ed;
    border-radius: 3px;
    background: #fff;
    overflow: hidden;
  }
  .group-heading,
  .child-heading {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 14px;
    color: #214f7a;
  }
  .group-heading {
    height: 42px;
    background: #e8f0fa;
  }
  .child-heading {
    height: 36px;
    padding-left: 28px;
    background: #f5f8fb;
    border-top: 1px solid #dfe7f0;
  }
  .type-title {
    display: flex;
    align-items: center;
    gap: 6px;
    min-width: 0;
  }
  .collapse-button {
    flex: none;
  }
  .collapse-button :deep(.kui-button) {
    padding: 2px 4px;
  }
  .metric-row {
    display: grid;
    grid-template-columns: minmax(160px, 1.5fr) 130px minmax(150px, 1fr) 100px 58px;
    gap: 10px;
    align-items: end;
    padding: 12px 14px;
    border-top: 1px dashed #dce4ed;
  }
  .metric-info {
    display: flex;
    flex-direction: column;
    gap: 4px;
    padding-bottom: 7px;
  }
  .metric-info small {
    color: #627287;
  }
  .field-control {
    display: flex;
    flex-direction: column;
    gap: 5px;
    min-width: 0;
  }
  .field-label {
    height: 16px;
    font-size: 12px;
    line-height: 16px;
    color: #627287;
  }
  .field-label small {
    color: #9aa8b8;
    font-size: 11px;
  }
  .scale-control :deep(.kui-input-number) {
    width: 100%;
  }
  .remove-button {
    align-self: end;
    margin-bottom: 0;
  }
  .control {
    width: 100%;
  }
  .stat-editor :deep(.kui-input-number) {
    width: 100%;
  }
</style>
