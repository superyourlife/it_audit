<template>
  <kui-drawer
    :model-value="modelValue"
    :title="strategy ? '编辑时间策略' : '新建时间策略'"
    size="620px"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <div class="strategy-form">
      <label class="form-field">
        <span class="field-label required">策略名称</span>
        <kui-input v-model="form.strategyName" maxlength="100" />
      </label>

      <label class="form-field">
        <span class="field-label required">排序号</span>
        <kui-number
          v-model="form.sortNo"
          :min="0"
          :precision="0"
          controls-position="right"
          width="260"
        />
        <small class="muted">数字越小越靠前。</small>
      </label>

      <div class="form-field full">
        <span class="field-label required">策略类型</span>
        <div class="segmented">
          <button
            type="button"
            class="segment"
            :class="{ active: form.strategyType === 'FIXED' }"
            @click="form.strategyType = 'FIXED'"
          >
            固定日期
          </button>
          <button
            type="button"
            class="segment"
            :class="{ active: form.strategyType === 'DYNAMIC' }"
            @click="form.strategyType = 'DYNAMIC'"
          >
            动态计算
          </button>
        </div>
      </div>

      <section v-if="form.strategyType === 'FIXED'" class="config-section full">
        <h4>固定日期</h4>
        <div class="segmented mode-segmented">
          <button
            type="button"
            class="segment"
            :class="{ active: form.fixedMode === 'RANGE' }"
            @click="form.fixedMode = 'RANGE'"
          >
            时间范围
          </button>
          <button
            type="button"
            class="segment"
            :class="{ active: form.fixedMode === 'POINT' }"
            @click="form.fixedMode = 'POINT'"
          >
            固定时间点
          </button>
        </div>

        <template v-if="form.fixedMode === 'RANGE'">
          <p class="muted">时间范围精确到秒。</p>
          <label class="form-field">
            <span class="field-label required">时间范围</span>
            <kui-date
              v-model="form.timeRange"
              type="datetimerange"
              format="YYYY-MM-DD HH:mm:ss"
              value-format="YYYY-MM-DD HH:mm:ss"
              range-separator="至"
              start-placeholder="请选择开始时间"
              end-placeholder="请选择结束时间"
              style="width: 100%"
            />
          </label>
        </template>

        <label v-else class="form-field">
          <span class="field-label required">固定时间点</span>
          <kui-input v-model="form.timePoint" placeholder="2025 / 2025-01 / 2025-01-01" />
          <small class="muted">单值支持年、年月或完整日期。</small>
        </label>
      </section>

      <section v-else class="config-section full">
        <h4>动态计算</h4>
        <label class="form-field">
          <span class="field-label required">Handler Bean Code</span>
          <kui-select
            v-model="form.handlerCode"
            :options="handlerOptions"
            value-key="value"
            label-key="label"
            placeholder="请选择时间处理类"
            style="width: 100%"
          />
          <small v-if="selectedHandler" class="muted">
            Bean Code：{{ selectedHandler.beanName }}
          </small>
        </label>
      </section>
    </div>

    <template #footer>
      <kui-button @click="emit('update:modelValue', false)">取消</kui-button>
      <kui-button type="primary" :loading="saving" @click="save">保存</kui-button>
    </template>
  </kui-drawer>
</template>

<script setup lang="ts">
  import { computed, reactive, ref, watch } from "vue";
  import { ElMessage } from "element-plus";

  import {
    addTimeStrategy,
    modifyTimeStrategy,
    queryTimeStrategyHandlers,
    type TechRiskTimeStrategy,
    type TechRiskTimeStrategyAdd,
    type TechRiskTimeStrategyFixedMode,
    type TechRiskTimeStrategyHandler,
    type TechRiskTimeStrategyType,
  } from "../api/time-strategy";

  interface StrategyForm {
    id?: string;
    strategyName: string;
    strategyType: TechRiskTimeStrategyType;
    fixedMode: TechRiskTimeStrategyFixedMode;
    timeRange: string[];
    timePoint: string;
    handlerCode: string;
    sortNo: number;
    revision?: number;
  }

  const props = defineProps<{
    modelValue: boolean;
    domainId: string;
    strategy?: TechRiskTimeStrategy;
  }>();
  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "saved"): void;
  }>();

  const saving = ref(false);
  const handlers = ref<TechRiskTimeStrategyHandler[]>([]);
  const form = reactive<StrategyForm>({
    strategyName: "",
    strategyType: "FIXED",
    fixedMode: "RANGE",
    timeRange: [],
    timePoint: "",
    handlerCode: "",
    sortNo: 0,
  });
  const handlerOptions = computed(() =>
    handlers.value.map((item) => ({ value: item.beanName, label: item.displayName })),
  );
  const selectedHandler = computed(() =>
    handlers.value.find((item) => item.beanName === form.handlerCode),
  );

  async function reset(): Promise<void> {
    handlers.value = (await queryTimeStrategyHandlers()).data || [];
    Object.assign(form, {
      id: props.strategy?.id,
      strategyName: props.strategy?.strategyName || "",
      strategyType: props.strategy?.strategyType || "FIXED",
      fixedMode: props.strategy?.fixedMode || "RANGE",
      timeRange:
        props.strategy?.startTime && props.strategy?.endTime
          ? [props.strategy.startTime, props.strategy.endTime]
          : [],
      timePoint: props.strategy?.timePoint || "",
      handlerCode: props.strategy?.handlerCode || handlers.value[0]?.beanName || "",
      sortNo: props.strategy?.sortNo ?? 0,
      revision: props.strategy?.revision,
    });
  }

  function validate(): boolean {
    if (!form.strategyName.trim()) {
      ElMessage.warning("请填写策略名称");
      return false;
    }
    if (form.strategyType === "DYNAMIC" && !form.handlerCode.trim()) {
      ElMessage.warning("请选择时间处理类");
      return false;
    }
    if (form.strategyType === "FIXED" && form.fixedMode === "POINT") {
      if (!/^\d{4}(-\d{2}(-\d{2})?)?$/.test(form.timePoint)) {
        ElMessage.warning("固定时间点格式必须为 2025、2025-01 或 2025-01-01");
        return false;
      }
    }
    if (form.strategyType === "FIXED" && form.fixedMode === "RANGE") {
      const [startTime, endTime] = form.timeRange || [];
      if (!startTime || !endTime) {
        ElMessage.warning("请选择开始时间和结束时间");
        return false;
      }
      if (endTime <= startTime) {
        ElMessage.warning("结束时间必须晚于开始时间");
        return false;
      }
    }
    return true;
  }

  async function save(): Promise<void> {
    if (!validate()) return;
    const body: TechRiskTimeStrategyAdd = {
      domainId: props.domainId,
      strategyName: form.strategyName.trim(),
      strategyType: form.strategyType,
      fixedMode: form.strategyType === "FIXED" ? form.fixedMode : undefined,
      startTime:
        form.strategyType === "FIXED" && form.fixedMode === "RANGE"
          ? form.timeRange[0]
          : undefined,
      endTime:
        form.strategyType === "FIXED" && form.fixedMode === "RANGE"
          ? form.timeRange[1]
          : undefined,
      timePoint:
        form.strategyType === "FIXED" && form.fixedMode === "POINT" ? form.timePoint : undefined,
      handlerCode: form.strategyType === "DYNAMIC" ? form.handlerCode.trim() : undefined,
      sortNo: form.sortNo,
      state: props.strategy?.state || "1",
    };
    saving.value = true;
    try {
      if (form.id && form.revision !== undefined) {
        await modifyTimeStrategy({ ...body, id: form.id, revision: form.revision });
      } else {
        await addTimeStrategy(body);
      }
      ElMessage.success("时间策略已保存");
      emit("saved");
      emit("update:modelValue", false);
    } finally {
      saving.value = false;
    }
  }

  watch(
    () => props.modelValue,
    (visible) => visible && reset(),
    { immediate: true },
  );
</script>

<style scoped>
  .strategy-form {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20px 18px;
  }
  .form-field {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
  .field-label {
    color: #344054;
    font-size: 14px;
  }
  .field-label.required::after {
    content: " *";
    color: #e34d59;
  }
  .full {
    grid-column: 1 / -1;
  }
  .segmented {
    display: inline-flex;
    width: 100%;
    padding: 3px;
    border-radius: 6px;
    background: #f2f4f7;
  }
  .segment {
    flex: 1;
    min-height: 32px;
    border: 0;
    border-radius: 4px;
    background: transparent;
    color: #667085;
    cursor: pointer;
  }
  .segment.active {
    background: #fff;
    color: #2a60a2;
    box-shadow: 0 1px 3px rgb(16 24 40 / 12%);
  }
  .config-section {
    padding: 18px;
    border: 1px solid #dce3eb;
    border-radius: 6px;
    background: #f8fafc;
  }
  .config-section h4 {
    margin: 0 0 14px;
    color: #1f2937;
  }
  .mode-segmented {
    width: 280px;
    margin-bottom: 14px;
  }
  .muted {
    margin: 0;
    color: #7b8794;
    font-size: 13px;
  }
</style>
