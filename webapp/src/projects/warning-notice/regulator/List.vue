<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="wn-page">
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
                <kui-select v-model="queryModel.noticeType" class="query-control" :options="noticeTypeFilterOptions" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="紧急程度" prop="urgencyLevel">
                <kui-select v-model="queryModel.urgencyLevel" class="query-control" :options="urgencyFilterOptions" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="状态" prop="noticeStatus">
                <kui-select v-model="queryModel.noticeStatus" class="query-control" :options="statusFilterOptions" placeholder="请选择" clearable />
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
        <div class="toolbar">
          <kui-button type="primary" @click="openCreateForm">
            <img class="btn-icon" :src="addIcon" alt="" />
            新建通报
          </kui-button>
        </div>

        <div class="table-scroll">
          <el-table v-loading="tableLoading" :data="tableRows" class="notice-table" height="100%" row-key="noticeId">
            <el-table-column prop="noticeNo" label="通报编号" min-width="200" class-name="notice-no-cell" fixed="left"/>
            <el-table-column prop="title" label="通报标题" min-width="250" fixed="left" show-overflow-tooltip/>
            <el-table-column label="通报类型" min-width="180">
              <template #default="{ row }">
                <span :class="['type-tag', noticeTypeClass(row.noticeType)]">{{ optionText(noticeTypeOptions, row.noticeType) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="紧急程度" min-width="100">
              <template #default="{ row }">
                <span :class="['urgency-text', row.urgencyLevel]">{{ optionText(urgencyOptions, row.urgencyLevel) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="下发机构数" min-width="110">
              <template #default="{ row }">{{ Number(row.targetOrgCount || 0).toLocaleString() }}家</template>
            </el-table-column>
            <el-table-column label="状态" min-width="260">
              <template #default="{ row }">
                <div class="status-cell">
                  <div :class="['status-line', row.noticeStatus]">
                    <i></i>
                    <span>{{ optionText(noticeStatusOptions, row.noticeStatus) }}</span>
                  </div>
                  <div v-if="showFeedbackStats(row)" class="feedback-line">
                    已读 <b>{{ formatFeedback(row.readCount || row.feedbackCount, row.targetOrgCount) }}</b>
                    <span>已反馈 <b>{{ formatFeedback(row.feedbackCount, row.targetOrgCount) }}</b></span>
                    <span>逾期 <em>{{ Number(row.overdueCount || 0).toLocaleString() }}</em></span>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="下发时间" min-width="200">
              <template #default="{ row }">{{ formatDateTimeText(row.publishTime) }}</template>
            </el-table-column>
            <el-table-column label="截止时间" min-width="200">
              <template #default="{ row }">
                <span :class="{ overdue: Number(row.overdueCount || 0) > 0 }">{{ formatDateText(row.deadlineTime) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" min-width="190">
              <template #default="{ row }">
                <div class="row-actions">
                  <button type="button" class="text-action" @click="openDetail(row)"><img class="action-icon" :src="detailsIcon" alt="" />查看</button>
                  <button type="button" class="text-action" @click="copyNotice(row)"><img class="action-icon" :src="copyIcon" alt="" />复制</button>
                  <button v-if="canAudit(row)" type="button" class="text-action" @click="openAudit(row)">审核</button>
                  <button v-if="canUrge(row)" type="button" class="text-action" @click="openUrge(row)"><img class="action-icon" :src="urgeIcon" alt="" />催办</button>
                  <button v-if="canEdit(row)" type="button" class="text-action" @click="editNotice(row)"><img class="action-icon" :src="editIcon" alt="" />编辑</button>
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

    <kui-dialog v-model="urgeVisible" title="催办确认" width="520px" :loading="urgeLoading" :ok-callback="confirmUrge">
      <div class="dialog-text">确认对当前通报中未反馈机构记录催办时间？</div>
    </kui-dialog>

    <kui-dialog v-model="auditVisible" title="科技司审核" width="620px" :loading="auditLoading" :ok-callback="confirmAudit">
      <kui-form
        ref="auditFormRef"
        :items="auditItems"
        :model="auditModel"
        :label-width="90"
        :inline="false"
        item-width="100%"
      />
    </kui-dialog>
  </page-wrapper>
</template>

<script lang="ts" setup name="WarningNoticeRegulatorList">
  import { computed, onActivated, onBeforeUnmount, onMounted, reactive, ref, watch } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { ElMessage } from "element-plus";
  import {
    formatDateTimeText,
    normalizePageResult,
    queryRegulatorPage,
    submitAudit,
    urgeNotice,
  } from "../services/api";
  import { isCsrcRegionUser, isTechDeptUser } from "../services/user";
  import { auditResultOptions, noticeStatusOptions, noticeTypeOptions, optionLabel, urgencyOptions } from "../constants/options";
  import { REGULATOR_LIST_REFRESH_EVENT } from "../constants/events";
  import addIcon from "../images/add.svg";
  import copyIcon from "../images/copy.svg";
  import detailsIcon from "../images/details.svg";
  import editIcon from "../images/edit.svg";
  import urgeIcon from "../images/urge.svg";

  const router = useRouter();
  const route = useRoute();
  const urgeVisible = ref(false);
  const urgeLoading = ref(false);
  const urgeNoticeId = ref("");
  const auditVisible = ref(false);
  const auditLoading = ref(false);
  const tableLoading = ref(false);
  const currentPage = ref(1);
  const pageSize = ref(10);
  const pageSizes = [10, 20, 50, 100];
  const total = ref(0);
  const tableRows = ref<any[]>([]);
  const auditModel = reactive({
    noticeId: "",
    auditResult: "PASS",
    auditOpinion: "",
  });
  const queryModel = reactive({
    noticeNo: "",
    title: "",
    noticeStatus: String(route.query.noticeStatus || ""),
    noticeType: String(route.query.noticeType || ""),
    urgencyLevel: "",
    publishRange: [] as string[],
    startTime: undefined as any,
    endTime: undefined as any,
  });
  const isTechDept = computed(() => isTechDeptUser());
  const isUrgeRestrictedRole = computed(() => isTechDept.value || isCsrcRegionUser());
  const noticeTypeFilterOptions = [{ label: "全部", value: "" }, ...noticeTypeOptions];
  const urgencyFilterOptions = [{ label: "全部", value: "" }, ...urgencyOptions];
  const pendingAndPublished = "PUBLISHED,PENDING_AUDIT";
  const statusFilterOptions = computed(() => [
    { label: "全部", value: "" },
    ...(isTechDept.value || queryModel.noticeStatus === pendingAndPublished
      ? [{ label: "已发布或待科技司审核", value: pendingAndPublished }] : []),
    ...noticeStatusOptions,
  ]);

  let reloadTimer: ReturnType<typeof window.setTimeout> | undefined;
  const scheduleReload = (pageNum = currentPage.value) => {
    if (reloadTimer !== undefined) {
      window.clearTimeout(reloadTimer);
    }
    reloadTimer = window.setTimeout(() => {
      reloadTimer = undefined;
      loadTable(pageNum);
    }, 0);
  };

  const reload = () => scheduleReload(currentPage.value);
  const handleDetailBack = () => reload();

  const buildQueryParams = (params: any = {}) => {
    const queryParams = { ...params };
    if (queryParams.noticeStatus === pendingAndPublished) {
      queryParams.noticeStatuses = pendingAndPublished.split(",");
      delete queryParams.noticeStatus;
    }
    const range = queryParams.publishRange || queryModel.publishRange;
    const startDate = String(range?.[0] || "").slice(0, 10);
    const endDate = String(range?.[1] || "").slice(0, 10);
    queryParams.startTime = startDate ? `${startDate} 00:00:00` : queryParams.startTime || undefined;
    queryParams.endTime = endDate ? `${endDate} 23:59:59` : queryParams.endTime || undefined;
    queryParams.keyword = [queryParams.noticeNo, queryParams.title].filter(Boolean).join(" ");
    delete queryParams.publishRange;
    delete queryParams.noticeNo;
    delete queryParams.title;
    return queryParams;
  };

  const loadTable = async (pageNum = currentPage.value, size = pageSize.value) => {
    tableLoading.value = true;
    try {
      const res = await queryRegulatorPage(buildQueryParams({ ...queryModel, pageNum, pageSize: size }));
      const pageResult = normalizePageResult(res);
      tableRows.value = pageResult.rows;
      total.value = pageResult.total;
      currentPage.value = pageNum;
      pageSize.value = size;
    } finally {
      tableLoading.value = false;
    }
  };

  const queryPage = () => {
    loadTable(1);
  };

  const clearFilters = (noticeType = "") => {
    Object.assign(queryModel, {
      noticeNo: "",
      title: "",
      noticeStatus: "",
      noticeType,
      urgencyLevel: "",
      publishRange: [],
      startTime: undefined,
      endTime: undefined,
    });
  };

  const resetQuery = () => {
    clearFilters();
    queryPage();
  };

  const pendingFeedbackCount = (row) => Math.max(Number(row.targetOrgCount || 0) - Number(row.feedbackCount || 0), 0);

  const canEdit = (row) => row.noticeStatus === "AUDIT_REJECTED";

  const canAudit = (row) => isTechDept.value && row.noticeStatus === "PENDING_AUDIT";

  const canUrge = (row) => !isUrgeRestrictedRole.value && row.noticeStatus === "PUBLISHED" && pendingFeedbackCount(row) > 0;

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

  const formatFeedback = (value: any, totalValue: any) => `${Number(value || 0).toLocaleString()} / ${Number(totalValue || 0).toLocaleString()}`;

  const showFeedbackStats = (row) => row.noticeStatus === "PUBLISHED" || row.noticeStatus === "COMPLETED";

  const noticeTypeClass = (value: string) => {
    const map: Record<string, string> = {
      NETWORK_RISK: "blue",
      THREAT_INTEL: "orange",
      SOFTWARE_VULN: "red",
      MINISTRY_NOTICE: "gray",
      TRADE_RISK: "purple",
      APP_SECURITY: "violet",
      ZERO_REPORT: "green",
      OTHER: "gray",
    };
    return map[value] || "blue";
  };

  const openDetail = (row) => {
    router.push({ path: "/warning-notice/regulator/Detail", query: { noticeId: row.noticeId } });
  };

  const openCreateForm = () => {
    router.push({ path: "/warning-notice/regulator/Form", query: { returnPath: route.fullPath } });
  };

  const copyNotice = (row) => {
    router.push({ path: "/warning-notice/regulator/Form", query: { copyId: row.noticeId, returnPath: route.fullPath } });
  };

  const editNotice = (row) => {
    if (!canEdit(row)) {
      return;
    }
    router.push({ path: "/warning-notice/regulator/Form", query: { noticeId: row.noticeId, returnPath: route.fullPath } });
  };

  const openUrge = (row) => {
    if (!canUrge(row)) {
      ElMessage.info("当前通报没有可催办的未反馈机构");
      return;
    }
    urgeNoticeId.value = row.noticeId;
    urgeVisible.value = true;
  };

  const confirmUrge = async () => {
    if (isUrgeRestrictedRole.value || urgeLoading.value) {
      return;
    }
    urgeLoading.value = true;
    try {
      await urgeNotice({ noticeId: urgeNoticeId.value });
      ElMessage.success("已对未反馈机构进行催办提醒");
      urgeVisible.value = false;
      reload();
    } finally {
      urgeLoading.value = false;
    }
  };

  const openAudit = (row) => {
    if (!canAudit(row)) {
      return;
    }
    auditModel.noticeId = row.noticeId;
    auditModel.auditResult = "PASS";
    auditModel.auditOpinion = "";
    auditVisible.value = true;
  };

  const confirmAudit = async () => {
    if (auditLoading.value) {
      return;
    }
    if (auditModel.auditResult === "REJECT" && !String(auditModel.auditOpinion || "").trim()) {
      ElMessage.warning("审核退回时请填写审核意见");
      return;
    }
    auditLoading.value = true;
    try {
      await submitAudit({ ...auditModel });
      ElMessage.success("审核处理完成");
      auditVisible.value = false;
      reload();
    } finally {
      auditLoading.value = false;
    }
  };

  const auditItems = [
    {
      mold: "radio-group",
      prop: "auditResult",
      label: "审核结论",
      required: true,
      itemWidth: "100%",
      options: auditResultOptions,
      moldProps: { isButton: false, border: false },
    },
    {
      mold: "textarea",
      prop: "auditOpinion",
      label: "审核意见",
      itemWidth: "100%",
      width: "100%",
      maxlength: 500,
      showWordLimit: true,
    },
  ];

  onMounted(() => {
    window.addEventListener(REGULATOR_LIST_REFRESH_EVENT, handleDetailBack);
    scheduleReload(1);
  });
  onActivated(reload);
  watch(() => route.query.refresh, () => reload());
  watch(
    () => [route.path, route.query.noticeType, route.query.noticeStatus] as const,
    ([path, type, status], [previousPath]) => {
      if (path !== "/warning-notice/regulator/List") return;
      if (type && !status && previousPath.startsWith("/workbench/")) {
        clearFilters(String(type));
      } else {
        queryModel.noticeType = String(type || "");
        queryModel.noticeStatus = String(status || "");
      }
      scheduleReload(1);
    },
  );
  onBeforeUnmount(() => {
    window.removeEventListener(REGULATOR_LIST_REFRESH_EVENT, handleDetailBack);
    if (reloadTimer !== undefined) {
      window.clearTimeout(reloadTimer);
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
    background: #eff3fa;
    color: #606266;
    font-size: 14px;
  }

  .query-panel {
    flex: none;
    padding: 18px 16px;
    padding-bottom: 10px;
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

  .toolbar {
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

  .status-cell {
    line-height: 22px;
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

  .status-line.PUBLISHED {
    --status-ring: rgba(36, 162, 96, 0.18);
    color: #24a260;
  }

  .status-line.COMPLETED {
    --status-ring: rgba(31, 99, 233, 0.18);
    color: #1f63e9;
  }

  .status-line.AUDIT_REJECTED {
    --status-ring: rgba(229, 72, 77, 0.18);
    color: #e5484d;
  }

  .status-line.PENDING_AUDIT {
    --status-ring: rgba(201, 133, 18, 0.2);
    color: #c98512;
  }

  .feedback-line {
    margin-top: 2px;
    color: #606266;
    font-size: 13px;
    white-space: nowrap;
  }

  .feedback-line span {
    margin-left: 10px;
  }

  .feedback-line b {
    color: #1664ff;
    font-weight: 500;
  }

  .feedback-line em {
    color: #e5484d;
    font-style: normal;
    font-weight: 600;
  }

  .overdue {
    color: #e5484d;
    font-weight: 600;
  }

  .dialog-text {
    line-height: 24px;
    color: var(--el-text-color-primary);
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
    filter: none;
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
