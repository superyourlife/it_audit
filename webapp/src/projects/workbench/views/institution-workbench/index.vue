<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="workbench-page">
      <section class="section-card fill-overview">
        <div class="section-header">
          <div class="section-title">数据填报概览</div>
          <div class="header-actions">
            <kui-button
              type="default"
              class="tab-button"
              :class="{ active: activeTab === 'fill' }"
              plain
              @click="activeTab = 'fill'"
            >
              最新填报内容
            </kui-button>
            <kui-button
              type="default"
              class="tab-button"
              :class="{ active: activeTab === 'notice' }"
              plain
              @click="activeTab = 'notice'"
            >
              系统通知
              <span v-if="noticeUnreadCount > 0" class="notice-badge">{{ badgeText(noticeUnreadCount) }}</span>
            </kui-button>
          </div>
        </div>

        <div v-if="activeTab === 'fill'" v-loading="fillOverviewLoading" class="fill-content">
          <div class="fill-summary">
            <div class="summary-title">{{ latestReportYear ? `${latestReportYear}年度信息科技台账` : "信息科技台账" }}</div>
            <div class="summary-extra">
              <!-- <span>更新时间:{{ formatDateTimeText(fillOverview.updateTime) }}</span> -->
              <kui-button type="text" class="link-action" @click="viewFillDetail">查看详情</kui-button>
            </div>
          </div>
          <div class="info-grid">
            <div v-for="item in fillInfoItems" :key="item.label" class="info-cell">
              <span class="info-label">{{ item.label }}</span>
              <span class="info-value">{{ item.value }}</span>
            </div>
          </div>
        </div>

        <div v-else class="notice-content">
          <el-table v-loading="noticeLoading" :data="noticeRows" class="workbench-table compact-table">
            <el-table-column prop="title" label="通知标题" min-width="250" show-overflow-tooltip fixed="left">
              <template #default="{ row }">
                <span v-if="row.lastUrgeTime" class="urge-label">【催办】</span><span v-if="row.auditStatus === 'REJECT'" class="rejected-label">【已驳回】</span>{{ row.title || "-" }}
              </template>
            </el-table-column>
            <el-table-column label="通知类型" min-width="170">
              <template #default="{ row }">{{ workNoticeTypeLabel(row.noticeType) }}</template>
            </el-table-column>
            <el-table-column label="报告期" min-width="190">
              <template #default="{ row }">{{ row.startMonth && row.endMonth
                ? `${row.startMonth} 至 ${row.endMonth}` : `${row.reportYear}年度` }}</template>
            </el-table-column>
            <el-table-column label="时间要求" min-width="190">
              <template #default="{ row }">{{ formatDateTimeText(row.deadlineTime) }}</template>
            </el-table-column>
            <el-table-column label="是否已读" min-width="110">
              <template #default="{ row }">
                <span :class="['read-status', row.readStatus === 'READ' ? 'read' : 'unread']">
                  {{ optionLabel(readStatusOptions, row.readStatus) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="审核状态" min-width="120">
              <template #default="{ row }">
                <span :class="['audit-status', auditStatusClass(row.auditStatus)]">
                  <i></i>{{ optionLabel(workNoticeAuditStatusOptions, row.auditStatus) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="opinion" label="审批意见" min-width="200" show-overflow-tooltip>
              <template #default="{ row }">{{ row.opinion || "-" }}</template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <kui-button type="text" class="text-action" @click="viewNotice(row)">
                  <img class="action-icon" :src="detailsIcon" alt="" />
                  查看
                </kui-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="noticeCurrentPage"
            v-model:page-size="noticePageSize"
            class="pagination-bar"
            layout="total, sizes, prev, pager, next, jumper"
            :page-sizes="pageSizes"
            :total="noticeTotal"
            @size-change="handleNoticePageSizeChange"
            @current-change="handleNoticeCurrentChange"
          />
        </div>
      </section>

      <section class="section-card warning-overview">
        <div class="section-header">
          <div class="section-title">通报预警预览</div>
          <kui-button type="text" class="link-action" @click="viewWarningDetail">查看详情</kui-button>
        </div>

        <div class="warning-cards">
          <div
            v-for="card in warningCards"
            :key="card.value"
            class="warning-card"
          >
            <span class="warning-name">{{ card.label }}</span>
            <span class="warning-count"><b>{{ card.current }}</b></span>
          </div>
        </div>

        <el-table v-loading="warningLoading" :data="warningRows" class="workbench-table warning-table">
          <el-table-column prop="noticeNo" label="通报编号" min-width="180" class-name="nowrap-cell" fixed="left"/>
          <el-table-column label="通报标题" min-width="250" show-overflow-tooltip fixed="left">
            <template #default="{ row }">
              <kui-button type="text" class="title-link" @click="handleWarning(row, 'readonly')">
                <span v-if="row.lastUrgeTime && !['SUBMITTED', 'PASS'].includes(institutionFeedbackStatus(row.feedbackStatus).value)" class="urge-label">【催办】</span>{{ row.title || "-" }}
              </kui-button>
            </template>
          </el-table-column>
          <el-table-column label="通报类型" min-width="180" class-name="nowrap-cell">
            <template #default="{ row }">
              <span :class="['type-tag', noticeTypeClass(row.noticeType)]">{{ optionLabel(institutionNoticeTypeOptions, row.noticeType) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="紧急程度" min-width="120">
            <template #default="{ row }">
              <span :class="['urgency-text', row.urgencyLevel]">{{ optionLabel(urgencyOptions, row.urgencyLevel) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="下发时间" min-width="180">
            <template #default="{ row }">{{ formatDateTimeText(row.publishTime) }}</template>
          </el-table-column>
          <el-table-column label="截止时间" min-width="180">
            <template #default="{ row }">
              <span :class="{ overdue: row.feedbackStatus === 'OVERDUE' }">{{ formatDateText(row.deadlineTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="阅读状态" min-width="120">
            <template #default="{ row }">
              <span :class="['read-status', row.readTime ? 'read' : 'unread']">{{ readStatusText(row) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" min-width="120">
            <template #default="{ row }">
              <span :class="['status-line', institutionFeedbackStatus(row.feedbackStatus).value]"><i></i>{{ institutionFeedbackStatus(row.feedbackStatus).label }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" min-width="150" fixed="right">
            <template #default="{ row }">
              <div class="row-actions">
                <kui-button type="text" class="text-action" @click="handleWarning(row, 'readonly')"><img class="action-icon" :src="detailsIcon" alt="" />查看</kui-button>
                <kui-button v-if="canForward(row)" type="text" class="text-action" @click="handleWarning(row, 'forward')"><img class="action-icon" :src="forwardIcon" alt="" />转发</kui-button>
                <kui-button v-if="canProcess(row)" type="text" class="text-action" @click="handleWarning(row, 'edit')"><img class="action-icon" :src="handleIcon" alt="" />处理</kui-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          v-model:current-page="warningCurrentPage"
          v-model:page-size="warningPageSize"
          class="pagination-bar warning-pagination"
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="pageSizes"
          :total="warningTotal"
          @size-change="handleWarningPageSizeChange"
          @current-change="handleWarningCurrentChange"
        />
      </section>
    </div>

    <kui-dialog v-model="noticeDetailVisible" width="86%" :show-footer="false">
      <template #title>
        <div class="notice-dialog-title">
          <span>任务详情</span>
          <small v-if="noticeDetail.auditStatus === 'REJECT'" :title="noticeDetail.opinion || '-'">
            （<strong>被驳回原因：</strong><span>{{ noticeDetail.opinion || "-" }}</span>）
          </small>
        </div>
      </template>
      <section v-loading="noticeDetailLoading" class="notice-dialog-section">
        <div class="section-title">任务信息</div>
        <div class="dialog-detail-grid">
          <div class="dialog-detail-item">
            <span>任务名称</span>
            <b>{{ noticeDetail.title || "-" }}</b>
          </div>
          <div class="dialog-detail-item">
            <span>报告期</span>
            <b>{{ noticeDetail.startMonth && noticeDetail.endMonth
              ? `${noticeDetail.startMonth} 至 ${noticeDetail.endMonth}` : `${noticeDetail.reportYear || "-"}年度` }}</b>
          </div>
          <div class="dialog-detail-item full-row task-time-range-item">
            <span>任务时间范围</span>
            <b>{{ noticeTaskTimeRangeText }}</b>
          </div>
          <div class="dialog-detail-item full-row workbench-report-form">
            <span>填报表单</span>
            <div v-if="selectedNoticeForms.length" class="workbench-form-tags">
              <span v-for="item in selectedNoticeForms" :key="item.value">{{ item.label }}</span>
            </div>
            <b v-else>-</b>
          </div>
          <div v-if="isNoticeOtherFormSelected" class="dialog-detail-item full-row">
            <span>自定义表单附件</span>
            <AttachmentList v-model="noticeDetail.attachments" readonly />
          </div>
          <div class="dialog-detail-item full-row task-description-item">
            <span>任务说明</span>
            <b class="dialog-content">{{ noticeDetail.content || "-" }}</b>
          </div>
        </div>
      </section>
    </kui-dialog>
  </page-wrapper>
</template>

<script lang="ts" setup name="DataFillWorkbench">
  import { computed, onActivated, onMounted, reactive, ref, watch } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { ElMessage } from "element-plus";
  import { httpClient } from "@szkingdom.koca/template/utils/http/request";
  import AttachmentList from "/@/projects/warning-notice/components/AttachmentList.vue";
  import detailsIcon from "../../images/details.svg";
  import forwardIcon from "../../images/submitReview.svg";
  import handleIcon from "../../images/urge.svg";
  import {
    formatDateTimeText,
    normalizePageResult,
    queryInstitutionPage,
    queryInstitutionTypeSummary,
    unwrapResponseData,
  } from "/@/projects/warning-notice/services/api";
  import { currentOrgCode, isCoreInstitutionUser } from "/@/projects/warning-notice/services/user";
  import { institutionNoticeTypeOptions, noticeTypeOptions, optionLabel, readStatusOptions, urgencyOptions } from "/@/projects/warning-notice/constants/options";
  import { canHandleReceipt, institutionFeedbackStatus } from "/@/projects/warning-notice/constants/institutionFeedback";
  import {
    getInstitutionWorkNoticeDetail,
    normalizeReportFormOptions,
    normalizeSelectedFormCodes,
    OTHER_REPORT_FORM_CODE,
    selectedReportFormOptions,
    queryInstitutionWorkNoticePage,
    queryReportFormOptions,
  } from "../../../data-fill-management/views/notice-management/services/api";
  import { getDictByCategoryCode, selectByCategoryCode } from "../../../data-fill-management/views/edit-fill-content/services/api";
  import reportResultApiList from "../../../data-fill-management/views/report-result/url.config";

  type ActiveTab = "fill" | "notice";

  interface WorkNoticeRow {
    noticeId: string;
    reportYear: string;
    startMonth?: string;
    endMonth?: string;
    noticeType: string;
    title: string;
    content?: string;
    deadlineTime?: string;
    readCount?: number;
    readStatus?: string;
    auditStatus?: string;
    opinion?: string;
  }

  interface WarningCard {
    label: string;
    value: string;
    current: number;
  }

  const router = useRouter();
  const route = useRoute();
  const activeTab = ref<ActiveTab>("fill");
  const noticeRows = ref<WorkNoticeRow[]>([]);
  const warningRows = ref<any[]>([]);
  const isCoreInstitution = computed(() => isCoreInstitutionUser());
  const noticeUnreadCount = ref(0);
  const noticeLoading = ref(false);
  const warningLoading = ref(false);
  const noticeDetailVisible = ref(false);
  const noticeDetailLoading = ref(false);
  const noticeCurrentPage = ref(1);
  const noticePageSize = ref(10);
  const noticeTotal = ref(0);
  const warningCurrentPage = ref(1);
  const warningPageSize = ref(10);
  const warningTotal = ref(0);
  const pageSizes = [10, 20, 50];
  const warningTypeSummary = ref<Record<string, number>>({});
  const fillOverviewLoading = ref(false);
  const latestReportYear = ref("");
  const fillOverview = reactive<Record<string, any>>({});
  const noticeDetail = reactive({
    noticeId: "",
    noticeType: "",
    title: "",
    reportYear: "",
    startMonth: "",
    endMonth: "",
    startTime: "",
    deadlineTime: "",
    selectedFormCodes: [] as string[],
    attachments: [] as Record<string, any>[],
    content: "",
    auditStatus: "",
    opinion: "",
  });
  const noticeReportFormOptions = ref<{ label: string; value: string }[]>([]);
  const selectedNoticeForms = computed(() =>
    selectedReportFormOptions(noticeDetail.selectedFormCodes, noticeReportFormOptions.value),
  );
  const isNoticeOtherFormSelected = computed(() =>
    noticeDetail.selectedFormCodes.includes(OTHER_REPORT_FORM_CODE),
  );
  const noticeTaskTimeRangeText = computed(() => noticeDetail.startTime
    ? `${formatDateTimeText(noticeDetail.startTime)} 至 ${formatDateTimeText(noticeDetail.deadlineTime)}`
    : formatDateTimeText(noticeDetail.deadlineTime));

  const normalizeNoticeSelectedForms = (detail: any) => {
    const source = detail.selectedForm ?? detail.notice?.selectedForm ?? "";
    return normalizeSelectedFormCodes(source);
  };

  const reportModeLabels = reactive<Record<string, string>>({});
  const reportModeText = (value: any) => reportModeLabels[String(value || "")] || String(value || "-");
  const fillValue = (value: any) => value === undefined || value === null || value === "" ? "-" : String(value);
  const formatDateText = (value: any) => {
    const text = formatDateTimeText(value);
    return text === "-" ? text : text.slice(0, 10);
  };
  const fillInfoItems = computed(() => {
    const items = [
      { label: "机构名称:", value: fillValue(fillOverview.orgFullName) },
      { label: "机构简称:", value: fillValue(fillOverview.orgShortName) },
      { label: "统一社会信用代码:", value: fillValue(fillOverview.unifiedSocialCreditCode) },
      { label: "填报方式:", value: reportModeText(fillOverview.reportMode) },
      { label: "机构类型:", value: fillValue(fillOverview.orgType) },
      { label: "机构成立日期:", value: fillValue(fillOverview.establishmentDate) },
      { label: "机构注册资本（万元）:", value: fillValue(fillOverview.registeredCapital) },
      { label: "所属证监局辖区名称:", value: fillValue(fillOverview.regionName) },
    ];
    const reportMode = String(fillOverview.reportMode || "").toUpperCase();
    if (reportMode === "SON"||reportMode==="作为子公司合并填报") {
      items.push({ label: "母公司机构名称:", value: fillValue(fillOverview.companyName) });
    } else if (reportMode === "PARENT"||reportMode==="作为母公司合并填报") {
      items.push({ label: "子公司机构名称:", value: fillValue(fillOverview.companyName) });
    }
    return items;
  });

  const workNoticeTypeOptions = [
   { label: "年度报送通知", value: "BS_NOTICE" },
   { label: "年度封板通知", value: "FB_NOTICE" },
  ];
  const workNoticeAuditStatusOptions = [
    { label: "待提交", value: "NON_SUBMITTED" },
    { label: "待审核", value: "SUBMITTED" },
    { label: "已驳回", value: "REJECT" },
    { label: "已通过", value: "PASS" },
    { label: "已封版", value: "SEALED" },
    { label: "已延期", value: "OVERDUE" },
  ];

  const warningCards = computed<WarningCard[]>(() =>
    noticeTypeOptions
      .filter((item) => item.value !== "DATA_QUALITY")
      .map((item) => ({ ...item, current: warningTypeSummary.value[item.value] ?? 0 })),
  );

  const loadReportModeLabels = async () => {
    try {
      const orgCode = currentOrgCode().trim();
      const response = await getDictByCategoryCode<Record<string, Array<Record<string, unknown>>>>({
        categoryCode: "1010000",
        ...(orgCode ? { orgCode } : {}),
      });
      const responseData = response as any;
      const dictMap = (responseData.body ?? responseData.data?.body ?? responseData.data ?? {}) as Record<string, Array<Record<string, unknown>>>;
      const items = Object.values(dictMap).find((values) => values?.[0]?.dictCode === "SUBMIT_TYPE") ?? [];
      Object.keys(reportModeLabels).forEach((key) => delete reportModeLabels[key]);
      items.forEach((item) => {
        const value = String(item.itemCode ?? item.itemName ?? "").trim();
        const label = String(item.itemName ?? "").trim();
        if (value && label) {
          reportModeLabels[value] = label;
        }
      });
    } catch (error) {
      console.error("获取填报方式字典失败:", error);
    }
  };

  const loadFillOverview = async () => {
    fillOverviewLoading.value = true;
    try {
      const yearResponse = await httpClient.get(reportResultApiList.RegulatorGetReportYear);
      const yearResponseData = yearResponse as any;
      if (yearResponseData.code !== undefined && String(yearResponseData.code) !== "0") {
        throw new Error(yearResponseData.msg || "获取报送年度失败");
      }
      const yearData = yearResponseData.body ?? yearResponseData.data?.body ?? yearResponseData.data ?? [];
      const years = (Array.isArray(yearData) ? yearData : [])
        .map((item: any) => String(item?.reportYear ?? item?.year ?? item ?? "").trim())
        .filter(Boolean)
        .sort((left: string, right: string) => right.localeCompare(left));
      latestReportYear.value = years[0] || "";
      if (!latestReportYear.value) {
        Object.keys(fillOverview).forEach((key) => delete fillOverview[key]);
        return;
      }

      const infoResponse = await selectByCategoryCode({
        year: latestReportYear.value,
        categoryCode: "1010000",
        queryType: "select",
        orgCode: currentOrgCode(),
      });
      const infoResponseData = infoResponse as any;
      if (infoResponseData.code !== undefined && String(infoResponseData.code) !== "0") {
        throw new Error(infoResponseData.msg || "获取机构基本信息失败");
      }
      const info = infoResponseData.body ?? infoResponseData.data?.body ?? infoResponseData.data ?? {};
      Object.keys(fillOverview).forEach((key) => delete fillOverview[key]);
      Object.assign(fillOverview, info && typeof info === "object" && !Array.isArray(info) ? info : {});
      await loadReportModeLabels();
    } catch (error) {
      console.error("获取最新填报内容失败:", error);
      ElMessage.error("获取最新填报内容失败，请稍后重试");
    } finally {
      fillOverviewLoading.value = false;
    }
  };

  const loadWorkbench = async () => {
    await Promise.all([loadFillOverview(), loadNoticeRows(), loadNoticeUnreadCount(), loadWarningSummary(), loadWarningRows()]);
  };

  const loadNoticeRows = async () => {
    noticeLoading.value = true;
    try {
      const res = await queryInstitutionWorkNoticePage({
        pageNum: noticeCurrentPage.value,
        pageSize: noticePageSize.value,
      });
      const pageResult = normalizePageResult(res);
      noticeRows.value = pageResult.rows;
      noticeTotal.value = pageResult.total;
    } finally {
      noticeLoading.value = false;
    }
  };

  const loadNoticeUnreadCount = async () => {
    const res = await queryInstitutionWorkNoticePage({ pageNum: 1, pageSize: 1, readStatus: "UNREAD" });
    const pageResult = normalizePageResult(res);
    noticeUnreadCount.value = pageResult.total || pageResult.rows.length;
  };

  const loadWarningSummary = async () => {
    try {
      const res = await queryInstitutionTypeSummary({ orgCode: currentOrgCode(),searchType:'workBench' });
      const payload = unwrapResponseData(res);
      const rows = Array.isArray(payload) ? payload : normalizePageResult(res).rows;
      const summary: Record<string, number> = {};
      rows.forEach((row: any) => {
        if (row?.noticeType) {
          summary[row.noticeType] = Number(row.typeCount || 0);
        }
      });
      warningTypeSummary.value = summary;
    } catch {
      warningTypeSummary.value = {};
    }
  };

  const loadWarningRows = async () => {
    warningLoading.value = true;
    try {
      const res = await queryInstitutionPage({
        orgCode: currentOrgCode(),
        pageNum: warningCurrentPage.value,
        pageSize: warningPageSize.value,
      });
      const pageResult = normalizePageResult(res);
      warningRows.value = pageResult.rows;
      warningTotal.value = pageResult.total;
    } finally {
      warningLoading.value = false;
    }
  };

  const handleNoticePageSizeChange = (size: number) => {
    noticePageSize.value = size;
    noticeCurrentPage.value = 1;
    loadNoticeRows();
  };

  const handleNoticeCurrentChange = (page: number) => {
    noticeCurrentPage.value = page;
    loadNoticeRows();
  };

  const handleWarningPageSizeChange = (size: number) => {
    warningPageSize.value = size;
    warningCurrentPage.value = 1;
    loadWarningRows();
  };

  const handleWarningCurrentChange = (page: number) => {
    warningCurrentPage.value = page;
    loadWarningRows();
  };

  const viewFillDetail = () => {
    if (!latestReportYear.value) {
      ElMessage.warning("暂无最新填报数据");
      return;
    }
    const queryType = "select";
    const categoryCode = "1010000";
    const id = fillOverview.id ?? fillOverview.reportId ?? "";
    const data = { ...fillOverview };
    const dataToken = `${Date.now()}-${String(id)}-${queryType}`;
    sessionStorage.setItem("data-fill-category-query-result", JSON.stringify(data));
    sessionStorage.setItem(`data-fill-category-query-result:${dataToken}`, JSON.stringify(data));
    router.push({
      path: "/data-fill-management/views/report-result/component/detail",
      query: {
        id,
        orgName: fillOverview.orgFullName || "",
        reportYear: latestReportYear.value,
        categoryCode,
        queryType,
        orgCode: currentOrgCode(),
        dataToken,
      },
    });
  };

  const viewWarningDetail = () => {
    router.push("/warning-notice/institution/NoticeList");
  };

  const viewNotice = async (row: WorkNoticeRow) => {
    if (!row?.noticeId) {
      return;
    }
    noticeDetailVisible.value = true;
    noticeDetailLoading.value = true;
    try {
      const [res, formOptionRes] = await Promise.all([
        getInstitutionWorkNoticeDetail(row.noticeId, currentOrgCode()),
        queryReportFormOptions(),
      ]);
      const detail = unwrapResponseData(res);
      noticeReportFormOptions.value = normalizeReportFormOptions(formOptionRes);
      Object.assign(noticeDetail, {
        noticeId: detail.noticeId || detail.notice?.noticeId || row.noticeId,
        noticeType: detail.noticeType || detail.notice?.noticeType || "",
        title: detail.title || detail.notice?.title || "",
        reportYear: detail.reportYear || detail.notice?.reportYear || "",
        startMonth: detail.startMonth || detail.notice?.startMonth || "",
        endMonth: detail.endMonth || detail.notice?.endMonth || "",
        startTime: detail.startTime || detail.notice?.startTime || "",
        deadlineTime: detail.deadlineTime || detail.notice?.deadlineTime || "",
        selectedFormCodes: normalizeNoticeSelectedForms(detail),
        attachments:
          detail.noticeAttachments ??
          detail.notice?.noticeAttachments ??
          detail.attachments ??
          detail.notice?.attachments ??
          [],
        content: detail.content || detail.notice?.content || "",
        auditStatus: detail.auditStatus || detail.notice?.auditStatus || row.auditStatus || "",
        opinion: detail.opinion || detail.notice?.opinion || row.opinion || "",
      });
      await Promise.all([loadNoticeRows(), loadNoticeUnreadCount()]);
    } finally {
      noticeDetailLoading.value = false;
    }
  };

  const handleWarning = (row: any, mode: "readonly" | "edit" | "forward" = "edit") => {
    if (!row?.receiptId) {
      return;
    }
    router.push({
      path: "/warning-notice/institution/Detail",
      query: {
        receiptId: row.receiptId,
        mode,
        from: "Workbench",
        returnPath: route.fullPath,
      },
    });
  };

  const badgeText = (value: number) => (value > 99 ? "99+" : String(value));
  const workNoticeTypeLabel = (value = "") => workNoticeTypeOptions.find((item) => item.value === value)?.label || value || "-";
  const auditStatusClass = (value = "") => {
    const map: Record<string, string> = {
      NON_SUBMITTED: "pending",
      SUBMITTED: "submitted",
      REJECT: "rejected",
      PASS: "passed",
      OVERDUE: "overdue",
      SEALED: "sealed",
    };
    return map[value] || "pending";
  };
  const canForward = (row: any) =>
    isCoreInstitution.value
    && row.feedbackStatus === "PENDING"
    && row.noticeType === "TRADE_RISK";
  const canProcess = (row: any) => canHandleReceipt(row) && !canForward(row);
  const readStatusText = (row: any) => optionLabel(readStatusOptions, row.readTime ? "READ" : "UNREAD");
  const noticeTypeClass = (value = "") => {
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

  watch(activeTab, (tab) => {
    if (tab === "notice" && !noticeRows.value.length) {
      loadNoticeRows();
    }
  });

  watch(() => route.query.refresh, (value) => {
    if (value) {
      Promise.all([loadWarningSummary(), loadWarningRows()]);
    }
  });

  onActivated(() => {
    if (window.sessionStorage.getItem("warning-notice:refresh-source") === "Workbench") {
      window.sessionStorage.removeItem("warning-notice:refresh-source");
      Promise.all([loadWarningSummary(), loadWarningRows()]);
    }
  });

  onMounted(loadWorkbench);
</script>

<style lang="scss" scoped>
  .workbench-page {
    display: flex;
    flex-direction: column;
    height: 100%;
    min-height: 0;
    overflow: auto;
    background: #f3f7ff;
    color: #606266;
    font-size: 14px;
  }

  .section-card {
    flex: none;
    background: #fff;
  }

  .fill-overview {
    margin-bottom: 10px;
  }

  .warning-overview {
    display: flex;
    flex: none;
    flex-direction: column;
    min-height: 0;
  }

  .section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    min-height: 60px;
    padding: 0 24px;
    border-bottom: 1px solid #edf1f7;
  }

  .section-title {
    position: relative;
    padding-left: 12px;
    color: #303133;
    font-size: 14px;
    font-weight: 700;
    line-height: 22px;
  }

  .section-title::before {
    position: absolute;
    top: 4px;
    bottom: 4px;
    left: 0;
    width: 3px;
    border-radius: 2px;
    background: #3573f3;
    content: "";
  }

  .header-actions {
    display: flex;
    align-items: center;
    overflow: hidden;
    border-radius: 4px;
  }

  .tab-button {
    min-width: 118px;
    height: 34px;
    margin-left: 0;
    border-color: #dcdfe6;
    border-radius: 0;
    background: #fff;
    color: #606266;
    font-size: 14px;
    font-weight: 400;
  }

  .tab-button:first-child {
    border-radius: 3px 0 0 3px;
  }

  .tab-button + .tab-button {
    margin-left: -1px;
  }

  .tab-button:last-child {
    border-radius: 0 3px 3px 0;
  }

  .tab-button.active {
    position: relative;
    z-index: 1;
    border-color: #3573f3;
    background: #e8f0ff;
    color: #3573f3;
  }

  .tab-button:hover,
  .tab-button:focus {
    border-color: #3573f3;
    background: #fff;
    color: #3573f3;
  }

  .tab-button.active:hover,
  .tab-button.active:focus {
    background: #e8f0ff;
  }

  .notice-badge {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 28px;
    height: 18px;
    margin-left: 4px;
    padding: 0 5px;
    border-radius: 9px;
    background: #e6003f;
    color: #fff;
    font-size: 12px;
    line-height: 18px;
  }

  .fill-content,
  .notice-content {
    padding: 18px 0;
  }

  .fill-content {
    padding: 18px 24px;
  }

  .fill-summary {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16px;
  }

  .summary-title {
    color: #303133;
    font-weight: 700;
  }

  .summary-extra {
    display: flex;
    align-items: center;
    gap: 18px;
    color: #909399;
  }

  .link-action,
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

  .action-icon {
    width: 14px;
    height: 14px;
    margin-right: 4px;
    flex: none;
  }

  .title-link {
    padding: 0;
    overflow: hidden;
    border: 0;
    background: transparent;
    color: #606266;
    cursor: pointer;
    font: inherit;
    text-align: left;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .urge-label,
  .rejected-label,
  .urgency-text.URGENT,
  .urgency-text.CRITICAL,
  .overdue {
    color: #e5484d;
  }

  .row-actions {
    display: flex;
    align-items: center;
    gap: 10px;
    white-space: nowrap;
  }

  .text-action:disabled {
    color: #c0c4cc;
    cursor: not-allowed;
  }

  .text-action:disabled .action-icon {
    filter: grayscale(1);
    opacity: 0.45;
  }

  .info-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    border-top: 1px solid #edf1f7;
    border-left: 1px solid #edf1f7;
  }

  .info-cell {
    display: grid;
    grid-template-columns: 180px minmax(0, 1fr);
    min-height: 46px;
    border-right: 1px solid #edf1f7;
    border-bottom: 1px solid #edf1f7;
  }

  .info-label {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    padding: 0 16px;
    background: #fafafa;
    color: #606266;
  }

  .info-value {
    display: flex;
    align-items: center;
    padding: 0 16px;
    color: #303133;
  }

  .warning-cards {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
    gap: 14px;
    padding: 18px 24px;
  }

  .warning-card {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    justify-content: center;
    height: 100px;
    padding: 0 14px;
    border: 1px solid #e5eaf3;
    border-radius: 4px;
    background: #fff;
    color: #606266;
    text-align: left;
    cursor: default;
  }

  .warning-name {
    width: 100%;
    overflow: hidden;
    font-size: 12px;
    line-height: 20px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .warning-count {
    margin-top: 10px;
    color: #909399;
    font-size: 12px;
    line-height: 26px;
  }

  .warning-count b {
    color: #303133;
    font-size: 20px;
    font-weight: 700;
  }

  .workbench-table {
    width: calc(100% - 48px);
    margin: 0 24px;
  }

  .warning-table {
    flex: 1;
    min-height: 0;
  }

  .pagination-bar {
    justify-content: flex-end;
    margin: 12px 24px 0;
  }

  .warning-pagination {
    flex: none;
    margin-bottom: 14px;
  }

  .danger,
  .read-status.unread {
    color: #C52B20;
  }

  .read-status.read {
    color: #666;
  }

  .audit-status {
    display: inline-flex;
    align-items: center;
    gap: 7px;
    color: var(--audit-status-color);
    line-height: 20px;
  }

  .audit-status i {
    position: relative;
    width: 10px;
    height: 10px;
    flex: none;
    border-radius: 50%;
    background: var(--audit-status-bg);
  }

  .audit-status i::after {
    position: absolute;
    top: 50%;
    left: 50%;
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: var(--audit-status-dot);
    content: "";
    transform: translate(-50%, -50%);
  }

  .audit-status.pending { --audit-status-color: #c07a13; --audit-status-dot: #c07a13; --audit-status-bg: #f8e4bd; }
  .audit-status.submitted { --audit-status-color: #3573f3; --audit-status-dot: #3573f3; --audit-status-bg: #dbe7ff; }
  .audit-status.rejected { --audit-status-color: #d14343; --audit-status-dot: #d14343; --audit-status-bg: #f8dada; }
  .audit-status.passed { --audit-status-color: #28a464; --audit-status-dot: #28a464; --audit-status-bg: #d9f2e5; }
  .audit-status.overdue { --audit-status-color: #9b6bca; --audit-status-dot: #9b6bca; --audit-status-bg: #eee2f8; }
  .audit-status.sealed { --audit-status-color: #606a75; --audit-status-dot: #606a75; --audit-status-bg: #e1e5ea; }

  .type-tag {
    display: inline-flex;
    align-items: center;
    height: 24px;
    padding: 0 8px;
    border-radius: 2px;
    line-height: 24px;
  }

  .type-tag.blue {
    background: #e8f0ff;
    color: #3573f3;
  }

  .type-tag.red {
    background: #ffe9e9;
    color: #d14343;
  }

  .type-tag.orange {
    background: #fff2e2;
    color: #c76a18;
  }

  .type-tag.purple {
    background: #efe9ff;
    color: #7d4ce6;
  }

  .type-tag.violet {
    background: #eeeefe;
    color: #5f63d9;
  }

  .type-tag.green {
    background: #e4f6e9;
    color: #28a464;
  }

  .type-tag.gray {
    background: #eef4f8;
    color: #60758c;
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

  .status-line.OVERDUE,
  .status-line.REJECT {
    --status-ring: rgba(229, 72, 77, 0.18);
    color: #e5484d;
  }

  .status-line.SUBMITTED,
  .status-line.FORWARD,
  .status-line.PASS,
  .status-line.COMPLETED {
    --status-ring: rgba(36, 162, 96, 0.18);
    color: #24a260;
  }

  .notice-dialog-section {
    padding: 2px 0 8px;
  }

  .notice-dialog-title {
    display: flex;
    align-items: baseline;
    gap: 18px;
    width: 100%;
    min-width: 0;
  }

  .notice-dialog-title > span {
    flex: none;
    color: #303133;
    font-size: 16px;
    font-weight: 600;
  }

  .notice-dialog-title small {
    display: flex;
    max-width: 70%;
    overflow: hidden;
    color: #606266;
    font-size: 14px;
    font-weight: 400;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .notice-dialog-title small strong {
    flex: none;
    color: #d14343;
    font-weight: 700;
  }

  .notice-dialog-title small span {
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .dialog-detail-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    column-gap: 110px;
    row-gap: 14px;
    margin-top: 16px;
    padding: 0 2px;
  }

  .dialog-detail-item {
    display: grid;
    grid-template-columns: 104px minmax(0, 1fr);
    align-items: center;
    gap: 10px;
    min-width: 0;
    color: #606266;
    line-height: 32px;
  }

  .dialog-detail-item span {
    text-align: right;
    white-space: nowrap;
  }

  .dialog-detail-item b {
    color: #303133;
    font-weight: 400;
    line-height: 24px;
    word-break: break-all;
  }

  .dialog-detail-item.full-row {
    grid-column: 1 / -1;
    align-items: flex-start;
  }

  .dialog-content {
    min-height: auto !important;
    padding: 0 !important;
    line-height: 24px;
    white-space: pre-wrap;
  }

  .workbench-report-form {
    display: grid;
  }

  .workbench-report-form > span {
    margin-bottom: 0;
    color: #606266;
    line-height: 24px;
    text-align: right;
  }

  .task-description-item > span,
  .task-description-item > .dialog-content {
    line-height: 24px;
  }

  .task-time-range-item b {
    padding-right: 16px;
    line-height: 24px;
    white-space: nowrap;
    word-break: keep-all;
  }

  .dialog-detail-item.full-row.task-time-range-item {
    align-items: center;
  }

  .task-time-range-item > span {
    line-height: 24px;
  }

  .workbench-form-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px 10px;
  }

  .workbench-form-tags span {
    display: inline-flex;
    align-items: center;
    min-height: 34px;
    padding: 4px 12px;
    border-radius: 4px;
    background: #eaf1fc;
    color: #303133;
    font-weight: 400;
    line-height: 22px;
    text-align: left;
  }

  :deep(.el-button--primary),
  :deep(.el-button--primary.is-plain) {
    border-color: #3573f3;
    background-color: #e8f0ff;
    color: #3573f3;
  }

  :deep(.el-button--primary:hover),
  :deep(.el-button--primary:focus),
  :deep(.el-button--primary.is-plain:hover),
  :deep(.el-button--primary.is-plain:focus) {
    border-color: #3573f3;
    background-color: #e8f0ff;
    color: #3573f3;
  }

  :deep(.el-button) {
    height: 32px;
    border-radius: 3px;
  }

  :deep(.el-table th.el-table__cell) {
    height: 38px;
    background: #fafafa;
    color: #303133;
    font-weight: 600;
  }

  :deep(.el-table .el-table__cell) {
    padding: 8px 0;
    border-bottom-color: #edf1f7;
  }

  :deep(.el-table .nowrap-cell .cell) {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  @media (max-width: 1440px) {
    .info-grid {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
  }
</style>
