<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="wn-page">
      <section class="query-panel">
        <div class="filters">
          <label class="filter-item">
            <span>分组名称</span>
            <kui-input v-model="queryModel.keyword" class="filter-search" placeholder="请输入" clearable @keyup.enter="queryPage" />
          </label>
          <label class="filter-item">
            <span>分组标签</span>
            <kui-select v-model="queryModel.groupTag" class="filter-select" :options="groupTagOptionsWithAll" placeholder="请输入" clearable />
          </label>
          <div class="query-actions">
            <kui-button type="primary" @click="queryPage">查询</kui-button>
            <kui-button type="default" @click="resetQuery">重置</kui-button>
          </div>
        </div>
      </section>

      <section class="table-panel">
        <div class="toolbar">
          <kui-button type="primary" :loading="groupSaving" @click="openCreate">
            <img class="btn-icon" :src="addIcon" alt="" />
            新建分组
          </kui-button>
        </div>
        <div class="table-scroll">
          <el-table v-loading="tableLoading" :data="tableRows" class="group-table" row-key="groupId">
            <el-table-column prop="groupName" label="分组名称" min-width="180" />
            <el-table-column label="机构数量" min-width="120">
              <template #default="{ row }">{{ Number(row.orgCount || 0).toLocaleString() }}家</template>
            </el-table-column>
            <el-table-column label="创建时间" min-width="180">
              <template #default="{ row }">{{ formatDateTimeText(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="分组标签" min-width="130">
              <template #default="{ row }">{{ groupTagLabel(row.groupTag) }}</template>
            </el-table-column>
            <el-table-column label="构成" min-width="360">
              <template #default="{ row }">
                <div class="composition-tags">
                  <span v-for="item in compositionOf(row)" :key="item.label" class="tag gray">{{ item.label }} {{ item.count }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" min-width="190">
              <template #default="{ row }">
                <div class="row-actions">
                  <button type="button" class="text-action" @click="openEdit(row)"><img class="action-icon" :src="editIcon" alt="" />编辑</button>
                  <button type="button" class="text-action" @click="openDetail(row)"><img class="action-icon" :src="detailsIcon" alt="" />查看</button>
                  <button type="button" class="text-action danger-action" @click="removeGroup(row)"><img class="action-icon" :src="deleteIcon" alt="" />删除</button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          class="pagination-bar"
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="pageSizes"
          :total="total"
          @size-change="handlePageSizeChange"
          @current-change="handleCurrentChange"
        />
      </section>
    </div>

    <GroupEditDialog
      v-model:visible="groupVisible"
      v-model:add-tab="addTab"
      v-model:org-keyword="orgKeyword"
      v-model:paste-text="pasteText"
      :group-model="groupModel"
      :group-tag-options="groupTagOptions"
      :org-searching="orgSearching"
      :org-search-results="orgSearchResults"
      :import-file-name="importFileName"
      :saving="groupSaving"
      :is-org-added="isOrgAdded"
      :confirm-callback="confirmGroup"
      @search="queryOrgResults"
      @append-org="appendOrg"
      @remove-org="removeGroupOrg"
      @file-change="handleImportFileChange"
      @download-template="downloadImportTemplate"
      @parse-file="parseImportFile"
      @parse-paste="parsePasteOrgs"
    />
    <GroupDetailDialog
      v-model:visible="detailVisible"
      :detail-group="detailGroup"
      :detail-orgs="detailOrgs"
      :group-tag-label="groupTagLabel"
      :composition-of="compositionOf"
    />
  </page-wrapper>
</template>

<script lang="ts" setup name="WarningNoticeRegulatorGroup">
  import { computed, onMounted, reactive, ref } from "vue";
  import { ElMessage, ElMessageBox } from "element-plus";
  import addIcon from "../images/add.svg";
  import editIcon from "../images/edit.svg";
  import detailsIcon from "../images/details.svg";
  import deleteIcon from "../images/detele.svg";
  import GroupEditDialog from "./group-dialogs/GroupEditDialog.vue";
  import GroupDetailDialog from "./group-dialogs/GroupDetailDialog.vue";
  import {
    deleteGroup,
    downloadGroupImportTemplate,
    getGroupDetail,
    normalizePageResult,
    queryGroupPage,
    saveGroup,
    searchGroupOrg,
    formatDateTimeText,
    unwrapResponseData,
  } from "../services/api";

  const groupVisible = ref(false);
  const detailVisible = ref(false);
  const groupSaving = ref(false);
  const addTab = ref("search");
  const orgKeyword = ref("");
  const orgSearching = ref(false);
  const orgSearchResults = ref<any[]>([]);
  const pasteText = ref("");
  const importFile = ref<File | null>(null);
  const importFileName = ref("");
  const tableLoading = ref(false);
  const tableRows = ref<any[]>([]);
  const currentPage = ref(1);
  const pageSize = ref(10);
  const pageSizes = [10, 20, 50, 100];
  const total = ref(0);
  const queryModel = reactive({ keyword: "", groupTag: "" });
  const detailGroup = reactive<Record<string, any>>({});
  const detailOrgs = ref<any[]>([]);
  const groupModel = reactive({
    groupId: "",
    groupName: "",
    groupTag: "CUSTOM",
    groupDesc: "",
    orgs: [] as any[],
  });

  const groupTagOptions = [
    { label: "系统", value: "SYSTEM" },
    { label: "自定义", value: "CUSTOM" },
    { label: "专项", value: "SPECIAL" },
  ];

  const groupTagOptionsWithAll = computed(() => [
    { label: "全部标签", value: "" },
    ...groupTagOptions,
  ]);

  const groupTagLabel = (value = "") => groupTagOptions.find((item) => item.value === value)?.label || value || "-";

  const loadTable = async (pageNum = currentPage.value, size = pageSize.value) => {
    tableLoading.value = true;
    try {
      const res = await queryGroupPage({ ...queryModel, pageNum, pageSize: size });
      const { rows, total: resultTotal } = normalizePageResult(res);
      tableRows.value = rows;
      total.value = resultTotal;
      currentPage.value = pageNum;
      pageSize.value = size;
    } finally {
      tableLoading.value = false;
    }
  };

  const resetGroup = () => {
    groupModel.groupId = "";
    groupModel.groupName = "";
    groupModel.groupTag = "CUSTOM";
    groupModel.groupDesc = "";
    groupModel.orgs = [];
    orgKeyword.value = "";
    orgSearchResults.value = [];
    pasteText.value = "";
    importFile.value = null;
    importFileName.value = "";
    addTab.value = "search";
  };

  const openCreate = () => {
    resetGroup();
    groupVisible.value = true;
  };

  const openEdit = async (row) => {
    resetGroup();
    const res = await getGroupDetail(row.groupId);
    const detail = unwrapResponseData(res);
    Object.assign(groupModel, detail.group || row);
    groupModel.orgs = detail.orgs || [];
    groupVisible.value = true;
  };

  const openDetail = async (row) => {
    const res = await getGroupDetail(row.groupId);
    const detail = unwrapResponseData(res);
    Object.assign(detailGroup, detail.group || row);
    detailOrgs.value = detail.orgs || [];
    detailVisible.value = true;
  };

  const confirmGroup = async () => {
    if (groupSaving.value) {
      return;
    }
    if (!groupModel.groupName) {
      ElMessage.warning("请输入分组名称");
      return;
    }
    if (!groupModel.groupTag) {
      ElMessage.warning("请选择分组标签");
      return;
    }
    groupSaving.value = true;
    try {
      await saveGroup(groupModel);
      ElMessage.success("保存成功");
      groupVisible.value = false;
      loadTable(1);
    } finally {
      groupSaving.value = false;
    }
  };

  const queryPage = () => {
    loadTable(1);
  };

  const resetQuery = () => {
    Object.assign(queryModel, { keyword: "", groupTag: "" });
    queryPage();
  };

  const queryOrgResults = async () => {
    if (!orgKeyword.value) {
      ElMessage.warning("请输入机构名称或机构编码");
      return;
    }
    orgSearching.value = true;
    try {
      const res = await searchGroupOrg({ keyword: orgKeyword.value });
      const payload = unwrapResponseData(res);
      const rows = Array.isArray(payload) ? payload : payload.data || payload.list || payload.records || payload.rows || [];
      orgSearchResults.value = Array.isArray(rows) ? rows : [];
    } finally {
      orgSearching.value = false;
    }
  };

  const isOrgAdded = (orgCode: string) => groupModel.orgs.some((item) => item.orgCode === orgCode);

  const appendOrg = (org) => {
    if (!org?.orgCode) {
      return false;
    }
    if (!isOrgAdded(org.orgCode)) {
      groupModel.orgs.push({
        orgCode: org.orgCode,
        orgName: org.orgName,
        orgType: org.orgType || "",
      });
      return true;
    }
    return false;
  };

  const removeGroupOrg = (row) => {
    groupModel.orgs = groupModel.orgs.filter((item) => item.orgCode !== row.orgCode);
  };

  const removeGroup = async (row) => {
    let deleted = false;
    await ElMessageBox.confirm("确认删除该机构分组？", "删除分组", {
      type: "warning",
      beforeClose: async (action, instance, done) => {
        if (action !== "confirm") {
          done();
          return;
        }
        instance.confirmButtonLoading = true;
        instance.confirmButtonText = "删除中...";
        try {
          await deleteGroup(row.groupId);
          deleted = true;
          done();
        } finally {
          instance.confirmButtonLoading = false;
          instance.confirmButtonText = "确定";
        }
      },
    });
    if (deleted) {
      ElMessage.success("删除成功");
      loadTable(1);
    }
  };

  const handleImportFileChange = (file?: File) => {
    importFile.value = file || null;
    importFileName.value = file?.name || "";
  };

  const parseImportFile = async () => {
    if (!importFile.value) {
      ElMessage.warning("请先选择导入文件");
      return;
    }
    const orgs = await readImportFile(importFile.value);
    await appendParsedOrgs(orgs);
  };

  const readImportFile = async (file: File) => {
    if (/\.(xlsx|xls)$/i.test(file.name)) {
      const XLSX = await import("xlsx");
      const workbook = XLSX.read(await file.arrayBuffer(), { type: "array" });
      const sheet = workbook.Sheets[workbook.SheetNames[0]];
      const rows = XLSX.utils.sheet_to_json(sheet, { header: 1 }) as any[][];
      return rowsToOrgCandidates(rows);
    }
    const text = await file.text();
    return textToOrgCandidates(text);
  };

  const parsePasteOrgs = async () => {
    await appendParsedOrgs(textToOrgCandidates(pasteText.value));
  };

  const appendParsedOrgs = async (candidates: any[]) => {
    if (!candidates.length) {
      ElMessage.warning("未解析到机构名单");
      return;
    }
    let added = 0;
    let skipped = 0;
    for (const candidate of candidates) {
      const org = await resolveOrgCandidate(candidate);
      if (org?.orgCode && appendOrg(org)) {
        added += 1;
      } else {
        skipped += 1;
      }
    }
    ElMessage.success(`已加入 ${added} 个机构${skipped ? `，跳过 ${skipped} 条` : ""}`);
  };

  const rowsToOrgCandidates = (rows: any[][]) => {
    const dataRows = rows
      .map((row) => row.map((cell) => String(cell || "").trim()))
      .filter((row) => row.some(Boolean));
    const first = dataRows[0] || [];
    const hasHeader = first.some((cell) => /机构名称|机构编码|统一编码|机构类型/.test(cell));
    const bodyRows = hasHeader ? dataRows.slice(1) : dataRows;
    const codeIndex = hasHeader ? first.findIndex((cell) => /机构编码|统一编码/.test(cell)) : -1;
    const nameIndex = hasHeader ? first.findIndex((cell) => /机构名称/.test(cell)) : -1;
    const typeIndex = hasHeader ? first.findIndex((cell) => /机构类型/.test(cell)) : -1;
    return bodyRows.map((row) => ({
      orgCode: codeIndex >= 0 ? row[codeIndex] || "" : row.length > 1 ? row[0] || "" : "",
      orgName: nameIndex >= 0 ? row[nameIndex] || "" : row.length > 1 ? row[1] || "" : row[0] || "",
      orgType: typeIndex >= 0 ? row[typeIndex] || "" : row.length > 2 ? row[2] || "" : "",
    })).filter((item) => item.orgCode || item.orgName);
  };

  const textToOrgCandidates = (text: string) => {
    return String(text || "")
      .split(/\r?\n|,|，|;|；/)
      .map((item) => item.trim())
      .filter(Boolean)
      .map((item) => {
        const columns = item.split(/\t|\s{2,}/).map((column) => column.trim()).filter(Boolean);
        if (columns.length >= 2) {
          return { orgCode: columns[0], orgName: columns[1], orgType: columns[2] || "" };
        }
        return { orgName: item };
      });
  };

  const resolveOrgCandidate = async (candidate: any) => {
    const keywords = [candidate.orgCode, candidate.orgName].filter(Boolean);
    for (const keyword of keywords) {
      const res = await searchGroupOrg({ keyword });
      const payload = unwrapResponseData(res);
      const rows = Array.isArray(payload) ? payload : payload.data || payload.list || payload.records || payload.rows || [];
      if (!Array.isArray(rows) || !rows.length) {
        continue;
      }
      const exact = rows.find((row) =>
        (candidate.orgCode && row.orgCode === candidate.orgCode)
        || (candidate.orgName && row.orgName === candidate.orgName),
      );
      return exact || rows[0];
    }
    return null;
  };

  const downloadImportTemplate = async () => {
    await downloadGroupImportTemplate();
  };

  const compositionOf = (row: any) => {
    const orgs = row.orgs || row._orgs || [];
    if (Array.isArray(orgs) && orgs.length) {
      const map = new Map<string, number>();
      orgs.forEach((org) => {
        const label = org.orgType || "机构";
        map.set(label, (map.get(label) || 0) + 1);
      });
      return Array.from(map.entries()).map(([label, count]) => ({ label, count }));
    }
    if (Array.isArray(row.composition) && row.composition.length) {
      return row.composition;
    }
    return [{ label: "机构", count: Number(row.orgCount || 0) }];
  };

  const handlePageSizeChange = (size: number) => loadTable(1, size);
  const handleCurrentChange = (page: number) => loadTable(page, pageSize.value);

  onMounted(() => {
    loadTable(1);
  });
</script>

<style lang="scss" scoped>
  .wn-page {
    display: flex;
    flex-direction: column;
    height: 100%;
    min-height: 0;
    overflow: hidden;
    background: #eff3fa;
    color: #606266;
    font-size: 14px;
  }

  .query-panel {
    flex: none;
    padding: 16px;
    background: #fff;
  }

  .filters {
    display: grid;
    grid-template-columns: 312px 312px minmax(260px, 1fr);
    align-items: center;
    column-gap: 16px;
  }

  .filter-item {
    display: flex;
    align-items: center;
    gap: 8px;
    min-width: 0;
    white-space: nowrap;
  }

  .filter-item > span {
    flex: none;
    color: #606266;
  }

  .filter-search,
  .filter-select {
    width: 256px;
  }

  .query-actions {
    display: flex;
    align-items: center;
    justify-content: flex-end;
  }

  .table-panel {
    display: flex;
    flex: 1;
    flex-direction: column;
    min-height: 0;
    margin-top: 10px;
    overflow: hidden;
    padding: 12px 16px 0;
    background: #fff;
  }

  .toolbar {
    flex: none;
    margin-bottom: 10px;
  }

  .btn-icon,
  .action-icon {
    width: 12px;
    height: 12px;
    margin-right: 4px;
    flex: none;
  }

  .table-scroll {
    flex: 1;
    min-height: 0;
    overflow: hidden;
  }

  .group-table {
    width: 100%;
  }

  .pagination-bar {
    flex: none;
    justify-content: flex-end;
    height: 50px;
  }

  .row-actions {
    display: flex;
    align-items: center;
    gap: 12px;
    white-space: nowrap;
  }

  .text-action {
    display: inline-flex;
    align-items: center;
    padding: 0;
    border: 0;
    background: transparent;
    color: #3573f3;
    cursor: pointer;
    font: inherit;
  }

  .danger-action {
    color: #d93026 !important;
  }

  .tag {
    display: inline-flex;
    align-items: center;
    min-height: 22px;
    padding: 0 8px;
    border-radius: 4px;
    background: #eef4ff;
    color: #2454d6;
    font-size: 12px;
    font-weight: 700;
    white-space: nowrap;
  }

  .tag.gray {
    min-height: 24px;
    border-radius: 2px;
    background: #f3f4f6;
    color: #606266;
    font-weight: 400;
  }

  .tag.green {
    background: #eaf8ef;
    color: #20945a;
  }

  .tag.orange {
    background: #fff5e6;
    color: #d97706;
  }

  .tag.purple {
    background: #f2edff;
    color: #6d4cc2;
  }

  .composition-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
  }

  :deep(.el-button) {
    height: 32px;
    border-radius: 3px;
  }

  :deep(.el-button--primary) {
    border-color: #3573f3;
    background-color: #3573f3;
  }

  :deep(.el-table th.el-table__cell) {
    height: 38px;
    padding: 0;
    background: #f7f7f8;
    color: #303133;
    font-weight: 600;
  }

  :deep(.el-table .el-table__cell) {
    height: 32px;
    padding: 4px 0;
    border-bottom-color: #e8edf5;
    color: #606266;
  }

  :deep(.el-table .cell) {
    padding: 0 10px;
    line-height: 24px;
  }

  .panel-note {
    color: #5b6b7f;
    line-height: 22px;
  }

  .btn-row {
    display: flex;
    flex-wrap: wrap;
    justify-content: flex-end;
    gap: 8px;
  }

  .group-dialog-main,
  .group-preview {
    border: 1px solid #e5e7eb;
    border-radius: 6px;
    background: #fff;
  }

  .group-dialog-layout {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 420px;
    gap: 16px;
  }

  .group-dialog-main,
  .group-preview {
    padding: 14px;
  }

  .form-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 14px;
  }

  .form-item {
    display: grid;
    gap: 8px;
    min-width: 0;
  }

  .form-item.wide {
    grid-column: 1 / -1;
  }

  .form-item label {
    color: #374151;
    font-weight: 700;
  }

  .required {
    margin-left: 2px;
    color: #e5484d;
  }

  .tabs {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 8px;
    margin: 16px 0 12px;
  }

  .tab {
    min-height: 34px;
    border: 1px solid #d7deea;
    border-radius: 6px;
    background: #fff;
    color: #374151;
    cursor: pointer;
    font-weight: 700;
  }

  .tab.active {
    border-color: #2454d6;
    background: #eef4ff;
    color: #2454d6;
  }

  .tab-panel {
    display: grid;
    gap: 10px;
  }

  .search-row {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 72px;
    gap: 8px;
  }

  .select-list {
    display: grid;
    gap: 8px;
  }

  .select-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    min-height: 42px;
    padding: 10px 12px;
    border: 1px solid #d7deea;
    border-radius: 6px;
    background: #fff;
    color: #374151;
  }

  .select-item.active {
    border-color: #2454d6;
    background: #eef4ff;
  }

  .select-item span:first-child {
    min-width: 0;
    font-weight: 700;
  }

  .select-item small {
    display: block;
    margin-top: 4px;
    color: #64748b;
    font-weight: 400;
  }

  .upload-panel,
  .empty-box {
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 6px;
    color: #64748b;
    text-align: center;
  }

  .upload-panel {
    flex-direction: column;
    gap: 6px;
    min-height: 142px;
    width: 100%;
    padding: 14px;
    border: 1px dashed #b7c6dd;
    background: #f8fbff;
    cursor: pointer;
  }

  .upload-icon {
    color: #2454d6;
    font-size: 28px;
    line-height: 28px;
  }

  .upload-panel small {
    font-size: 12px;
    line-height: 18px;
  }

  .file-input {
    display: none;
  }

  .paste-box {
    display: block;
    width: 100%;
  }

  .paste-box :deep(textarea) {
    width: 100% !important;
    min-height: 178px !important;
  }

  .preview-head {
    display: flex;
    justify-content: space-between;
    gap: 8px;
    align-items: center;
    margin-bottom: 12px;
  }

  .card-title {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #1f2937;
    font-size: 16px;
    font-weight: 700;
  }

  .title-mark {
    width: 4px;
    height: 16px;
    border-radius: 2px;
    background: #2454d6;
  }

  .preview-list {
    max-height: 330px;
    overflow: auto;
  }

  .empty-box {
    min-height: 46px;
    margin-top: 10px;
    border: 1px dashed #d7deea;
    background: #f8fafc;
  }

  .mini-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px;
  }

  .mini-cell {
    min-height: 54px;
    padding: 10px 12px;
    border-radius: 6px;
    background: #f8fafc;
    color: #1f2937;
    font-weight: 700;
  }

  .mini-cell span {
    display: block;
    margin-bottom: 6px;
    color: #60758f;
    font-size: 12px;
    font-weight: 400;
  }

  .detail-composition {
    display: grid;
    gap: 8px;
    margin-top: 14px;
  }

  .file-item {
    min-height: 42px;
    padding: 10px 12px;
    border: 1px solid #e5e7eb;
    border-radius: 6px;
    background: #fff;
  }

  .file-name {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #374151;
  }

  @media (max-width: 1180px) {
    .group-dialog-layout {
      grid-template-columns: 1fr;
    }
  }

  @media (max-width: 800px) {
    .wn-page-head,
    .filter-card {
      flex-direction: column;
      align-items: flex-start;
    }

    .filters,
    .wn-head-actions {
      width: 100%;
      justify-content: flex-start;
    }

    .filter-search,
    .filter-select {
      width: 100%;
    }

    .form-grid,
    .tabs,
    .mini-grid {
      grid-template-columns: 1fr;
    }
  }
</style>
