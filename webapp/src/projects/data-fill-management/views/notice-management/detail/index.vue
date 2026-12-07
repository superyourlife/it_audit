<template>
  <NoticePageShell
    title="任务详情"
    :primary-text="urgeButtonText"
    @back="goBack"
    @primary="urgeNotice"
  >
    <div v-loading="pageLoading" class="notice-detail-page">
      <section class="section-block notice-info">
        <div class="section-title">任务信息</div>
        <div class="detail-grid">
          <div class="detail-item">
            <span>任务名称</span>
            <b>{{ noticeInfo.title || "-" }}</b>
          </div>
          <div class="detail-item">
            <span>报告期</span>
            <b>{{ noticeInfo.startMonth && noticeInfo.endMonth
              ? `${noticeInfo.startMonth} 至 ${noticeInfo.endMonth}` : `${noticeInfo.reportYear || "-"}年度` }}</b>
          </div>
          <div class="detail-item task-time-detail">
            <span>任务时间范围</span>
            <b>{{ taskTimeRangeText }}</b>
          </div>
          <div
            class="detail-item full-row report-form-detail"
            :class="{ 'is-empty': !selectedReportForms.length }"
          >
            <span>填报表单</span>
            <div v-if="selectedReportForms.length" class="report-form-tags">
              <span v-for="item in selectedReportForms" :key="item.value">{{ item.label }}</span>
            </div>
            <b v-else>-</b>
          </div>
          <div
            v-if="isOtherFormSelected"
            class="detail-item full-row attachment-detail"
          >
            <span>自定义表单附件</span>
            <AttachmentList v-model="noticeInfo.customFormAttachments" readonly />
          </div>
          <div class="detail-item full-row description-detail">
            <span>任务说明</span>
            <b>{{ noticeInfo.content || "-" }}</b>
          </div>
        </div>
      </section>

      <section class="section-block target-section">
        <div class="target-top">
          <div class="section-title">下发对象</div>
          <div class="search-line">
            <span>机构名称</span>
            <kui-input v-model="queryModel.orgName" class="search-input" placeholder="请输入" clearable @keyup.enter="queryPage" />
            <span>机构类型</span>
            <kui-select v-model="queryModel.orgType" class="search-input" :options="orgTypeOptions" placeholder="请选择" clearable />
            <kui-button type="primary" @click="queryPage">查询</kui-button>
            <kui-button type="default" @click="resetQuery">重置</kui-button>
          </div>
        </div>

        <div class="table-scroll">
          <el-table v-loading="orgLoading" :data="orgRows" class="notice-detail-table" row-key="id">
            <el-table-column prop="orgName" label="机构名称" min-width="260" show-overflow-tooltip />
            <el-table-column prop="orgType" label="机构类型" min-width="220" />
            <el-table-column prop="orgCode" label="统一编码" min-width="220" />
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

      <UrgeNoticeDialog
        v-model="urgeDialogVisible"
        :row="currentUrgeRow"
        @preview="openUrgePreview"
        @send="sendUrgeNotice"
      />
      <UrgeNoticePreviewDialog v-model="urgePreviewVisible" :row="currentUrgeRow" />
    </div>
  </NoticePageShell>
</template>

<script lang="ts" setup name="DataFillNoticeDetail">
  import { computed, onMounted, reactive, ref } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { useTabs } from "@szkingdom.koca/template/hooks";
  import { ElMessage } from "element-plus";
  import AttachmentList from "/@/projects/warning-notice/components/AttachmentList.vue";
  import { isCsrcRegionUser, isTechDeptUser } from "/@/projects/warning-notice/services/user";
  import NoticePageShell from "../components/NoticePageShell.vue";
  import UrgeNoticeDialog from "../UrgeNoticeDialog.vue";
  import UrgeNoticePreviewDialog from "../UrgeNoticePreviewDialog.vue";
  import {
    getWorkNoticeDetail,
    normalizePageResult,
    normalizeReportFormOptions,
    OTHER_REPORT_FORM_CODE,
    selectedReportFormOptions,
    queryOrgTypeDict,
    queryReportFormOptions,
    queryWorkNoticeOrgPage,
    urgeWorkNotice,
    unwrapResponseData,
  } from "../services/api";

  interface OrgRow {
    id: string;
    noticeId: string;
    orgCode: string;
    orgName: string;
    orgType: string;
    readTime?: string;
  }

  const router = useRouter();
  const route = useRoute();
  const { getCurrentTab, close } = useTabs(router);
  const pageLoading = ref(false);
  const orgLoading = ref(false);
  const currentPage = ref(1);
  const pageSize = ref(10);
  const total = ref(0);
  const pageSizes = [10, 20, 50, 100];
  const orgRows = ref<OrgRow[]>([]);
  const allDetailOrgs = ref<OrgRow[]>([]);
  const urgeDialogVisible = ref(false);
  const urgePreviewVisible = ref(false);
  const urgeSending = ref(false);
  const noticeId = computed(() => String(route.query.noticeId || route.query.id || ""));

  const noticeInfo = reactive({
    noticeId: "",
    noticeType: "",
    title: "",
    reportYear: "",
    startMonth: "",
    endMonth: "",
    startTime: "",
    deadlineTime: "",
    categoryCodes: [] as string[],
    customFormAttachments: [] as Record<string, any>[],
    content: "",
    noticeStatus: "",
    targetScopeName: "",
    lastUrgeTime: "",
    urgeTime: "",
    urgeFlag: "" as string | boolean | number,
    urgeStatus: "" as string | boolean | number,
    urgeCount: 0,
  });

  const queryModel = reactive({
    orgName: "",
    orgType: "",
  });

  const reportFormOptions = ref<{ label: string; value: string }[]>([]);
  const orgTypeOptions = ref<{ label: string; value: string }[]>([]);
  const isUrgeRestrictedRole = computed(() => isTechDeptUser() || isCsrcRegionUser());

  const selectedReportForms = computed(() =>
    selectedReportFormOptions(noticeInfo.categoryCodes, reportFormOptions.value),
  );
  const isOtherFormSelected = computed(() =>
    noticeInfo.categoryCodes.includes(OTHER_REPORT_FORM_CODE),
  );
  const taskTimeRangeText = computed(() => {
    const startTime = noticeInfo.startTime;
    return startTime
      ? `${formatDateTime(startTime)} 至 ${formatDateTime(noticeInfo.deadlineTime)}`
      : formatDateTime(noticeInfo.deadlineTime);
  });

  const normalizeArray = (value: any): any[] => {
    if (Array.isArray(value)) return value;
    if (typeof value === "string") {
      return value.split(/[,，;；]/).map((item) => item.trim()).filter(Boolean);
    }
    return value ? [value] : [];
  };

  const normalizeCategoryCodes = (detail: any) => {
    const notice = detail?.notice || {};
    const source = detail.selectedForm ?? notice.selectedForm ?? detail.categoryCodes
      ?? detail.formItems ?? detail.reportForms ?? notice.categoryCodes
      ?? notice.formItems ?? notice.reportForms;
    if (source === undefined || source === null || source === "") {
      return [];
    }
    const labelValueMap = new Map(reportFormOptions.value.map((item) => [item.label, item.value]));
    return normalizeArray(source).map((item) => {
      const rawValue = typeof item === "object"
        ? item.categoryCode ?? item.formCode ?? item.code ?? item.value ?? item.categoryName ?? item.name
        : item;
      const value = String(rawValue ?? "").trim();
      if (["OTHER", "OTHERS", "其他", "其它"].includes(value.toUpperCase())) {
        return OTHER_REPORT_FORM_CODE;
      }
      return labelValueMap.get(value) || value;
    }).flat().filter((value, index, values) => value && values.indexOf(value) === index);
  };

  const normalizeAttachments = (detail: any) => {
    const notice = detail?.notice || {};
    return normalizeArray(detail.noticeAttachments ?? notice.noticeAttachments
      ?? detail.attachments ?? notice.attachments ?? detail.customFormAttachments
      ?? detail.attachmentList ?? notice.customFormAttachments ?? notice.attachmentList);
  };

  const canUrge = computed(() =>
    !isUrgeRestrictedRole.value && noticeInfo.noticeStatus === "YXF");
  const urgeButtonText = computed(() => {
    if (isUrgeRestrictedRole.value || noticeInfo.noticeStatus !== "YXF") {
      return undefined;
    }
    return "催办";
  });
  const currentUrgeRow = computed(() => ({
    noticeTitle: noticeInfo.title,
    noticeTarget: noticeInfo.targetScopeName || "--",
    timeRequired: formatDateTime(noticeInfo.deadlineTime),
    readCount: formatNumber(readCount.value),
    totalCount: formatNumber(totalCount.value),
  }));
  const totalCount = computed(() => allDetailOrgs.value.length || total.value);
  const readCount = computed(() => allDetailOrgs.value.filter((org) => !!org.readTime).length);

  const loadDetail = async () => {
    if (!noticeId.value) {
      ElMessage.warning("缺少通知ID");
      return;
    }
    const res = await getWorkNoticeDetail(noticeId.value);
    const detail = unwrapResponseData(res);
    Object.assign(noticeInfo, {
      noticeId: detail.noticeId || detail.notice?.noticeId || noticeId.value,
      noticeType: detail.noticeType || detail.notice?.noticeType || "",
      title: detail.title || detail.notice?.title || "",
      reportYear: detail.reportYear || detail.notice?.reportYear || "",
      startMonth: detail.startMonth || detail.notice?.startMonth || "",
      endMonth: detail.endMonth || detail.notice?.endMonth || "",
      startTime: detail.startTime || detail.taskStartTime || detail.notice?.startTime
        || detail.notice?.taskStartTime || "",
      deadlineTime: detail.deadlineTime || detail.notice?.deadlineTime || "",
      categoryCodes: normalizeCategoryCodes(detail),
      customFormAttachments: normalizeAttachments(detail),
      content: detail.content || detail.notice?.content || "",
      noticeStatus: detail.notice?.noticeStatus || "",
      targetScopeName: detail.notice?.targetScopeName || "",
      lastUrgeTime: detail.lastUrgeTime || detail.notice?.lastUrgeTime || "",
      urgeTime: detail.urgeTime || detail.notice?.urgeTime || "",
      urgeFlag: detail.urgeFlag ?? detail.notice?.urgeFlag ?? "",
      urgeStatus: detail.urgeStatus ?? detail.notice?.urgeStatus ?? "",
      urgeCount: Number(detail.urgeCount ?? detail.notice?.urgeCount ?? 0),
    });
    allDetailOrgs.value = Array.isArray(detail.orgs) ? detail.orgs : [];
  };

  const loadOrgPage = async (pageNum = currentPage.value, size = pageSize.value) => {
    if (!noticeId.value) {
      return;
    }
    orgLoading.value = true;
    try {
      const res = await queryWorkNoticeOrgPage({
        noticeId: noticeId.value,
        orgName: queryModel.orgName.trim() || undefined,
        orgType: queryModel.orgType || undefined,
        pageNum,
        pageSize: size,
      });
      const pageResult = normalizePageResult(res);
      orgRows.value = pageResult.rows;
      total.value = pageResult.total;
      currentPage.value = pageNum;
      pageSize.value = size;
    } finally {
      orgLoading.value = false;
    }
  };

  const loadOrgTypeOptions = async () => {
    const res = await queryOrgTypeDict({
      dictCode: "ORG_TYPE",
      dictItemName: "",
      dictItem: "",
      pageSize: 100,
      pageNum: 1,
    });
    const { rows } = normalizePageResult(res);
    orgTypeOptions.value = rows
      .map((item: any) => ({
        label: String(item.dictItemName || "").trim(),
        value: String(item.dictItem || "").trim(),
      }))
      .filter((item) => item.label && item.value);
  };

  const loadReportFormOptions = async () => {
    const res = await queryReportFormOptions();
    reportFormOptions.value = normalizeReportFormOptions(res);
  };

  const queryPage = () => {
    loadOrgPage(1, pageSize.value);
  };

  const resetQuery = () => {
    queryModel.orgName = "";
    queryModel.orgType = "";
    loadOrgPage(1, pageSize.value);
  };

  const handlePageSizeChange = (size: number) => {
    loadOrgPage(1, size);
  };

  const handleCurrentChange = (page: number) => {
    loadOrgPage(page, pageSize.value);
  };

  const urgeNotice = () => {
    if (!canUrge.value) {
      return;
    }
    urgeDialogVisible.value = true;
  };

  const openUrgePreview = () => {
    urgePreviewVisible.value = true;
  };

  const sendUrgeNotice = async () => {
    if (urgeSending.value || !canUrge.value) {
      return;
    }
    urgeSending.value = true;
    try {
      await urgeWorkNotice({ noticeId: noticeId.value });
      noticeInfo.lastUrgeTime = new Date().toISOString();
      ElMessage.success("催办已发起");
      urgeDialogVisible.value = false;
      urgePreviewVisible.value = false;
      loadOrgPage(currentPage.value, pageSize.value);
    } finally {
      urgeSending.value = false;
    }
  };

  const goBack = async () => {
    const currentTab = getCurrentTab();
    await router.push("/data-fill-management/views/notice-management/index");
    if (currentTab) {
      await close(currentTab);
    }
  };

  const formatNumber = (value: any) => {
    const normalized = Number(String(value ?? 0).replace(/,/g, ""));
    return Number.isFinite(normalized) ? normalized.toLocaleString() : "0";
  };
  const formatDateTime = (value: any) => {
    if (!value) {
      return "-";
    }
    const text = String(value).replace("T", " ");
    const matched = text.match(/^(\d{4}-\d{2}-\d{2})(?:\s+(\d{2}:\d{2}:\d{2}))?/);
    return matched ? `${matched[1]} ${matched[2] || "00:00:00"}` : text;
  };

  onMounted(async () => {
    pageLoading.value = true;
    try {
      await loadReportFormOptions();
      await Promise.all([loadDetail(), loadOrgPage(), loadOrgTypeOptions()]);
    } finally {
      pageLoading.value = false;
    }
  });
</script>

<style lang="scss" scoped>
  .notice-detail-page {
    min-height: calc(100% - 66px);
  }

  .section-block {
    margin-top: 10px;
    padding: 18px 20px 16px;
    background: #fff;
  }

  .section-title {
    position: relative;
    margin-bottom: 18px;
    padding-left: 10px;
    color: #303133;
    font-size: 15px;
    font-weight: 600;
    line-height: 20px;
  }

  .section-title::before {
    position: absolute;
    top: 3px;
    left: 0;
    width: 3px;
    height: 14px;
    background: #3573f3;
    content: "";
  }

  .detail-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    row-gap: 28px;
    column-gap: 40px;
    padding: 0 10px 6px;
  }

  .detail-item {
    display: grid;
    grid-template-columns: max-content minmax(0, 1fr);
    align-items: center;
    gap: 10px;
    color: #606266;
    font-size: 14px;
    line-height: 22px;
  }

  .detail-item span {
    color: #606266;
  }

  .detail-item b {
    color: #303133;
    font-weight: 400;
    word-break: break-all;
  }

  .task-time-detail {
    min-width: 0;
  }

  .task-time-detail b {
    overflow: visible;
    white-space: nowrap;
    word-break: keep-all;
  }

  .full-row {
    grid-column: 1 / -1;
  }

  .report-form-detail,
  .attachment-detail,
  .description-detail {
    align-items: flex-start;
  }

  .report-form-detail {
    display: block;
  }

  .report-form-detail.is-empty {
    display: grid;
    grid-template-columns: max-content minmax(0, 1fr);
    align-items: center;
  }

  .report-form-detail.is-empty > span {
    margin-bottom: 0;
    font-size: 14px;
  }

  .report-form-detail > span {
    display: block;
    margin-bottom: 12px;
    color: #606266;
    font-size: 15px;
    font-weight: 400;
  }

  .report-form-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 10px 12px;
  }

  .report-form-tags span {
    display: inline-flex;
    align-items: center;
    min-height: 38px;
    padding: 5px 14px;
    border-radius: 5px;
    background: #eaf1fc;
    color: #303133;
    font-size: 14px;
    font-weight: 400;
    line-height: 24px;
  }

  .attachment-detail :deep(.attachment-list) {
    min-width: 0;
  }

  .description-detail b {
    line-height: 24px;
    white-space: pre-wrap;
  }

  @media (max-width: 1280px) {
    .detail-grid {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
  }

  .target-top {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;
  }

  .target-top .section-title {
    margin-bottom: 0;
  }

  .search-line {
    display: flex;
    align-items: center;
    gap: 10px;
  }

  .search-line span {
    color: #606266;
    white-space: nowrap;
  }

  .search-input {
    width: 304px;
  }

  .table-scroll {
    min-height: 0;
    overflow: auto;
  }

  .notice-detail-table {
    width: 100%;
    min-width: 980px;
  }

  .pagination-bar {
    justify-content: flex-end;
    height: 50px;
  }

  :deep(.el-button--primary) {
    border-color: #3573f3;
    background-color: #3573f3;
  }

  :deep(.el-button) {
    height: 32px;
    border-radius: 3px;
  }

  :deep(.el-input),
  :deep(.el-select),
  :deep(.kui-select) {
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
