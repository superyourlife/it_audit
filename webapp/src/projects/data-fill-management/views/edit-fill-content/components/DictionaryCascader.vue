<template>
  <div v-if="readonly" class="readonly-text">{{ selection.text }}</div>
  <div v-else class="dictionary-cascader">
    <kui-cascader
      :id="id"
      :model-value="mode === 'children' ? (selection.values[0] ?? '') : selection.values"
      :options="selection.options"
      :props="cascaderProps"
      :disabled="disabled"
      :aria-required="required"
      :aria-invalid="invalid"
      :aria-describedby="describedby"
      :placeholder="mode === 'children' ? '请选择' : '请选择，可多选'"
      separator=" / "
      show-all-levels
      filterable
      clearable
      @update:model-value="setValue"
    />
    <kui-button
      v-if="selection.values.length && !disabled"
      type="text"
      aria-label="清空选择"
      @click="setValue([])"
      >清空</kui-button
    >
  </div>
</template>

<script setup lang="ts">
  import { computed, ref } from "vue";
  import type { DictionaryItem, FormValue } from "../model/formData";
  import {
    buildDictionaryTree,
    resolveDictionarySelection,
    updateDictionarySelection,
    type DictionaryTreeMode,
  } from "../model/dictionaryTree";

  const props = defineProps<{
    id: string;
    modelValue: FormValue;
    items: DictionaryItem[];
    mode: DictionaryTreeMode;
    disabled: boolean;
    readonly: boolean;
    required: boolean;
    invalid: boolean;
    describedby?: string;
  }>();
  const emit = defineEmits<{
    (event: "update:model-value", value: FormValue): void;
  }>();
  const preferredValues = ref<string[]>([]);
  const tree = computed(() => buildDictionaryTree(props.items, props.mode));
  const selection = computed(() =>
    resolveDictionarySelection(tree.value, props.modelValue, props.mode, preferredValues.value),
  );
  // 严格模式配合禁用父节点，只允许展开分组；叶子不继承父节点的禁用状态。
  const cascaderProps = computed(() => ({
    multiple: props.mode !== "children",
    emitPath: false,
    checkStrictly: true,
  }));
  const setValue = (input: unknown) => {
    if (props.disabled || props.readonly) return;
    const next = updateDictionarySelection(selection.value, input, props.mode);
    preferredValues.value = next.values;
    emit("update:model-value", next.value);
  };
</script>

<style scoped lang="scss">
  .dictionary-cascader {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  :deep(.kui-cascader-wrapper) {
    flex: 1;
    min-width: 0;
  }

  :deep(.el-cascader) {
    width: 100%;
  }
</style>
