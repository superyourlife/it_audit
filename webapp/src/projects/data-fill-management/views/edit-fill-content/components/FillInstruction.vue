<template>
  <kui-tooltip
    placement="top-start"
    :disabled="!isOverflowing"
    :trigger="['hover', 'focus']"
    :show-after="150"
    :hide-after="100"
    :enterable="true"
    :popper-options="{
      modifiers: [{ name: 'preventOverflow', options: { altAxis: true, padding: 16 } }],
    }"
    popper-class="report-fill-instruction-popper"
  >
    <template #content>
      <div class="instruction-content">{{ text }}</div>
    </template>
    <p
      :id="id"
      ref="instructionRef"
      class="fill-instruction"
      :class="{
        'fill-instruction--overflow': isOverflowing,
        'fill-instruction--multiline': multiline,
      }"
      tabindex="0"
      >{{ text }}</p
    >
  </kui-tooltip>
</template>

<script setup lang="ts">
  import { onMounted, ref, watch } from "vue";
  import { useResizeObserver } from "@vueuse/core";

  const props = defineProps<{ id: string; text: string; multiline?: boolean }>();
  const instructionRef = ref<HTMLParagraphElement>();
  const isOverflowing = ref(false);

  const updateOverflow = () => {
    const element = instructionRef.value;
    isOverflowing.value = Boolean(
      element && element.clientWidth > 0 && element.scrollWidth > element.clientWidth,
    );
  };

  onMounted(updateOverflow);
  watch(() => props.text, updateOverflow, { flush: "post" });
  useResizeObserver(instructionRef, updateOverflow);
</script>

<style scoped lang="scss">
  .fill-instruction {
    min-width: 0;
    margin: 6px 0 0;
    overflow: hidden;
    color: #909399;
    font-size: 12px;
    font-weight: 400;
    line-height: 20px;
    text-overflow: ellipsis;
    white-space: nowrap;
    cursor: default;
  }

  .fill-instruction--overflow {
    cursor: help;
  }

  .fill-instruction--multiline {
    overflow-wrap: anywhere;
    white-space: pre-line;
  }

  .fill-instruction:focus-visible {
    outline: 1px solid #3573f3;
    outline-offset: 2px;
  }

  .instruction-content {
    max-width: min(520px, calc(100vw - 48px));
    max-height: min(420px, 60vh);
    overflow: auto;
    font-size: 12px;
    line-height: 20px;
    white-space: pre-wrap;
    overflow-wrap: anywhere;
  }
</style>
