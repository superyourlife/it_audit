<template>
  <div class="metric-purpose-panel">
    <div class="metric-layout">
      <aside class="side-panel">
        <div class="side-header">
          <strong>指标分类树</strong>
          <span>拖拽同级节点可排序</span>
        </div>
        <div class="side-body">
          <kui-tree
            class="metric-type-tree"
            :data="metricTypeTreeNodes"
            node-key="id"
            :props="treeProps"
            :current-node-key="selectedTypeId || ALL_METRIC_TYPES_TREE_ID"
            default-expand-all
            draggable
            highlight-current
            :expand-on-click-node="false"
            :allow-drag="allowMetricTypeDrag"
            :allow-drop="allowMetricTypeDrop"
            @node-click="handleMetricTypeNodeClick"
            @node-drop="handleMetricTypeDrop"
          >
            <template #default="{ data }">
              <div class="metric-tree-node">
                <span class="tree-node-label">{{ data.label }}</span>
                <small>{{ data.isRoot ? catalogMetrics.length : metricCountForType(data.id) }}</small>
                <span class="node-actions">
                  <button
                    v-if="data.isRoot"
                    type="button"
                    title="新增分类"
                    @click.stop="openTypeCreate()"
                  >＋</button>
                  <template v-else>
                    <button type="button" title="新增子分类" @click.stop="openTypeCreate(data.id)">＋</button>
                    <button type="button" title="编辑分类" @click.stop="openTypeEdit(data.metricType)">✎</button>
                    <button
                      type="button"
                      class="danger"
                      title="删除分类"
                      @click.stop="removeType(data.metricType)"
                    >×</button>
                  </template>
                </span>
              </div>
            </template>
          </kui-tree>
        </div>
      </aside>

      <section class="main-panel">
        <div class="panel-header">
          <strong>{{ selectedType?.typeName || "全部指标" }}</strong>
          <div class="query-actions">
            <kui-input v-model="keyword" clearable placeholder="名称/代码" @keyup.enter="query" />
            <kui-select
              v-model="metricStatusFilter"
              :options="stateOptions"
              value-key="value"
              label-key="label"
              placeholder="全部状态"
            />
            <kui-button @click="query">查询</kui-button>
            <kui-button @click="resetQuery">重置</kui-button>
            <kui-button
              :disabled="selectedMetrics.length === 0"
              @click="openBatchDataTest"
            >批量数据测试（{{ selectedMetrics.length }}）</kui-button>
            <kui-button type="primary" @click="openMetricCreate">
              ＋ 在当前分类新建指标
            </kui-button>
          </div>
        </div>

        <div class="panel-body">
          <kui-table
            v-loading="loading"
            :data="metricItems"
            height="100%"
            row-key="id"
            border
            @selection-change="handleMetricSelectionChange"
          >
            <kui-table-column type="selection" width="48" :selectable="canSelectMetric" />
            <kui-table-column prop="metricCode" label="指标代码" min-width="130" />
            <kui-table-column prop="metricName" label="指标名称" min-width="150" />
            <kui-table-column label="指标类型" width="90">
              <template #default="scope">
                {{ scope.row.sourceType === "FORMULA" ? "运算指标" : "固定指标" }}
              </template>
            </kui-table-column>
            <kui-table-column label="数据类型" width="90">
              <template #default="scope">{{ dataTypeText(scope.row.dataType) }}</template>
            </kui-table-column>
            <kui-table-column label="指标用途" width="110">
              <template #default="scope">{{ metricUsageText(scope.row.metricUsage) }}</template>
            </kui-table-column>
            <kui-table-column prop="typeName" label="指标分类" width="230" />
            <kui-table-column label="状态" width="90">
              <template #default="scope">
                <kui-tag :type="metricStatus(scope.row).tagType">
                  {{ metricStatus(scope.row).text }}
                </kui-tag>
              </template>
            </kui-table-column>
            <kui-table-column label="操作" width="80" fixed="right">
              <template #default="scope">
                <kui-button type="text" @click="openMetricEdit(scope.row)">编辑</kui-button>
              </template>
            </kui-table-column>
          </kui-table>

          <kui-pagination
            v-if="metricTotal > 0"
            :current-page="page"
            :page-size="pageSize"
            :total="metricTotal"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            class="pagination"
            @current-change="handlePageChange"
            @size-change="handlePageSizeChange"
          />
        </div>
      </section>
    </div>

    <metric-type-editor
      v-model="typeEditorVisible"
      :domain-id="domainId"
      :type-usage="metricUsage"
      :metric-types="metricTypes"
      :metric-type="editingType"
      :parent-id="newTypeParentId"
      @saved="handleTypeSaved"
    />
    <metric-editor
      v-model="metricEditorVisible"
      :domain-id="domainId"
      :metric-usage="metricUsage"
      :metric-types="metricTypes"
      :available-metrics="catalogMetrics"
      :type-id="selectedTypeId"
      :metric="editingMetric"
      @saved="handleMetricsChanged"
      @stale="handleMetricStale"
    />
    <metric-data-test-dialog
      v-model="dataTestVisible"
      :domain-id="domainId"
      :metrics="selectedMetrics"
      @verified="handleMetricsChanged"
    />
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, ref, watch } from "vue";
  import { ElMessage, ElMessageBox } from "element-plus";

  import {
    deleteMetricType,
    queryMetricTypes,
    sortMetricTypes,
    type TechRiskMetricType,
  } from "../api/metric-type";
  import {
    queryMetricById,
    queryMetricPage,
    queryMetrics,
    type TechRiskMetric,
    type TechRiskMetricDataType,
    type TechRiskMetricSingleUsage,
  } from "../api/metric";
  import {
    ALL_METRIC_TYPES_TREE_ID,
    buildMetricTypeSortItems,
    buildMetricPageQuery,
    buildMetricTypeTreeNodes,
    canDropMetricTypeAtSameLevel,
    getMetricTypeScopeIds,
    type MetricTypeDropType,
    type MetricTypeTreeNode,
  } from "../metric-management-view";
  import { metricStatus } from "../metric-verification-view";
  import { metricUsageText } from "../metric-usage";
  import MetricDataTestDialog from "./MetricDataTestDialog.vue";
  import MetricEditor from "./MetricEditor.vue";
  import MetricTypeEditor from "./MetricTypeEditor.vue";

  interface SelectOption {
    value: "" | "NORMAL" | "PENDING" | "OBSOLETE";
    label: string;
  }

  interface MetricTypeDragNode {
    data: MetricTypeTreeNode;
    parent?: MetricTypeDragNode;
    childNodes?: MetricTypeDragNode[];
  }

  const props = defineProps<{
    domainId: string;
    metricUsage: TechRiskMetricSingleUsage;
  }>();

  const metricUsage = computed(() => props.metricUsage);
  const metricTypes = ref<TechRiskMetricType[]>([]);
  const catalogMetrics = ref<TechRiskMetric[]>([]);
  const metricItems = ref<TechRiskMetric[]>([]);
  const metricTotal = ref(0);
  const selectedTypeId = ref("");
  const keyword = ref("");
  const appliedKeyword = ref("");
  const metricStatusFilter = ref<SelectOption["value"]>("");
  const appliedStatus = ref<SelectOption["value"]>("");
  const page = ref(1);
  const pageSize = ref(10);
  const loading = ref(false);
  const treeProps = { children: "children", label: "label" };
  const typeEditorVisible = ref(false);
  const metricEditorVisible = ref(false);
  const editingType = ref<TechRiskMetricType>();
  const editingMetric = ref<TechRiskMetric>();
  const newTypeParentId = ref<string>();
  const dataTestVisible = ref(false);
  const selectedMetrics = ref<TechRiskMetric[]>([]);
  const sortingMetricTypes = ref(false);
  let metricRequestSequence = 0;

  const stateOptions: SelectOption[] = [
    { value: "", label: "全部状态" },
    { value: "NORMAL", label: "正常" },
    { value: "PENDING", label: "待验证" },
    { value: "OBSOLETE", label: "已作废" },
  ];
  const metricTypeTreeNodes = computed(() => buildMetricTypeTreeNodes(metricTypes.value));
  const selectedType = computed(() =>
    metricTypes.value.find((item) => item.id === selectedTypeId.value),
  );
  function dataTypeText(type: TechRiskMetricDataType): string {
    return { NUMBER: "数值", STRING: "字符串", BOOLEAN: "布尔" }[type];
  }

  function metricCountForType(typeId: string): number {
    const scopeIds = getMetricTypeScopeIds(metricTypes.value, typeId);
    return catalogMetrics.value.filter((item) => scopeIds.includes(item.typeId)).length;
  }

  async function loadMetricTypes(): Promise<void> {
    metricTypes.value = (await queryMetricTypes({
      domainId: props.domainId,
      typeUsage: props.metricUsage,
    })).data || [];
    if (selectedTypeId.value && !metricTypes.value.some((item) => item.id === selectedTypeId.value)) {
      selectType("");
    }
  }

  async function loadMetrics(): Promise<void> {
    const requestSequence = ++metricRequestSequence;
    loading.value = true;
    try {
      const response = await queryMetricPage(buildMetricPageQuery({
        domainId: props.domainId,
        typeIds: selectedTypeId.value
          ? getMetricTypeScopeIds(metricTypes.value, selectedTypeId.value)
          : undefined,
        keyword: appliedKeyword.value,
        status: appliedStatus.value || undefined,
        usageMask: props.metricUsage,
        pageNum: page.value,
        pageSize: pageSize.value,
      }));
      if (requestSequence !== metricRequestSequence) return;
      metricItems.value = response.data || [];
      metricTotal.value = response.total || 0;
      selectedMetrics.value = [];
    } finally {
      if (requestSequence === metricRequestSequence) loading.value = false;
    }
  }

  async function loadMetricCatalog(): Promise<void> {
    catalogMetrics.value = (await queryMetrics({
      domainId: props.domainId,
      usageMask: props.metricUsage,
    })).data || [];
  }

  function selectType(typeId: string): void {
    selectedTypeId.value = typeId;
    page.value = 1;
    void loadMetrics();
  }

  function handleMetricTypeNodeClick(data: MetricTypeTreeNode): void {
    selectType(data.isRoot ? "" : data.id);
  }

  function allowMetricTypeDrag(node: MetricTypeDragNode): boolean {
    return !sortingMetricTypes.value && !node.data.isRoot;
  }

  function allowMetricTypeDrop(
    draggingNode: MetricTypeDragNode,
    dropNode: MetricTypeDragNode,
    dropType: MetricTypeDropType,
  ): boolean {
    if (draggingNode.data.isRoot || dropNode.data.isRoot) return false;
    const draggingType = draggingNode.data.metricType;
    const targetType = dropNode.data.metricType;
    return dropType !== "inner"
      && Boolean(draggingType && targetType
        && canDropMetricTypeAtSameLevel(draggingType, targetType, dropType));
  }

  async function handleMetricTypeDrop(
    draggingNode: MetricTypeDragNode,
    dropNode: MetricTypeDragNode,
    dropType: MetricTypeDropType,
  ): Promise<void> {
    if (!allowMetricTypeDrop(draggingNode, dropNode, dropType)) {
      await loadMetricTypes();
      return;
    }
    const siblings = (dropNode.parent?.childNodes || [])
      .map((node) => node.data.metricType)
      .filter((item): item is TechRiskMetricType => Boolean(item));
    if (siblings.length < 2) return;
    sortingMetricTypes.value = true;
    try {
      await sortMetricTypes({
        domainId: props.domainId,
        typeUsage: props.metricUsage,
        parentId: siblings[0].parentId || undefined,
        items: buildMetricTypeSortItems(siblings),
      });
      await loadMetricTypes();
      ElMessage.success("指标分类顺序已保存");
    } catch {
      await loadMetricTypes();
      ElMessage.error("指标分类排序失败，已恢复原顺序");
    } finally {
      sortingMetricTypes.value = false;
    }
  }

  function query(): void {
    appliedKeyword.value = keyword.value.trim();
    appliedStatus.value = metricStatusFilter.value;
    page.value = 1;
    void loadMetrics();
  }

  function resetQuery(): void {
    keyword.value = "";
    metricStatusFilter.value = "";
    appliedKeyword.value = "";
    appliedStatus.value = "";
    selectedTypeId.value = "";
    page.value = 1;
    void loadMetrics();
  }

  function handlePageChange(currentPage: number): void {
    page.value = currentPage;
    void loadMetrics();
  }

  function handlePageSizeChange(size: number): void {
    pageSize.value = size;
    page.value = 1;
    void loadMetrics();
  }

  function openTypeCreate(parentId?: string): void {
    editingType.value = undefined;
    newTypeParentId.value = parentId;
    typeEditorVisible.value = true;
  }

  function openTypeEdit(type: TechRiskMetricType): void {
    editingType.value = type;
    newTypeParentId.value = undefined;
    typeEditorVisible.value = true;
  }

  async function removeType(type: TechRiskMetricType): Promise<void> {
    await ElMessageBox.confirm(
      `确认删除指标分类“${type.typeName}”吗？仅未包含子分类和指标的分类可以删除。`,
      "删除指标分类",
    );
    await deleteMetricType({ id: type.id, revision: type.revision });
    ElMessage.success("指标分类已删除");
    if (selectedTypeId.value === type.id) selectedTypeId.value = "";
    await handleTypeSaved();
  }

  async function handleTypeSaved(): Promise<void> {
    await loadMetricTypes();
    await Promise.all([loadMetricCatalog(), loadMetrics()]);
  }

  function openMetricCreate(): void {
    if (!selectedTypeId.value) {
      ElMessage.warning("请先在左侧选择一个指标分类");
      return;
    }
    editingMetric.value = undefined;
    metricEditorVisible.value = true;
  }

  async function openMetricEdit(metric: TechRiskMetric): Promise<void> {
    const latest = (await queryMetricById(metric.id)).data;
    if (!latest) {
      ElMessage.warning("指标不存在或已被删除");
      await handleMetricsChanged();
      return;
    }
    editingMetric.value = latest;
    metricEditorVisible.value = true;
  }

  async function handleMetricStale(metricId: string): Promise<void> {
    await Promise.all([loadMetricCatalog(), loadMetrics()]);
    const latest = (await queryMetricById(metricId)).data;
    if (latest) editingMetric.value = latest;
    ElMessage.warning("指标数据已更新，已加载最新内容，请重新确认后保存");
  }

  async function handleMetricsChanged(): Promise<void> {
    await Promise.all([loadMetricCatalog(), loadMetrics()]);
  }

  function canSelectMetric(metric: TechRiskMetric): boolean {
    return metric.state === "1";
  }

  function handleMetricSelectionChange(metrics: TechRiskMetric[]): void {
    selectedMetrics.value = metrics;
  }

  function openBatchDataTest(): void {
    if (selectedMetrics.value.length === 0) {
      ElMessage.warning("请先选择需要测试的指标");
      return;
    }
    dataTestVisible.value = true;
  }

  async function loadAll(): Promise<void> {
    keyword.value = "";
    metricStatusFilter.value = "";
    appliedKeyword.value = "";
    appliedStatus.value = "";
    selectedTypeId.value = "";
    page.value = 1;
    await Promise.all([loadMetricTypes(), loadMetricCatalog()]);
    await loadMetrics();
  }

  watch(() => [props.domainId, props.metricUsage] as const, loadAll);
  onMounted(loadAll);
</script>

<style scoped>
  .metric-purpose-panel {
    display: flex;
    height: 100%;
    min-height: 0;
    flex-direction: column;
  }

  .side-header,
  .panel-header,
  .query-actions {
    display: flex;
    align-items: center;
  }

  .side-header,
  .panel-header {
    justify-content: space-between;
  }

  .side-header span {
    color: #7b8794;
    font-size: 12px;
  }

  .metric-layout {
    display: grid;
    min-height: 0;
    flex: 1;
    grid-template-columns: 230px minmax(0, 1fr);
    gap: 12px;
  }

  .side-panel,
  .main-panel {
    min-height: 0;
    border: 1px solid #dce3eb;
    border-radius: 4px;
    background: #fff;
    box-shadow: 0 1px 4px rgb(31 41 55 / 6%);
  }

  .side-panel,
  .main-panel {
    display: flex;
    flex-direction: column;
  }

  .side-header,
  .panel-header {
    min-height: 44px;
    padding: 8px 14px;
    border-bottom: 1px solid #dce3eb;
  }

  .side-body {
    min-height: 0;
    flex: 1;
    overflow: auto;
    padding: 10px 0;
  }

  .metric-tree-node {
    display: flex;
    width: 100%;
    min-height: 34px;
    align-items: center;
    gap: 6px;
    padding-right: 7px;
  }

  .tree-node-label {
    min-width: 0;
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .metric-tree-node small {
    color: #8a96a3;
  }

  :deep(.metric-type-tree .el-tree-node__content) {
    min-height: 34px;
  }

  .node-actions {
    display: none;
    align-items: center;
    gap: 2px;
  }

  :deep(.el-tree-node__content:hover) .node-actions,
  :deep(.is-current > .el-tree-node__content) .node-actions,
  .metric-tree-node:focus-within .node-actions {
    display: inline-flex;
  }

  .node-actions button {
    width: 24px;
    height: 24px;
    border: 0;
    background: transparent;
    color: #2a60a2;
    cursor: pointer;
  }

  .node-actions button.danger {
    color: #e34d59;
  }

  .query-actions {
    flex-wrap: wrap;
    justify-content: flex-end;
    gap: 8px;
  }

  .query-actions :deep(.el-input) {
    width: 150px;
  }

  .panel-body {
    display: grid;
    min-height: 0;
    flex: 1;
    grid-template-rows: minmax(0, 1fr) auto;
    padding: 14px;
  }

  .pagination {
    display: flex;
    justify-content: flex-end;
    padding: 12px 0 0;
  }

  @media (max-width: 960px) {
    .metric-layout {
      grid-template-columns: 1fr;
    }

    .panel-header {
      align-items: flex-start;
      flex-direction: column;
      gap: 8px;
    }
  }
</style>
