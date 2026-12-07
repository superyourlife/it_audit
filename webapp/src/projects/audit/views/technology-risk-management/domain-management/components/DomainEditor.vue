<template>
  <kui-drawer
    :model-value="modelValue"
    :title="editorView.title"
    :direction="editorView.direction"
    :size="editorView.size"
    :close-on-click-modal="!submitting"
    :close-on-press-escape="!submitting"
    destroy-on-close
    @update:model-value="updateVisible"
  >
    <kui-form
      class="domain-editor-form"
      label-position="top"
      :style="{ '--kui-input-default-width': editorView.controlWidth }"
    >
      <div
        :class="['domain-form-list', editorView.layout]"
        :style="{ gridTemplateColumns: editorView.gridTemplateColumns }"
      >
        <kui-form-item label="领域名称" required>
          <kui-input
            v-model="form.domainName"
            class="domain-field-control"
            maxlength="100"
            placeholder="请输入领域名称"
          />
        </kui-form-item>

        <kui-form-item label="领域编码" required>
          <kui-input
            v-model="form.domainCode"
            class="domain-field-control"
            maxlength="64"
            placeholder="大写字母、数字或下划线"
          />
        </kui-form-item>

        <kui-form-item label="领域说明">
          <kui-input
            v-model="form.domainDesc"
            class="domain-field-control"
            :type="editorView.descriptionControl"
            maxlength="500"
            placeholder="请输入领域说明"
          />
        </kui-form-item>

        <kui-form-item label="默认时间策略">
          <kui-select
            v-model="form.defaultTimeStrategyId"
            class="domain-field-control"
            :options="strategyOptions"
            value-key="value"
            label-key="label"
            clearable
            :disabled="editorView.strategyDisabled"
            :placeholder="editorView.strategyPlaceholder"
          />
        </kui-form-item>

        <kui-form-item label="状态">
          <kui-select
            v-model="form.state"
            class="domain-field-control"
            :options="stateOptions"
            value-key="value"
            label-key="label"
          />
        </kui-form-item>
      </div>
    </kui-form>

    <template #footer>
      <div class="domain-drawer-footer">
        <kui-button :disabled="submitting" @click="updateVisible(false)">取消</kui-button>
        <kui-button type="primary" :loading="submitting" @click="save">保存</kui-button>
      </div>
    </template>
  </kui-drawer>
</template>

<script setup lang="ts">
  import { computed, reactive, ref, watch } from "vue";
  import { ElMessage } from "element-plus";

  import { addDomain, modifyDomain, type TechRiskDomain } from "../api";
  import { queryTimeStrategies, type TechRiskTimeStrategy } from "../api/time-strategy";
  import { submitDomainEditor, type DomainEditorForm } from "../domain-editor-submit";
  import { createDomainEditorView } from "../domain-editor-view";

  interface SelectOption {
    value: string;
    label: string;
  }

  const props = defineProps<{
    modelValue: boolean;
    domain?: TechRiskDomain;
  }>();

  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "saved"): void;
  }>();

  const form = reactive<DomainEditorForm>(createEmptyForm());
  const timeStrategies = ref<TechRiskTimeStrategy[]>([]);
  const submitting = ref(false);
  const editorView = computed(() => createDomainEditorView(Boolean(props.domain)));
  const strategyOptions = computed<SelectOption[]>(() =>
    timeStrategies.value.map((strategy) => ({
      value: strategy.id,
      label: strategy.strategyName,
    })),
  );
  const stateOptions: SelectOption[] = [
    { value: "1", label: "启用" },
    { value: "0", label: "停用" },
  ];

  function createEmptyForm(): DomainEditorForm {
    return {
      domainName: "",
      domainCode: "",
      domainDesc: "",
      state: "1",
    };
  }

  function resetForm(): void {
    Object.assign(form, createEmptyForm(), props.domain || {});
    if (!props.domain) {
      delete form.id;
      delete form.revision;
      delete form.defaultTimeStrategyId;
    }
  }

  async function loadTimeStrategies(): Promise<void> {
    timeStrategies.value = [];
    if (!props.domain?.id) return;

    const response = await queryTimeStrategies({ domainId: props.domain.id });
    timeStrategies.value = response.data || [];
  }

  function updateVisible(visible: boolean): void {
    if (submitting.value && !visible) return;
    emit("update:modelValue", visible);
  }

  async function save(): Promise<void> {
    if (!form.domainName.trim() || !form.domainCode.trim()) {
      ElMessage.warning("请填写领域名称和领域编码");
      return;
    }

    submitting.value = true;
    try {
      await submitDomainEditor(form, {
        add: addDomain,
        modify: modifyDomain,
      });
      ElMessage.success("领域已保存");
      emit("update:modelValue", false);
      emit("saved");
    } finally {
      submitting.value = false;
    }
  }

  watch(
    () => [props.modelValue, props.domain?.id] as const,
    async ([visible]) => {
      if (!visible) return;
      resetForm();
      await loadTimeStrategies();
    },
    { immediate: true },
  );
</script>

<style scoped>
  .domain-editor-form {
    display: block;
    width: 100%;
    padding: 0;
  }

  .domain-form-list {
    display: grid;
    width: 100%;
    grid-template-columns: minmax(0, 1fr) !important;
    gap: 0;
  }

  .domain-field-control {
    width: 100%;
  }

  .domain-drawer-footer {
    display: flex;
    width: 100%;
    justify-content: flex-end;
    gap: 8px;
  }

  :deep(.domain-editor-form .kui-form-item),
  :deep(.domain-editor-form .el-form-item) {
    width: 100%;
    margin-bottom: 0;
  }

  :deep(.domain-editor-form .el-form-item__content) {
    display: block;
    width: 100%;
    min-width: 0;
  }
</style>
