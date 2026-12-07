<template>
  <kui-drawer
    :model-value="visible"
    :title="strategy ? '编辑汇总策略' : '新建汇总策略'"
    size="560px"
    destroy-on-close
    @update:model-value="visible = $event"
  >
    <kui-form label-position="top" class="strategy-form">
      <div class="form-section">
        <div class="section-heading">基本信息</div>
        <kui-form-item label="策略名称" required
          ><kui-input
            v-model="form.strategyName"
            width="100%"
            maxlength="100"
            placeholder="请输入策略名称"
        /></kui-form-item>
        <kui-form-item label="策略说明"
          ><kui-input
            v-model="form.strategyDesc"
            width="100%"
            maxlength="500"
            type="textarea"
            :rows="4"
            placeholder="说明该策略生成的统计范围"
        /></kui-form-item>
      </div>
      <div class="form-section">
        <div class="section-heading">执行配置</div>
        <kui-form-item label="处理器" required
          ><kui-select
            v-model="form.handlerCode"
            :disabled="Boolean(strategy)"
            width="100%"
            placeholder="请选择已注册处理器"
            ><kui-option
              v-for="handler in handlers"
              :key="handler.beanName"
              :label="`${handler.displayName}（${handler.beanName}）`"
              :value="handler.beanName" /></kui-select
        ></kui-form-item>
        <div class="config-row">
          <kui-form-item label="排序号" required>
            <kui-number
              v-model="form.sortNo"
              width="100%"
              :min="0"
              :max="9999"
              :precision="0"
            />
            <span class="field-tip">数字越小越靠前</span>
          </kui-form-item>
          <kui-form-item label="状态">
            <kui-switch v-model="enabled" active-text="启用" inactive-text="停用" />
          </kui-form-item>
        </div>
      </div>
    </kui-form>
    <template #footer
      ><div class="drawer-footer"
        ><kui-button @click="close">取消</kui-button
        ><kui-button type="primary" :loading="saving" @click="submit">保存</kui-button></div
    ></template>
  </kui-drawer>
</template>

<script setup lang="ts">
  import { computed, reactive, ref, watch } from "vue";
  import { ElMessage } from "element-plus";
  import {
    addSummaryStrategy,
    modifySummaryStrategy,
    type TechRiskSummaryStrategy,
    type TechRiskSummaryStrategyHandler,
  } from "../api/summary-strategy";

  const props = defineProps<{
    modelValue: boolean;
    domainId: string;
    strategy?: TechRiskSummaryStrategy;
    handlers: TechRiskSummaryStrategyHandler[];
  }>();
  const emit = defineEmits<{ "update:modelValue": [value: boolean]; saved: [] }>();
  const visible = computed({
    get: () => props.modelValue,
    set: (value) => emit("update:modelValue", value),
  });
  const form = reactive({ strategyName: "", strategyDesc: "", handlerCode: "", sortNo: 10 });
  const enabled = ref(true);
  const saving = ref(false);
  watch(
    () => [props.modelValue, props.strategy, props.handlers],
    () => {
      if (props.modelValue) reset();
    },
    { deep: true },
  );
  function reset(): void {
    form.strategyName = props.strategy?.strategyName || "";
    form.strategyDesc = props.strategy?.strategyDesc || "";
    form.handlerCode = props.strategy?.handlerCode || props.handlers[0]?.beanName || "";
    form.sortNo = props.strategy?.sortNo ?? (props.handlers.length + 1) * 10;
    enabled.value = props.strategy ? props.strategy.state === "1" : true;
  }
  function close(): void {
    visible.value = false;
  }
  async function submit(): Promise<void> {
    if (
      !form.strategyName.trim() ||
      !form.handlerCode ||
      !Number.isInteger(form.sortNo) ||
      form.sortNo < 0
    ) {
      ElMessage.warning("请完整填写汇总策略配置");
      return;
    }
    saving.value = true;
    try {
      if (props.strategy)
        await modifySummaryStrategy({
          ...form,
          domainId: props.strategy.domainId,
          id: props.strategy.id,
          revision: props.strategy.revision,
          state: enabled.value ? "1" : "0",
        });
      else
        await addSummaryStrategy({
          ...form,
          domainId: props.domainId,
          state: enabled.value ? "1" : "0",
        });
      ElMessage.success("汇总策略已保存");
      emit("saved");
      close();
    } finally {
      saving.value = false;
    }
  }
</script>

<style scoped>
  .strategy-form {
    display: block !important;
    width: 100%;
    padding: 0;
  }
  .form-section {
    width: 100%;
    padding: 0 0 22px;
    margin-bottom: 22px;
    border-bottom: 1px solid #edf1f5;
  }
  .form-section:last-child {
    padding-bottom: 0;
    margin-bottom: 0;
    border-bottom: 0;
  }
  .section-heading {
    margin-bottom: 18px;
    color: #27384c;
    font-size: 15px;
    font-weight: 600;
  }
  .strategy-form :deep(.kui-input),
  .strategy-form :deep(.kui-select),
  .strategy-form :deep(.kui-number),
  .strategy-form :deep(.el-input),
  .strategy-form :deep(.el-select),
  .strategy-form :deep(.el-input-number) {
    width: 100%;
  }
  .strategy-form :deep(.kui-form-item) {
    margin-bottom: 18px;
  }
  .strategy-form :deep(.kui-form-item:last-child) {
    margin-bottom: 0;
  }
  .config-row {
    display: grid;
    grid-template-columns: minmax(0, 1fr) minmax(150px, 0.8fr);
    gap: 20px;
    align-items: start;
  }
  .field-tip {
    display: block;
    margin-top: 6px;
    color: #8a98a8;
    font-size: 12px;
  }
  .drawer-footer {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
  }
</style>
