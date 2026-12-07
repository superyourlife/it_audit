<template>
  <kui-dialog
    :model-value="visible"
    title="批次运行进度"
    width="560px"
    @close="emit('close')"
  >
    <div v-loading="loading">
      <p>批次 #{{ batchId }}</p>
      <kui-progress :percentage="progress?.progress || 0" />
      <div class="progress-summary">
        <strong>{{ progress?.progress || 0 }}%</strong>
        <span
          >已完成 {{ progress?.completedCount || 0 }} /
          {{ progress?.totalCount || 0 }} 家</span
        >
        <span>成功 {{ progress?.successCount || 0 }}</span>
        <span>失败 {{ progress?.failureCount || 0 }}</span>
        <span>预计剩余 {{ remainingTime }}</span>
      </div>
      <kui-alert v-if="progress?.errorSummary" type="error" :closable="false">{{
        progress.errorSummary
      }}</kui-alert>
    </div>
    <template #footer>
      <kui-button @click="emit('close')">关闭</kui-button>
      <kui-button
        v-if="progress?.status === 'RUNNING'"
        type="danger"
        :loading="terminating"
        @click="terminate"
        >终止运行</kui-button
      >
    </template>
  </kui-dialog>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, ref, watch } from "vue";
import { queryRunProgress, terminateRun } from "../api";
import type { TechRiskRunProgress } from "../types";
const props = defineProps<{ visible: boolean; batchId: string }>();
const emit = defineEmits<{ close: []; terminated: [] }>();
const progress = ref<TechRiskRunProgress>();
const loading = ref(false);
const terminating = ref(false);
const remainingTime = computed(() => {
  const value = progress.value;
  if (
    !value?.gmtStarted ||
    !value.completedCount ||
    value.completedCount >= value.totalCount
  )
    return "—";
  const elapsed = Math.max(
    0,
    (Date.now() - new Date(value.gmtStarted).getTime()) / 1000
  );
  const seconds = Math.round(
    (elapsed / value.completedCount) * (value.totalCount - value.completedCount)
  );
  return `${Math.floor(seconds / 60)} 分 ${seconds % 60} 秒`;
});
let timer: number | undefined;
watch(
  () => [props.visible, props.batchId],
  () => {
    stop();
    if (props.visible && props.batchId) {
      void load();
      timer = window.setInterval(load, 3000);
    }
  },
  { immediate: true }
);
onBeforeUnmount(stop);
function stop(): void {
  if (timer) window.clearInterval(timer);
  timer = undefined;
}
async function load(): Promise<void> {
  loading.value = !progress.value;
  try {
    progress.value = (await queryRunProgress(props.batchId)).data;
    if (
      progress.value &&
      !["PENDING", "RUNNING", "TERMINATING"].includes(progress.value.status)
    )
      stop();
  } finally {
    loading.value = false;
  }
}
async function terminate(): Promise<void> {
  terminating.value = true;
  try {
    await terminateRun(props.batchId);
    await load();
    emit("terminated");
  } finally {
    terminating.value = false;
  }
}
</script>

<style scoped>
.progress-summary {
  display: flex;
  align-items: center;
  gap: 30px;
  flex-wrap: wrap;
  margin: 12px 0;
  padding: 14px 16px;
  border: 1px solid #dceaf9;
  border-radius: 4px;
  background: #f8fbff;
}
.progress-summary strong {
  font-size: 20px;
  color: #2a60a2;
}
</style>
