<template>
  <kui-drawer
    :model-value="modelValue"
    :title="object ? '编辑对象' : '手动创建对象'"
    direction="rtl"
    size="34%"
    :close-on-click-modal="!submitting"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <kui-form label-position="top" class="object-form">
      <kui-form-item label="对象名称" required>
        <kui-input v-model="form.objectName" maxlength="100" placeholder="请输入对象名称" />
      </kui-form-item>
      <kui-form-item label="对象代码" required>
        <kui-input v-model="form.objectCode" maxlength="64" placeholder="请输入对象代码" />
      </kui-form-item>

      <kui-form-item label="对象分类" required>
        <kui-tree-select
          v-model="form.categoryId"
          :data="categoryTreeOptions"
          :multiple="false"
          check-strictly
          filterable
          clearable
          :render-after-expand="false"
          placeholder="请选择对象分类"
        />
        <p v-if="selectedCategoryPath" class="category-path">
          分类路径：{{ selectedCategoryPath }}
        </p>
      </kui-form-item>

      <kui-form-item label="数据来源">
        <div class="source-display">
          <kui-tag :type="form.sourceType === 'SYNC' ? 'success' : 'info'">
            {{ form.sourceType === "SYNC" ? "同步接入" : "手动创建" }}
          </kui-tag>
          <span>保存后不可修改数据来源</span>
        </div>
      </kui-form-item>
    </kui-form>

    <template #footer>
      <div class="drawer-footer">
        <kui-button :disabled="submitting" @click="emit('update:modelValue', false)"
          >取消</kui-button
        >
        <kui-button type="primary" :loading="submitting" @click="save">保存</kui-button>
      </div>
    </template>
  </kui-drawer>
</template>

<script setup lang="ts">
  import { computed, reactive, ref, watch } from "vue";
  import { ElMessage } from "element-plus";

  import type { TechRiskObjectCategory } from "../api/object-category";
  import {
    addObject,
    modifyObject,
    type TechRiskObject,
    type TechRiskObjectAdd,
    type TechRiskObjectSourceType,
  } from "../api/object";
  import { buildCategoryPath, buildCategoryTreeOptions } from "../object-management-view";

  interface ObjectForm {
    categoryId: string;
    objectName: string;
    objectCode: string;
    sourceType: TechRiskObjectSourceType;
  }

  const props = defineProps<{
    modelValue: boolean;
    domainId: string;
    categories: TechRiskObjectCategory[];
    categoryId?: string;
    object?: TechRiskObject;
  }>();
  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "saved"): void;
  }>();

  const form = reactive<ObjectForm>({
    categoryId: "",
    objectName: "",
    objectCode: "",
    sourceType: "MANUAL",
  });
  const submitting = ref(false);
  const categoryTreeOptions = computed(() => buildCategoryTreeOptions(props.categories));
  const selectedCategoryPath = computed(() => buildCategoryPath(props.categories, form.categoryId));

  function reset(): void {
    form.categoryId = props.object?.categoryId || props.categoryId || "";
    form.objectName = props.object?.objectName || "";
    form.objectCode = props.object?.objectCode || "";
    form.sourceType = props.object?.sourceType || "MANUAL";
  }

  async function save(): Promise<void> {
    if (!form.objectName.trim() || !form.objectCode.trim() || !form.categoryId) {
      ElMessage.warning("请填写对象名称、代码并选择分类");
      return;
    }
    const body: TechRiskObjectAdd = {
      domainId: props.domainId,
      categoryId: form.categoryId,
      objectName: form.objectName.trim(),
      objectCode: form.objectCode.trim(),
      sourceType: form.sourceType,
      sourceId: props.object?.sourceId,
      objectDesc: props.object?.objectDesc,
      state: props.object?.state || "1",
    };
    submitting.value = true;
    try {
      if (props.object) {
        await modifyObject({ ...body, id: props.object.id, revision: props.object.revision });
      } else {
        await addObject(body);
      }
      ElMessage.success("对象已保存");
      emit("update:modelValue", false);
      emit("saved");
    } finally {
      submitting.value = false;
    }
  }

  watch(
    () => [props.modelValue, props.object?.id, props.categoryId] as const,
    ([visible]) => visible && reset(),
    { immediate: true },
  );
</script>

<style scoped>
  .object-form {
    display: block;
    width: 100%;
    --kui-input-default-width: 100%;
  }

  .category-path {
    margin: 7px 0 0;
    color: #7b8794;
    font-size: 12px;
  }

  .source-display,
  .drawer-footer {
    display: flex;
    align-items: center;
  }

  .source-display {
    gap: 8px;
    color: #8a94a2;
  }

  .drawer-footer {
    justify-content: flex-end;
    gap: 8px;
  }

  :deep(.object-form .el-form-item__content) {
    display: block;
    width: 100%;
  }
</style>
