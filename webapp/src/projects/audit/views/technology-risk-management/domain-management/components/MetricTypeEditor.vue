<template>
  <kui-dialog
    :model-value="modelValue"
    :title="dialogTitle"
    width="480px"
    :close-on-click-modal="!submitting"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <kui-form label-position="top" class="type-form">
      <kui-form-item label="分类名称" required>
        <kui-input
          v-model="form.typeName"
          maxlength="100"
          placeholder="请输入分类名称"
          @keyup.enter="save"
        />
      </kui-form-item>
    </kui-form>

    <template #footer>
      <div class="dialog-footer">
        <kui-button :disabled="submitting" @click="emit('update:modelValue', false)">
          取消
        </kui-button>
        <kui-button type="primary" :loading="submitting" @click="save">确认</kui-button>
      </div>
    </template>
  </kui-dialog>
</template>

<script setup lang="ts">
  import { computed, reactive, ref, watch } from "vue";
  import { ElMessage } from "element-plus";

  import type { TechRiskMetricSingleUsage } from "../api/metric";
  import {
    addMetricType,
    modifyMetricType,
    type TechRiskMetricType,
    type TechRiskMetricTypeAdd,
  } from "../api/metric-type";

  interface MetricTypeForm {
    typeName: string;
  }

  const props = defineProps<{
    modelValue: boolean;
    domainId: string;
    typeUsage: TechRiskMetricSingleUsage;
    metricTypes: TechRiskMetricType[];
    metricType?: TechRiskMetricType;
    parentId?: string;
  }>();
  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "saved"): void;
  }>();

  const form = reactive<MetricTypeForm>({ typeName: "" });
  const submitting = ref(false);
  const dialogTitle = computed(() => {
    if (props.metricType) return "编辑分类";
    return props.parentId ? "新增子分类" : "新增分类";
  });

  function reset(): void {
    form.typeName = props.metricType?.typeName || "";
  }

  async function save(): Promise<void> {
    if (props.metricType && props.metricType.typeUsage !== props.typeUsage) {
      ElMessage.warning("指标分类用途与当前页签不一致，禁止修改用途");
      return;
    }
    const typeName = form.typeName.trim();
    if (!typeName) {
      ElMessage.warning("请填写分类名称");
      return;
    }
    const body: TechRiskMetricTypeAdd = {
      domainId: props.domainId,
      typeUsage: props.typeUsage,
      parentId: props.metricType?.parentId || props.parentId || undefined,
      typeName,
      typeCode: props.metricType?.typeCode,
      sortNo: props.metricType?.sortNo,
      state: props.metricType?.state || "1",
    };
    submitting.value = true;
    try {
      if (props.metricType) {
        await modifyMetricType({
          ...body,
          id: props.metricType.id,
          revision: props.metricType.revision,
        });
      } else {
        await addMetricType(body);
      }
      ElMessage.success("指标分类已保存");
      emit("update:modelValue", false);
      emit("saved");
    } finally {
      submitting.value = false;
    }
  }

  watch(
    () => [props.modelValue, props.metricType?.id, props.parentId] as const,
    ([visible]) => visible && reset(),
    { immediate: true },
  );
</script>

<style scoped>
  .type-form {
    display: block;
    width: 100%;
    --kui-input-default-width: 100%;
  }

  .dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
  }

  :deep(.type-form .el-form-item__content) {
    display: block;
    width: 100%;
  }
</style>
