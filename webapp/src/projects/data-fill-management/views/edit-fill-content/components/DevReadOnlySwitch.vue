<template>
  <div class="dev-readonly-switch" role="group" aria-label="开发调试：忽略表单只读">
    <span class="dev-readonly-switch__tag">开发调试</span>
    <span class="dev-readonly-switch__label">忽略表单只读</span>
    <kui-switch :model-value="modelValue" @update:model-value="handleChange" />
    <span class="dev-readonly-switch__state" :class="{ 'is-on': modelValue }">
      {{ modelValue ? "已忽略 onlyRead" : "按后端 onlyRead" }}
    </span>
  </div>
</template>

<script lang="ts" setup name="DevReadOnlySwitch">
  withDefaults(
    defineProps<{
      modelValue?: boolean;
    }>(),
    { modelValue: false },
  );

  const emit = defineEmits<{
    (e: "update:modelValue", value: boolean): void;
  }>();

  const handleChange = (value: boolean | string | number) => {
    emit("update:modelValue", Boolean(value));
  };
</script>

<style lang="scss" scoped>
  .dev-readonly-switch {
    position: fixed;
    right: 16px;
    bottom: 16px;
    z-index: 3000;
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 14px;
    border: 1px solid #d9e2f2;
    border-radius: 20px;
    background: #fff;
    box-shadow: 0 4px 16px rgb(0 0 0 / 12%);
    color: #303133;
    font-size: 12px;
    line-height: 1;
    user-select: none;
  }

  .dev-readonly-switch__tag {
    padding: 2px 6px;
    border-radius: 4px;
    background: #e8f0ff;
    color: #3573f3;
    font-size: 12px;
  }

  .dev-readonly-switch__label {
    color: #606266;
  }

  .dev-readonly-switch__state {
    color: #909399;

    &.is-on {
      color: #e6a23c;
    }
  }
</style>
