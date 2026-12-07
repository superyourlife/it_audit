<template>
  <kui-drawer
    :model-value="modelValue"
    title="对象详情"
    direction="rtl"
    size="34%"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <div v-if="object" class="detail-list">
      <div
        ><span>对象名称</span><strong>{{ object.objectName }}</strong></div
      >
      <div
        ><span>对象代码</span><strong>{{ object.objectCode }}</strong></div
      >
      <div
        ><span>对象分类</span><strong>{{ object.categoryName || "—" }}</strong></div
      >
      <div>
        <span>数据来源</span>
        <kui-tag :type="object.sourceType === 'SYNC' ? 'success' : 'info'">
          {{ object.sourceType === "SYNC" ? "同步接入" : "手动创建" }}
        </kui-tag>
      </div>
      <div
        ><span>数据源 ID</span><strong>{{ object.sourceId || "—" }}</strong></div
      >
      <div
        ><span>对象说明</span><strong>{{ object.objectDesc || "—" }}</strong></div
      >
      <div
        ><span>更新时间</span
        ><strong>{{ object.gmtModified || object.gmtCreated || "—" }}</strong></div
      >
    </div>
    <template #footer>
      <div class="drawer-footer">
        <kui-button type="primary" @click="emit('update:modelValue', false)">关闭</kui-button>
      </div>
    </template>
  </kui-drawer>
</template>

<script setup lang="ts">
  import type { TechRiskObject } from "../api/object";

  defineProps<{
    modelValue: boolean;
    object?: TechRiskObject;
  }>();

  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
  }>();
</script>

<style scoped>
  .detail-list {
    display: grid;
    gap: 0;
  }

  .detail-list > div {
    display: grid;
    grid-template-columns: 110px minmax(0, 1fr);
    gap: 16px;
    padding: 14px 0;
    border-bottom: 1px solid #edf0f4;
  }

  .detail-list span {
    color: #7b8794;
  }

  .detail-list strong {
    color: #303844;
    font-weight: 500;
  }

  .drawer-footer {
    display: flex;
    justify-content: flex-end;
  }
</style>
