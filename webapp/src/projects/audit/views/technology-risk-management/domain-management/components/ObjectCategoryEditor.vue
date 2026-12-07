<template>
  <kui-dialog
    :model-value="modelValue"
    :title="category ? '编辑分类' : parentId ? '新增子分类' : '新增分类'"
    width="480px"
    :close-on-click-modal="!submitting"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <kui-form label-position="top" class="category-form">
      <kui-form-item label="上级分类名称（选择全部分类为顶级）">
        <kui-tree-select
          v-model="form.parentId"
          :data="parentTreeOptions"
          :multiple="false"
          check-strictly
          filterable
          clearable
          :render-after-expand="false"
          placeholder="不选择则作为一级分类"
        />
      </kui-form-item>
      <kui-form-item label="上级分类编码">
        <kui-input
          :model-value="parentCategory?.categoryCode || ''"
          disabled
          placeholder="选择上级分类后自动带出"
        />
      </kui-form-item>
      <kui-form-item label="分类名称" required>
        <kui-input v-model="form.categoryName" maxlength="100" placeholder="请输入分类名称" />
      </kui-form-item>
      <kui-form-item label="分类编码（非必填）">
        <kui-input
          v-model="form.categoryCode"
          maxlength="64"
          :placeholder="category ? '清空不会修改原编码' : '不填写时由系统自动生成'"
        />
        <p class="code-help">
          <template v-if="category">
            编辑时可填写新编码；清空后保存将保留原编码。修改上级分类或分类名称，不会自动改变当前编码。
          </template>
          <template v-else>
            手工填写则原样保存；不填写时按“上级分类编码_分类名称拼音首字母”生成，重复时追加 _2、_3。
          </template>
        </p>
      </kui-form-item>
    </kui-form>

    <template #footer>
      <div class="dialog-footer">
        <kui-button :disabled="submitting" @click="emit('update:modelValue', false)"
          >取消</kui-button
        >
        <kui-button type="primary" :loading="submitting" @click="save">确认</kui-button>
      </div>
    </template>
  </kui-dialog>
</template>

<script setup lang="ts">
  import { computed, reactive, ref, watch } from "vue";
  import { ElMessage } from "element-plus";

  import {
    addObjectCategory,
    modifyObjectCategory,
    type TechRiskObjectCategory,
    type TechRiskObjectCategoryAdd,
    type TechRiskObjectCategoryModify,
  } from "../api/object-category";
  import { buildCategoryTreeOptions, getCategoryScopeIds } from "../object-management-view";

  interface CategoryForm {
    parentId: string;
    categoryName: string;
    categoryCode: string;
  }

  const props = defineProps<{
    modelValue: boolean;
    domainId: string;
    categories: TechRiskObjectCategory[];
    category?: TechRiskObjectCategory;
    parentId?: string;
  }>();

  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "saved"): void;
  }>();

  const form = reactive<CategoryForm>({ parentId: "", categoryName: "", categoryCode: "" });
  const submitting = ref(false);
  const excludedParentIds = computed(() =>
    props.category ? getCategoryScopeIds(props.categories, props.category.id) : [],
  );
  const parentTreeOptions = computed(() => [
    { value: "", label: "全部分类" },
    ...buildCategoryTreeOptions(props.categories, "", excludedParentIds.value),
  ]);
  const parentCategory = computed(() => props.categories.find((item) => item.id === form.parentId));

  function reset(): void {
    form.parentId = props.category?.parentId || props.parentId || "";
    form.categoryName = props.category?.categoryName || "";
    form.categoryCode = props.category?.categoryCode || "";
  }

  async function save(): Promise<void> {
    if (!form.categoryName.trim()) {
      ElMessage.warning("请填写分类名称");
      return;
    }
    const body: TechRiskObjectCategoryAdd = {
      domainId: props.domainId,
      parentId: form.parentId || undefined,
      categoryName: form.categoryName.trim(),
      categoryCode: form.categoryCode.trim() || undefined,
    };
    submitting.value = true;
    try {
      if (props.category) {
        const modifyBody: TechRiskObjectCategoryModify = {
          ...body,
          id: props.category.id,
          revision: props.category.revision,
        };
        await modifyObjectCategory(modifyBody);
      } else {
        await addObjectCategory(body);
      }
      ElMessage.success("对象分类已保存");
      emit("update:modelValue", false);
      emit("saved");
    } finally {
      submitting.value = false;
    }
  }

  watch(
    () => [props.modelValue, props.category?.id, props.parentId] as const,
    ([visible]) => visible && reset(),
    { immediate: true },
  );
</script>

<style scoped>
  .category-form {
    display: block;
    width: 100%;
    --kui-input-default-width: 100%;
  }

  .code-help {
    margin: 7px 0 0;
    color: #8a94a2;
    font-size: 12px;
    line-height: 1.7;
  }

  .dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
  }

  :deep(.category-form .el-form-item__content) {
    display: block;
    width: 100%;
  }
</style>
