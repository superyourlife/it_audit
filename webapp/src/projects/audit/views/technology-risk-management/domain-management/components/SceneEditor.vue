<template>
  <kui-dialog
    :model-value="modelValue"
    :title="dialogTitle"
    :width="mode === 'copy' ? '480px' : '90%'"
    top="3vh"
    :close-on-click-modal="!submitting"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <template v-if="mode === 'copy'">
      <kui-form label-position="top" class="scene-form">
        <kui-form-item label="新场景名称" required>
          <kui-input v-model="form.sceneName" maxlength="100" />
        </kui-form-item>
      </kui-form>
      <p class="copy-help">
        将同步复制「{{ scene?.sceneName }}」的全部 {{ selectedIds.length }} 个对象到新场景。
      </p>
    </template>

    <template v-else>
      <div class="scene-editor-content">
        <div v-if="mode === 'append'" class="append-summary">
          <span>场景</span><strong>{{ scene?.sceneName }}</strong>
          <span>当前已含 {{ initialSelectedCount }} 个对象</span>
        </div>

        <kui-form v-else label-position="top" class="scene-form">
          <div class="scene-basic-grid">
          <kui-form-item label="场景名称" required>
              <kui-input v-model="form.sceneName" width="100%" maxlength="100" />
            </kui-form-item>
            <kui-form-item label="场景说明">
              <kui-input v-model="form.sceneDesc" width="100%" maxlength="500" />
            </kui-form-item>
          </div>
        </kui-form>

        <div class="picker-label">选择对象 <span>*</span></div>
        <div class="object-picker">
          <aside class="picker-categories">
            <div class="picker-column-title">对象分类</div>
            <kui-tree
              class="scene-category-tree"
              :data="categoryTreeNodes"
              node-key="id"
              :props="treeProps"
              :current-node-key="categoryId || ALL_CATEGORIES_TREE_ID"
              default-expand-all
              highlight-current
              :expand-on-click-node="false"
              @node-click="handleCategoryNodeClick"
            />
          </aside>

          <section class="picker-main">
            <div class="picker-column-title">筛选对象</div>
            <div class="picker-toolbar">
              <div class="picker-search-row">
                <kui-input
                  v-model="keyword"
                  width="100%"
                  clearable
                  placeholder="搜索对象名称 / 代码"
                />
                <kui-button type="primary" @click="searchObjectPool">查询</kui-button>
              </div>
              <div class="picker-meta-row">
                <label>
                  <input
                    type="checkbox"
                    :checked="allCurrentSelected"
                    @change="toggleCurrentPage"
                  />
                  全选当前列表
                </label>
                <span>共 {{ objectTotal }} 个</span>
              </div>
            </div>
            <div class="picker-list">
              <label
                v-for="object in objectPool"
                :key="object.id"
                class="picker-item"
                :class="{ selected: selectedIds.includes(object.id) }"
              >
                <input
                  type="checkbox"
                  :checked="selectedIds.includes(object.id)"
                  @change="toggleObject(object)"
                />
                <span :title="object.objectName">{{ object.objectName }}</span>
                <small>{{ object.objectCode }}</small>
                <small>{{ object.categoryName || "—" }}</small>
              </label>
              <kui-empty v-if="objectPool.length === 0" description="无匹配对象" />
            </div>
            <kui-pagination
              v-if="objectTotal > 0"
              v-model:currentPage="pageNum"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="objectTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @current-change="handlePageChange"
              @size-change="handlePageSizeChange"
            />
          </section>

          <aside class="picker-selected">
            <div class="selected-header">
              <div class="picker-column-title">已选对象 <span>{{ selectedIds.length }}</span></div>
              <kui-button v-if="selectedObjects.length" type="text" @click="clearSelected">
                清空
              </kui-button>
            </div>
            <div class="selected-list">
              <div v-for="item in selectedObjects" :key="item.id" class="selected-item">
                <div>
                  <strong :title="item.objectName">{{ item.objectName }}</strong>
                  <small>{{ item.objectCode || "—" }}</small>
                  <small>{{ item.categoryName || "—" }}</small>
                </div>
                <button type="button" title="移除已选对象" @click="removeSelected(item.id)">×</button>
              </div>
              <kui-empty v-if="selectedObjects.length === 0" description="尚未选择对象" />
            </div>
          </aside>
        </div>
      </div>
    </template>

    <template #footer>
      <div class="dialog-footer">
        <kui-button :disabled="submitting" @click="emit('update:modelValue', false)"
          >取消</kui-button
        >
        <kui-button type="primary" :loading="submitting" @click="save">保存</kui-button>
      </div>
    </template>
  </kui-dialog>
</template>

<script setup lang="ts">
  import { computed, reactive, ref, watch } from "vue";
  import { ElMessage } from "element-plus";

  import type { TechRiskObjectCategory } from "../api/object-category";
  import { queryObjectPage, type TechRiskObject } from "../api/object";
  import {
    addScene,
    modifyScene,
    querySceneObjects,
    type TechRiskScene,
    type TechRiskSceneObject,
  } from "../api/scene";
  import {
    ALL_CATEGORIES_TREE_ID,
    buildCategoryTreeNodes,
    getCategoryScopeIds,
    type CategoryTreeNode,
  } from "../object-management-view";
  import { mergeSceneObjectIds } from "../object-selection";

  export type SceneEditorMode = "create" | "edit" | "copy" | "append";

  const props = defineProps<{
    modelValue: boolean;
    domainId: string;
    categories: TechRiskObjectCategory[];
    scene?: TechRiskScene;
    mode: SceneEditorMode;
  }>();

  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "saved", objectCount: number): void;
  }>();

  const form = reactive({ sceneName: "", sceneDesc: "" });
  const keyword = ref("");
  const categoryId = ref("");
  const objectPool = ref<TechRiskObject[]>([]);
  const selectedIds = ref<string[]>([]);
  const selectedObjects = ref<TechRiskSceneObject[]>([]);
  const initialSelectedCount = ref(0);
  const pageNum = ref(1);
  const pageSize = ref(10);
  const objectTotal = ref(0);
  const submitting = ref(false);
  const treeProps = { children: "children", label: "label" };

  const dialogTitle = computed(
    () =>
      ({
        create: "新建场景",
        edit: "编辑场景",
        copy: "复制场景",
        append: "添加对象",
      }[props.mode]),
  );
  const categoryTreeNodes = computed(() => buildCategoryTreeNodes(props.categories));
  const allCurrentSelected = computed(
    () =>
      objectPool.value.length > 0 &&
      objectPool.value.every((item) => selectedIds.value.includes(item.id)),
  );

  function rememberSelection(): void {
    const remembered = selectedObjects.value.filter((item) => selectedIds.value.includes(item.id));
    objectPool.value.forEach((item) => {
      if (
        selectedIds.value.includes(item.id) &&
        !remembered.some((selected) => selected.id === item.id)
      ) {
        remembered.push(item);
      }
    });
    selectedObjects.value = remembered;
  }

  async function loadObjectPool(): Promise<void> {
    // 第一步：记录当前页已经勾选的对象，避免翻页或筛选后丢失选择。
    rememberSelection();
    // 第二步：按分类范围、名称或代码关键词向服务端请求当前页对象。
    const categoryIds = categoryId.value
      ? getCategoryScopeIds(props.categories, categoryId.value)
      : undefined;
    const response = await queryObjectPage({
      domainId: props.domainId,
      categoryIds,
      keyword: keyword.value.trim() || undefined,
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    });
    // 第三步：刷新候选列表；已有选择仍由 selectedIds 统一控制勾选状态。
    objectPool.value = response.data || [];
    objectTotal.value = response.total || 0;
    rememberSelection();
  }

  function searchObjectPool(): void {
    pageNum.value = 1;
    void loadObjectPool();
  }

  function handlePageChange(page: number): void {
    pageNum.value = page;
    void loadObjectPool();
  }

  function handlePageSizeChange(size: number): void {
    pageSize.value = size;
    pageNum.value = 1;
    void loadObjectPool();
  }

  async function selectPickerCategory(value: string): Promise<void> {
    categoryId.value = value;
    pageNum.value = 1;
    await loadObjectPool();
  }

  function handleCategoryNodeClick(data: CategoryTreeNode): void {
    void selectPickerCategory(data.isRoot ? "" : data.id);
  }

  function toggleCurrentPage(): void {
    const currentIds = objectPool.value.map((item) => item.id);
    selectedIds.value = allCurrentSelected.value
      ? selectedIds.value.filter((id) => !currentIds.includes(id))
      : mergeSceneObjectIds(selectedIds.value, currentIds);
    rememberSelection();
  }

  function toggleObject(object: TechRiskObject): void {
    selectedIds.value = selectedIds.value.includes(object.id)
      ? selectedIds.value.filter((item) => item !== object.id)
      : [...selectedIds.value, object.id];
    rememberSelection();
  }

  function removeSelected(id: string): void {
    selectedIds.value = selectedIds.value.filter((item) => item !== id);
    rememberSelection();
  }

  function clearSelected(): void {
    selectedIds.value = [];
    selectedObjects.value = [];
  }

  async function reset(): Promise<void> {
    form.sceneName =
      props.mode === "copy"
        ? `${props.scene?.sceneName || ""}（副本）`
        : props.scene?.sceneName || "";
    form.sceneDesc =
      props.mode === "copy" && props.scene?.sceneDesc
        ? `${props.scene.sceneDesc}（副本）`
        : props.scene?.sceneDesc || "";
    keyword.value = "";
    categoryId.value = "";
    pageNum.value = 1;
    try {
      selectedObjects.value = props.scene ? (await querySceneObjects(props.scene.id)).data || [] : [];
      selectedIds.value = selectedObjects.value.map((item) => item.id);
      initialSelectedCount.value = selectedIds.value.length;
      if (props.mode !== "copy") await loadObjectPool();
    } catch {
      ElMessage.error(props.mode === "copy" ? "场景复制失败，请重试" : "场景加载失败，请重试");
      emit("update:modelValue", false);
    }
  }

  async function save(): Promise<void> {
    const sceneName =
      props.mode === "append" ? props.scene?.sceneName || "" : form.sceneName.trim();
    if (!sceneName) {
      ElMessage.warning("请填写场景名称");
      return;
    }
    if (selectedIds.value.length === 0) {
      ElMessage.warning("请至少选择一个对象");
      return;
    }
    const body = {
      domainId: props.domainId,
      sceneName,
      sceneDesc:
        props.mode === "append" ? props.scene?.sceneDesc : form.sceneDesc.trim() || undefined,
      objectIds: [...selectedIds.value],
      state: props.scene?.state || ("1" as const),
    };
    submitting.value = true;
    try {
      if ((props.mode === "edit" || props.mode === "append") && props.scene) {
        await modifyScene({ ...body, id: props.scene.id, revision: props.scene.revision });
      } else {
        await addScene(body);
      }
      ElMessage.success(props.mode === "copy" ? "场景已复制" : "场景已保存");
      emit("update:modelValue", false);
      emit("saved", selectedIds.value.length);
    } finally {
      submitting.value = false;
    }
  }

  watch(
    () => [props.modelValue, props.scene?.id, props.mode] as const,
    ([visible]) => visible && reset(),
    { immediate: true },
  );
</script>

<style scoped>
  .scene-form {
    display: block;
    box-sizing: border-box;
    width: 100%;
    --kui-input-default-width: 100%;
  }

  .scene-editor-content {
    display: flex;
    height: min(600px, calc(100vh - 260px));
    min-height: 0;
    overflow: hidden;
    flex-direction: column;
  }

  .scene-basic-grid {
    display: grid;
    box-sizing: border-box;
    width: 100%;
    grid-template-columns: 1fr 2fr;
    gap: 0 18px;
  }

  .append-summary {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 14px;
    padding: 12px 14px;
    border: 1px solid #dceaf9;
    border-radius: 4px;
    background: #f8fbff;
  }

  .append-summary span {
    color: #7b8794;
  }

  .picker-label {
    margin-bottom: 7px;
    color: #596577;
  }

  .picker-label span {
    color: #e34d59;
  }

  .object-picker {
    display: grid;
    box-sizing: border-box;
    width: 100%;
    grid-template-columns: 190px minmax(0, 48.2fr) minmax(0, 51.8fr);
    min-height: 0;
    flex: 1;
    padding: 10px;
    border: 1px solid #dce3eb;
    border-radius: 4px;
    background: #fbfcfd;
  }

  .picker-categories {
    min-width: 0;
    min-height: 0;
    overflow: auto;
    padding-right: 12px;
    border-right: 1px solid #dce3eb;
  }

  .picker-main {
    display: flex;
    min-width: 0;
    min-height: 0;
    flex-direction: column;
    padding: 0 14px;
  }

  .picker-selected {
    display: flex;
    min-width: 0;
    min-height: 0;
    flex-direction: column;
    padding-left: 14px;
    border-left: 1px solid #dce3eb;
  }

  .picker-column-title,
  .selected-header {
    display: flex;
    align-items: center;
  }

  .picker-column-title {
    min-height: 32px;
    color: #303844;
    font-weight: 600;
  }

  .picker-column-title span {
    margin-left: 6px;
    color: #2a60a2;
  }

  .selected-header {
    min-height: 32px;
    justify-content: space-between;
  }

  :deep(.scene-category-tree .el-tree-node__content) {
    min-height: 32px;
  }

  .picker-toolbar {
    display: flex;
    gap: 8px;
    margin-bottom: 8px;
    flex-direction: column;
  }

  .picker-search-row {
    display: grid;
    min-width: 0;
    grid-template-columns: minmax(0, 1fr) auto;
    gap: 8px;
  }

  .picker-meta-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    min-width: 0;
  }

  :deep(.picker-search-row .kui-input),
  :deep(.picker-search-row .el-input) {
    min-width: 0;
    width: 100%;
  }

  .picker-toolbar span,
  .picker-item small,
  .copy-help {
    color: #8a94a2;
  }

  .picker-list {
    min-height: 0;
    flex: 1;
    overflow: auto;
    border: 1px solid #dce3eb;
    border-radius: 4px;
    background: #fff;
  }

  :deep(.picker-main .kui-pagination) {
    margin: auto 0 0;
    padding-top: 10px;
    flex: 0 0 auto;
  }

  .picker-item {
    display: grid;
    grid-template-columns: 22px minmax(140px, 1fr) 100px 100px;
    align-items: center;
    gap: 7px;
    min-height: 36px;
    padding: 5px 10px;
    cursor: pointer;
  }

  .picker-item > span {
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .picker-item:hover,
  .picker-item.selected {
    background: #edf4fc;
  }

  .selected-list {
    display: grid;
    min-height: 0;
    flex: 1;
    overflow: auto;
    align-content: start;
    border: 1px solid #dce3eb;
    border-radius: 4px;
    background: #fff;
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .selected-item,
  .dialog-footer {
    display: flex;
    align-items: center;
  }

  .selected-item {
    min-height: 54px;
    justify-content: space-between;
    gap: 8px;
    padding: 7px 10px;
    border-right: 1px solid #edf0f3;
    border-bottom: 1px solid #edf0f3;
  }

  .selected-item:nth-child(2n) {
    border-right: 0;
  }

  .selected-item > div {
    display: grid;
    min-width: 0;
    flex: 1;
    grid-template-columns: minmax(0, 1fr) auto;
    gap: 3px 8px;
  }

  .selected-item strong {
    overflow: hidden;
    grid-column: 1 / -1;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .selected-item small {
    overflow: hidden;
    color: #8a94a2;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .selected-item button {
    width: 24px;
    height: 24px;
    border: 0;
    background: transparent;
    color: #e34d59;
    cursor: pointer;
  }

  .copy-help {
    margin: 8px 0 0;
    line-height: 1.7;
  }

  .dialog-footer {
    justify-content: flex-end;
    gap: 8px;
  }

  :deep(.scene-form .el-form-item__content) {
    display: block;
    width: 100%;
  }

  :deep(.scene-form.el-form--inline .el-form-item) {
    display: block;
    width: 100%;
    margin-right: 0;
  }

  :deep(.scene-form .kui-input),
  :deep(.scene-form .el-input) {
    width: 100%;
  }

  @media (max-width: 1200px) {
    .object-picker {
      grid-template-columns: 170px minmax(0, 48.2fr) minmax(0, 51.8fr);
    }
  }
</style>
