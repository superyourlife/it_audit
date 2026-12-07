<template>
  <section
    v-show="!collapsibleFields || fieldSettingsVisible"
    id="asset-field-settings"
    class="field-card"
    aria-label="自定义外显字段"
  >
    <div class="field-head">
      <h2 class="field-title">{{ groupName }}展示字段（{{ visibleCodes.length }}）</h2>
      <div class="field-actions">
        <button class="btn" type="button" @click="emit('selectAll')">全部展示</button>
        <button class="btn" type="button" @click="emit('selectFilters')">只看筛选项</button>
        <button class="btn" type="button" @click="emit('restore')">恢复默认</button>
      </div>
    </div>
    <div class="field-grid">
      <label v-for="column in columns" :key="column.code" class="field-option">
        <input
          v-model="visibleCodes"
          type="checkbox"
          :value="column.code"
          :disabled="visibleCodes.length === 1 && visibleCodes[0] === column.code"
          @change="emit('save')"
        />
        <span :title="column.name">{{ column.name }}</span>
      </label>
    </div>
  </section>
</template>

<script setup lang="ts">
  import type { AssetColumn } from "../types";
  const visibleCodes = defineModel<string[]>("visibleCodes", { required: true });
  defineProps<{
    columns: AssetColumn[];
    groupName: string;
    collapsibleFields: boolean;
    fieldSettingsVisible: boolean;
  }>();
  const emit = defineEmits<{ selectAll: []; selectFilters: []; restore: []; save: [] }>();
</script>
