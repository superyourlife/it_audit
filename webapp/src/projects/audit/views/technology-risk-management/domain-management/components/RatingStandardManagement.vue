<template>
  <div class="list-management-view">
    <header class="prototype-page-header">
      <div><h2>评级标准</h2><p>维护得分区间到等级的映射，模型配置时可选择</p></div>
      <div class="header-actions">
        <kui-button @click="emit('back')">返回领域</kui-button>
        <kui-button :loading="loading" @click="refreshStandards">刷新</kui-button>
        <kui-button type="primary" @click="openCreate">＋ 新建评级标准</kui-button>
      </div>
    </header>
    <div class="rating-callout"
      >评级标准定义“得分区间 →
      等级”的映射。模型配置时选择一套标准，运行结果按该标准输出对象评级。</div
    >
    <section class="table-panel">
      <kui-table v-loading="loading" :data="standards" border>
        <kui-table-column prop="standardName" label="标准名称" min-width="180" />
        <kui-table-column label="说明" min-width="180">
          <template #default="scope">{{ scope.row.standardDesc || "—" }}</template>
        </kui-table-column>
        <kui-table-column label="评级分段" min-width="360"
          ><template #default="scope"
            ><div class="rating-tags"
              ><kui-tag
                v-for="(segment, index) in scope.row.segments"
                :key="segment.id || index"
                type="success"
                >{{ formatRatingRange(segment) }}</kui-tag
              ></div
            ></template
          ></kui-table-column
        >
        <kui-table-column prop="segmentCount" label="分段数" width="90" />
        <kui-table-column label="操作" width="150"
          ><template #default="scope"
            ><kui-button type="text" @click="openEdit(scope.row)">编辑</kui-button
            ><kui-button type="text" class="danger-action" @click="remove(scope.row)"
              >删除</kui-button
            ></template
          ></kui-table-column
        >
      </kui-table>
      <div class="table-total">共 {{ standards.length }} 套标准</div>
    </section>
    <rating-standard-editor
      v-model="editorVisible"
      :domain-id="domainId"
      :standards="allStandards"
      :standard="editingStandard"
      @saved="refreshStandards"
    />
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref, watch } from "vue";
  import { ElMessage, ElMessageBox } from "element-plus";

  import {
    deleteRatingStandard,
    queryRatingStandards,
    type TechRiskRatingStandard,
  } from "../api/rating-standard";
  import { formatRatingRange } from "../rating-range";
  import RatingStandardEditor from "./RatingStandardEditor.vue";

  const props = defineProps<{ domainId: string }>();
  const emit = defineEmits<{
    (event: "back"): void;
  }>();
  const standards = ref<TechRiskRatingStandard[]>([]);
  const allStandards = ref<TechRiskRatingStandard[]>([]);
  const loading = ref(false);
  const editorVisible = ref(false);
  const editingStandard = ref<TechRiskRatingStandard>();

  async function loadStandards(): Promise<void> {
    loading.value = true;
    try {
      // 仅查询启用记录，避免软删除（停用）的标准仍显示为幽灵记录
      const [currentResponse, allResponse] = await Promise.all([
        queryRatingStandards({ domainId: props.domainId, state: "1" }),
        queryRatingStandards({ state: "1" }),
      ]);
      standards.value = currentResponse.data || [];
      allStandards.value = allResponse.data || [];
    } finally {
      loading.value = false;
    }
  }
  async function refreshStandards(): Promise<void> {
    await loadStandards();
    ElMessage.success("评级标准已刷新");
  }
  function openCreate(): void {
    editingStandard.value = undefined;
    editorVisible.value = true;
  }
  function openEdit(standard: TechRiskRatingStandard): void {
    editingStandard.value = standard;
    editorVisible.value = true;
  }
  async function remove(standard: TechRiskRatingStandard): Promise<void> {
    await ElMessageBox.confirm(
      `删除后模型将无法再选择“${standard.standardName}”。确认删除吗？`,
      "确认删除评级标准",
      { type: "warning", confirmButtonText: "确认删除", cancelButtonText: "取消" },
    );
    await deleteRatingStandard({ id: standard.id, revision: standard.revision });
    ElMessage.success("评级标准已删除");
    await loadStandards();
  }
  watch(() => props.domainId, loadStandards);
  onMounted(loadStandards);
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
  .rating-callout {
    margin-bottom: 12px;
    padding: 12px 14px;
    border: 1px solid #dceaf9;
    border-radius: 5px;
    background: #f8fbff;
    color: #3b5e7e;
  }
  .table-panel {
    border: 1px solid #dce3eb;
    border-radius: 6px;
    background: #fff;
  }
  .rating-tags {
    display: flex;
    gap: 6px;
    flex-wrap: wrap;
  }
  .table-total {
    padding: 12px 14px;
    color: #7b8794;
  }
  .danger-action {
    color: #e34d59;
  }
</style>
