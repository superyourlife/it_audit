<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div v-loading="loading" class="notice-management-page">
      <section class="query-panel">
        <kui-form class="query-form" :model="queryModel" :label-width="100" :col-num="-1">
          <kui-row :gutter="24" class="query-grid">
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="报送年度" prop="reportYear">
                <kui-select v-model="queryModel.reportYear" class="query-control" :options="yearOptions" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="任务名称" prop="keyword">
                <kui-input v-model="queryModel.keyword" class="query-control" placeholder="请输入" clearable @keyup.enter="queryPage" />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="任务状态" prop="noticeStatus">
                <kui-select v-model="queryModel.noticeStatus" class="query-control" :options="noticeStatusOptionsWithAll" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="任务时间范围" prop="deadlineRange">
                <kui-date
                  v-model="queryModel.deadlineRange"
                  class="query-control"
                  type="datetimerange"
                  format="YYYY-MM-DD HH:mm:ss"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  start-placeholder="开始时间"
                  end-placeholder="结束时间"
                  clearable
                />
              </kui-form-item>
            </kui-col>
            <kui-col
              :xs="24"
              :sm="12"
              :md="8"
              :lg="{ span: 6, offset: 18 }"
              :xl="{ span: 4, offset: 4 }"
              class="query-actions-col"
            >
              <div class="query-actions">
                <kui-button type="primary" @click="queryPage">查询</kui-button>
                <kui-button type="default" @click="resetQuery">重置</kui-button>
              </div>
            </kui-col>
          </kui-row>
        </kui-form>
      </section>

      <section class="table-panel">
        <div v-if="canCreateNotice" class="toolbar">
          <kui-button type="primary" @click="createNotice">
            <img class="btn-icon" :src="addIcon" alt="" />
            新建任务
          </kui-button>
        </div>

        <div class="table-scroll">
          <el-table :data="tableRows" class="notice-table" row-key="noticeId">
            <el-table-column prop="title" label="任务名称" min-width="250" show-overflow-tooltip fixed="left"/>
            <el-table-column label="报告期" min-width="190">
              <template #default="{ row }">{{ row.startMonth && row.endMonth
                ? `${row.startMonth} 至 ${row.endMonth}` : `${row.reportYear}年度` }}</template>
            </el-table-column>
            <el-table-column prop="targetScopeName" label="下发对象" min-width="170" show-overflow-tooltip />
            <el-table-column label="填报表单" min-width="220" show-overflow-tooltip>
              <template #default="{ row }">{{ selectedFormText(row.selectedForm) }}</template>
            </el-table-column>
            <el-table-column label="机构数" min-width="110">
              <template #default="{ row }">{{ formatNumber(row.targetCount) }}</template>
            </el-table-column>
            <el-table-column label="任务时间范围" min-width="230">
              <template #default="{ row }">
                <span class="task-time-range-text">{{ formatTaskDateRange(row) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="任务状态" min-width="130">
              <template #default="{ row }">
                <span :class="['status', statusClass(row.noticeStatus)]">
                  <i></i>
                  {{ noticeStatusLabel(row.noticeStatus) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="查收情况" min-width="180">
              <template #default="{ row }">
                <div class="read-cell">
                  <div class="read-progress">
                    <span :style="{ width: `${readPercent(row)}%` }"></span>
                  </div>
                  <div>已查收 <b>{{ formatNumber(row.readCount) }}</b> / {{ formatNumber(row.targetCount) }}</div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="190" fixed="right">
              <template #default="{ row }">
                <div class="row-actions">
                  <button type="button" class="text-action" @click="openDetail(row)">
                    <img class="action-icon" :src="detailsIcon" alt="" />
                    查看
                  </button>
                  <button v-if="!isUrgeRestrictedRole && row.noticeStatus === 'YXF'" type="button" class="text-action" @click="openUrge(row)">
                    <img class="action-icon" :src="urgeIcon" alt="" />
                    催办
                  </button>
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
    <UrgeNoticeDialog
      v-model="urgeDialogVisible"
      :row="currentUrgeRow"
      @preview="openUrgePreview"
      @send="sendUrgeNotice"
    />
    <UrgeNoticePreviewDialog v-model="urgePreviewVisible" :row="currentUrgeRow" />
  </page-wrapper>
</template>

<script lang="ts" setup name="DataFillNoticeManagement">
  import { computed, onMounted, reactive, ref, watch } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { usePermission } from "@szkingdom.koca/template/hooks";
  import { ElMessage } from "element-plus";
  import addIcon from "../../images/add.svg";
  import detailsIcon from "../../images/details.svg";
  import urgeIcon from "../../images/urge.svg";
  import UrgeNoticeDialog from "./UrgeNoticeDialog.vue";
  import UrgeNoticePreviewDialog from "./UrgeNoticePreviewDialog.vue";
  import { normalizePageResult, normalizeReportFormOptions, normalizeReportYears, normalizeSelectedFormCodes, selectedReportFormOptions, queryRegulatorReportYears, queryReportFormOptions, queryWorkNoticePage, urgeWorkNotice } from "./services/api";
  import { isCsrcRegionUser, isTechDeptUser } from "/@/projects/warning-notice/services/user";

  interface NoticeRow {
    noticeId: string;
    reportYear: string;
    startMonth?: string;
    endMonth?: string;
    noticeType: string;
    title: string;
    content?: string;
    noticeStatus: string;
    createdAt?: string;
    deadlineTime: string;
    targetScopeName: string;
    selectedForm?: string;
    targetCount: number;
    readCount: number;
    lastUrgeTime?: string;
    urgeTime?: string;
    urgeFlag?: string | boolean | number;
    urgeStatus?: string | boolean | number;
    urgeCount?: number;
  }

  const loading = ref(false);
  const currentPage = ref(1);
  const pageSize = ref(10);
  const total = ref(0);
  const tableRows = ref<NoticeRow[]>([]);
  const router = useRouter();
  const route = useRoute();
  const permission = usePermission();
  const CREATE_NOTICE_PERMISSION_ID = 1310401;
  const canCreateNotice = computed(() => permission.isAuth(CREATE_NOTICE_PERMISSION_ID) && !isCsrcRegionUser());
  const isUrgeRestrictedRole = computed(() => isTechDeptUser() || isCsrcRegionUser());
  const urgeDialogVisible = ref(false);
  const urgePreviewVisible = ref(false);
  const urgeSending = ref(false);
  const currentUrgeNotice = ref<NoticeRow | null>(null);
  const queryModel = reactive({
    reportYear: "",
    keyword: "",
    noticeStatus: "",
    deadlineRange: [] as string[],
  });

  const noticeStatusOptions = [
    { label: "已下发", value: "YXF" },
    { label: "已截止", value: "YJZ" },
    { label: "已封板", value: "YFB" },
  ];
  const noticeStatusOptionsWithAll = [{ label: "全部", value: "" }, ...noticeStatusOptions];
  const yearOptions = ref([{ label: "全部", value: "" }]);
  const reportFormOptions = ref<{ label: string; value: string }[]>([]);
  const pageSizes = [10, 20, 50, 100];

  const loadReportYearOptions = async () => {
    const res = await queryRegulatorReportYears();
    yearOptions.value = [
      { label: "全部", value: "" },
      ...normalizeReportYears(res).map((year) => ({ label: year, value: year })),
    ];
  };

  const loadReportFormOptions = async () => {
    const res = await queryReportFormOptions();
    reportFormOptions.value = normalizeReportFormOptions(res);
  };

  const selectedFormText = (value: any) => {
    const codes = normalizeSelectedFormCodes(value);
    return selectedReportFormOptions(codes, reportFormOptions.value).map((item) => item.label).join("、") || "-";
  };

  const currentUrgeRow = computed(() => {
    const row = currentUrgeNotice.value;
    if (!row) {
      return null;
    }
    return {
      noticeTitle: row.title,
      noticeTarget: row.targetScopeName || "--",
      timeRequired: formatDateTime(row.deadlineTime),
      readCount: formatNumber(row.readCount),
      totalCount: formatNumber(row.targetCount),
    };
  });

  const buildQueryParams = (pageNum = currentPage.value, size = pageSize.value) => {
    const [deadlineStart, deadlineEnd] = queryModel.deadlineRange || [];
    return {
      reportYear: queryModel.reportYear || undefined,
      noticeStatus: queryModel.noticeStatus || undefined,
      keyword: queryModel.keyword?.trim() || undefined,
      deadlineStart: deadlineStart || undefined,
      deadlineEnd: deadlineEnd || undefined,
      pageNum,
      pageSize: size,
    };
  };

  const loadTable = async (pageNum = currentPage.value, size = pageSize.value) => {
    loading.value = true;
    try {
      const res = await queryWorkNoticePage(buildQueryParams(pageNum, size));
      const pageResult = normalizePageResult(res);
      tableRows.value = pageResult.rows;
      total.value = pageResult.total;
      currentPage.value = pageNum;
      pageSize.value = size;
    } finally {
      loading.value = false;
    }
  };

  const queryPage = () => {
    loadTable(1, pageSize.value);
  };

  const resetQuery = () => {
    queryModel.reportYear = "";
    queryModel.keyword = "";
    queryModel.noticeStatus = "";
    queryModel.deadlineRange = [];
    loadTable(1, pageSize.value);
  };

  const handlePageSizeChange = (size: number) => {
    loadTable(1, size);
  };

  const handleCurrentChange = (page: number) => {
    loadTable(page, pageSize.value);
  };

  const createNotice = () => {
    if (!canCreateNotice.value) {
      return;
    }
    router.push("/data-fill-management/views/notice-management/create-notice/index");
  };

  const openDetail = (row: NoticeRow) => {
    router.push({
      path: "/data-fill-management/views/notice-management/detail/index",
      query: { noticeId: row.noticeId, status: row.noticeStatus },
    });
  };

  const openUrge = (row: NoticeRow) => {
    if (isUrgeRestrictedRole.value || row.noticeStatus !== "YXF") {
      return;
    }
    currentUrgeNotice.value = row;
    urgeDialogVisible.value = true;
  };

  const openUrgePreview = () => {
    urgePreviewVisible.value = true;
  };

  const sendUrgeNotice = async () => {
    if (isUrgeRestrictedRole.value || urgeSending.value || !currentUrgeNotice.value?.noticeId
      || currentUrgeNotice.value.noticeStatus !== "YXF") {
      return;
    }
    urgeSending.value = true;
    try {
      await urgeWorkNotice({ noticeId: currentUrgeNotice.value.noticeId });
      currentUrgeNotice.value.lastUrgeTime = new Date().toISOString();
      ElMessage.success("催办已发起");
      urgeDialogVisible.value = false;
      urgePreviewVisible.value = false;
      loadTable(currentPage.value, pageSize.value);
    } finally {
      urgeSending.value = false;
    }
  };

  const noticeStatusLabel = (value = "") => noticeStatusOptions.find((item) => item.value === value)?.label || value || "-";
  const statusClass = (value = "") => (["YJZ", "YFB"].includes(value) ? "ended" : "sent");
  const formatNumber = (value: any) => {
    const normalized = Number(String(value ?? 0).replace(/,/g, ""));
    return Number.isFinite(normalized) ? normalized.toLocaleString() : "0";
  };
  const readPercent = (row: NoticeRow) => {
    const totalCount = Number(row.targetCount || 0);
    if (!totalCount) {
      return 0;
    }
    return Math.min(Math.round((Number(row.readCount || 0) / totalCount) * 100), 100);
  };
  const formatDateTime = (value: any) => {
    if (!value) {
      return "-";
    }
    const text = String(value).replace("T", " ");
    const matched = text.match(/^(\d{4}-\d{2}-\d{2})(?:\s+(\d{2}:\d{2}:\d{2}))?/);
    return matched ? `${matched[1]} ${matched[2] || "00:00:00"}` : text;
  };
  const formatDate = (value: any) => {
    if (!value) {
      return "-";
    }
    const matched = String(value).match(/^(\d{4}-\d{2}-\d{2})/);
    return matched?.[1] || String(value);
  };
  const formatTaskDateRange = (row: NoticeRow) => {
    return row.createdAt
      ? `${formatDate(row.createdAt)} 至 ${formatDate(row.deadlineTime)}`
      : formatDate(row.deadlineTime);
  };

  watch(
    () => route.query.refresh,
    () => loadTable(currentPage.value, pageSize.value),
  );

  onMounted(() => {
    Promise.all([loadReportYearOptions(), loadReportFormOptions(), loadTable()]);
  });
</script>

<style lang="scss" scoped>
  .notice-management-page {
    display: flex;
    flex-direction: column;
    width: 100%;
    max-width: 100%;
    height: 100%;
    min-width: 0;
    min-height: 0;
    box-sizing: border-box;
    overflow: hidden;
    background: #eff3fa;
    color: #606266;
    font-size: 14px;
  }

  .query-panel {
    width: 100%;
    max-width: 100%;
    min-width: 0;
    flex: none;
    box-sizing: border-box;
    overflow: hidden;
    padding: 18px 16px 10px;
    background: #fff;
  }

  .query-form,
  .query-grid {
    width: 100%;
    min-width: 0;
  }

  .query-grid {
    row-gap: 14px;
  }

  .query-control {
    width: 100%;
  }

  .query-actions-col {
    display: flex;
    justify-content: flex-end;
    padding-right: 0 !important;
  }

  .query-actions {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    height: 32px;
  }

  .table-panel {
    display: flex;
    flex: 1;
    flex-direction: column;
    width: 100%;
    max-width: 100%;
    min-width: 0;
    min-height: 0;
    margin-top: 10px;
    box-sizing: border-box;
    overflow: hidden;
    padding: 18px 16px 0;
    background: #fff;
  }

  .toolbar {
    flex: none;
    margin-bottom: 12px;
  }

  .btn-icon,
  .action-icon {
    width: 14px;
    height: 14px;
    margin-right: 4px;
  }

  .table-scroll {
    flex: 1;
    min-height: 0;
    min-width: 0;
    overflow: auto;
  }

  .notice-table {
    width: 100%;
    max-width: 100%;
  }

  .task-time-range-text {
    display: inline-block;
    max-width: none;
    white-space: nowrap !important;
    word-break: keep-all !important;
  }

  .status {
    display: inline-flex;
    align-items: center;
    gap: 7px;
    color: var(--status-color);
    line-height: 20px;
  }

  .status i {
    position: relative;
    width: 10px;
    height: 10px;
    flex: none;
    border-radius: 50%;
    background: var(--status-bg);
  }

  .status i::after {
    position: absolute;
    top: 50%;
    left: 50%;
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: var(--status-dot);
    content: "";
    transform: translate(-50%, -50%);
  }

  .status.sent {
    --status-color: #28a464;
    --status-dot: #28a464;
    --status-bg: #d9f2e5;
  }

  .status.ended {
    --status-color: #606a75;
    --status-dot: #606a75;
    --status-bg: #e1e5ea;
  }

  .read-cell {
    color: #606266;
    line-height: 20px;
  }

  .read-cell b {
    color: #3573f3;
    font-weight: 500;
  }

  .read-progress {
    width: 120px;
    height: 4px;
    margin-bottom: 6px;
    overflow: hidden;
    border-radius: 999px;
    background: #e9eff8;
  }

  .read-progress span {
    display: block;
    height: 100%;
    border-radius: inherit;
    background: #3573f3;
  }

  .row-actions {
    display: flex;
    align-items: center;
    gap: 14px;
    white-space: nowrap;
  }

  .text-action {
    display: inline-flex;
    align-items: center;
    padding: 0;
    border: 0;
    background: transparent;
    color: #3573f3;
    font: inherit;
    cursor: pointer;
  }

  .text-action:disabled {
    color: #c0c4cc;
    cursor: not-allowed;
  }

  .text-action:disabled .action-icon {
    filter: grayscale(1);
    opacity: 0.5;
  }

  .pagination-bar {
    flex: none;
    justify-content: flex-end;
    height: 50px;
  }

  :deep(.el-button--primary) {
    border-color: #3573f3;
    background-color: #3573f3;
  }

  :deep(.el-button--primary:hover),
  :deep(.el-button--primary:focus) {
    border-color: #3573f3;
    background-color: #3573f3;
  }

  :deep(.el-button) {
    height: 32px;
    border-radius: 3px;
  }

  :deep(.query-form .el-form-item) {
    margin-bottom: 0;
  }

  :deep(.query-form .el-form-item__label) {
    color: #606266;
    white-space: nowrap;
  }

  :deep(.query-form .el-form-item__content) {
    min-width: 0;
  }

  :deep(.query-form .kui-select),
  :deep(.query-form .el-select),
  :deep(.query-form .el-input),
  :deep(.query-form .el-date-editor) {
    width: 100%;
  }

  :deep(.el-table th.el-table__cell) {
    height: 38px;
    background: #fafafa;
    color: #303133;
    font-weight: 600;
  }

  :deep(.el-table .el-table__cell) {
    padding: 10px 0;
    border-bottom-color: #edf1f7;
  }
</style>
