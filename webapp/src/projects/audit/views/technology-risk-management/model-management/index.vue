<template>
  <page-wrapper fixed-height content-full-height
    ><model-list
      v-if="state.view === 'list'"
      :models="models"
      :loading="loading"
      @open="handleOpen"
      @versions="openVersionManagement"
      @query="loadModels" /><model-editor
      v-else-if="state.view === 'editor'"
      :model-id="state.modelId"
      :domain-id="state.domainId"
      @back="handleBack"
      @created="handleCreated" /><manual-run
      v-else-if="state.view === 'manual'"
      :key="manualRunKey"
      :model-id="state.modelId"
      :rerun-payload="rerunPayload"
      @back="handleBack"
      @submitted="openBatch" /><schedule-management
      v-else-if="state.view === 'schedule'"
      :model-id="state.modelId"
      @back="handleBack"
      @logs="openScheduleLogs" /><run-batch-list
      v-else-if="state.view === 'batches'"
      :domain-id="state.domainId"
      :model-id="state.modelId"
      :schedule-id="state.scheduleId"
      @back="handleBack"
      @detail="openBatch" /><run-batch-detail
      v-else-if="state.view === 'batch'"
      :batch-id="state.batchId"
      @back="openBatches"
      @object="openObject"
      @rerun="openRerun" /><run-object-detail
      v-else
      :batch-id="state.batchId"
      :object-id="state.objectId"
      @back="openBatch(state.batchId)"
  />
    <model-version-dialog
      :visible="versionVisible"
      :versions="versions"
      :model-id="versionModelId"
      @close="versionVisible=false"
      @clone="cloneVersionDraft"
      @activate="activateVersion"
    />
  </page-wrapper>
</template>
<script setup lang="ts">
import { computed, onActivated, onDeactivated, onMounted, reactive, ref } from "vue";
import { onBeforeRouteUpdate, useRoute, useRouter } from "vue-router";
import ModelList from "./components/ModelList.vue";
import ModelEditor from "./components/ModelEditor.vue";
import ModelVersionDialog from "./components/ModelVersionDialog.vue";
import ManualRun from "./components/ManualRun.vue";
import ScheduleManagement from "./components/ScheduleManagement.vue";
import RunBatchList from "./components/RunBatchList.vue";
import RunBatchDetail from "./components/RunBatchDetail.vue";
import RunObjectDetail from "./components/RunObjectDetail.vue";
import { activateModelVersion, cloneModelDraft, queryModels, queryModelVersions } from "./api";
import type { RiskModel, TechRiskModelVersion, TechRiskRerunPayload } from "./types";
import { mutateModelVersionAndRefresh } from "./model-version-refresh";
import {
  consumeRerunNavigation,
  createRerunNavigation,
  type RerunNavigation,
} from "./rerun-navigation";
import {
  backToModelList,
  createModelManagementNavigationQuery,
  createModelManagementState,
  openModelView,
  syncModelManagementState,
  type ModelManagementView,
} from "./model-management-state";
const route = useRoute(),
  router = useRouter();
const state = reactive(createModelManagementState());
syncModelManagementState(state, route.query);
const models = ref<RiskModel[]>([]),
  loading = ref(false);
const versions = ref<TechRiskModelVersion[]>([]),
  versionVisible = ref(false),
  versionModelId = ref("");
const pendingRerunNavigation = ref<RerunNavigation>();
const rerunPayload = ref<TechRiskRerunPayload>();
const manualRunKey = computed(
  () => `manual:${state.modelId}:${rerunPayload.value?.scopeId || "ordinary"}`
);
let reactivationSyncRequired = false;
const activeQuery = ref<{ keyword?: string; status?: string }>({});
async function loadModels(
  query: { keyword?: string; status?: string } = activeQuery.value
): Promise<void> {
  activeQuery.value = { ...query };
  loading.value = true;
  try {
    models.value =
      (
        await queryModels({
          domainId: state.domainId || undefined,
          keyword: query.keyword,
          state: query.status as any,
        })
      ).data || [];
  } finally {
    loading.value = false;
  }
}
async function loadVersions(): Promise<void> {
  if (!versionModelId.value) {
    versions.value = [];
    return;
  }
  versions.value = (await queryModelVersions(versionModelId.value)).data || [];
}
async function openVersionManagement(modelId: string): Promise<void> {
  versionModelId.value = modelId;
  await loadVersions();
  versionVisible.value = true;
}
async function cloneVersionDraft(
  versionId: string,
  versionType: "MAJOR" | "MINOR"
): Promise<void> {
  await mutateModelVersionAndRefresh(
    async () => {
      await cloneModelDraft({
        modelId: versionModelId.value,
        sourceVersionId: versionId,
        versionType,
      });
    },
    loadVersions,
    () => loadModels(activeQuery.value)
  );
  versionVisible.value = false;
}
async function activateVersion(versionId: string): Promise<void> {
  await mutateModelVersionAndRefresh(
    async () => {
      await activateModelVersion({ modelId: versionModelId.value, versionId });
    },
    loadVersions,
    () => loadModels(activeQuery.value)
  );
}
function navigate(
  view: ModelManagementView,
  extra: Record<string, string | undefined> = {}
): void {
  void router.push({
    query: createModelManagementNavigationQuery(state, view, extra),
  });
}
function handleOpen(view: ModelManagementView, id: string, domainId?: string): void {
  clearRerunNavigation();
  openModelView(state, view, id, domainId);
  navigate(view);
}
function openRerun(payload: TechRiskRerunPayload): void {
  pendingRerunNavigation.value = createRerunNavigation(payload);
  rerunPayload.value = undefined;
  const targetState = {
    ...state,
    view: "manual" as const,
    modelId: payload.modelId,
    scheduleId: "",
  };
  void router.push({
    query: createModelManagementNavigationQuery(targetState, "manual"),
  });
}
function handleCreated(modelId: string): void {
  state.modelId = modelId;
  void router.replace({
    query: createModelManagementNavigationQuery(state, "editor", { modelId }),
  });
}
function handleBack(): void {
  clearRerunNavigation();
  backToModelList(state);
  void router.push({
    query: createModelManagementNavigationQuery(state, "list"),
  });
}
function openBatch(batchId: string): void {
  state.batchId = batchId;
  navigate("batch", { batchId });
}
function openBatches(): void {
  navigate("batches", { scheduleId: state.scheduleId || undefined });
}
function openObject(batchId: string, objectId: string): void {
  state.batchId = batchId;
  state.objectId = objectId;
  navigate("object", { batchId, objectId });
}
function openScheduleLogs(scheduleId: string): void {
  state.scheduleId = scheduleId;
  navigate("batches", { scheduleId });
}
function clearRerunNavigation(): void {
  pendingRerunNavigation.value = undefined;
  rerunPayload.value = undefined;
}
function consumePendingRerun(): void {
  const consumed = consumeRerunNavigation(
    pendingRerunNavigation.value,
    state.view,
    state.modelId
  );
  pendingRerunNavigation.value = consumed.pending;
  rerunPayload.value = consumed.payload;
}
onBeforeRouteUpdate((to) => {
  syncModelManagementState(state, to.query);
  consumePendingRerun();
  if (state.view === "list") void loadModels();
});
onDeactivated(() => {
  clearRerunNavigation();
  reactivationSyncRequired = true;
});
onActivated(() => {
  if (!reactivationSyncRequired) return;
  reactivationSyncRequired = false;
  clearRerunNavigation();
  syncModelManagementState(state, route.query);
  if (state.view === "list") void loadModels();
});
onMounted(() => {
  if (state.view === "list") void loadModels();
});
</script>
