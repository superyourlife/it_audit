<template>
  <span v-if="text" :class="['notice-tag', tone]">{{ text }}</span>
  <span v-else>--</span>
</template>

<script lang="ts" setup>
  import { computed } from "vue";
  import {
    levelOptions,
    noticeStatusOptions,
    noticeTypeOptions,
    readStatusOptions,
    receiptStatusOptions,
    scheduleStatusOptions,
  } from "../constants/options";

  const props = defineProps<{
    kind: "type" | "level" | "notice" | "receipt" | "read" | "schedule";
    value?: string;
  }>();

  const dictionaries = {
    type: noticeTypeOptions,
    level: levelOptions,
    notice: noticeStatusOptions,
    receipt: receiptStatusOptions,
    read: readStatusOptions,
    schedule: scheduleStatusOptions,
  };
  const tones: Record<string, string> = {
    BLUE: "blue",
    YELLOW: "yellow",
    ORANGE: "orange",
    RED: "red",
    DRAFT: "gray",
    PENDING_AUDIT: "yellow",
    AUDIT_REJECTED: "red",
    PUBLISHED: "blue",
    COMPLETED: "green",
    PENDING: "yellow",
    OVERDUE: "red",
    REVIEW: "purple",
    REJECT: "red",
    DONE: "green",
    READ: "green",
    UNREAD: "gray",
    ACTIVE: "green",
    TRADE_RISK: "purple",
  };
  const text = computed(
    () => dictionaries[props.kind].find((item) => item.value === props.value)?.label,
  );
  const tone = computed(() => tones[props.value || ""] || "gray");
</script>

<style lang="scss" scoped>
  .notice-tag {
    display: inline-block;
    padding: 0 8px;
    border-radius: 3px;
    font-size: 13px;
    line-height: 24px;
    white-space: nowrap;

    &.gray {
      background: #eef2f7;
      color: #60758c;
    }

    &.blue {
      background: #edf4ff;
      color: #2563d9;
    }

    &.green {
      background: #e8f6ee;
      color: #1c8a50;
    }

    &.yellow {
      background: #fff5d6;
      color: #946200;
    }

    &.orange {
      background: #ffeedd;
      color: #b4470b;
    }

    &.red {
      background: #feecec;
      color: #d1353a;
    }

    &.purple {
      background: #f0ebff;
      color: #6d4cc2;
    }
  }
</style>
