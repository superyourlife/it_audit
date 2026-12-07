<template>
  <kui-dialog v-model="visible" title="分组详情" width="720px" :show-footer="false">
    <div class="mini-grid">
      <div class="mini-cell"><span>分组名称</span>{{ detailGroup.groupName || "-" }}</div>
      <div class="mini-cell"><span>机构数量</span>{{ detailOrgs.length }} 家</div>
      <div class="mini-cell"><span>分组标签</span>{{ groupTagLabel(detailGroup.groupTag) }}</div>
      <div class="mini-cell"><span>创建时间</span>{{ formatDateTimeText(detailGroup.createTime) }}</div>
    </div>
    <div class="detail-composition">
      <div v-for="item in compositionOf({ orgs: detailOrgs, orgCount: detailOrgs.length })" :key="item.label" class="file-item">
        <div class="file-name"><span class="tag">{{ item.label }}</span>{{ item.count }} 家</div>
      </div>
    </div>
    <kui-table :data="detailOrgs" :items="detailOrgItems" style="margin-top: 12px" />
  </kui-dialog>
</template>

<script lang="ts" setup>
  import { formatDateTimeText } from "../../services/api";

  defineProps<{
    detailGroup: Record<string, any>;
    detailOrgs: any[];
    groupTagLabel: (value?: string) => string;
    compositionOf: (row: any) => any[];
  }>();

  const visible = defineModel<boolean>("visible", { required: true });
  const detailOrgItems = [
    { prop: "orgCode", label: "机构编码", minWidth: 160 },
    { prop: "orgName", label: "机构名称", minWidth: 220 },
    { prop: "orgType", label: "机构类型", minWidth: 120 },
  ];
</script>

<style lang="scss" scoped>
  .mini-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 10px; }
  .mini-cell { min-height: 54px; padding: 10px 12px; border-radius: 6px; background: #f8fafc; color: #1f2937; font-weight: 700; }
  .mini-cell span { display: block; margin-bottom: 6px; color: #60758f; font-size: 12px; font-weight: 400; }
  .detail-composition { display: grid; gap: 8px; margin-top: 14px; }
  .file-item { padding: 10px 12px; border: 1px solid #d7deea; border-radius: 6px; background: #fff; }
  .file-name { display: flex; align-items: center; gap: 8px; color: #334155; font-weight: 700; }
  .tag { display: inline-flex; align-items: center; min-height: 22px; padding: 0 8px; border-radius: 4px; background: #eef4ff; color: #2454d6; font-size: 12px; font-weight: 700; }
</style>
