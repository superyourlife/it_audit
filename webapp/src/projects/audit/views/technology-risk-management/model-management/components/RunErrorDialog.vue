<template>
  <kui-dialog
    :model-value="visible"
    title="查看错误日志"
    width="680px"
    @close="emit('close')"
    ><div class="callout">
      <strong>指标取数失败</strong>
      <p>{{ batch?.errorSummary || "暂无错误摘要" }}</p>
    </div>
    <pre class="formula">{{ batch?.errorSummary || "暂无错误堆栈" }}</pre>
    <kui-descriptions v-if="batch" :column="2" border
      ><kui-descriptions-item label="批次ID"
        >#{{ batch.id }}</kui-descriptions-item
      ><kui-descriptions-item label="模型">{{
        batch.modelName
      }}</kui-descriptions-item
      ><kui-descriptions-item label="模型版本">{{
        batch.versionNo
      }}</kui-descriptions-item
      ><kui-descriptions-item label="执行时间">{{
        batch.gmtCreated
      }}</kui-descriptions-item></kui-descriptions
    ><template #footer
      ><kui-button type="primary" @click="emit('close')"
        >关闭</kui-button
      ></template
    ></kui-dialog
  >
</template>
<script setup lang="ts">
import type { TechRiskRunBatch } from "../types";
defineProps<{ visible: boolean; batch?: TechRiskRunBatch }>();
const emit = defineEmits<{ close: [] }>();
</script>
<style scoped>
.callout {
  padding: 12px 14px;
  border: 1px solid #f1b6b6;
  border-radius: 4px;
  background: #fff4f4;
  color: #983434;
}
.callout p {
  margin: 8px 0 0;
}
.formula {
  margin: 12px 0;
  padding: 14px;
  overflow: auto;
  border-radius: 4px;
  background: #17243b;
  color: #cfe3fb;
  white-space: pre-wrap;
}
</style>
