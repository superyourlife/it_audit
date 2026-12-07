<template>
  <kui-card class="strategy-card">
    <template #header
      ><div class="card-heading"
        ><strong>汇总策略设置</strong
        ><kui-tooltip
          content="统计指标会按所选策略分别生成汇总结果，顺序即为运行和展示顺序。"
          placement="top"
          trigger="hover"
          ><span class="field-help" tabindex="0">?</span></kui-tooltip
        ></div
      ></template
    >
    <p class="description">选择统计结果需要生成的汇总范围，可多选并拖动调整顺序。</p>
    <div v-if="strategies.length" class="strategy-options"
      ><kui-checkbox
        v-for="strategy in strategies"
        :key="strategy.id"
        :model-value="modelValue.includes(strategy.id)"
        :disabled="disabled"
        @change="toggle(strategy.id, $event)"
        >{{ strategy.strategyName
        }}<span v-if="strategy.strategyDesc" class="option-desc"
          >（{{ strategy.strategyDesc }}）</span
        ></kui-checkbox
      ></div
    >
    <kui-empty v-else description="当前领域暂无可用汇总策略" />
    <div v-if="selectedStrategies.length" class="selected-heading">执行顺序</div>
    <kui-draggable
      v-if="selectedStrategies.length"
      :list="selectedStrategies"
      item-key="id"
      handle=".strategy-drag-handle"
      ghost-class="strategy-drag-ghost"
      :animation="160"
      :disabled="disabled"
      @end="emitChange"
      ><template #item="{ element, index }"
        ><div class="selected-strategy"
          ><span class="strategy-drag-handle" aria-label="拖动调整顺序">☷</span
          ><span class="order">{{ index + 1 }}</span
          ><span>{{ element.strategyName }}</span></div
        ></template
      ></kui-draggable
    >
    <p v-else class="empty-tip">尚未选择汇总策略</p>
  </kui-card>
</template>

<script setup lang="ts">
  import { ref, watch } from "vue";
  import type { TechRiskSummaryStrategy } from "../types";

  const props = defineProps<{
    modelValue: string[];
    strategies: TechRiskSummaryStrategy[];
    disabled?: boolean;
  }>();
  const emit = defineEmits<{ "update:modelValue": [value: string[]]; change: [] }>();
  const selectedStrategies = ref<TechRiskSummaryStrategy[]>([]);
  function syncSelected(): void {
    const byId = new Map(props.strategies.map((strategy) => [strategy.id, strategy]));
    selectedStrategies.value = props.modelValue
      .map((id) => byId.get(id))
      .filter((strategy): strategy is TechRiskSummaryStrategy => Boolean(strategy));
  }
  watch(() => [props.modelValue, props.strategies], syncSelected, { immediate: true, deep: true });
  function toggle(id: string, checked: boolean): void {
    emit(
      "update:modelValue",
      checked ? [...props.modelValue, id] : props.modelValue.filter((item) => item !== id),
    );
    emit("change");
  }
  function emitChange(): void {
    emit(
      "update:modelValue",
      selectedStrategies.value.map((strategy) => strategy.id),
    );
    emit("change");
  }
</script>

<style scoped>
  .strategy-card {
    margin: 12px 0;
  }
  .card-heading {
    display: flex;
    align-items: center;
    gap: 6px;
  }
  .description,
  .empty-tip {
    margin: 0 0 10px;
    color: #68788b;
  }
  .strategy-options {
    display: flex;
    flex-wrap: wrap;
    gap: 12px 24px;
    padding: 4px 0 12px;
    border-bottom: 1px solid #edf1f5;
  }
  .option-desc {
    color: #7b8794;
  }
  .selected-heading {
    margin: 12px 0 8px;
    font-weight: 600;
    color: #40556b;
  }
  .selected-strategy {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 10px;
    margin-bottom: 6px;
    border: 1px solid #dce5ee;
    border-radius: 4px;
    background: #f8fafc;
  }
  .strategy-drag-handle {
    color: #8b9bad;
    cursor: grab;
    font-size: 18px;
  }
  .order {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 20px;
    height: 20px;
    border-radius: 50%;
    background: #e8f1fb;
    color: #28659a;
    font-size: 12px;
  }
  .field-help {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 15px;
    height: 15px;
    border: 1px solid #8a98a8;
    border-radius: 50%;
    color: #748397;
    font-size: 11px;
    cursor: help;
  }
</style>
