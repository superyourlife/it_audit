<template>
  <section class="workbench-panel" :aria-label="title">
    <header class="panel-header">
      <h2>{{ title }}</h2>
      <div class="panel-actions">
        <slot name="actions"></slot>
        <router-link v-if="detailTo" :to="detailTo" class="panel-detail">查看详情</router-link>
        <kui-button v-else type="text" class="panel-detail" @click="$emit('detail')">
          查看详情
        </kui-button>
      </div>
    </header>
    <slot></slot>
  </section>
</template>

<script setup lang="ts">
  defineProps<{ title: string; detailTo?: string }>();
  defineEmits<{ detail: [] }>();
</script>

<style scoped lang="scss">
  .workbench-panel {
    min-width: 0;
    background: #fff;
  }

  .panel-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    min-height: 48px;
    padding: 0 20px;
    border-bottom: 1px solid #e6e7eb;
  }

  .panel-header h2 {
    display: flex;
    align-items: center;
    gap: 8px;
    min-width: 0;
    margin: 0;
    color: #333;
    font-size: 14px;
    font-weight: 500;
    line-height: 20px;
  }

  .panel-header h2::before {
    width: 3px;
    height: 14px;
    flex-shrink: 0;
    border-radius: 2px;
    background: #3475ff;
    content: "";
  }

  .panel-actions {
    display: flex;
    align-items: center;
    flex-shrink: 0;
    gap: 16px;
  }

  .panel-detail {
    height: auto;
    margin: 0;
    padding: 0;
    border: 0;
    background: transparent;
    color: #3475ff;
    font-size: 12px;
    line-height: 20px;
    text-decoration: none;
    white-space: nowrap;
  }

  .panel-detail:hover {
    background: transparent;
    color: #1f5ed9;
    text-decoration: underline;
  }

  .panel-detail:focus-visible {
    outline: 2px solid #3475ff;
    outline-offset: 3px;
  }

  @container (max-width: 1400px) {
    .panel-header {
      padding: 0 12px;
    }
  }
</style>
