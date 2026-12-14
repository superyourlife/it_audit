<template>
  <section class="table-card list-panel">
    <header class="table-header list-header">
      <h2 class="table-title"
        >{{ title
        }}<span class="table-count"
          >共 {{ total }} 条展示记录，涉及 {{ institutions }} 家机构</span
        ></h2
      >
      <div class="toolbar">
        <button
          class="btn"
          type="button"
          :disabled="exportLoading || !total || !columns.length"
          @click="emit('export')"
        >
          <img
            v-if="presentation.toolbarIcons"
            class="button-icon"
            :src="networkExportUrl"
            alt=""
          />
          <span v-else class="icon" aria-hidden="true">↓</span
          >{{ exportLoading ? "正在导出…" : presentation.isChange ? "导出" : "导出 Excel" }}
        </button>
        <button
          v-if="presentation.collapsibleFields"
          class="btn"
          type="button"
          :aria-expanded="fieldSettingsVisible"
          aria-controls="asset-field-settings"
          @click="emit('toggleFields')"
          ><img
            v-if="presentation.toolbarIcons"
            class="button-icon"
            :src="networkFieldsUrl"
            alt=""
          />自定义外显字段</button
        >
      </div>
    </header>
    <el-table
      v-loading="loading"
      :data="rows"
      :row-key="(row: AssetRow) => `${row.orgCode}:${row.recordId ?? 'empty'}`"
      border
      stripe
      :max-height="presentation.tableMaxHeight"
      @sort-change="emit('sortChange', $event)"
    >
      <el-table-column
        v-for="column in columns"
        :key="column.code"
        :prop="column.code"
        :label="column.name"
        :min-width="presentation.tableMinWidth"
        :sortable="sortable(column.code) ? 'custom' : false"
        show-overflow-tooltip
      >
        <template #default="{ row }">
          <el-button
            v-if="column.code === '2010405' && row.rectificationFileId"
            link
            type="primary"
            @click.stop="downloadRectification(row.rectificationFileId)"
          >
            下载
          </el-button>
          <template v-else>{{ assetCell(row, column.code) }}</template>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination">
      <span>当前范围 {{ total }} 条展示记录</span>
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="emit('pageChange')"
        @size-change="emit('pageSizeChange')"
      />
    </div>
  </section>
</template>

<script setup lang="ts">
  import { computed } from "vue";
  import { ElMessage } from "element-plus";
  import { downloadRectificationFile } from "../services/asset-api";
  import type { AssetColumn, AssetRow, AssetSortChange } from "../types";
  import { assetCell } from "../utils/format";
  import { categoryPresentation, sortable } from "../config";
  import networkExportUrl from "../assets/network-export.svg?url";
  import networkFieldsUrl from "../assets/network-fields.svg?url";
  const props = defineProps<{
    category: string;
    title: string;
    unit: string;
    columns: AssetColumn[];
    rows: AssetRow[];
    total: number;
    institutions: number;
    loading: boolean;
    exportLoading: boolean;
    fieldSettingsVisible: boolean;
  }>();
  async function downloadRectification(fileCode: string) {
    try {
      await downloadRectificationFile(fileCode);
    } catch {
      ElMessage.error("整改附件下载失败");
    }
  }

  const pageNum = defineModel<number>("pageNum", { required: true });
  const pageSize = defineModel<number>("pageSize", { required: true });
  const presentation = computed(() => categoryPresentation(props.category));
  const emit = defineEmits<{
    export: [];
    toggleFields: [];
    sortChange: [event: AssetSortChange];
    pageChange: [];
    pageSizeChange: [];
  }>();
</script>
