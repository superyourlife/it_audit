<template>
  <div class="list-management-view">
    <header class="prototype-page-header"
      ><div><h2>汇总策略</h2><p>维护模型统计结果的汇总范围和执行顺序</p></div
      ><div class="header-actions"
        ><kui-button @click="emit('back')">返回领域</kui-button
        ><kui-button :loading="loading" @click="refresh">刷新</kui-button
        ><kui-button type="primary" @click="openCreate">＋ 新建汇总策略</kui-button></div
      ></header
    >
    <section class="table-panel"
      ><kui-table v-loading="loading" :data="strategies" border
        ><kui-table-column prop="strategyName" label="策略名称" min-width="180" /><kui-table-column
          prop="strategyDesc"
          label="策略说明"
          min-width="260"
        /><kui-table-column label="Handler" min-width="280"
          ><template #default="scope"
            ><span>{{ scope.row.handlerCode }}</span
            ><small class="handler-class">（系统注册处理器）</small></template
          ></kui-table-column
        ><kui-table-column prop="sortNo" label="排序号" width="90" /><kui-table-column
          label="状态"
          width="90"
          ><template #default="scope"
            ><kui-tag :type="scope.row.state === '1' ? 'success' : 'info'">{{
              scope.row.state === "1" ? "启用" : "停用"
            }}</kui-tag></template
          ></kui-table-column
        ><kui-table-column label="操作" width="180"
          ><template #default="scope"
            ><kui-button v-if="scope.row.state === '1'" type="text" @click="openEdit(scope.row)"
              >编辑</kui-button
            ><kui-button
              v-if="scope.row.state === '1'"
              type="text"
              class="danger-action"
              @click="deactivate(scope.row)"
              >停用</kui-button
            ><span v-else class="muted-action">已停用</span></template
          ></kui-table-column
        ></kui-table
      ><kui-empty v-if="!loading && !strategies.length" description="暂无汇总策略" />
    </section>
    <summary-strategy-editor
      v-model="editorVisible"
      :domain-id="domainId"
      :strategy="editingStrategy"
      :handlers="handlers"
      @saved="load"
    />
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref, watch } from "vue";
  import { ElMessage, ElMessageBox } from "element-plus";
  import {
    deleteSummaryStrategy,
    querySummaryStrategies,
    querySummaryStrategyHandlers,
    type TechRiskSummaryStrategy,
    type TechRiskSummaryStrategyHandler,
  } from "../api/summary-strategy";
  import SummaryStrategyEditor from "./SummaryStrategyEditor.vue";

  const props = defineProps<{ domainId: string }>();
  const emit = defineEmits<{ back: [] }>();
  const strategies = ref<TechRiskSummaryStrategy[]>([]);
  const handlers = ref<TechRiskSummaryStrategyHandler[]>([]);
  const loading = ref(false);
  const editorVisible = ref(false);
  const editingStrategy = ref<TechRiskSummaryStrategy>();
  async function load(): Promise<void> {
    loading.value = true;
    try {
      const [strategyResponse, handlerResponse] = await Promise.all([
        querySummaryStrategies({ domainId: props.domainId }),
        querySummaryStrategyHandlers(),
      ]);
      strategies.value = strategyResponse.data || [];
      handlers.value = handlerResponse.data || [];
    } finally {
      loading.value = false;
    }
  }
  function refresh(): void {
    void load().then(() => ElMessage.success("汇总策略已刷新"));
  }
  function openCreate(): void {
    editingStrategy.value = undefined;
    editorVisible.value = true;
  }
  function openEdit(strategy: TechRiskSummaryStrategy): void {
    editingStrategy.value = strategy;
    editorVisible.value = true;
  }
  async function deactivate(strategy: TechRiskSummaryStrategy): Promise<void> {
    await ElMessageBox.confirm(
      `停用后新模型将无法再选择“${strategy.strategyName}”，确认停用吗？`,
      "确认停用汇总策略",
      { type: "warning", confirmButtonText: "确认停用", cancelButtonText: "取消" },
    );
    await deleteSummaryStrategy({ id: strategy.id, revision: strategy.revision });
    ElMessage.success("汇总策略已停用");
    await load();
  }
  watch(() => props.domainId, load);
  onMounted(load);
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
  .handler-class {
    margin-left: 6px;
    color: #8996a5;
  }
  .danger-action {
    color: #e34d59;
  }
  .muted-action {
    color: #8996a5;
  }
</style>
