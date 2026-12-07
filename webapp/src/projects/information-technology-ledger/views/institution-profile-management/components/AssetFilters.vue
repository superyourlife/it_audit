<template>
  <form class="filter-card" @submit.prevent="emit('query')">
    <h2 class="filter-title">筛选查询</h2>
    <div v-if="error" role="alert">
      {{ error }} <button class="btn" type="button" @click="emit('retry')">重试</button>
    </div>
    <div class="filter-grid">
      <label v-for="column in columns" :key="column.code" class="filter-item filter-field">
        <span
          >{{ column.name
          }}{{ regionLocked && column.code === "1010107" ? "（本辖区）" : "" }}</span
        >
        <el-input
          v-if="definitions[column.code]?.kind === 'TEXT'"
          v-model="draft[column.code]"
          clearable
          :placeholder="isChangeCategory ? '请输入' : '关键词'"
        />
        <el-tree-select
          v-else-if="definitions[column.code]?.kind === 'TREE'"
          v-model="draft[column.code]"
          :data="definitions[column.code].options"
          check-strictly
          filterable
          clearable
          :render-after-expand="false"
          placeholder="全部"
          :disabled="loading || (regionLocked && column.code === '1010107')"
        />
        <el-select
          v-else
          v-model="draft[column.code]"
          filterable
          clearable
          placeholder="全部"
          :loading="loading"
          :disabled="
            loading || !definitions[column.code] || (regionLocked && column.code === '1010107')
          "
        >
          <el-option
            v-for="option in definitions[column.code]?.options || []"
            :key="option.value"
            :value="option.value"
            :label="option.label"
          />
        </el-select>
      </label>
      <div class="toolbar filter-actions">
        <button class="btn primary" type="submit" :disabled="loading || !!error">查询</button>
        <button class="btn" type="button" @click="emit('reset')">重置</button>
      </div>
    </div>
  </form>
</template>

<script setup lang="ts">
  import type { AssetColumn, AssetFilterDefinition } from "../types";
  const draft = defineModel<Record<string, string>>("draft", { required: true });
  defineProps<{
    columns: AssetColumn[];
    definitions: Record<string, AssetFilterDefinition>;
    loading: boolean;
    error: string;
    regionLocked: boolean;
    isChangeCategory: boolean;
  }>();
  const emit = defineEmits<{
    query: [];
    reset: [];
    retry: [];
  }>();
</script>
