<template>
  <kui-dialog v-model="visible" :title="title" width="980px" :show-footer="false">
    <div v-loading="loading" class="asset-detail-body">
      <el-alert
        v-for="warning in detail?.warnings || []"
        :key="warning"
        :title="warning"
        type="warning"
        :closable="false"
      />
      <el-descriptions v-if="detail" :column="1" border
        ><el-descriptions-item v-for="column in columns" :key="column.code" :label="column.name">{{
          assetCell(detail, column.code)
        }}</el-descriptions-item></el-descriptions
      >
      <section
        v-for="(value, sectionTitle) in detail?.details || {}"
        :key="sectionTitle"
        class="nested-detail"
      >
        <h3>{{ sectionTitle }}</h3>
        <el-table v-if="Array.isArray(value) && value.length" :data="value" border>
          <el-table-column
            v-for="field in detailColumns(value)"
            :key="field"
            :label="detailFieldName(field)"
            min-width="160"
          >
            <template #default="{ row }">{{ detailValue(row[field]) }}</template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="暂无明细" :image-size="60" />
      </section>
    </div>
  </kui-dialog>
</template>

<script setup lang="ts">
  import type { AssetColumn, AssetRow } from "../types";
  import { assetCell, detailColumns, detailFieldName, detailValue } from "../utils/format";
  const visible = defineModel<boolean>({ required: true });
  defineProps<{ title: string; loading: boolean; detail?: AssetRow; columns: AssetColumn[] }>();
</script>

<style scoped lang="scss">
  .asset-detail-body {
    box-sizing: border-box;
    position: relative;
    min-height: 200px;
    max-height: 60vh;
    overflow-y: auto;
    padding-right: 6px;
  }

  .nested-detail {
    margin-top: 20px;

    h3 {
      margin: 0 0 10px;
      color: #24354a;
      font-size: 14px;
      font-weight: 700;
    }
  }
</style>
