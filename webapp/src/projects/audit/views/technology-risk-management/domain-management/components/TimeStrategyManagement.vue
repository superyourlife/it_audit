<template>
  <div class="list-management-view">
    <header class="prototype-page-header">
      <div>
        <h2>时间策略</h2>
        <p>固定日期支持时间范围或固定时间点；默认策略在列表操作中设置</p>
      </div>
      <div class="header-actions">
        <kui-button @click="emit('back')">返回领域</kui-button>
        <kui-button :loading="loading" @click="refreshStrategies">刷新</kui-button>
        <kui-button type="primary" @click="openCreate">＋ 新建策略</kui-button>
      </div>
    </header>
    <section class="table-panel">
      <kui-table v-loading="loading" :key="tableVersion" :data="strategies" border>
        <kui-table-column label="策略名称" min-width="220">
          <template #default="scope">
            <span class="strategy-name">{{ scope.row.strategyName }}</span>
            <kui-tag v-if="scope.row.isDefault" type="success" class="default-tag">默认</kui-tag>
          </template>
        </kui-table-column>
        <kui-table-column label="策略模式">
          <template #default="scope">
            {{ formatTimeStrategyMode(scope.row.strategyType, scope.row.fixedMode) }}
          </template>
        </kui-table-column>
        <kui-table-column label="时间值 / 处理类" min-width="280">
          <template #default="scope">{{ formatTimeStrategyValue(scope.row, handlers) }}</template>
        </kui-table-column>
        <kui-table-column prop="sortNo" label="排序号" width="100" />
        <kui-table-column label="操作" width="240">
          <template #default="scope">
            <kui-button type="text" @click="openEdit(scope.row)">编辑</kui-button>
            <kui-button v-if="!scope.row.isDefault" type="text" @click="setDefault(scope.row)">
              设为默认
            </kui-button>
            <kui-button type="text" class="danger-action" @click="remove(scope.row)">
              删除
            </kui-button>
          </template>
        </kui-table-column>
      </kui-table>
    </section>
    <time-strategy-editor
      v-model="editorVisible"
      :domain-id="domainId"
      :strategy="editingStrategy"
      @saved="handleStrategySaved"
    />
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref, watch } from "vue";
  import { ElMessage, ElMessageBox } from "element-plus";

  import {
    deleteTimeStrategy,
    queryTimeStrategies,
    queryTimeStrategyHandlers,
    setDefaultTimeStrategy,
    type TechRiskTimeStrategy,
    type TechRiskTimeStrategyHandler,
  } from "../api/time-strategy";
  import { formatTimeStrategyMode, formatTimeStrategyValue } from "../time-strategy-display";
  import TimeStrategyEditor from "./TimeStrategyEditor.vue";

  const props = defineProps<{ domainId: string }>();
  const emit = defineEmits<{
    (event: "back"): void;
  }>();
  const strategies = ref<TechRiskTimeStrategy[]>([]);
  const handlers = ref<TechRiskTimeStrategyHandler[]>([]);
  const tableVersion = ref(0);
  const loading = ref(false);
  const editorVisible = ref(false);
  const editingStrategy = ref<TechRiskTimeStrategy>();

  async function loadStrategies(): Promise<void> {
    loading.value = true;
    try {
      const [strategyResponse, handlerResponse] = await Promise.all([
        queryTimeStrategies({ domainId: props.domainId }),
        queryTimeStrategyHandlers(),
      ]);
      strategies.value = strategyResponse.data || [];
      handlers.value = handlerResponse.data || [];
    } finally {
      loading.value = false;
    }
  }
  function openCreate(): void {
    editingStrategy.value = undefined;
    editorVisible.value = true;
  }
  function openEdit(strategy: TechRiskTimeStrategy): void {
    editingStrategy.value = strategy;
    editorVisible.value = true;
  }
  async function handleStrategySaved(): Promise<void> {
    await refreshStrategies();
    tableVersion.value += 1;
  }
  async function refreshStrategies(): Promise<void> {
    await loadStrategies();
    ElMessage.success("时间策略已刷新");
  }
  async function setDefault(strategy: TechRiskTimeStrategy): Promise<void> {
    await setDefaultTimeStrategy(strategy.id);
    ElMessage.success("已设为当前领域默认时间策略");
    await loadStrategies();
  }
  async function remove(strategy: TechRiskTimeStrategy): Promise<void> {
    await ElMessageBox.confirm(
      `删除后模型将无法再选择“${strategy.strategyName}”。确认删除吗？`,
      "确认删除时间策略",
      { type: "warning", confirmButtonText: "确认删除", cancelButtonText: "取消" },
    );
    await deleteTimeStrategy({ id: strategy.id, revision: strategy.revision });
    ElMessage.success("策略已删除");
    await loadStrategies();
  }
  watch(() => props.domainId, loadStrategies);
  onMounted(loadStrategies);
</script>

<style scoped>
  .prototype-page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 14px;
  }
  .prototype-page-header h2 {
    margin: 0 0 6px;
    font-size: 20px;
    color: #1f2937;
  }
  .prototype-page-header p {
    margin: 0;
    color: #7b8794;
  }
  .header-actions {
    display: flex;
    gap: 8px;
  }
  .table-panel {
    border: 1px solid #dce3eb;
    border-radius: 6px;
    background: #fff;
  }
  .strategy-name {
    margin-right: 8px;
  }
  .default-tag {
    vertical-align: middle;
  }
  .danger-action {
    color: #e34d59;
  }
</style>
