<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="security-incident-page">
      <section class="query-panel">
        <kui-form :model="queryModel" :label-width="0" :col-num="-1" class="query-form">
          <kui-row :gutter="24" class="query-grid">
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item prop="eventType">
                <span class="field-label">事件类型</span>
                <kui-select v-model="queryModel.eventType" :options="eventTypeOptions" class="query-control" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item prop="eventLevel">
                <span class="field-label">事件级别</span>
                <kui-select v-model="queryModel.eventLevel" :options="eventLevelOptions" class="query-control" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item prop="eventTimeRange">
                <span class="field-label">事件发生时间</span>
                <kui-date
                  v-model="queryModel.eventTimeRange"
                  class="query-control"
                  type="daterange"
                  value-format="YYYY-MM-DD"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  clearable
                />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item prop="aiRelated">
                <span class="field-label">是否涉及人工智能大模型相关系统</span>
                <kui-select v-model="queryModel.aiRelated" :options="yesNoOptions" class="query-control" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item prop="changeRelated">
                <span class="field-label">是否因变更引起</span>
                <kui-select v-model="queryModel.changeRelated" :options="yesNoOptions" class="query-control" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item prop="keyword">
                <span class="field-label">关键词</span>
                <kui-input v-model="queryModel.keyword" class="query-control" placeholder="影响系统、描述、原因、处置等" clearable @keyup.enter="queryPage" />
              </kui-form-item>
            </kui-col>
            <kui-col :span="24" class="query-actions-col">
              <div class="query-actions">
                <kui-button type="primary" @click="queryPage">查询</kui-button>
                <kui-button type="default" @click="resetQuery">重置</kui-button>
              </div>
            </kui-col>
          </kui-row>
        </kui-form>
      </section>

      <section class="table-panel">
        <div v-if="canCreate || canDelete || canExport" class="toolbar">
          <kui-button v-if="canCreate" type="primary" @click="createIncident"><img class="btn-icon" :src="addIcon" alt="" />新建事件</kui-button>
          <kui-button v-if="canDelete" class="danger-action" plain :disabled="!selectedRows.length" @click="batchDelete"><img class="btn-icon" :src="deleteIcon" alt="" />批量删除</kui-button>
          <kui-button v-if="canExport" class="light-action" plain @click="exportRows"><img class="btn-icon" :src="downloadIcon" alt="" />导出台账</kui-button>
        </div>
        <div class="table-scroll">
          <el-table
            v-loading="tableLoading"
            :data="tableRows"
            class="incident-table"
            row-key="id"
            @selection-change="handleSelectionChange"
          >
            <el-table-column v-if="canDelete" type="selection" width="48" fixed="left" />
            <el-table-column label="事件类型" min-width="140" fixed="left"><template #default="{ row }">{{ row.eventTypeName || optionText(eventTypeOptions, row.eventType) }}</template></el-table-column>
            <el-table-column label="是否涉及人工智能大模型相关系统" min-width="230"><template #default="{ row }">{{ row.aiModelRelatedName || optionText(yesNoOptions, row.aiModelRelated) }}</template></el-table-column>
            <el-table-column label="是否因变更引起" min-width="150"><template #default="{ row }">{{ row.changeRelatedName || optionText(yesNoOptions, row.changeRelated) }}</template></el-table-column>
            <el-table-column prop="eventDesc" label="事件简要描述" min-width="220" show-overflow-tooltip />
            <el-table-column prop="eventReason" label="事件原因" min-width="200" show-overflow-tooltip />
            <el-table-column prop="eventHandling" label="事件处置" min-width="220" show-overflow-tooltip />
            <el-table-column prop="occurredAt" label="事件发生时间" min-width="170" />
            <el-table-column prop="durationText" label="故障持续时间" min-width="140" />
            <el-table-column prop="reportAt" label="事件报告时间" min-width="170" />
            <el-table-column prop="summaryReportAt" label="总结报告时间" min-width="170" />
            <el-table-column label="事件级别" min-width="120"><template #default="{ row }">{{ row.eventLevelName || optionText(eventLevelOptions, row.eventLevel) }}</template></el-table-column>
            <el-table-column prop="affectedSystems" label="事件影响系统" min-width="160" />
            <el-table-column prop="complaints" label="投诉情况" min-width="130" />
            <el-table-column prop="compensationAmount" label="赔偿金额（万元）" min-width="150" />
            <el-table-column prop="publicOpinion" label="舆情情况" min-width="160" />
            <el-table-column prop="regulatoryMeasureForm" label="监管措施形式" min-width="160" />
            <el-table-column prop="regulatoryMeasureTarget" label="监管措施对象" min-width="160" />
            <el-table-column prop="penaltyDetail" label="具体处罚情况" min-width="180" />
            <el-table-column v-if="hasRowAction" label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <div class="row-actions">
                  <button v-if="canView" type="button" class="text-action" @click="viewIncident(row)"><img class="action-icon" :src="detailsIcon" alt="" />查看详情</button>
                  <button v-if="canEdit" type="button" class="text-action" @click="editIncident(row)"><img class="action-icon" :src="editIcon" alt="" />编辑</button>
                  <button v-if="canDelete" type="button" class="text-action danger" @click="deleteIncident(row)"><img class="action-icon" :src="deleteIcon" alt="" />删除</button>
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
      <IncidentDialog
        v-model="dialogVisible"
        :mode="dialogMode"
        :row="currentRow"
        :event-type-options="eventTypeFormOptions"
        :event-level-options="eventLevelFormOptions"
        :saving="dialogSaving"
        @save="saveIncident"
      />
    </div>
  </page-wrapper>
</template>

<script lang="ts" setup name="InformationSecurityIncident">
  import { computed, onMounted, reactive, ref } from "vue";
  import { usePermission } from "@szkingdom.koca/template/hooks";
  import { ElMessage, ElMessageBox } from "element-plus";
  import {
    eventLevelFormOptions as defaultEventLevelFormOptions,
    eventTypeFormOptions as defaultEventTypeFormOptions,
    yesNoOptions as defaultYesNoOptions,
  } from "../../constants/options";
  import IncidentDialog from "./IncidentDialog.vue";
  import addIcon from "../../images/add.svg";
  import deleteIcon from "../../images/detele.svg";
  import detailsIcon from "../../images/details.svg";
  import downloadIcon from "../../images/Download.svg";
  import editIcon from "../../images/edit.svg";
  import {
    batchDeleteSecurityEvents,
    deleteSecurityEvent,
    exportSecurityEvents,
    normalizeDictResult,
    normalizePageResult,
    querySecurityEventDict,
    querySecurityEventPage,
    saveSecurityEvent,
    updateSecurityEvent,
  } from "./api";

  interface IncidentRow {
    id: string;
    [key: string]: any;
  }

  const SECURITY_EVENT_PERMISSION_IDS = {
    create: 1510010301,
    edit: 1510010302,
    view: 1510010303,
    delete: 1510010304,
    export: 1510010305,
  } as const;
  const permission = usePermission();
  const canCreate = computed(() => permission.isAuth(SECURITY_EVENT_PERMISSION_IDS.create));
  const canEdit = computed(() => permission.isAuth(SECURITY_EVENT_PERMISSION_IDS.edit));
  const canView = computed(() => permission.isAuth(SECURITY_EVENT_PERMISSION_IDS.view));
  const canDelete = computed(() => permission.isAuth(SECURITY_EVENT_PERMISSION_IDS.delete));
  const canExport = computed(() => permission.isAuth(SECURITY_EVENT_PERMISSION_IDS.export));
  const hasRowAction = computed(() => canView.value || canEdit.value || canDelete.value);

  const queryModel = reactive({
    eventType: "",
    eventLevel: "",
    eventTimeRange: [] as string[],
    aiRelated: "",
    changeRelated: "",
    keyword: "",
  });
  const tableLoading = ref(false);
  const tableRows = ref<IncidentRow[]>([]);
  const selectedRows = ref<IncidentRow[]>([]);
  const currentPage = ref(1);
  const pageSize = ref(10);
  const pageSizes = [10, 20, 50, 100];
  const total = ref(0);
  const dialogSaving = ref(false);
  const dialogVisible = ref(false);
  const dialogMode = ref<"create" | "view" | "edit">("create");
  const currentRow = ref<IncidentRow | null>(null);
  const eventTypeFormOptions = ref([...defaultEventTypeFormOptions]);
  const eventLevelFormOptions = ref([...defaultEventLevelFormOptions]);
  const eventTypeOptions = ref([{ label: "全部", value: "" }, ...defaultEventTypeFormOptions]);
  const eventLevelOptions = ref([{ label: "全部", value: "" }, ...defaultEventLevelFormOptions]);
  const yesNoOptions = defaultYesNoOptions.map((item) => ({
    ...item,
    value: item.value === "YES" ? "Y" : item.value === "NO" ? "N" : item.value,
  }));
  const optionText = (options: Array<{ label: string; value: string }>, value: string) =>
    options.find((item) => item.value === value)?.label || value || "-";

  const buildQueryParams = (pageNum = currentPage.value, size = pageSize.value) => {
    const [occurredStart, occurredEnd] = queryModel.eventTimeRange || [];
    return {
      eventType: queryModel.eventType || undefined,
      eventLevel: queryModel.eventLevel || undefined,
      aiModelRelated: queryModel.aiRelated || undefined,
      changeRelated: queryModel.changeRelated || undefined,
      occurredStart: occurredStart || undefined,
      occurredEnd: occurredEnd || undefined,
      keyword: queryModel.keyword.trim() || undefined,
      pageNum,
      pageSize: size,
    };
  };
  const loadTable = async (pageNum = currentPage.value, size = pageSize.value) => {
    tableLoading.value = true;
    try {
      const result = normalizePageResult(await querySecurityEventPage(buildQueryParams(pageNum, size)));
      tableRows.value = result.rows;
      total.value = result.total;
      selectedRows.value = [];
      currentPage.value = pageNum;
      pageSize.value = size;
    } finally {
      tableLoading.value = false;
    }
  };
  const queryPage = () => {
    loadTable(1, pageSize.value);
  };
  const resetQuery = () => {
    Object.assign(queryModel, {
      eventType: "",
      eventLevel: "",
      eventTimeRange: [],
      aiRelated: "",
      changeRelated: "",
      keyword: "",
    });
    loadTable(1, pageSize.value);
  };
  const handleSelectionChange = (rows: IncidentRow[]) => {
    selectedRows.value = rows;
  };
  const handlePageSizeChange = (size: number) => {
    loadTable(1, size);
  };
  const handleCurrentChange = (page: number) => {
    loadTable(page, pageSize.value);
  };
  const exportRows = async () => {
    if (!canExport.value) return;
    await exportSecurityEvents(buildQueryParams(0, 0));
    ElMessage.success("导出成功");
  };
  const batchDelete = async () => {
    if (!canDelete.value || !selectedRows.value.length) return;
    const eventLines = selectedRows.value.map((row) => {
      const typeName = row.eventTypeName || optionText(eventTypeOptions.value, row.eventType);
      return `${row.eventNo || "-"} / ${formatDateTime(row.occurredAt)} / ${typeName}`;
    });
    const batchDeleteMessage = `
      <div class="security-event-batch-delete-content">
        <div class="security-event-batch-delete-title">确认批量删除 ${selectedRows.value.length} 条信息安全事件？</div>
        <div class="security-event-batch-delete-list">
          ${eventLines.map((line) => `<div class="security-event-batch-delete-item">${escapeHtml(line)}</div>`).join("")}
        </div>
      </div>
    `;
    await ElMessageBox.confirm(batchDeleteMessage, "批量删除", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
      dangerouslyUseHTMLString: true,
      customClass: "security-event-batch-delete-confirm",
    });
    await batchDeleteSecurityEvents(selectedRows.value.map((item) => item.id));
    ElMessage.success("批量删除成功");
    const targetPage = tableRows.value.length === selectedRows.value.length && currentPage.value > 1
      ? currentPage.value - 1
      : currentPage.value;
    await loadTable(targetPage, pageSize.value);
  };
  const toDialogRow = (row: IncidentRow) => ({
    ...row,
    aiRelated: row.aiModelRelated,
    description: row.eventDesc,
    reason: row.eventReason,
    disposal: row.eventHandling,
    eventTime: row.occurredAt,
    duration: row.durationText,
    reportTime: row.reportAt,
    summaryReportTime: row.summaryReportAt,
    affectedSystem: row.affectedSystems,
    complaint: row.complaints,
    compensation: row.compensationAmount ?? 0,
    regulatoryMeasure: row.regulatoryMeasureForm,
    regulatoryTarget: row.regulatoryMeasureTarget,
    penalty: row.penaltyDetail,
  });
  const openDialog = (mode: "create" | "view" | "edit", row: IncidentRow | null = null) => {
    dialogMode.value = mode;
    currentRow.value = row ? toDialogRow(row) : null;
    dialogVisible.value = true;
  };
  const createIncident = () => canCreate.value && openDialog("create");
  const viewIncident = (row: IncidentRow) => canView.value && openDialog("view", row);
  const editIncident = (row: IncidentRow) => canEdit.value && openDialog("edit", row);
  const toSaveParams = (row: IncidentRow) => ({
    id: row.id || undefined,
    eventType: row.eventType,
    aiModelRelated: row.aiRelated,
    changeRelated: row.changeRelated,
    eventDesc: row.description,
    eventReason: row.reason,
    eventHandling: row.disposal,
    occurredAt: row.eventTime,
    durationText: row.duration,
    reportAt: row.reportTime,
    summaryReportAt: row.summaryReportTime,
    eventLevel: row.eventLevel,
    affectedSystems: row.affectedSystem,
    complaints: row.complaint,
    compensationAmount: row.compensation === "" ? 0 : row.compensation,
    publicOpinion: row.publicOpinion,
    regulatoryMeasureForm: row.regulatoryMeasure,
    regulatoryMeasureTarget: row.regulatoryTarget,
    penaltyDetail: row.penalty,
  });
  const saveIncident = async (row: IncidentRow) => {
    if (dialogSaving.value) return;
    dialogSaving.value = true;
    try {
      if (dialogMode.value === "edit") {
        await updateSecurityEvent(toSaveParams(row));
        ElMessage.success("事件修改成功");
      } else {
        await saveSecurityEvent(toSaveParams(row));
        ElMessage.success("事件新增成功");
      }
      dialogVisible.value = false;
      await loadTable(dialogMode.value === "create" ? 1 : currentPage.value, pageSize.value);
    } finally {
      dialogSaving.value = false;
    }
  };
  const deleteIncident = async (row: IncidentRow) => {
    if (!canDelete.value) return;
    const eventTypeName = row.eventTypeName || optionText(eventTypeOptions.value, row.eventType);
    const deleteMessage = [
      "确认删除以下信息安全事件？",
      `事件记录标识：${row.eventNo || "-"}`,
      `事件发生时间：${formatDateTime(row.occurredAt)}`,
      `事件类型：${eventTypeName}`,
    ].join("\n");
    await ElMessageBox.confirm(deleteMessage, "删除", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
      dangerouslyUseHTMLString: false,
      customClass: "security-event-delete-confirm",
    });
    await deleteSecurityEvent(row.id);
    ElMessage.success("删除成功");
    const targetPage = tableRows.value.length === 1 && currentPage.value > 1
      ? currentPage.value - 1
      : currentPage.value;
    await loadTable(targetPage, pageSize.value);
  };
  const formatDateTime = (value: any) => {
    if (!value) return "-";
    const text = String(value).replace("T", " ");
    const matched = text.match(/^(\d{4}-\d{2}-\d{2}\s+\d{2}:\d{2})/);
    return matched?.[1] || text;
  };
  const escapeHtml = (value: any) => String(value ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
  const normalizeDictOptions = (items: any[]) => (Array.isArray(items) ? items : [])
    .map((item) => ({
      label: String(item?.itemName ?? item?.label ?? "").trim(),
      value: String(item?.itemCode ?? item?.value ?? "").trim(),
    }))
    .filter((item) => item.label && item.value);
  const loadDict = async () => {
    const dict = normalizeDictResult(await querySecurityEventDict());
    const typeOptions = normalizeDictOptions(dict.SEC_EVENT_TYPE);
    const levelOptions = normalizeDictOptions(dict.SEC_EVENT_LEVEL);
    if (typeOptions.length) {
      eventTypeFormOptions.value.splice(0, eventTypeFormOptions.value.length, ...typeOptions);
      eventTypeOptions.value = [{ label: "全部", value: "" }, ...typeOptions];
    }
    if (levelOptions.length) {
      eventLevelFormOptions.value.splice(0, eventLevelFormOptions.value.length, ...levelOptions);
      eventLevelOptions.value = [{ label: "全部", value: "" }, ...levelOptions];
    }
  };

  onMounted(() => Promise.all([loadDict(), loadTable()]));
</script>

<style lang="scss" scoped>
  .security-incident-page {
    display: flex;
    flex-direction: column;
    width: 100%;
    height: 100%;
    min-height: 0;
    overflow: hidden;
    background: #eff3fa;
    color: #606266;
    font-size: 14px;
  }

  .query-actions,
  .row-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .query-panel {
    flex: none;
    padding: 18px 16px 10px;
    background: #fff;
  }

  .query-form,
  .query-grid,
  .query-control {
    width: 100%;
  }

  .query-grid {
    row-gap: 12px;
  }

  :deep(.query-form .el-form-item) {
    display: block;
    margin-bottom: 0;
  }

  :deep(.query-form .el-form-item__content) {
    display: block;
    min-width: 0;
  }

  .field-label {
    display: block;
    margin-bottom: 6px;
    color: #606266;
    font-weight: 400;
    line-height: 22px;
    white-space: nowrap;
  }

  .query-actions-col {
    display: flex;
    justify-content: flex-end;
  }

  .table-panel {
    display: flex;
    flex: 1;
    flex-direction: column;
    min-height: 0;
    margin-top: 10px;
    padding: 12px 16px 0;
    overflow: hidden;
    background: #fff;
  }

  .toolbar {
    display: flex;
    align-items: center;
    justify-content: flex-start;
    gap: 8px;
    flex: none;
    margin-bottom: 12px;
  }

  .btn-icon,
  .action-icon {
    width: 14px;
    height: 14px;
    margin-right: 4px;
    flex: none;
  }

  .light-action {
    border-color: #d7e4ff !important;
    background: #e8f0ff !important;
    color: #3573f3 !important;
  }

  .danger-action {
    border-color: #f5c2c7 !important;
    background: #fff0f0 !important;
    color: #e5484d !important;
  }

  .danger-action:disabled {
    opacity: 0.55;
  }

  .table-scroll {
    flex: 1;
    min-height: 0;
    overflow: auto;
  }

  .incident-table {
    width: 100%;
  }

  :deep(.el-table th.el-table__cell) {
    height: 38px;
    background: #fafafa;
    color: #303133;
    font-weight: 600;
  }

  :deep(.el-table .el-table__cell) {
    padding: 9px 0;
    border-bottom-color: #edf1f7;
    color: #606266;
    font-size: 13px;
  }

  .text-action {
    display: inline-flex;
    align-items: center;
    padding: 0;
    border: 0;
    background: transparent;
    color: #1664ff;
    font: inherit;
    cursor: pointer;
    white-space: nowrap;
  }

  .text-action.danger {
    color: #e5484d;
  }

  .pagination-bar {
    flex: none;
    justify-content: flex-end;
    padding: 10px 0 12px;
  }

  :global(.security-event-delete-confirm .el-message-box__message) {
    white-space: pre-line;
    line-height: 1.8;
  }

  :global(.security-event-batch-delete-confirm) {
    width: 620px;
    max-width: calc(100vw - 32px);
  }

  :global(.security-event-batch-delete-confirm .el-message-box__message) {
    width: 100%;
  }

  :global(.security-event-batch-delete-content) {
    width: 100%;
    color: #303133;
    line-height: 1.8;
  }

  :global(.security-event-batch-delete-title) {
    margin-bottom: 4px;
    font-weight: 600;
  }

  :global(.security-event-batch-delete-list) {
    max-height: 240px;
    overflow-y: auto;
    overflow-x: hidden;
    padding-right: 8px;
  }

  :global(.security-event-batch-delete-item) {
    white-space: nowrap;
  }
</style>
