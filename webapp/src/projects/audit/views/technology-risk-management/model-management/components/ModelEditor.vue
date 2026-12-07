<template>
  <section v-loading="loading" class="editor">
    <header class="heading"
      ><kui-button type="text" @click="emit('back')">← 返回模型管理</kui-button
      ><div
        ><h2>模型配置</h2><p>{{ editorSubtitle }}</p></div
      ><span class="spacer" /><kui-button @click="openVersions">版本管理</kui-button
      ><kui-button @click="openLogs">变更日志</kui-button></header
    >
    <div class="lifecycle"
      ><strong>版本生命周期</strong><span>编辑中草稿 → 校验通过 → 发布版本 → 激活运行 → 归档</span
      ><small
        >保存只更新草稿，发布生成不可变版本，发布后不会自动激活；手动执行与定时任务仅使用激活运行版本。</small
      ></div
    >
    <kui-card class="basic-card"
      ><kui-form label-position="top"
        ><div class="form-grid"
          ><kui-form-item label="模型名称" required class="span-2 model-name"
            ><kui-input v-model="draft.modelName" @change="invalidate" /></kui-form-item
          ><kui-form-item required class="third domain"
            ><template #label
              ><span>所属领域（必填）</span
              ><kui-tooltip
                content="领域决定下方可用的时间策略、评级标准和指标。"
                placement="top"
                trigger="hover"
                ><span class="field-help" tabindex="0">?</span></kui-tooltip
              ></template
            ><kui-select
              v-model="draft.domainId"
              :disabled="Boolean(modelId)"
              @change="handleDomainChange"
              ><kui-option
                v-for="domain in domains"
                :key="domain.id"
                :label="domain.domainName"
                :value="domain.id" /></kui-select></kui-form-item
          ><kui-form-item label="模型说明" class="span-2 model-desc"
            ><kui-input v-model="draft.modelDesc" @change="invalidate" /></kui-form-item
          ><kui-form-item label="评级标准" :required="hasScoreMetrics" class="third rating-standard"
            ><kui-select
              v-model="draft.ratingStandardId"
              :disabled="!hasScoreMetrics"
              clearable
              @change="invalidate"
              ><kui-option label="不评级" value="" /><kui-option
                v-for="option in ratings"
                :key="option.id"
                :label="resourceName(option)"
                :value="option.id" /></kui-select></kui-form-item
          ><kui-form-item required class="third time-strategy"
            ><template #label
              ><span>数据时间策略</span
              ><kui-tooltip
                content="数据时间策略的选择只影响模型默认值，手动执行时可另选策略。"
                placement="top"
                trigger="hover"
                ><span class="field-help" tabindex="0">?</span></kui-tooltip
              ></template
            ><kui-select v-model="draft.timeStrategyId" @change="invalidate"
              ><kui-option
                v-for="option in strategies"
                :key="option.id"
                :label="resourceName(option)"
                :value="option.id" /></kui-select></kui-form-item
          ><kui-form-item label="版本号" class="third version-no"
            ><kui-input :model-value="versionNoDisplay" disabled /></kui-form-item
          ><kui-form-item label="版本号名称" class="third version-name"
            ><kui-input
              v-model="draft.versionName"
              placeholder="如：2026半年报评估版"
              @change="invalidate" /></kui-form-item></div></kui-form
    ></kui-card>
    <summary-strategy-editor
      v-model="draft.summaryStrategyIds"
      :strategies="summaryStrategies"
      @change="invalidate"
    />
    <kui-tabs v-model="activePurposeTab" class="purpose-tabs"
      ><kui-tab-pane label="跑分指标设置" name="score"
        ><div class="config-layout"
          ><metric-pool-tree
            :metrics="scoreCatalog"
            :metric-types="scoreMetricTypes"
            :selected-ids="scoreMetrics.map((item) => item.metricId)"
            @toggle="toggleMetric" /><metric-rule-editor
            :metrics="scoreMetrics"
            :validated="draft.validated"
            :total-score="draft.totalScore"
            @update:total-score="draft.totalScore = $event"
            @remove="removeMetric"
            @change="invalidate" /></div></kui-tab-pane
      ><kui-tab-pane label="统计指标设置" name="stat"
        ><div class="config-layout"
          ><metric-pool-tree
            :metrics="statCatalog"
            :metric-types="statMetricTypes"
            :selected-ids="statMetrics.map((item) => item.metricId)"
            @toggle="toggleMetric" /><stat-metric-editor
            :metrics="statMetrics"
            @remove="removePurposeMetric"
            @change="invalidate" /></div></kui-tab-pane
    ></kui-tabs>
    <footer class="actions"
      ><kui-tag :type="draft.validated ? 'success' : 'warning'">{{
        draft.validated ? "已校验" : "待校验"
      }}</kui-tag
      ><span class="spacer" /><kui-button @click="validateOnServer">验证配置</kui-button
      ><kui-button :loading="saving" @click="save">保存草稿</kui-button
      ><kui-button type="primary" :disabled="!draft.validated || !draft.versionId" @click="publish"
        >发布版本</kui-button
      ></footer
    >
    <model-validation-dialog
      :visible="validationVisible"
      :result="validationResult"
      @close="validationVisible = false"
      @locate="locate"
    />
    <model-version-dialog
      :visible="versionVisible"
      :versions="versions"
      :model-id="draft.modelId"
      @close="versionVisible = false"
      @clone="cloneDraft"
      @activate="activateVersion"
    />
    <model-change-log-drawer :visible="logVisible" :logs="logs" @close="logVisible = false" />
    <version-type-dialog
      :visible="versionTypeVisible"
      description="当前模型没有编辑中草稿，请选择本次新草稿的版本升级方式。"
      @cancel="cancelVersionChoice"
      @select="selectVersionType"
    />
  </section>
</template>
<script setup lang="ts">
  import { computed, onMounted, reactive, ref } from "vue";
  import {
    addModel,
    activateModelVersion,
    cloneModelDraft,
    publishModel,
    queryModelChangeLogs,
    queryModelDomains,
    queryModelDraft,
    queryModelMetrics,
    queryModelMetricTypes,
    queryModelRatingStandards,
    queryModelTimeStrategies,
    queryModelVersionDetail,
    queryModelVersions,
    querySummaryStrategies,
    saveModelDraft,
    validateModelDraftByServer,
  } from "../api";
  import type {
    TechRiskDomainOption,
    TechRiskModelChangeLog,
    TechRiskModelDraft,
    TechRiskModelMetricDraft,
    TechRiskModelVersion,
    TechRiskResourceOption,
    TechRiskSummaryStrategy,
    TechRiskValidationResult,
  } from "../types";
  import MetricPoolTree from "./MetricPoolTree.vue";
  import MetricRuleEditor from "./MetricRuleEditor.vue";
  import StatMetricEditor from "./StatMetricEditor.vue";
  import SummaryStrategyEditor from "./SummaryStrategyEditor.vue";
  import ModelValidationDialog from "./ModelValidationDialog.vue";
  import ModelVersionDialog from "./ModelVersionDialog.vue";
  import ModelChangeLogDrawer from "./ModelChangeLogDrawer.vue";
  import VersionTypeDialog from "./VersionTypeDialog.vue";
  import { validateModelConfiguration } from "../model-validation";
  import { needsVersionTypeChoice } from "../version-draft-policy";
  import { normalizeDraftForEdit, normalizeDraftForSave } from "../draft-normalization";
  import { buildDraftFromVersion, selectLatestVersion } from "../version-history";
  import {
    createScoreMetric,
    createStatMetric,
    nextStatSortNo,
    splitMetricsByPurpose,
  } from "../model-purpose-tabs";
  import { buildMetricTree, flattenMetricTree } from "../metric-tree";
  const props = defineProps<{ modelId: string; domainId: string }>();
  const emit = defineEmits<{ back: []; created: [modelId: string] }>();
  const emptyDraft = (): TechRiskModelDraft => ({
    modelId: "",
    modelName: "",
    modelCode: "",
    domainId: props.domainId,
    versionNo: "v1.0",
    versionName: "",
    timeStrategyId: "",
    ratingStandardId: "",
    totalScore: 100,
    validated: false,
    summaryStrategyIds: [],
    metrics: [],
  });
  const draft = reactive<TechRiskModelDraft>(emptyDraft());
  const domains = ref<TechRiskDomainOption[]>([]),
    scoreCatalog = ref<TechRiskModelMetricDraft[]>([]),
    statCatalog = ref<TechRiskModelMetricDraft[]>([]),
    scoreMetricTypes = ref<Array<{ id: string; parentId?: string; typeName: string }>>([]),
    statMetricTypes = ref<Array<{ id: string; parentId?: string; typeName: string }>>([]),
    strategies = ref<TechRiskResourceOption[]>([]),
    ratings = ref<TechRiskResourceOption[]>([]),
    summaryStrategies = ref<TechRiskSummaryStrategy[]>([]),
    versions = ref<TechRiskModelVersion[]>([]),
    logs = ref<TechRiskModelChangeLog[]>([]);
  const activePurposeTab = ref<"score" | "stat">("score");
  const loading = ref(false),
    saving = ref(false),
    validationVisible = ref(false),
    versionVisible = ref(false),
    logVisible = ref(false),
    versionTypeVisible = ref(false),
    loadedDomainId = ref(""),
    sourceVersionId = ref(""),
    sourceVersionNo = ref("");
  const validationResult = ref<TechRiskValidationResult>();
  const scoreMetrics = computed(() => splitMetricsByPurpose(draft.metrics).scoreMetrics);
  const statMetrics = computed(() => splitMetricsByPurpose(draft.metrics).statMetrics);
  const hasScoreMetrics = computed(() => scoreMetrics.value.length > 0);
  const editorSubtitle = computed(() =>
    sourceVersionId.value
      ? `${draft.modelName} · 基于 ${sourceVersionNo.value} 待创建草稿（保存时选择版本升级方式）`
      : `${draft.modelName || "新建模型"} · 编辑中草稿 ${draft.versionNo || "v1.0"}（${draft.validated ? "校验通过" : "待校验"}）`,
  );
  const versionNoDisplay = computed(() =>
    sourceVersionId.value
      ? `基于 ${sourceVersionNo.value}，保存时生成`
      : draft.versionNo || "首次保存生成 v1.0",
  );
  onMounted(load);
  async function load(): Promise<void> {
    loading.value = true;
    try {
      domains.value = (await queryModelDomains()).data || [];
      if (props.modelId) await loadDraftOrLatestVersion(props.modelId);
      if (draft.domainId) {
        loadedDomainId.value = draft.domainId;
        await loadResources(draft.domainId);
      }
    } finally {
      loading.value = false;
    }
  }
  async function loadDraftOrLatestVersion(modelId: string): Promise<void> {
    const queried = normalizeDraftForEdit((await queryModelDraft(modelId)).data);
    sourceVersionId.value = "";
    sourceVersionNo.value = "";
    if (queried.versionId) {
      Object.assign(draft, queried);
      return;
    }
    versions.value = (await queryModelVersions(modelId)).data || [];
    const latest = selectLatestVersion(versions.value);
    if (!latest) {
      Object.assign(draft, queried);
      return;
    }
    const detail = (await queryModelVersionDetail(modelId, latest.id)).data;
    sourceVersionId.value = latest.id;
    sourceVersionNo.value = latest.versionNo;
    Object.assign(draft, buildDraftFromVersion(detail));
  }
  async function loadResources(domainId: string): Promise<void> {
    const [
      scoreResult,
      statResult,
      scoreTypeResult,
      statTypeResult,
      strategyResult,
      ratingResult,
      summaryStrategyResult,
    ] = await Promise.all([
      queryModelMetrics(domainId, 1),
      queryModelMetrics(domainId, 2),
      queryModelMetricTypes(domainId, 1),
      queryModelMetricTypes(domainId, 2),
      queryModelTimeStrategies(domainId),
      queryModelRatingStandards(domainId),
      querySummaryStrategies(domainId),
    ]);
    scoreMetricTypes.value = scoreTypeResult.data || [];
    statMetricTypes.value = statTypeResult.data || [];
    const scoreTypeMap = new Map(scoreMetricTypes.value.map((type) => [type.id, type]));
    const statTypeMap = new Map(statMetricTypes.value.map((type) => [type.id, type]));
    const typePath = (
      typeId: string | undefined,
      typeMap: Map<string, { id: string; parentId?: string; typeName: string }>,
    ): string => {
      const names: string[] = [];
      let current = typeId ? typeMap.get(typeId) : undefined;
      while (current) {
        names.unshift(current.typeName);
        current = current.parentId ? typeMap.get(current.parentId) : undefined;
      }
      return names.join(" / ");
    };
    const mapCatalog = (
      rows: any[],
      usage: 1 | 2,
      typeMap: Map<string, { id: string; parentId?: string; typeName: string }>,
    ): TechRiskModelMetricDraft[] =>
      rows.map((metric: any) => ({
        metricId: metric.id || metric.metricId,
        typeId: metric.typeId,
        typeName: metric.typeName,
        metricCode: metric.metricCode,
        metricName: metric.metricName,
        categoryName: typePath(metric.typeId, typeMap) || metric.typeName || "",
        dataType: metric.dataType || "NUMBER",
        formulaContent: metric.formulaContent,
        metricUsage: usage,
        weightValue: 10,
        sortNo: 0,
        emptyEnabled: true,
        emptyScore: 0,
        emptyVeto: false,
        rules: [],
      }));
    scoreCatalog.value = sortCatalogByCategory(
      mapCatalog(scoreResult.data || [], 1, scoreTypeMap),
      scoreMetricTypes.value,
    );
    statCatalog.value = sortCatalogByCategory(
      mapCatalog(statResult.data || [], 2, statTypeMap),
      statMetricTypes.value,
    );
    const allCatalog = [...scoreCatalog.value, ...statCatalog.value];
    draft.metrics = sortMetricsByCatalog(
      draft.metrics.map((metric) => ({
        ...allCatalog.find(
          (item) => item.metricId === metric.metricId && item.metricUsage === metric.metricUsage,
        ),
        ...metric,
        categoryName:
          allCatalog.find(
            (item) => item.metricId === metric.metricId && item.metricUsage === metric.metricUsage,
          )?.categoryName || metric.categoryName,
      })),
    );
    strategies.value = (strategyResult.data || []) as TechRiskResourceOption[];
    ratings.value = (ratingResult.data || []) as TechRiskResourceOption[];
    summaryStrategies.value = summaryStrategyResult.data || [];
    if (!hasScoreMetrics.value) draft.ratingStandardId = "";
  }
  function sortCatalogByCategory(
    catalog: TechRiskModelMetricDraft[],
    types: Array<{ id: string; parentId?: string; typeName: string; sortNo?: number }>,
  ): TechRiskModelMetricDraft[] {
    const order = new Map(
      flattenMetricTree(buildMetricTree(types, catalog)).map((metric, index) => [
        metric.metricId,
        index,
      ]),
    );
    return [...catalog].sort(
      (left, right) =>
        (order.get(left.metricId) ?? Number.MAX_SAFE_INTEGER) -
        (order.get(right.metricId) ?? Number.MAX_SAFE_INTEGER),
    );
  }
  function sortMetricsByCatalog(metrics: TechRiskModelMetricDraft[]): TechRiskModelMetricDraft[] {
    const order = new Map(
      [...scoreCatalog.value, ...statCatalog.value].map((metric, index) => [
        `${metric.metricUsage}-${metric.metricId}`,
        index,
      ]),
    );
    return [...metrics].sort(
      (left, right) =>
        (order.get(`${left.metricUsage}-${left.metricId}`) ?? Number.MAX_SAFE_INTEGER) -
        (order.get(`${right.metricUsage}-${right.metricId}`) ?? Number.MAX_SAFE_INTEGER),
    );
  }
  function resourceName(option: any): string {
    return option.name || option.strategyName || option.standardName || option.id;
  }
  async function handleDomainChange(domainId: string): Promise<void> {
    if (loading.value || domainId === loadedDomainId.value) return;
    if (
      draft.metrics.length &&
      !window.confirm("切换领域会清空已选指标、评分规则、评级标准和汇总策略，是否继续？")
    ) {
      draft.domainId = loadedDomainId.value;
      return;
    }
    draft.metrics = [];
    draft.summaryStrategyIds = [];
    draft.ratingStandardId = "";
    draft.timeStrategyId = "";
    loadedDomainId.value = domainId;
    invalidate();
    await loadResources(domainId);
  }
  function toggleMetric(metric: TechRiskModelMetricDraft): void {
    const usage = metric.metricUsage;
    const index = draft.metrics.findIndex(
      (item) => item.metricId === metric.metricId && item.metricUsage === usage,
    );
    if (index >= 0) draft.metrics.splice(index, 1);
    else {
      const selected = usage === 1 ? scoreMetrics.value : statMetrics.value;
      const created =
        usage === 1
          ? createScoreMetric(metric)
          : createStatMetric(metric, nextStatSortNo(selected));
      draft.metrics = sortMetricsByCatalog([...draft.metrics, created]);
      if (usage === 1 && selected.length === 0) draft.totalScore = 100;
    }
    invalidate();
  }
  function removeMetric(metricId: string): void {
    removePurposeMetric(metricId, 1);
  }
  function removePurposeMetric(metricId: string, usage: 1 | 2): void {
    draft.metrics = draft.metrics.filter(
      (metric) => !(metric.metricId === metricId && metric.metricUsage === usage),
    );
    if (usage === 1 && !scoreMetrics.value.length) draft.ratingStandardId = "";
    invalidate();
  }
  function invalidate(): void {
    draft.validated = false;
  }
  function normalizeDraft(): TechRiskModelDraft {
    return normalizeDraftForSave(draft);
  }
  async function save(): Promise<void> {
    if (draft.modelId && !draft.versionId) {
      versions.value = (await queryModelVersions(draft.modelId)).data || [];
      if (needsVersionTypeChoice(draft, versions.value)) {
        versionTypeVisible.value = true;
        return;
      }
    }
    await persistDraft(draft.versionType || "MINOR");
  }
  async function persistDraft(versionType: "MAJOR" | "MINOR"): Promise<void> {
    saving.value = true;
    try {
      draft.versionType = versionType;
      if (!draft.modelId) {
        draft.modelCode = draft.modelCode || `MODEL_${Date.now()}`;
        draft.modelId =
          (
            await addModel({
              domainId: draft.domainId,
              modelName: draft.modelName,
              modelCode: draft.modelCode,
              modelDesc: draft.modelDesc,
            })
          ).data || "";
        emit("created", draft.modelId);
      }
      if (!draft.versionId && sourceVersionId.value) {
        draft.versionId =
          (
            await cloneModelDraft({
              modelId: draft.modelId,
              sourceVersionId: sourceVersionId.value,
              versionType,
            })
          ).data || undefined;
      }
      await saveModelDraft(normalizeDraft());
      sourceVersionId.value = "";
      sourceVersionNo.value = "";
      Object.assign(draft, normalizeDraftForEdit((await queryModelDraft(draft.modelId)).data));
    } finally {
      saving.value = false;
    }
  }
  function cancelVersionChoice(): void {
    versionTypeVisible.value = false;
  }
  async function selectVersionType(type: "MAJOR" | "MINOR"): Promise<void> {
    versionTypeVisible.value = false;
    await persistDraft(type);
  }
  async function validateOnServer(): Promise<void> {
    const local = validateModelConfiguration(normalizeDraft());
    if (!local.valid) {
      validationResult.value = local;
      draft.validated = false;
      validationVisible.value = true;
      return;
    }
    if (!draft.versionId) {
      validationResult.value = {
        valid: false,
        errors: [
          { code: "DRAFT_NOT_SAVED", message: "请先保存草稿，再执行服务器校验", severity: "ERROR" },
        ],
        warnings: [],
      };
      validationVisible.value = true;
      return;
    }
    validationResult.value = (
      await validateModelDraftByServer({ modelId: draft.modelId, versionId: draft.versionId })
    ).data;
    draft.validated = Boolean(validationResult.value?.valid);
    validationVisible.value = true;
  }
  async function publish(): Promise<void> {
    if (!draft.versionId) return;
    await publishModel({ modelId: draft.modelId, versionId: draft.versionId });
    await load();
  }
  async function openVersions(): Promise<void> {
    if (!draft.modelId) return;
    versions.value = (await queryModelVersions(draft.modelId)).data || [];
    versionVisible.value = true;
  }
  async function openLogs(): Promise<void> {
    if (!draft.modelId) return;
    logs.value = (await queryModelChangeLogs(draft.modelId)).data || [];
    logVisible.value = true;
  }
  async function cloneDraft(versionId: string, versionType: "MAJOR" | "MINOR"): Promise<void> {
    await cloneModelDraft({ modelId: draft.modelId, sourceVersionId: versionId, versionType });
    versionVisible.value = false;
    sourceVersionId.value = "";
    sourceVersionNo.value = "";
    Object.assign(draft, normalizeDraftForEdit((await queryModelDraft(draft.modelId)).data));
  }
  async function activateVersion(versionId: string): Promise<void> {
    await activateModelVersion({ modelId: draft.modelId, versionId });
    await openVersions();
  }
  function locate(target: string): void {
    validationVisible.value = false;
    const id = target.startsWith("metric:") ? target.slice(7) : "";
    if (id)
      document
        .querySelector(`[data-metric-id="${id}"]`)
        ?.scrollIntoView({ behavior: "smooth", block: "center" });
  }
</script>
<style scoped>
  .editor {
    height: 100%;
    overflow: auto;
    padding: 14px;
    background: #f4f6f9;
    color: #28394b;
  }
  .heading {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 10px;
  }
  .heading h2,
  .heading p {
    margin: 0;
  }
  .heading h2 {
    font-size: 20px;
  }
  .heading p {
    margin-top: 5px;
    color: #53667a;
  }
  .spacer {
    flex: 1;
  }
  .lifecycle {
    display: flex;
    align-items: center;
    gap: 14px;
    min-height: 44px;
    padding: 0 14px;
    margin-bottom: 12px;
    border: 1px solid #cfe0f4;
    border-radius: 3px;
    background: #f3f8fe;
    color: #315f89;
  }
  .lifecycle small {
    color: #667589;
  }
  .basic-card {
    margin-bottom: 12px;
  }
  .basic-card :deep(.kui-card__body) {
    padding: 14px;
  }
  .basic-card :deep(.kui-form) {
    width: 100%;
  }
  .form-grid {
    width: 100%;
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 0 22px;
  }
  .form-grid .span-2 {
    grid-column: span 2;
  }
  .form-grid :deep(.kui-form-item) {
    min-width: 0;
    margin-bottom: 12px;
  }
  .form-grid :deep(.kui-form-item__content) {
    min-width: 0;
  }
  .form-grid :deep(.kui-input) {
    width: 100%;
  }
  .form-grid :deep(.kui-input__wrapper) {
    width: 100%;
  }
  .form-grid :deep(.kui-select) {
    width: 100%;
  }
  .field-help {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 15px;
    height: 15px;
    margin-left: 5px;
    border: 1px solid #8a98a8;
    border-radius: 50%;
    color: #748397;
    font-size: 11px;
    font-weight: 600;
    line-height: 1;
    cursor: help;
    vertical-align: 1px;
  }
  .field-help:hover,
  .field-help:focus {
    border-color: #2469ad;
    color: #2469ad;
    outline: none;
  }
  .config-layout {
    display: grid;
    grid-template-columns: 380px minmax(0, 1fr);
    gap: 12px;
  }
  .actions {
    position: sticky;
    z-index: 3;
    bottom: 0;
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 18px;
    background: #fff;
    border-top: 1px solid #e2e8ef;
    box-shadow: 0 -3px 12px rgba(31, 53, 76, 0.08);
  }
  @media (max-width: 1100px) {
    .config-layout,
    .form-grid {
      grid-template-columns: 1fr;
    }
    .form-grid .span-2 {
      grid-column: auto;
    }
    .lifecycle {
      align-items: flex-start;
      flex-direction: column;
      padding: 10px;
    }
  }
</style>
