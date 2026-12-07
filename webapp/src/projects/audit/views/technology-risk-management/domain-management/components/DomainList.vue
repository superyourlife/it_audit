<template>
  <div class="domain-list-view">
    <header class="prototype-page-header">
      <div>
        <h2>领域管理</h2>
        <p>每个领域独立维护对象、指标、时间口径与评级标准</p>
      </div>
      <kui-button type="primary" @click="openCreate">＋ 新建领域</kui-button>
    </header>

    <div v-loading="loading" class="domain-grid">
      <article
        v-for="domain in domainCards"
        :key="domain.id"
        class="domain-card"
        :class="{ 'is-disabled': domain.state === '0' }"
      >
        <div class="domain-card-top">
          <span class="domain-icon">◫</span>
          <div class="domain-card-heading">
            <div class="domain-title-row">
              <h3>{{ domain.domainName }}</h3>
              <kui-tag :type="domain.state === '1' ? 'success' : 'warning'">
                {{ domain.state === "1" ? "启用" : "停用" }}
              </kui-tag>
            </div>
            <p>{{ domain.domainDesc || "暂无领域说明" }}</p>
          </div>
        </div>

        <div class="domain-stats">
          <span
            ><strong>{{ domain.objectCount || 0 }}</strong> 对象</span
          >
          <span
            ><strong>{{ domain.scoreMetricCount || 0 }}</strong> 跑分指标</span
          >
          <span
            ><strong>{{ domain.statMetricCount || 0 }}</strong> 统计指标</span
          >
          <span
            ><strong>{{ domain.strategyCount || 0 }}</strong> 策略</span
          >
          <span
            ><strong>{{ domain.ratingCount || 0 }}</strong> 评级</span
          >
          <span
            ><strong>{{ domain.modelCount || 0 }}</strong> 模型</span
          >
        </div>

        <div class="domain-completeness">
          <span class="completeness-title">
            配置完整度 <strong>{{ domain.completeness.percent }}%</strong>
          </span>
          <div class="completeness-progress">
            <span :style="{ width: `${domain.completeness.percent}%` }"></span>
          </div>
        </div>

        <footer class="domain-actions">
          <kui-button type="text" @click="emit('enter', domain.id)">进入领域</kui-button>
          <kui-button type="text" @click="openEdit(domain)">编辑</kui-button>
          <kui-button type="text" @click="openStatusConfirm(domain)">
            {{ domain.state === "1" ? "停用领域" : "启用领域" }}
          </kui-button>
          <kui-button type="text" class="danger-action" @click="openDeleteConfirm(domain)">
            删除
          </kui-button>
        </footer>
      </article>

      <div v-if="!loading && domains.length === 0" class="domain-empty">
        <kui-empty description="暂无领域">
          <kui-button type="primary" @click="openCreate">新建领域</kui-button>
        </kui-empty>
      </div>
    </div>

    <domain-editor v-model="editorVisible" :domain="editingDomain" @saved="loadDomains" />

    <kui-dialog
      v-model="actionDialogVisible"
      :title="actionDialog?.title || ''"
      width="480px"
      :close-on-click-modal="!actionSubmitting"
      :close-on-press-escape="!actionSubmitting"
      destroy-on-close
    >
      <template v-if="actionDialog">
        <div :class="{ 'relation-callout': actionDialog.kind === 'delete-blocked' }">
          <strong v-if="actionDialog.kind === 'delete-blocked'">{{ actionDialog.message }}</strong>
          <p v-else class="dialog-message">{{ actionDialog.message }}</p>
          <p v-if="actionDialog.detail" class="dialog-detail">{{ actionDialog.detail }}</p>
        </div>
      </template>

      <template #footer>
        <div class="dialog-actions">
          <kui-button
            v-if="actionDialog?.kind !== 'delete-blocked'"
            :disabled="actionSubmitting"
            @click="closeActionDialog"
          >
            取消
          </kui-button>
          <kui-button
            :type="actionDialog?.kind === 'delete-confirm' ? 'danger' : 'primary'"
            :loading="actionSubmitting"
            @click="confirmAction"
          >
            {{ actionDialog?.kind === "delete-blocked" ? "我知道了" : "确认" }}
          </kui-button>
        </div>
      </template>
    </kui-dialog>
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, ref } from "vue";
  import { ElMessage } from "element-plus";

  import { deleteDomain, modifyDomain, queryDomains, type TechRiskDomain } from "../api";
  import {
    createDomainDeletePrompt,
    createDomainStatusPrompt,
    type DomainDeletePrompt,
    type DomainStatusPrompt,
  } from "../domain-card-view";
  import { calculateDomainCompleteness, type DomainCompleteness } from "../domain-completeness";
  import DomainEditor from "./DomainEditor.vue";

  const emit = defineEmits<{
    (event: "enter", domainId: string): void;
  }>();

  const domains = ref<TechRiskDomain[]>([]);
  const loading = ref(false);
  const editorVisible = ref(false);
  const editingDomain = ref<TechRiskDomain>();
  const actionDialogVisible = ref(false);
  const actionSubmitting = ref(false);

  type DomainActionKind = "status" | "delete-blocked" | "delete-confirm";

  interface DomainActionDialog {
    kind: DomainActionKind;
    domain: TechRiskDomain;
    title: string;
    message: string;
    detail: string;
    targetState?: "0" | "1";
  }

  const actionDialog = ref<DomainActionDialog>();

  interface DomainCardView extends TechRiskDomain {
    completeness: DomainCompleteness;
  }

  const domainCards = computed<DomainCardView[]>(() =>
    domains.value.map((domain) => ({
      ...domain,
      completeness: calculateDomainCompleteness(domain),
    })),
  );

  async function loadDomains(): Promise<void> {
    loading.value = true;
    try {
      domains.value = (await queryDomains()).data || [];
    } finally {
      loading.value = false;
    }
  }

  function openCreate(): void {
    editingDomain.value = undefined;
    editorVisible.value = true;
  }

  function openEdit(domain: TechRiskDomain): void {
    editingDomain.value = domain;
    editorVisible.value = true;
  }

  function showActionDialog(dialog: DomainActionDialog): void {
    actionDialog.value = dialog;
    actionDialogVisible.value = true;
  }

  function openStatusConfirm(domain: TechRiskDomain): void {
    const prompt: DomainStatusPrompt = createDomainStatusPrompt(domain);
    showActionDialog({
      kind: "status",
      domain,
      ...prompt,
    });
  }

  function openDeleteConfirm(domain: TechRiskDomain): void {
    const prompt: DomainDeletePrompt = createDomainDeletePrompt(domain);
    showActionDialog({
      kind: prompt.blocked ? "delete-blocked" : "delete-confirm",
      domain,
      title: prompt.title,
      message: prompt.message,
      detail: prompt.detail,
    });
  }

  function closeActionDialog(): void {
    if (actionSubmitting.value) return;
    actionDialogVisible.value = false;
  }

  async function confirmAction(): Promise<void> {
    const dialog = actionDialog.value;
    if (!dialog || dialog.kind === "delete-blocked") {
      closeActionDialog();
      return;
    }

    actionSubmitting.value = true;
    try {
      if (dialog.kind === "status" && dialog.targetState) {
        await modifyDomain({
          id: dialog.domain.id,
          domainName: dialog.domain.domainName,
          domainCode: dialog.domain.domainCode,
          domainDesc: dialog.domain.domainDesc,
          defaultTimeStrategyId: dialog.domain.defaultTimeStrategyId,
          state: dialog.targetState,
          revision: dialog.domain.revision,
        });
        ElMessage.success(`领域已${dialog.targetState === "0" ? "停用" : "启用"}`);
      } else {
        await deleteDomain({ id: dialog.domain.id, revision: dialog.domain.revision });
        ElMessage.success("空领域已删除");
      }
      actionDialogVisible.value = false;
      await loadDomains();
    } finally {
      actionSubmitting.value = false;
    }
  }

  onMounted(loadDomains);
</script>

<style scoped>
  .prototype-page-header,
  .domain-title-row,
  .domain-actions {
    display: flex;
    align-items: center;
  }

  .domain-completeness {
    display: grid;
    grid-template-columns: auto minmax(0, 1fr);
    align-items: center;
    gap: 12px;
    margin-top: 12px;
  }

  .completeness-title {
    color: #303844;
    white-space: nowrap;
  }

  .completeness-title strong {
    color: #202731;
  }

  .completeness-progress {
    overflow: hidden;
    height: 7px;
    border-radius: 6px;
    background: #e8edf3;
  }

  .completeness-progress span {
    display: block;
    height: 100%;
    border-radius: 6px;
    background: #2a60a2;
  }

  .prototype-page-header {
    justify-content: space-between;
    margin-bottom: 18px;
  }

  .prototype-page-header h2 {
    margin: 0 0 6px;
    color: #1f2937;
    font-size: 20px;
  }

  .prototype-page-header p {
    margin: 0;
    color: #7b8794;
  }

  .domain-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 14px;
    min-height: 260px;
  }

  .domain-card {
    border: 1px solid #dce3eb;
    border-top: 3px solid #2a60a2;
    border-radius: 5px;
    background: #fff;
    box-shadow: 0 2px 8px rgb(31 41 55 / 5%);
    padding: 18px;
  }

  .domain-card.is-disabled {
    background: #f7f8fa;
    filter: saturate(0.5);
  }

  .domain-card-top {
    display: flex;
    gap: 14px;
  }

  .domain-icon {
    display: grid;
    width: 42px;
    height: 42px;
    flex: none;
    place-items: center;
    border-radius: 5px;
    background: #edf4fc;
    color: #2a60a2;
    font-size: 22px;
  }

  .domain-card-heading {
    min-width: 0;
    flex: 1;
  }

  .domain-title-row {
    justify-content: flex-start;
    gap: 8px;
  }

  .domain-title-row h3 {
    overflow: hidden;
    margin: 0;
    font-size: 16px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .domain-card-heading p {
    color: #7b8794;
  }

  .domain-card-heading p {
    margin: 7px 0 0;
    line-height: 1.7;
  }

  .domain-stats {
    display: flex;
    justify-content: space-between;
    margin-top: 15px;
    padding: 15px 0;
    border-top: 1px dashed #dce3eb;
    border-bottom: 1px dashed #dce3eb;
    color: #687585;
  }

  .domain-stats strong {
    color: #27384c;
  }

  .domain-actions {
    justify-content: flex-end;
    padding-top: 12px;
  }

  .danger-action {
    color: #e34d59;
  }

  .domain-empty {
    grid-column: 1 / -1;
    padding: 48px;
    border: 1px solid #dce3eb;
    border-radius: 6px;
    background: #fff;
  }

  .dialog-message,
  .dialog-detail {
    margin: 0;
    line-height: 1.7;
  }

  .dialog-detail {
    margin-top: 8px;
    color: #8a94a2;
  }

  .relation-callout {
    padding: 12px 14px;
    border: 1px solid #f1b6b6;
    border-radius: 4px;
    background: #fff4f4;
    color: #983434;
  }

  .relation-callout .dialog-detail {
    color: #983434;
  }

  .dialog-actions {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
  }

  @media (max-width: 1180px) {
    .domain-grid {
      grid-template-columns: repeat(2, minmax(280px, 1fr));
    }
  }

  @media (max-width: 700px) {
    .domain-grid {
      grid-template-columns: 1fr;
    }

    .domain-stats {
      flex-direction: column;
      gap: 7px;
    }
  }
</style>
