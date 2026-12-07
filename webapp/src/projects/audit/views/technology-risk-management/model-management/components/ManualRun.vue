<template>
  <section v-loading="loading" class="page">
    <header>
      <kui-button type="text" @click="emit('back')">← 返回模型管理</kui-button>
      <h2>手动执行</h2>
      <p>只允许选择服务端返回的可运行版本</p>
    </header>
    <kui-alert v-if="runningBatchId" type="warning" :closable="false"
      ><strong>同一模型存在运行中批次，不允许再次运行</strong>
      <p>批次 #{{ runningBatchId }} 正在运行。</p>
      <kui-button type="text" @click="openProgress(runningBatchId)"
        >查看进度</kui-button
      ></kui-alert
    ><kui-card
      ><kui-form label-width="120px"
        ><div class="grid">
          <kui-form-item label="选择模型版本" required
            ><kui-select v-model="form.versionId"
              ><kui-option
                v-for="item in versions"
                :key="item.versionId"
                :label="`${item.versionNo} · ${
                  item.versionName || ''
                }（可运行）`"
                :value="item.versionId" /></kui-select></kui-form-item
          ><kui-form-item label="数据时间策略" required
            ><kui-select v-model="form.timeStrategyId"
              ><kui-option
                v-for="item in strategies"
                :key="item.id"
                :label="item.strategyName || item.name || item.id"
                :value="item.id" /></kui-select></kui-form-item
          ><kui-form-item label="对象范围" required class="full"
            ><object-scope-selector
              v-model="form.scope"
              :categories="categories"
              :scenes="scenes"
              :total-object-count="totalObjectCount" /></kui-form-item
          ><kui-form-item label="执行备注" class="full"
            ><kui-input v-model="form.remark" type="textarea" :rows="3"
          /></kui-form-item></div
      ></kui-form>
      <footer>
        <kui-button
          :disabled="disabled"
          :loading="submitting === 'trial'"
          @click="confirmSubmit(true)"
          >试跑（最多10个对象）</kui-button
        ><kui-button
          type="primary"
          :disabled="disabled"
          :loading="submitting === 'run'"
          @click="confirmSubmit(false)"
          >立即执行</kui-button
        >
      </footer></kui-card
    ><run-progress-dialog
      :visible="progressVisible"
      :batch-id="progressBatchId"
      @close="progressVisible = false"
      @terminated="reload"
    />
  </section>
</template>
<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { ElMessageBox } from "element-plus";
import {
  queryModelTimeStrategies,
  queryRunCategories,
  queryActiveObjectPage,
  queryRunOptions,
  queryRunSceneObjects,
  queryRunScenes,
  submitRun,
  submitTrialRun,
} from "../api";
import type {
  TechRiskResourceOption,
  TechRiskRunOption,
  TechRiskRerunPayload,
  TechRiskRunSubmit,
  TechRiskSceneOption,
} from "../types";
import { normalizeObjectScope } from "../object-scope";
import { buildActiveObjectPageQuery } from "../object-query";
import {
  buildRunRequest,
  cloneScopeResponse,
  isRunSubmitAllowed,
  runConfirmationMessage,
  toEditableRunScope,
} from "../run-scope-contract";
import ObjectScopeSelector from "./ObjectScopeSelector.vue";
import RunProgressDialog from "./RunProgressDialog.vue";
const props = defineProps<{
  modelId: string;
  rerunPayload?: TechRiskRerunPayload;
}>();
const emit = defineEmits<{ back: []; submitted: [batchId: string] }>();
const versions = ref<TechRiskRunOption[]>([]),
  strategies = ref<TechRiskResourceOption[]>([]),
  categories = ref<TechRiskSceneOption[]>([]),
  scenes = ref<TechRiskSceneOption[]>([]),
  totalObjectCount = ref(0),
  loading = ref(false),
  submitting = ref(""),
  progressVisible = ref(false),
  progressBatchId = ref("");
const form = reactive<TechRiskRunSubmit>({
  modelId: props.modelId,
  versionId: "",
  timeStrategyId: "",
  scope: { type: "CATEGORY", categoryIds: [], sceneIds: [], objectCount: 0 },
  remark: "",
});
const originalScope = props.rerunPayload
  ? cloneScopeResponse({
      ...props.rerunPayload.scope,
      id: props.rerunPayload.scopeId,
    })
  : undefined;
const runningBatchId = computed(
  () => versions.value.find((item) => item.runningBatchId)?.runningBatchId || ""
);
const disabled = computed(
  () => !isRunSubmitAllowed(form, originalScope, runningBatchId.value)
);
onMounted(reload);
async function reload(): Promise<void> {
  loading.value = true;
  try {
    versions.value = (await queryRunOptions(props.modelId)).data || [];
    const selected = versions.value[0];
    form.versionId = selected?.versionId || "";
    const domainId = selected?.domainId;
    if (!domainId) return;
    const [strategyResult, categoryResult, sceneResult, objectResult] =
      await Promise.all([
        queryModelTimeStrategies(domainId),
        queryRunCategories(domainId),
        queryRunScenes(domainId),
        queryActiveObjectPage(buildActiveObjectPageQuery(domainId, "", 1, 1)),
      ]);
    strategies.value = strategyResult.data || [];
    categories.value = (categoryResult.data || []).map((item: any) => ({
      id: item.id,
      name: item.categoryName,
      objectCount: item.objectCount,
    }));
    scenes.value = await Promise.all(
      (sceneResult.data || []).map(async (item: any) => ({
        id: item.id,
        name: item.sceneName,
        objectCount: item.objectCount,
        objectIds: ((await queryRunSceneObjects(item.id)).data || []).map(
          (row) => row.objectId
        ),
      }))
    );
    totalObjectCount.value = objectResult.total || 0;
    form.timeStrategyId =
      (props.rerunPayload?.timeStrategyId &&
      strategies.value.some((item) => item.id === props.rerunPayload?.timeStrategyId)
        ? props.rerunPayload.timeStrategyId
        : selected.timeStrategyId) ||
      strategies.value[0]?.id ||
      "";
    form.scope = originalScope
      ? toEditableRunScope(
          originalScope,
          categories.value,
          scenes.value,
          totalObjectCount.value
        )
      : normalizeObjectScope(
          "CATEGORY",
          [],
          [],
          scenes.value,
          totalObjectCount.value,
          categories.value
        );
  } finally {
    loading.value = false;
  }
}
function openProgress(id: string): void {
  progressBatchId.value = id;
  progressVisible.value = true;
}
async function confirmSubmit(trial: boolean): Promise<void> {
  if (disabled.value) return;
  const confirmed = await ElMessageBox.confirm(
    runConfirmationMessage(trial, form, originalScope),
    "执行确认",
    {
      type: "warning",
      confirmButtonText: trial ? "确认试跑" : "确认执行",
      cancelButtonText: "取消",
      distinguishCancelAndClose: true,
    },
  )
    .then(() => true)
    .catch(() => false);
  if (!confirmed) return;
  submitting.value = trial ? "trial" : "run";
  try {
    const request = buildRunRequest(form, originalScope);
    const response = trial ? await submitTrialRun(request) : await submitRun(request);
    const batchId = response.data || "";
    openProgress(batchId);
    emit("submitted", batchId);
  } finally {
    submitting.value = "";
  }
}
</script>
<style scoped>
.page {
  height: 100%;
  overflow: auto;
  padding: 20px;
  background: #f5f7fa;
}
.page header {
  margin-bottom: 14px;
}
.page h2 {
  margin: 5px 0;
}
.page header p {
  color: #7b8da0;
}
.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 24px;
}
.full {
  grid-column: 1/-1;
}
.page footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 14px;
  border-top: 1px solid #e3e9ef;
}
</style>
