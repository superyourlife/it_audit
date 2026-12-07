<template>
  <header :class="['panel-heading', { 'is-large': large }]">
    <div class="panel-title">
      <img :src="markerIcon" alt="" />
      <h2>{{ title }}</h2>
    </div>
    <div class="panel-actions">
      <slot name="meta"></slot>
      <slot name="actions"></slot>
      <button v-if="detailLabel" type="button" class="panel-link" @click="$emit('detail')">
        {{ detailLabel }}
      </button>
    </div>
  </header>
</template>

<script setup lang="ts">
  import markerIcon from "../images/panel-marker.svg";

  withDefaults(
    defineProps<{
      title: string;
      detailLabel?: string;
      large?: boolean;
    }>(),
    {
      detailLabel: "查看详情",
      large: false,
    },
  );

  defineEmits<{ detail: [] }>();
</script>

<style scoped lang="scss">
  .panel-heading {
    display: flex;
    box-sizing: border-box;
    width: 100%;
    height: 32px;
    flex: none;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16px;
    padding: 0 20px 12px;
    border-bottom: 1px solid #e7e8e9;
  }

  .panel-heading.is-large {
    height: 44px;
  }

  .panel-title {
    display: flex;
    min-width: 0;
    align-items: center;
    gap: 8px;
  }

  .panel-title img {
    display: block;
    width: 3px;
    height: 14px;
    flex: none;
  }

  .panel-title h2 {
    overflow: hidden;
    margin: 0;
    color: #36373a;
    font-family: "PingFang SC", "Microsoft YaHei", "Helvetica Neue", Arial, sans-serif;
    font-size: 14px;
    font-weight: 600;
    line-height: 20px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .panel-actions {
    display: flex;
    min-width: 0;
    align-items: center;
    justify-content: flex-end;
    gap: 12px;
  }

  .panel-link {
    padding: 0;
    border: 0;
    background: transparent;
    color: #3573f3;
    cursor: pointer;
    font: inherit;
    font-size: 12px;
    font-weight: 500;
    line-height: 20px;
    white-space: nowrap;
  }

  .panel-link:hover {
    color: #1f5ed9;
    text-decoration: underline;
    text-underline-offset: 3px;
  }

  .panel-link:focus-visible {
    border-radius: 2px;
    outline: 2px solid rgba(53, 115, 243, 0.55);
    outline-offset: 3px;
  }
</style>
