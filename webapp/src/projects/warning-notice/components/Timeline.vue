<template>
  <ol class="timeline">
    <li v-for="item in items" :key="item.title" :class="{ waiting: !item.done }">
      <strong>{{ item.title }}</strong>
      <span v-if="item.text">{{ item.text }}</span>
    </li>
  </ol>
</template>

<script lang="ts" setup>
  export interface TimelineItem {
    title: string;
    text?: string;
    done: boolean;
  }

  defineProps<{ items: TimelineItem[] }>();
</script>

<style lang="scss" scoped>
  .timeline {
    margin: 0;
    padding: 0;
    list-style: none;

    li {
      position: relative;
      padding: 0 0 16px 20px;
      border-left: 2px solid #dfe6f1;

      &:last-child {
        padding-bottom: 0;
        border-left-color: transparent;
      }

      &::before {
        position: absolute;
        top: 4px;
        left: -7px;
        width: 12px;
        height: 12px;
        border-radius: 50%;
        background: #24a260;
        content: "";
      }

      &.waiting::before {
        background: #efac39;
      }
    }

    strong {
      display: block;
      color: #303133;
      line-height: 20px;
    }

    span {
      display: block;
      margin-top: 2px;
      color: #7b8794;
      font-size: 13px;
      line-height: 20px;
      white-space: pre-line;
      overflow-wrap: anywhere;
    }
  }
</style>
