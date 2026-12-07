<template>
  <kui-drawer
    :model-value="visible"
    :title="value.id ? '编辑定时任务' : '新建定时任务'"
    size="720px"
    @close="emit('close')"
    ><div class="drawer-body"
      ><div class="form-grid"
        ><label class="field full"
          ><span class="field-label required">任务名称</span
          ><kui-input v-model="value.name" /></label
        ><label class="field"
          ><span class="field-label required">关联模型</span
          ><kui-select v-model="value.modelId" @change="emit('modelChange', value.modelId)"
            ><kui-option
              v-for="item in models"
              :key="item.id"
              :label="`${item.name}（${item.version}）`"
              :value="item.id" /></kui-select></label
        ><label class="field"
          ><span class="field-label required">时间策略</span
          ><kui-select v-model="value.timeStrategyId"
            ><kui-option
              v-for="item in strategies"
              :key="item.id"
              :label="item.strategyName || item.name || item.id"
              :value="item.id" /></kui-select></label
        ><label class="field"
          ><span class="field-label required">首次执行时间</span
          ><kui-date
            v-model="value.firstRunTime"
            type="datetime"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择首次执行时间" /></label
        ><label class="field"
          ><span class="field-label required">循环周期</span
          ><kui-select v-model="value.period"
            ><kui-option label="每天" value="DAILY" /><kui-option
              label="每周"
              value="WEEKLY" /><kui-option label="每月" value="MONTHLY" /><kui-option
              label="每季度"
              value="QUARTERLY" /><kui-option label="每年" value="YEARLY" /></kui-select></label
        ><div class="next-run field"
          ><span class="field-label">下次执行时间</span
          ><strong>{{ schedule?.nextRunTime || "保存后由服务端计算" }}</strong></div
        ><div class="field full"
          ><span class="field-label required">对象范围</span
          ><object-scope-selector
            v-model="editableScope"
            :categories="categories"
            :scenes="scenes"
            :total-object-count="totalObjectCount" /></div
        ><label class="checkbox-line full"
          ><input v-model="value.enabled" type="checkbox" /> 保存后立即启用</label
        ></div
      ></div
    ><template #footer
      ><kui-button @click="emit('close')">取消</kui-button
      ><kui-button type="primary" :loading="saving" @click="save">保存</kui-button></template
    ></kui-drawer
  >
</template>
<script setup lang="ts">
  import { computed, reactive, ref, watch } from "vue";
  import { addSchedule, modifySchedule } from "../api";
  import { withCurrentObjectCount } from "../object-scope";
  import { isScheduleSaveAllowed, toScheduleSaveRequest } from "../schedule-contract";
  import type {
    RiskModel,
    TechRiskResourceOption,
    TechRiskRunScope,
    TechRiskSchedule,
    TechRiskScheduleSave,
    TechRiskSceneOption,
  } from "../types";
  import ObjectScopeSelector from "./ObjectScopeSelector.vue";
  const props = defineProps<{
    visible: boolean;
    schedule?: TechRiskSchedule;
    modelId: string;
    models: RiskModel[];
    strategies: TechRiskResourceOption[];
    categories: TechRiskResourceOption[];
    scenes: TechRiskSceneOption[];
    totalObjectCount: number;
  }>();
  const emit = defineEmits<{ close: []; saved: []; modelChange: [modelId: string] }>();
  const empty = (): TechRiskScheduleSave => ({
    name: "",
    modelId: props.modelId,
    timeStrategyId: "",
    scope: { type: "CATEGORY", categoryIds: [], sceneIds: [], objectCount: 0 },
    firstRunTime: "",
    period: "MONTHLY",
    enabled: true,
  });
  const value = reactive<TechRiskScheduleSave>(empty()),
    saving = ref(false);
  const originalScope = ref<TechRiskRunScope>();
  const cloneScope = (scope: TechRiskRunScope): TechRiskRunScope => ({
    ...scope,
    categoryIds: [...scope.categoryIds],
    sceneIds: [...scope.sceneIds],
  });
  const editableScope = computed<TechRiskRunScope>({
    get: () =>
      withCurrentObjectCount(value.scope, props.scenes, props.totalObjectCount, props.categories),
    set: (scope) => {
      value.scope = cloneScope(scope);
    },
  });
  watch(
    () => [props.visible, props.schedule],
    () => {
      originalScope.value = props.schedule ? cloneScope(props.schedule.scope) : undefined;
      Object.assign(
        value,
        empty(),
        props.schedule ? { ...props.schedule, scope: cloneScope(props.schedule.scope) } : {},
      );
    },
    { immediate: true, deep: true },
  );
  async function save(): Promise<void> {
    const scope = editableScope.value;
    if (
      !value.name ||
      !value.modelId ||
      !value.timeStrategyId ||
      !value.firstRunTime ||
      !isScheduleSaveAllowed(scope, originalScope.value)
    ) {
      window.alert("请完整填写任务名称、模型、时间策略、首次执行时间和对象范围");
      return;
    }
    saving.value = true;
    try {
      const request = toScheduleSaveRequest({ ...value, scope });
      if (value.id) await modifySchedule(request);
      else await addSchedule(request);
      emit("saved");
    } finally {
      saving.value = false;
    }
  }
</script>
<style scoped>
  .drawer-body {
    padding: 0 24px 8px;
  }
  .form-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 16px 20px;
  }
  .field {
    min-width: 0;
  }
  .full {
    grid-column: 1 / -1;
  }
  .field-label {
    display: block;
    margin-bottom: 8px;
    color: #4f6074;
  }
  .required:before {
    content: "* ";
    color: #e34d59;
  }
  .next-run {
    min-height: 60px;
  }
  .next-run strong {
    display: block;
    margin-top: 12px;
    color: #1f2d3d;
  }
  .checkbox-line {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #27384c;
  }
  .checkbox-line input {
    margin: 0;
  }
  @media (max-width: 720px) {
    .form-grid {
      grid-template-columns: 1fr;
    }
  }
</style>
