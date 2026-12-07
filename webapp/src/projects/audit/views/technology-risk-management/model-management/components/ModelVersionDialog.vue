<template>
  <kui-dialog :model-value="visible" title="版本管理" width="94%" :show-footer="false" @close="close">
    <div class="version-filters">
      <kui-input v-model="versionNo" clearable placeholder="版本号" @keyup.enter="search" />
      <kui-input v-model="versionName" clearable placeholder="版本名称" @keyup.enter="search" />
      <kui-button type="primary" @click="search">查询</kui-button>
      <kui-button @click="reset">重置</kui-button>
    </div>
    <kui-table :data="rows" table-layout="fixed">
      <kui-table-column prop="versionNo" label="版本号" width="100" />
      <kui-table-column prop="versionName" label="版本名称" min-width="140" />
      <kui-table-column prop="timeStrategyName" label="时间策略" min-width="130" />
      <kui-table-column prop="ratingStandardName" label="评级标准" min-width="130" />
      <kui-table-column label="状态" width="100"><template #default="{ row }">{{ versionStateName(row.versionState) }}</template></kui-table-column>
      <kui-table-column label="操作" width="360" fixed="right">
        <template #default="{ row }"><div class="row-actions">
          <kui-button type="text" @click="view(row.id)">查看完整配置</kui-button>
          <kui-button v-if="row.versionState!=='DRAFT'" type="text" @click="chooseClone(row.id)">基于此版本创建草稿</kui-button>
          <kui-button v-if="['PUBLISHED','ARCHIVED'].includes(row.versionState)" type="text" @click="emit('activate',row.id)">激活</kui-button>
        </div></template>
      </kui-table-column>
    </kui-table>
    <kui-pagination v-if="total > 0" :current-page="pageNum" :page-size="pageSize" :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @update:page-size="changePageSize" @update:current-page="changePage" />
    <div class="dialog-actions"><kui-button @click="close">关闭</kui-button></div>
    <model-version-detail-dialog :visible="Boolean(detail)" :detail="detail" @close="detail=undefined" @clone="chooseClone" />
    <version-type-dialog :visible="Boolean(cloneSourceId)" description="将基于所选版本创建新的编辑中草稿，请选择升级方式。" @cancel="cloneSourceId=''" @select="clone" />
  </kui-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import { queryModelVersionDetail, queryModelVersionsPage } from '../api';
import type { TechRiskModelVersion, TechRiskModelVersionDetail } from '../types';
import { versionStateName } from '../version-history';
import ModelVersionDetailDialog from './ModelVersionDetailDialog.vue';
import VersionTypeDialog from './VersionTypeDialog.vue';

const props = defineProps<{ visible: boolean; versions: TechRiskModelVersion[]; modelId: string }>();
const emit = defineEmits<{ close: []; clone: [versionId: string, versionType: 'MAJOR' | 'MINOR']; activate: [versionId: string] }>();
const detail = ref<TechRiskModelVersionDetail>();
const cloneSourceId = ref('');
const rows = ref<TechRiskModelVersion[]>([]);
const versionNo = ref('');
const versionName = ref('');
const pageNum = ref(1);
const pageSize = ref(10);
const total = ref(0);
watch(() => [props.visible, props.modelId, props.versions], () => { if (props.visible) void load(); }, { immediate: true });
async function load(): Promise<void> {
  if (!props.modelId) return;
  const response = await queryModelVersionsPage({ modelId: props.modelId, versionNo: versionNo.value || undefined, versionName: versionName.value || undefined, pageNum: pageNum.value, pageSize: pageSize.value });
  rows.value = response.data || [];
  total.value = response.total || 0;
}
function search(): void { pageNum.value = 1; void load(); }
function reset(): void { versionNo.value = ''; versionName.value = ''; search(); }
function changePage(page: number): void { pageNum.value = page; void load(); }
function changePageSize(size: number): void { pageSize.value = size; pageNum.value = 1; void load(); }
function close(): void { detail.value = undefined; cloneSourceId.value = ''; emit('close'); }
async function view(id: string): Promise<void> { detail.value = (await queryModelVersionDetail(props.modelId, id)).data; }
function chooseClone(id: string): void { detail.value = undefined; cloneSourceId.value = id; }
function clone(type: 'MAJOR' | 'MINOR'): void { const id = cloneSourceId.value; cloneSourceId.value = ''; if (id) emit('clone', id, type); }
</script>

<style scoped>
.version-filters{display:flex;gap:10px;margin-bottom:12px}.version-filters .kui-input{width:220px}.row-actions{display:flex;align-items:center;gap:4px;white-space:nowrap}.dialog-actions{display:flex;justify-content:flex-end;padding-top:16px}
</style>
