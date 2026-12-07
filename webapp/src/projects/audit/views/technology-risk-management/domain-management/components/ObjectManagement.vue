<template>
  <div class="object-management-view">
    <header class="prototype-page-header">
      <div>
        <div class="page-title">
          <h2>对象管理</h2>
          <kui-tooltip
            content="对象分类是领域内相对稳定的组织结构；场景是面向建模或监测的可复用对象集合，可跨分类选取对象。场景不会改变对象所属分类，模型执行时可按分类、场景、上传名单或全量对象选择范围。"
            placement="right"
          >
            <span class="title-help-icon" tabindex="0" aria-label="对象分类与场景有什么区别"
              >ⓘ</span
            >
          </kui-tooltip>
        </div>
        <p> {{ domainName }} · 左侧可在对象分类与场景管理之间切换，点击分类/场景过滤右侧对象 </p>
      </div>
      <div class="header-actions">
        <kui-button @click="emit('back')">返回领域</kui-button>
        <kui-button @click="openSyncDialog">↻ 同步对象</kui-button>
        <kui-button type="primary" @click="openObjectCreate">＋ 手动创建对象</kui-button>
      </div>
    </header>

    <div class="object-layout">
      <div class="left-column">
        <div class="side-switch">
          <button :class="{ active: sideMode === 'category' }" @click="setSideMode('category')">
            对象分类
          </button>
          <button :class="{ active: sideMode === 'scene' }" @click="setSideMode('scene')">
            场景管理
          </button>
        </div>

        <aside v-if="sideMode === 'category'" class="side-panel category-panel">
          <div class="side-header">
            <strong>对象分类树</strong>
            <span>悬停节点可维护分类</span>
          </div>
          <div class="side-body">
            <kui-tree
              class="category-tree"
              :data="categoryTreeNodes"
              node-key="id"
              :props="treeProps"
              :current-node-key="selectedCategoryId || ALL_CATEGORIES_TREE_ID"
              default-expand-all
              highlight-current
              :expand-on-click-node="false"
              @node-click="handleCategoryNodeClick"
            >
              <template #default="{ data }">
                <div class="category-tree-node">
                  <span class="tree-node-label">{{ data.label }}</span>
                  <small v-if="data.isRoot">{{ objectCategoryTotal }}</small>
                  <small v-else>{{ formatCategoryObjectCount(data.category) }}</small>
                  <span class="node-actions">
                    <button
                      v-if="data.isRoot"
                      title="新增分类"
                      @click.stop="openCategoryCreate()"
                    >＋</button>
                    <template v-else>
                      <button title="新增子分类" @click.stop="openCategoryCreate(data.id)">＋</button>
                      <button title="编辑分类" @click.stop="openCategoryEdit(data.category)">✎</button>
                      <button
                        class="danger"
                        title="删除分类"
                        @click.stop="removeCategory(data.category)"
                      >×</button>
                    </template>
                  </span>
                </div>
              </template>
            </kui-tree>
          </div>
        </aside>

        <aside v-else class="side-panel scene-panel">
          <div class="side-header">
            <span><strong>场景管理</strong> {{ scenes.length }} 个</span>
            <kui-button type="primary" @click="openScene(undefined, 'create')"
              >＋ 新建场景</kui-button
            >
          </div>
          <div class="side-body scene-list">
            <article
              v-for="scene in scenes"
              :key="scene.id"
              class="scene-card"
              :class="{ active: selectedSceneId === scene.id }"
              @click.stop="selectScene(scene)"
            >
              <div class="scene-card-top">
                <strong>{{ scene.sceneName }}</strong>
                <kui-tag type="info">{{ scene.objectCount || 0 }} 个对象</kui-tag>
              </div>
              <p v-if="scene.sceneDesc">{{ scene.sceneDesc }}</p>
              <footer class="scene-actions">
                <span @click.stop>
                  <kui-button type="text" @click="openScene(scene, 'edit')">编辑</kui-button>
                </span>
                <span @click.stop>
                  <kui-button type="text" @click="openScene(scene, 'copy')">复制</kui-button>
                </span>
                <span @click.stop>
                  <kui-button
                    type="text"
                    class="danger-action"
                    :data="scene"
                    @click="removeSceneItem"
                  >
                    删除
                  </kui-button>
                </span>
              </footer>
            </article>
            <kui-empty v-if="scenes.length === 0" description="暂无场景，点击右上角新建" />
          </div>
        </aside>
      </div>

      <section class="main-panel">
        <div class="panel-header">
          <div class="list-title">
            <strong>{{ listTitle }}</strong>
            <span>{{ objectTotal }} 个</span>
          </div>
          <kui-button v-if="hasScope" type="text" @click="clearScope">× 返回全部对象</kui-button>
          <div class="list-filters">
            <kui-input v-model="keyword" clearable placeholder="对象名称/代码" />
            <kui-select
              v-model="sourceType"
              :options="sourceOptions"
              value-key="value"
              label-key="label"
              placeholder="全部数据来源"
            />
            <kui-button type="primary" @click="searchObjects">查询</kui-button>
            <kui-button @click="resetObjectQuery">重置</kui-button>
          </div>
        </div>
        <div class="table-body">
          <kui-table v-loading="loading" :data="objects" border style="width: 100%">
            <kui-table-column prop="objectName" label="对象名称" min-width="150" />
            <kui-table-column prop="objectCode" label="对象代码" min-width="110" />
            <kui-table-column prop="categoryName" label="对象分类" min-width="120" />
            <kui-table-column label="数据来源" min-width="110">
              <template #default="scope">
                <kui-tag :type="scope.row.sourceType === 'SYNC' ? 'success' : 'info'">
                  {{ sourceTypeText(scope.row.sourceType) }}
                </kui-tag>
              </template>
            </kui-table-column>
            <kui-table-column label="数据源ID" min-width="120">
              <template #default="scope">{{ scope.row.sourceId || "—" }}</template>
            </kui-table-column>
            <kui-table-column label="更新时间" min-width="165">
              <template #default="scope">{{
                scope.row.gmtModified || scope.row.gmtCreated || "—"
              }}</template>
            </kui-table-column>
            <kui-table-column label="操作" width="130" fixed="right">
              <template #default="scope">
                <kui-button type="text" @click="openObjectEdit(scope.row)">编辑</kui-button>
                <kui-button type="text" @click="openObjectDetail(scope.row)">详情</kui-button>
              </template>
            </kui-table-column>
          </kui-table>
          <kui-pagination
            v-if="objectTotal > 0"
            v-model:currentPage="pageNum"
            v-model:page-size="pageSize"
            :total="objectTotal"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @current-change="handlePageChange"
            @size-change="handlePageSizeChange"
          />
        </div>
      </section>
    </div>

    <object-category-editor
      v-model="categoryEditorVisible"
      :domain-id="domainId"
      :categories="categories"
      :category="editingCategory"
      :parent-id="newCategoryParentId"
      @saved="handleCategorySaved"
    />
    <object-editor
      v-model="objectEditorVisible"
      :domain-id="domainId"
      :categories="categories"
      :category-id="selectedCategoryId"
      :object="editingObject"
      @saved="loadObjects"
    />
    <object-detail v-model="objectDetailVisible" :object="viewingObject" />
    <scene-editor
      v-model="sceneEditorVisible"
      :domain-id="domainId"
      :categories="categories"
      :scene="editingScene"
      :mode="sceneEditorMode"
      @saved="handleSceneSaved"
    />

    <kui-dialog
      v-model="syncDialogVisible"
      title="同步机构数据"
      width="480px"
      :close-on-click-modal="false"
    >
      <p>确认同步「{{ domainName }}」分类下的机构数据吗？</p>
      <kui-form label-position="top" class="sync-form">
        <kui-form-item label="可用同步处理类" required>
          <kui-select
            v-model="syncHandlerCode"
            :options="syncHandlerOptions"
            value-key="value"
            label-key="label"
            placeholder="请选择处理类名称"
            style="width: 100%"
          />
        </kui-form-item>
      </kui-form>
      <div v-if="selectedSyncHandler" class="sync-handler-class">
        <span>处理器 Bean 名称：</span>{{ selectedSyncHandler.beanName }}
      </div>
      <p class="muted"> 系统只展示当前领域可用的同步处理类。同步完成后刷新对象列表。 </p>
      <template #footer>
        <div class="dialog-actions">
          <kui-button @click="syncDialogVisible = false">取消</kui-button>
          <kui-button type="primary" :loading="syncSubmitting" @click="submitSync">确认</kui-button>
        </div>
      </template>
    </kui-dialog>
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, ref, watch } from "vue";
  import { ElMessage, ElMessageBox } from "element-plus";

  import { queryDomains } from "../api";
  import {
    deleteObjectCategory,
    queryObjectCategories,
    type TechRiskObjectCategory,
  } from "../api/object-category";
  import {
    queryObjectPage,
    querySyncHandlers,
    syncObjects,
    type TechRiskObject,
    type TechRiskObjectSyncHandler,
    type TechRiskObjectSourceType,
  } from "../api/object";
  import { deleteScene, querySceneObjects, queryScenes, type TechRiskScene } from "../api/scene";
  import {
    ALL_CATEGORIES_TREE_ID,
    buildCategoryTreeNodes,
    getCategoryScopeIds,
    type CategoryTreeNode,
  } from "../object-management-view";
  import ObjectCategoryEditor from "./ObjectCategoryEditor.vue";
  import ObjectDetail from "./ObjectDetail.vue";
  import ObjectEditor from "./ObjectEditor.vue";
  import SceneEditor, { type SceneEditorMode } from "./SceneEditor.vue";

  interface SelectOption {
    value: "" | TechRiskObjectSourceType;
    label: string;
  }

  const props = defineProps<{ domainId: string }>();
  const emit = defineEmits<{ (event: "back"): void }>();

  const domainName = ref("当前领域");
  const sideMode = ref<"category" | "scene">("category");
  const categories = ref<TechRiskObjectCategory[]>([]);
  const scenes = ref<TechRiskScene[]>([]);
  const objects = ref<TechRiskObject[]>([]);
  const selectedCategoryId = ref("");
  const selectedSceneId = ref("");
  const selectedSceneObjectIds = ref<string[]>();
  const keyword = ref("");
  const sourceType = ref<"" | TechRiskObjectSourceType>("");
  const pageNum = ref(1);
  const pageSize = ref(10);
  const objectTotal = ref(0);
  const loading = ref(false);
  const categoryEditorVisible = ref(false);
  const objectEditorVisible = ref(false);
  const objectDetailVisible = ref(false);
  const sceneEditorVisible = ref(false);
  const syncDialogVisible = ref(false);
  const editingCategory = ref<TechRiskObjectCategory>();
  const editingObject = ref<TechRiskObject>();
  const viewingObject = ref<TechRiskObject>();
  const editingScene = ref<TechRiskScene>();
  const newCategoryParentId = ref<string>();
  const sceneEditorMode = ref<SceneEditorMode>("create");
  const syncHandlerCode = ref("");
  const syncHandlers = ref<TechRiskObjectSyncHandler[]>([]);
  const syncSubmitting = ref(false);
  const treeProps = { children: "children", label: "label" };

  const sourceOptions: SelectOption[] = [
    { value: "", label: "全部数据来源" },
    { value: "MANUAL", label: "手动创建" },
    { value: "SYNC", label: "同步接入" },
  ];

  const categoryTreeNodes = computed(() => buildCategoryTreeNodes(categories.value));
  const objectCategoryTotal = computed(() =>
    categories.value.reduce((total, item) => total + (item.objectCount || 0), 0),
  );
  const selectedCategory = computed(() =>
    categories.value.find((item) => item.id === selectedCategoryId.value),
  );
  const selectedScene = computed(() =>
    scenes.value.find((item) => item.id === selectedSceneId.value),
  );
  const hasScope = computed(() => Boolean(selectedCategoryId.value || selectedSceneId.value));
  const listTitle = computed(() => {
    if (selectedScene.value) return `场景「${selectedScene.value.sceneName}」· 对象列表`;
    if (selectedCategory.value) return `分类「${selectedCategory.value.categoryName}」· 对象列表`;
    return `${domainName.value} · 对象列表`;
  });
  const syncHandlerOptions = computed(() =>
    syncHandlers.value.map((item) => ({ value: item.beanName, label: item.displayName })),
  );
  const selectedSyncHandler = computed(() =>
    syncHandlers.value.find((item) => item.beanName === syncHandlerCode.value),
  );

  function getCategoryDescendantObjectCount(categoryId: string): number {
    // 第一步：取得当前分类的全部子孙分类。
    const descendantIds = getCategoryScopeIds(categories.value, categoryId).filter(
      (item) => item !== categoryId,
    );
    // 第二步：汇总子孙分类各自直属的对象数量。
    return categories.value
      .filter((item) => descendantIds.includes(item.id))
      .reduce((total, item) => total + (item.objectCount || 0), 0);
  }

  function formatCategoryObjectCount(category: TechRiskObjectCategory): string {
    // 第一步：展示当前分类直属对象数量。
    const directCount = category.objectCount || 0;
    // 第二步：存在子孙分类对象时，同时展示聚合数量，便于区分两个口径。
    const descendantCount = getCategoryDescendantObjectCount(category.id);
    return descendantCount > 0 ? `${directCount}+${descendantCount}` : String(directCount);
  }

  async function loadDomain(): Promise<void> {
    const domains = (await queryDomains()).data || [];
    domainName.value = domains.find((item) => item.id === props.domainId)?.domainName || "当前领域";
  }

  async function loadCategories(): Promise<void> {
    categories.value = (await queryObjectCategories({ domainId: props.domainId })).data || [];
    if (
      selectedCategoryId.value &&
      !categories.value.some((item) => item.id === selectedCategoryId.value)
    ) {
      selectCategory("");
    }
  }

  async function loadScenes(): Promise<void> {
    scenes.value = (await queryScenes({ domainId: props.domainId, state: "1" })).data || [];
  }

  async function loadObjects(): Promise<void> {
    loading.value = true;
    try {
      const response = await queryObjectPage({
        domainId: props.domainId,
        categoryIds: selectedCategoryId.value
          ? getCategoryScopeIds(categories.value, selectedCategoryId.value)
          : undefined,
        objectIds: selectedSceneObjectIds.value,
        sceneSelected: Boolean(selectedSceneId.value),
        keyword: keyword.value.trim() || undefined,
        sourceType: sourceType.value || undefined,
        pageNum: pageNum.value,
        pageSize: pageSize.value,
      });
      objects.value = response.data || [];
      objectTotal.value = response.total || 0;
    } finally {
      loading.value = false;
    }
  }

  function searchObjects(): void {
    pageNum.value = 1;
    void loadObjects();
  }

  function resetObjectQuery(): void {
    keyword.value = "";
    sourceType.value = "";
    pageNum.value = 1;
    void loadObjects();
  }

  function handlePageChange(page: number): void {
    pageNum.value = page;
    void loadObjects();
  }

  function handlePageSizeChange(size: number): void {
    pageSize.value = size;
    pageNum.value = 1;
    void loadObjects();
  }

  function setSideMode(mode: "category" | "scene"): void {
    sideMode.value = mode;
  }

  function selectCategory(categoryId: string): void {
    selectedCategoryId.value = categoryId;
    selectedSceneId.value = "";
    selectedSceneObjectIds.value = undefined;
    pageNum.value = 1;
    void loadObjects();
  }

  function handleCategoryNodeClick(data: CategoryTreeNode): void {
    selectCategory(data.isRoot ? "" : data.id);
  }

  async function selectScene(scene: TechRiskScene): Promise<void> {
    selectedSceneId.value = scene.id;
    selectedCategoryId.value = "";
    selectedSceneObjectIds.value = ((await querySceneObjects(scene.id)).data || []).map(
      (item) => item.id,
    );
    pageNum.value = 1;
    await loadObjects();
  }

  function clearScope(): void {
    selectedCategoryId.value = "";
    selectedSceneId.value = "";
    selectedSceneObjectIds.value = undefined;
    pageNum.value = 1;
    void loadObjects();
  }

  function openCategoryCreate(parentId?: string): void {
    editingCategory.value = undefined;
    newCategoryParentId.value = parentId;
    categoryEditorVisible.value = true;
  }

  function openCategoryEdit(category: TechRiskObjectCategory): void {
    editingCategory.value = category;
    newCategoryParentId.value = undefined;
    categoryEditorVisible.value = true;
  }

  async function removeCategory(category: TechRiskObjectCategory): Promise<void> {
    await ElMessageBox.confirm(`确认删除分类“${category.categoryName}”吗？`, "删除确认");
    await deleteObjectCategory({ id: category.id, revision: category.revision });
    ElMessage.success("对象分类已删除");
    clearScope();
    await loadCategories();
  }

  async function handleCategorySaved(): Promise<void> {
    await Promise.all([loadCategories(), loadObjects()]);
  }

  function openObjectCreate(): void {
    editingObject.value = undefined;
    objectEditorVisible.value = true;
  }

  function openObjectEdit(object: TechRiskObject): void {
    editingObject.value = object;
    objectEditorVisible.value = true;
  }

  function openObjectDetail(object: TechRiskObject): void {
    viewingObject.value = object;
    objectDetailVisible.value = true;
  }

  function openScene(scene: TechRiskScene | undefined, mode: SceneEditorMode): void {
    editingScene.value = scene;
    sceneEditorMode.value = mode;
    sceneEditorVisible.value = true;
  }

  async function removeSceneItem(scene: TechRiskScene): Promise<void> {
    try {
      await ElMessageBox.confirm(`确认删除场景“${scene.sceneName}”吗？`, "确认删除场景");
      await deleteScene({ id: scene.id, revision: scene.revision });
      ElMessage.success("场景已删除");
      if (selectedSceneId.value === scene.id) clearScope();
      await loadScenes();
    } catch (error) {
      if (error !== "cancel" && error !== "close") ElMessage.error("场景删除失败，请重试");
    }
  }

  async function handleSceneSaved(objectCount: number): Promise<void> {
    // 第一步：刷新场景卡片，确保编辑后的对象数量立即展示最新值。
    const previousSelectedSceneId = selectedSceneId.value;
    await loadScenes();
    const editedSceneId = editingScene.value?.id;
    const refreshedEditedScene = scenes.value.find((scene) => scene.id === editedSceneId);
    if (refreshedEditedScene) refreshedEditedScene.objectCount = objectCount;
    // 第二步：当前选中场景仍存在时，重新读取其对象范围并刷新右侧列表。
    const refreshedScene = scenes.value.find((scene) => scene.id === previousSelectedSceneId);
    if (refreshedScene) {
      await selectScene(refreshedScene);
    }
  }

  function sourceTypeText(type: TechRiskObjectSourceType): string {
    return type === "SYNC" ? "同步接入" : "手动创建";
  }

  async function openSyncDialog(): Promise<void> {
    syncHandlers.value = (await querySyncHandlers(props.domainId)).data || [];
    syncHandlerCode.value = syncHandlers.value[0]?.beanName || "";
    syncDialogVisible.value = true;
  }

  async function submitSync(): Promise<void> {
    const handlerCode = syncHandlerCode.value.trim();
    if (!handlerCode) {
      ElMessage.warning("请选择同步处理类");
      return;
    }
    syncSubmitting.value = true;
    try {
      const response = await syncObjects({ domainId: props.domainId, handlerCode });
      syncDialogVisible.value = false;
      const result = response.data;
      ElMessage.success(
        `同步完成：新增 ${result?.addedCount || 0}，更新 ${result?.updatedCount || 0}，失效 ${
          result?.invalidatedCount || 0
        }`,
      );
      await loadObjects();
    } finally {
      syncSubmitting.value = false;
    }
  }

  async function loadAll(): Promise<void> {
    selectedCategoryId.value = "";
    selectedSceneId.value = "";
    selectedSceneObjectIds.value = undefined;
    keyword.value = "";
    sourceType.value = "";
    pageNum.value = 1;
    await Promise.all([loadDomain(), loadCategories(), loadScenes(), loadObjects()]);
  }

  watch(() => props.domainId, loadAll);
  onMounted(loadAll);
</script>

<style scoped>
  .prototype-page-header,
  .header-actions,
  .side-header,
  .panel-header,
  .list-title,
  .list-filters,
  .scene-card-top,
  .scene-card footer,
  .dialog-actions,
  .sync-handler-class {
    display: flex;
    align-items: center;
  }

  .sync-form {
    display: block;
    width: 100%;
    --kui-input-default-width: 100%;
  }

  :deep(.sync-form.el-form--inline .el-form-item) {
    display: block;
    width: 100%;
    margin-right: 0;
  }

  :deep(.sync-form .el-form-item__content),
  :deep(.sync-form .kui-select) {
    display: block;
    width: 100%;
  }

  .prototype-page-header,
  .side-header,
  .panel-header,
  .scene-card-top {
    justify-content: space-between;
  }

  .prototype-page-header {
    margin-bottom: 12px;
  }

  .prototype-page-header h2 {
    margin: 0;
    color: #1f2937;
    font-size: 20px;
  }

  .prototype-page-header p {
    margin: 6px 0 0;
    color: #657386;
  }

  .header-actions,
  .list-filters,
  .dialog-actions {
    gap: 8px;
  }

  .page-title {
    display: flex;
    align-items: center;
    gap: 6px;
  }

  .title-help-icon {
    color: #7b8794;
    font-size: 15px;
    line-height: 1;
    cursor: help;
  }

  .object-layout {
    display: grid;
    grid-template-columns: 276px minmax(0, 1fr);
    gap: 12px;
    min-height: 560px;
  }

  .side-switch {
    display: flex;
    width: 100%;
    margin-bottom: 12px;
    overflow: hidden;
    border: 1px solid #cbd2da;
    border-radius: 4px;
  }

  .side-switch button {
    flex: 1;
    height: 32px;
    padding: 0;
    border: 0;
    border-right: 1px solid #cbd2da;
    background: #fff;
    cursor: pointer;
  }

  .side-switch button:last-child {
    border-right: 0;
  }

  .side-switch button.active {
    background: #2a60a2;
    color: #fff;
  }

  .side-panel,
  .main-panel {
    border: 1px solid #dce3eb;
    border-radius: 4px;
    background: #fff;
    box-shadow: 0 1px 4px rgb(31 41 55 / 6%);
  }

  .side-header,
  .panel-header {
    min-height: 44px;
    padding: 8px 14px;
    border-bottom: 1px solid #dce3eb;
  }

  .side-header span {
    color: #7b8794;
    font-size: 12px;
  }

  .side-body {
    padding: 10px 0;
  }

  .category-tree-node {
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

  .category-tree-node small {
    color: #8a96a3;
  }

  :deep(.category-tree .el-tree-node__content) {
    min-height: 34px;
  }

  .node-actions {
    display: none;
    align-items: center;
    gap: 2px;
  }

  :deep(.el-tree-node__content:hover) .node-actions,
  :deep(.is-current > .el-tree-node__content) .node-actions,
  .category-tree-node:focus-within .node-actions {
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

  .node-actions button.danger,
  .danger-action {
    color: #e34d59;
  }

  .scene-list {
    max-height: 620px;
    overflow: auto;
  }

  .scene-card {
    margin: 0 10px 10px;
    padding: 10px 12px;
    border: 1px solid #dce3eb;
    border-radius: 6px;
    background: #fff;
    cursor: pointer;
  }

  .scene-card.active {
    border-color: #2a60a2;
    background: #edf4fc;
    box-shadow: 0 0 0 1px #2a60a2;
  }

  .scene-card p {
    display: -webkit-box;
    overflow: hidden;
    margin: 7px 0 0;
    color: #7b8794;
    line-height: 1.6;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
  }

  .scene-card footer {
    flex-wrap: nowrap;
    gap: 12px;
    margin-top: 9px;
    padding-top: 9px;
    border-top: 1px dashed #dce3eb;
  }

  .main-panel {
    align-self: start;
    overflow: hidden;
  }

  .list-title {
    gap: 8px;
  }

  .list-title span {
    color: #7b8794;
  }

  .list-filters {
    margin-left: auto;
  }

  .table-body {
    padding: 14px;
  }

  .sync-handler-class {
    margin: 8px 0 12px;
    color: #657386;
    font-size: 12px;
  }

  .muted {
    color: #8a94a2;
    line-height: 1.7;
  }

  .dialog-actions {
    justify-content: flex-end;
  }

  @media (max-width: 1100px) {
    .object-layout {
      grid-template-columns: 264px minmax(0, 1fr);
    }

    .prototype-page-header {
      align-items: flex-start;
    }

    .header-actions {
      flex-wrap: wrap;
      justify-content: flex-end;
    }
  }
</style>
