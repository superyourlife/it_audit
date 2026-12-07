<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="wn-page">
      <section class="stat-panel">
        <div v-for="card in statCards" :key="card.key" :class="['stat-card', card.type]">
          <div class="stat-icon-box">
            <img class="stat-icon" :src="card.icon" alt="" />
          </div>
          <div class="stat-body">
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-title">{{ card.label }}</div>
            <div class="stat-note">{{ card.note }}</div>
          </div>
        </div>
      </section>

      <section class="query-panel">
        <kui-form class="query-form" :model="queryModel" :label-width="70" :col-num="-1">
          <kui-row :gutter="24" class="query-grid">
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="通报编号" prop="noticeNo">
                <kui-input v-model="queryModel.noticeNo" class="query-control" placeholder="请输入" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="通报标题" prop="title">
                <kui-input v-model="queryModel.title" class="query-control" placeholder="请输入" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="通报类型" prop="noticeType">
                <kui-select v-model="queryModel.noticeType" class="query-control" :options="noticeTypeFilterOptions" placeholder="请选择" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="紧急程度" prop="urgencyLevel">
                <kui-select v-model="queryModel.urgencyLevel" class="query-control" :options="urgencyFilterOptions" placeholder="请选择" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="状态" prop="feedbackStatus">
                <kui-select
                  v-model="queryModel.feedbackStatus"
                  class="query-control"
                  :options="feedbackStatusFilterOptions"
                  placeholder="请选择"
                  multiple
                  collapse-tags
                  collapse-tags-tooltip
                  clearable
                />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="下发时间" prop="publishRange">
                <kui-date
                  v-model="queryModel.publishRange"
                  class="query-control"
                  type="daterange"
                  start-placeholder="请选择"
                  end-placeholder="请选择"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  clearable
                />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="{ span: 8, offset: 16 }" :lg="{ span: 6, offset: 6 }" :xl="{ span: 4, offset: 20 }" class="query-actions-col">
              <div class="query-actions">
                <kui-button type="primary" @click="queryPage">查询</kui-button>
                <kui-button type="default" @click="resetQuery">重置</kui-button>
              </div>
            </kui-col>
          </kui-row>
        </kui-form>
      </section>

      <section class="table-panel">
        <div class="table-scroll">
          <el-table v-loading="tableLoading" :data="tableRows" class="notice-table" height="100%" row-key="receiptId">
            <el-table-column prop="noticeNo" label="通报编号" min-width="180" class-name="notice-no-cell" fixed="left"/>
            <el-table-column label="通报标题" min-width="250" show-overflow-tooltip fixed="left">
              <template #default="{ row }">
                <button type="button" class="title-link" @click="openDetail(row, 'readonly')">
                  <span v-if="row.lastUrgeTime&&row.feedbackStatus!='SUBMITTED'" class="urge-label">【催办】</span>{{ row.title || "-" }}
                </button>
              </template>
            </el-table-column>
            <el-table-column label="通报类型" min-width="180">
              <template #default="{ row }">
                <span :class="['type-tag', noticeTypeClass(row.noticeType)]">{{ optionText(institutionNoticeTypeOptions, row.noticeType) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="紧急程度" min-width="100">
              <template #default="{ row }">
                <span :class="['urgency-text', row.urgencyLevel]">{{ optionText(urgencyOptions, row.urgencyLevel) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="下发时间" min-width="170">
              <template #default="{ row }">{{ formatDateTimeText(row.publishTime) }}</template>
            </el-table-column>
            <el-table-column label="截止时间" min-width="130">
              <template #default="{ row }">
                <span :class="{ overdue: row.feedbackStatus === 'OVERDUE' }">{{ formatDateText(row.deadlineTime) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="阅读状态" min-width="100">
              <template #default="{ row }">
                <span :class="['read-status', row.readTime ? 'read' : 'unread']">{{ readStatusText(row) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" min-width="110">
              <template #default="{ row }">
                <span :class="['status-line', row.feedbackStatus]"><i></i>{{ feedbackStatusText(row) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" min-width="150">
              <template #default="{ row }">
                <div class="row-actions">
                  <button type="button" class="text-action" @click="openDetail(row, 'readonly')">
                    <img class="action-icon" :src="detailsIcon" alt="" />查看
                  </button>
                  <button v-if="canForward(row)" type="button" class="text-action" @click="openDetail(row, 'forward')">
                    <img class="action-icon" :src="forwardIcon" alt="" />转发
                  </button>
                  <button v-if="canProcess(row)" type="button" class="text-action" @click="openDetail(row, 'edit')">
                    <img class="action-icon" :src="urgeIcon" alt="" />处理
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
  </page-wrapper>
</template>

<script lang="ts" setup name="WarningNoticeInstitutionList">
  import { computed, onActivated, onMounted, reactive, ref, watch } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { formatDateTimeText, normalizePageResult, queryInstitutionPage, queryInstitutionTypeSummary, unwrapResponseData } from "../services/api";
  import { currentOrgCode, isCoreInstitutionUser } from "../services/user";
  import { feedbackStatusOptions, institutionNoticeTypeOptions, optionLabel, readStatusOptions, urgencyOptions } from "../constants/options";
  import noticeIcon1 from "../images/Notice1.svg";
  import noticeIcon2 from "../images/Notice2.svg";
  import noticeIcon3 from "../images/Notice3.svg";
  import noticeIcon4 from "../images/Notice4.svg";
  import detailsIcon from "../images/details.svg";
  import forwardIcon from "../images/submitReview.svg";
  import urgeIcon from "../images/urge.svg";

  const router = useRouter();
  const route = useRoute();
  const tableLoading = ref(false);
  const currentPage = ref(1);
  const pageSize = ref(10);
  const pageSizes = [10, 20, 50, 100];
  const total = ref(0);
  const tableRows = ref<any[]>([]);
  const isCoreInstitution = computed(() => isCoreInstitutionUser());
  const summary = reactive({ total: 0, unread: 0, pending: 0, overdue: 0, submitted: 0 });
  const queryModel = reactive({
    noticeNo: "",
    title: "",
    keyword: "",
    noticeType: "",
    urgencyLevel: "",
    feedbackStatus: [] as string[],
    publishRange: [] as string[],
    startTime: undefined as any,
    endTime: undefined as any,
    orgCode: currentOrgCode(),
  });

  const statCards = computed(() => [
    { key: "total", icon: noticeIcon1, label: "收到通报", note: "仅本机构范围", value: summary.total, type: "blue" },
    { key: "unread", icon: noticeIcon2, label: "未读通报", note: "需确认阅读", value: summary.unread, type: "orange" },
    { key: "pending", icon: noticeIcon3, label: "待反馈", note: "需按时提交", value: summary.pending, type: "red" },
    { key: "submitted", icon: noticeIcon4, label: "已反馈", note: "已提交材料", value: summary.submitted, type: "green" },
  ]);
  const noticeTypeFilterOptions = [{ label: "全部", value: "" }, ...institutionNoticeTypeOptions];
  const urgencyFilterOptions = [{ label: "全部", value: "" }, ...urgencyOptions];
  const feedbackStatusFilterOptions = feedbackStatusOptions;

  const buildQueryParams = (params: any = {}) => {
    const queryParams = { ...params, orgCode: currentOrgCode() };
    const range = queryParams.publishRange || queryModel.publishRange;
    const startDate = String(range?.[0] || "").slice(0, 10);
    const endDate = String(range?.[1] || "").slice(0, 10);
    queryParams.startTime = startDate ? `${startDate} 00:00:00` : queryParams.startTime || undefined;
    queryParams.endTime = endDate ? `${endDate} 23:59:59` : queryParams.endTime || undefined;
    queryParams.keyword = [queryParams.noticeNo, queryParams.title, queryParams.keyword].filter(Boolean).join(" ");
    delete queryParams.publishRange;
    delete queryParams.noticeNo;
    delete queryParams.title;
    return queryParams;
  };

  const loadSummary = async () => {
    const res = await queryInstitutionTypeSummary({
      orgCode: currentOrgCode(),
      searchType: "other",
    });
    const payload = unwrapResponseData(res);
    const rows = Array.isArray(payload) ? payload : normalizePageResult(res).rows;
    const countMap = new Map<string, number>(rows.map((item: any) => [String(item.noticeType || ""), Number(item.typeCount || 0)]));

    summary.total = countMap.get("totalCount") || 0;
    summary.unread = countMap.get("notRead") || 0;
    summary.pending = countMap.get("pendingCount") || 0;
    summary.overdue = 0;
    summary.submitted = countMap.get("submittedCount") || 0;
  };

  const loadTable = async (pageNum = currentPage.value, size = pageSize.value) => {
    tableLoading.value = true;
    try {
      const res = await queryInstitutionPage(buildQueryParams({ ...queryModel, pageNum, pageSize: size }));
      const pageResult = normalizePageResult(res);
      tableRows.value = pageResult.rows;
      total.value = pageResult.total;
      currentPage.value = pageNum;
      pageSize.value = size;
    } finally {
      tableLoading.value = false;
    }
  };

  const openDetail = (row, mode = "readonly") => {
    router.push({ path: "/warning-notice/institution/Detail", query: { receiptId: row.receiptId, mode, from: "NoticeList", returnPath: route.fullPath } });
  };

  const canForward = (row) =>
    isCoreInstitution.value
    && row.feedbackStatus === "PENDING"
    && row.noticeType === "TRADE_RISK";

  const canProcess = (row) =>
    row.customTask ? ["PENDING", "OVERDUE", "FORM_RETURN", "FORM_LATE"].includes(row.feedbackStatus) :
      !["SUBMITTED", "OVERDUE", "FORWARD","PASS"].includes(row.feedbackStatus) && !canForward(row);

  const feedbackStatusText = (row) =>
    canForward(row) ? "待转发" : optionText(feedbackStatusOptions, row.feedbackStatus);

  const readStatusText = (row) => optionLabel(readStatusOptions, row.readTime ? "READ" : "UNREAD");

  const queryPage = () => {
    loadTable(1);
  };

  const resetQuery = () => {
    Object.assign(queryModel, {
      noticeNo: "",
      title: "",
      keyword: "",
      noticeType: "",
      urgencyLevel: "",
      feedbackStatus: [],
      publishRange: [],
      startTime: undefined,
      endTime: undefined,
      orgCode: currentOrgCode(),
    });
    queryPage();
  };

  const handlePageSizeChange = (size: number) => {
    loadTable(1, size);
  };

  const handleCurrentChange = (page: number) => {
    loadTable(page, pageSize.value);
  };

  const optionText = optionLabel;

  const formatDateText = (value: any) => {
    const text = formatDateTimeText(value);
    return text === "-" ? text : text.slice(0, 10);
  };

  const noticeTypeClass = (value: string) => {
    const map: Record<string, string> = {
      NETWORK_RISK: "blue",
      THREAT_INTEL: "orange",
      SOFTWARE_VULN: "red",
      TRADE_RISK: "purple",
      APP_SECURITY: "violet",
      ZERO_REPORT: "green",
      OTHER: "gray",
    };
    return map[value] || "blue";
  };

  onMounted(() => {
    Promise.all([loadTable(1), loadSummary()]);
  });
  onActivated(() => {
    if (window.sessionStorage.getItem("warning-notice:refresh-source") === "NoticeList") {
      window.sessionStorage.removeItem("warning-notice:refresh-source");
      Promise.all([loadTable(1), loadSummary()]);
    }
  });
  watch(() => route.query.refresh, (value) => {
    if (value) {
      Promise.all([loadTable(1), loadSummary()]);
    }
  });
</script>

<style lang="scss" scoped>
  .wn-page {
    display: flex;
    flex-direction: column;
    height: 100%;
    min-height: 0;
    overflow: hidden;
    color: #606266;
    font-size: 14px;
  }

  .stat-panel {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 26px;
    flex: none;
    background: transparent;
  }

  .stat-card {
    display: flex;
    align-items: flex-start;
    min-height: 118px;
    padding: 20px 26px;
    border: 0;
    border-top: 3px solid var(--stat-color);
    border-radius: 4px;
    background: #fff;
    box-sizing: border-box;
    box-shadow: none;
  }

  .stat-card.blue {
    --stat-bg: #edf4ff;
    --stat-color: #3573f3;
  }

  .stat-card.orange {
    --stat-bg: #fff5e8;
    --stat-color: #efac39;
  }

  .stat-card.red {
    --stat-bg: #fff0f0;
    --stat-color: #e5484d;
  }

  .stat-card.green {
    --stat-bg: #eaf7ef;
    --stat-color: #24a260;
  }

  .stat-icon-box {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    flex: none;
    margin-right: 10px;
    border-radius: 4px;
    background: var(--stat-bg);
  }

  .stat-icon {
    width: 20px;
    height: 20px;
    flex: none;
  }

  .stat-body {
    min-width: 0;
    flex: 1;
  }

  .stat-title {
    margin-top: 4px;
    color: #606266;
    font-size: 14px;
    font-weight: 400;
    line-height: 20px;
  }

  .stat-note {
    margin-top: 1px;
    color: var(--stat-color);
    font-size: 12px;
    line-height: 18px;
  }

  .stat-value {
    color: #303133;
    font-size: 26px;
    font-weight: 700;
    line-height: 30px;
  }

  .query-panel {
    flex: none;
    margin-top: 10px;
    padding: 18px 16px 10px;
    background: #fff;
  }

  .query-form,
  .query-grid {
    width: 100%;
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
    min-height: 0;
    margin-top: 10px;
    overflow: hidden;
    padding: 18px 16px 0;
    background: #fff;
  }

  .table-scroll {
    flex: 1;
    min-height: 0;
    overflow: hidden;
  }

  .notice-table {
    width: 100%;
  }

  :deep(.notice-no-cell) {
    white-space: nowrap;
  }

  .title-link {
    max-width: 100%;
    padding: 0;
    border: 0;
    background: transparent;
    color: #303133;
    font: inherit;
    text-align: left;
    cursor: pointer;
  }

  .title-link:hover,
  .text-action:hover {
    color: #1664ff;
  }

  .urge-label {
    color: #d93026;
    font-weight: 700;
  }

  .type-tag {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 72px;
    height: 24px;
    padding: 0 12px;
    border-radius: 2px;
    font-size: 13px;
    line-height: 24px;
  }

  .type-tag.blue {
    background: #edf4ff;
    color: #3573f3;
  }

  .type-tag.red {
    background: #fff1f0;
    color: #f04438;
  }

  .type-tag.orange {
    background: #fff4e8;
    color: #b45f06;
  }

  .type-tag.purple,
  .type-tag.violet {
    background: #f0edff;
    color: #6d4cc2;
  }

  .type-tag.green {
    background: #eaf7ef;
    color: #29985f;
  }

  .type-tag.gray {
    background: #eef4fb;
    color: #60758c;
  }

  .urgency-text {
    color: #606266;
  }

  .urgency-text.URGENT,
  .urgency-text.CRITICAL {
    color: #f04438;
  }

  .read-status.unread,
  .overdue {
    color: #e5484d;
    font-weight: 600;
  }

  .read-status.read {
    color: #606266;
  }

  .status-line {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    --status-ring: rgba(96, 102, 112, 0.16);
    color: #606266;
  }

  .status-line i {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: currentColor;
    box-shadow: 0 0 0 3px var(--status-ring);
  }

  .status-line.PENDING {
    --status-ring: rgba(201, 133, 18, 0.2);
    color: #c98512;
  }

  .status-line.OVERDUE {
    --status-ring: rgba(229, 72, 77, 0.18);
    color: #e5484d;
  }

  .status-line.SUBMITTED {
    --status-ring: rgba(36, 162, 96, 0.18);
    color: #24a260;
  }
  .status-line.FORWARD {
    --status-ring: rgba(36, 162, 96, 0.18);
    color: #24a260;
  }
  .status-line.REJECT
 {
    --status-ring: rgba(229, 72, 77, 0.18);
    color: #e5484d;
  }
  .status-line.PASS {
    --status-ring: rgba(36, 162, 96, 0.18);
    color: #24a260;
  }
  .status-line.COMPLETED {
    --status-ring: rgba(36, 162, 96, 0.18);
    color: #24a260;
  }
  .row-actions {
    display: flex;
    align-items: center;
    gap: 10px;
    white-space: nowrap;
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
  }

  .text-action:disabled {
    color: #c0c4cc;
    cursor: not-allowed;
  }

  .text-action:disabled .action-icon {
    filter: grayscale(1);
    opacity: 0.45;
  }

  .action-icon {
    width: 14px;
    height: 14px;
    margin-right: 4px;
    flex: none;
  }

  :deep(.el-table th.el-table__cell) {
    height: 38px;
    background: #fafafa;
    color: #606266;
    font-weight: 500;
  }

  :deep(.el-table .el-table__cell) {
    padding: 10px 0;
    border-bottom-color: #edf1f7;
    color: #606266;
    font-size: 14px;
  }

  .pagination-bar {
    flex: none;
    justify-content: flex-end;
    padding: 12px 0;
  }

  @media (max-width: 1400px) {
    .stat-panel {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
  }

  @media (max-width: 900px) {
    .stat-panel {
      grid-template-columns: 1fr;
    }
  }
</style>
