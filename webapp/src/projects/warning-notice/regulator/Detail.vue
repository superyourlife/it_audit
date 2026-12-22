<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="detail-page" v-loading="pageLoading" element-loading-text="页面加载中...">
      <div class="detail-head">
        <h1>通报详情</h1>
        <div class="head-actions">
          <kui-button type="default" @click="goBack">返回列表</kui-button>
        </div>
      </div>
      <div class="detail-content">
        <main class="detail-main">
          <section class="detail-card info-card">
            <div class="card-title">通报信息</div>
            <div class="info-grid">
              <div class="info-row"><span>通报编号</span><b>{{ notice.noticeNo || "-" }}</b></div>
              <div class="info-row"><span>通报标题</span><b>{{ notice.title || "-" }}</b></div>
              <div class="info-row"><span>通报类型</span><b><i :class="['type-tag', noticeTypeClass(notice.noticeType)]">{{ optionLabel(noticeTypeOptions, notice.noticeType) }}</i></b></div>
              <div class="info-row"><span>下发时间</span><b>{{ formatDateTimeText(notice.publishTime) }}</b></div>
              <div class="info-row"><span>紧急程度</span><b :class="['urgency-text', notice.urgencyLevel]">{{ optionLabel(urgencyOptions, notice.urgencyLevel) }}</b></div>
              <div class="info-row"><span>截止时间</span><b>{{ formatDateText(notice.deadlineTime) }}</b></div>
              <div class="info-row"><span>下发单位</span><b>{{ notice.publisherAgencyName || "-" }}</b></div>
              <div class="info-row"><span>通报状态</span><b><i :class="['notice-status', notice.noticeStatus]"><em></em>{{ optionLabel(noticeStatusOptions, notice.noticeStatus) }}</i></b></div>
              <div class="info-row"><span>下发机构</span><b>{{ Number(notice.targetOrgCount || detail.allReceipts.length).toLocaleString() }}家</b></div>
              <div class="info-row"><span>是否需要科技司审核</span><b>{{ noticeDisplay.techAuditRequired }}</b></div>
              <div class="info-row progress-summary"><span>状态进度</span><b>已读 <i>{{ readCount }} / {{ receiptTotal }}</i>　已反馈 <i>{{ feedbackCount }} / {{ receiptTotal }}</i>　逾期 <strong>{{ overdueCount }}</strong></b></div>
            </div>
          </section>

          <section class="detail-card">
            <div class="card-title">通报正文</div>
            <div class="notice-content">{{ notice.content || "-" }}</div>
          </section>

          <section class="detail-card">
            <div class="card-title">附件</div>
            <attachment-list :model-value="detail.noticeAttachments" readonly />
          </section>

          <section class="detail-card receipt-card">
            <div class="card-head">
              <div class="card-title">机构反馈记录</div>
            </div>
            <div class="receipt-panel">
              <kui-form class="receipt-toolbar" :model="receiptQuery" :label-width="70" :col-num="-1">
                <kui-row :gutter="16" class="receipt-query-grid org-receipt-grid">
                  <kui-col :span="6">
                    <kui-form-item label="机构名称" prop="orgName">
                      <kui-input v-model="receiptQuery.orgName" class="receipt-query-control" placeholder="请输入机构名称" clearable @keyup.enter="queryReceiptPage" />
                    </kui-form-item>
                  </kui-col>
                  <kui-col :span="6">
                    <kui-form-item label="阅读状态" prop="readStatus">
                      <kui-select v-model="receiptQuery.readStatus" class="receipt-query-control" :options="receiptReadStatusOptions" clearable />
                    </kui-form-item>
                  </kui-col>
                  <kui-col :span="6">
                    <kui-form-item label="反馈状态" prop="feedbackStatus">
                      <kui-select v-model="receiptQuery.feedbackStatus" class="receipt-query-control" :options="receiptFeedbackStatusOptions" clearable />
                    </kui-form-item>
                  </kui-col>
                  <kui-col :span="6">
                    <kui-form-item label="机构类型" prop="orgType">
                      <kui-select v-model="receiptQuery.orgType" class="receipt-query-control" :options="receiptOrgTypeOptions" clearable />
                    </kui-form-item>
                  </kui-col>
                  <kui-col :span="24" class="filter-actions-col">
                    <div class="filter-actions">
                      <kui-button type="primary" @click="queryReceiptPage">查询</kui-button>
                      <kui-button type="default" @click="resetReceiptQuery">重置</kui-button>
                      <kui-button v-if="!isCarbonCopyDetail" class="export-button" :loading="exportLoading" @click="exportReceipts"><img class="button-icon" :src="downloadIcon" alt="" />导出数据</kui-button>
                    </div>
                  </kui-col>
                </kui-row>
              </kui-form>
              <feedback-table v-if="customForm" v-loading="receiptLoading" :form="customForm" :receipts="detail.receipts"
                :can-review="detail.formReviewAllowed && !isCarbonCopyDetail" :org-label="orgTypeText" @refresh="loadDetail"/>
              <div v-else
                class="receipt-table-wrap"
                :class="{ 'is-scrollable': detail.receipts.length > 10 }"
                v-loading="receiptLoading"
              >
                <table class="receipt-table">
                  <thead>
                    <tr>
                      <th>机构名称</th>
                      <th>机构类型</th>
                      <th>阅读状态</th>
                      <th>反馈状态</th>
                      <th>反馈时间</th>
                      <th>操作</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="row in detail.receipts" :key="row.receiptId">
                      <td>{{ row.orgName || "-" }}</td>
                      <td>
                        <span class="status-tag org-tag">{{ orgTypeText(row.orgType) }}</span>
                      </td>
                      <td>
                        <span :class="['status-tag', readStatusCode(row) === 'READ' ? 'green' : 'gray']">{{ readStatusText(row) }}</span>
                      </td>
                      <td>
                        <span :class="['status-tag', feedbackTagClass(row.feedbackStatus)]">{{ feedbackStatusText(row.feedbackStatus) }}</span>
                      </td>
                      <td>{{ formatDateTimeText(row.submitTime) }}</td>
                      <td>
                        <button v-if="row.feedbackStatus === 'SUBMITTED'" type="button" class="text-action" @click="openFeedbackDetail(row)"><img :src="detailsIcon" alt="" />查看</button>
                        <button v-else-if="row.feedbackStatus === 'FORWARD'" type="button" class="text-action" @click="openForwardedReceiptDialog"><img :src="detailsIcon" alt="" />查看</button>
                        <button v-else-if="!isCarbonCopyDetail && !isUrgeRestrictedRole" type="button" class="text-action" :disabled="urgeLoading" @click="urgeReceipt(row)"><img :src="urgeIcon" alt="" />催办</button>
                      </td>
                    </tr>
                    <tr v-if="!detail.receipts.length">
                      <td colspan="6" class="receipt-empty">暂无机构反馈记录</td>
                    </tr>
                  </tbody>
                </table>
              </div>
              <el-pagination
                v-model:current-page="receiptCurrentPage"
                v-model:page-size="receiptPageSize"
                class="receipt-pagination"
                layout="total, sizes, prev, pager, next, jumper"
                :page-sizes="receiptPageSizes"
                :total="receiptPageTotal"
                @size-change="handleReceiptPageSizeChange"
                @current-change="handleReceiptCurrentChange"
              />
            </div>
          </section>

          <section class="detail-card audit-card">
            <div class="card-title">科技司审核记录</div>
            <div class="audit-table-wrap">
              <kui-table :data="detail.audits" :items="auditRecordItems" />
            </div>
          </section>
        </main>

        <aside class="detail-side">
          <section class="side-card">
            <div class="card-title">状态记录</div>
            <div class="status-timeline">
              <template v-if="tradeRiskTracking">
                <div class="timeline-item blue"><i></i><b>通报创建完成</b><span>{{ formatDateTimeText(notice.createdAt || notice.createTime) }}</span></div>
                <div :class="['timeline-item', tradeRiskTracking.forwarded ? 'blue' : 'orange']">
                  <i></i><b>{{ tradeRiskTracking.forwarded ? "核心机构已转发" : "核心机构待转发" }}</b>
                  <span v-if="tradeRiskTracking.forwarded">已转发至 {{ tradeRiskTracking.total }} 家经营机构</span>
                </div>
                <div :class="['timeline-item', tradeRiskTracking.forwarded ? 'orange' : 'gray']">
                  <i></i><b>经营机构反馈跟踪</b>
                  <span>已反馈 {{ tradeRiskTracking.submitted }} 家，逾期 {{ tradeRiskTracking.overdue }} 家</span>
                </div>
              </template>
              <template v-else>
                <div class="timeline-item blue"><i></i><b>通报创建完成</b><span>{{ formatDateTimeText(notice.createTime) }}</span></div>
                <div v-if="detail.audits.length" class="timeline-item blue"><i></i><b>通报发布审核{{ auditStatusText }}</b><span>{{ formatDateTimeText(detail.audits[0]?.auditTime) }}</span></div>
                <div class="timeline-item orange"><i></i><b>已下发至{{ receiptTotal.toLocaleString() }}家机构</b><span>{{ formatDateTimeText(notice.publishTime) }}</span></div>
                <div class="timeline-item gray"><i></i><b>机构反馈跟踪</b><span>已反馈 {{ feedbackCount }} 家，逾期 {{ overdueCount }} 家</span></div>
              </template>
            </div>
          </section>

          <section class="side-card">
            <div class="card-title">进度分布</div>
            <div class="progress-list">
              <div v-for="item in progressItems" :key="item.label" class="progress-item">
                <div><span>{{ item.label }}</span><b>{{ item.percent }}%　{{ item.count.toLocaleString() }}</b></div>
                <div class="progress-track"><i :style="{ width: `${item.percent}%`, background: item.color }"></i></div>
              </div>
            </div>
          </section>

          <section v-if="!isCarbonCopyDetail" class="side-card quick-card">
            <div class="card-title">快捷操作</div>
            <button v-if="canAuditNotice" type="button" :disabled="auditLoading" @click="openAudit">科技司审核</button>
            <button v-if="!isUrgeRestrictedRole" type="button" :disabled="!canUrgeNotice || urgeLoading" @click="openUrge">催办未反馈机构</button>
            <button type="button" @click="router.push({ path: '/warning-notice/regulator/Form', query: { copyId: noticeId } })">复制此通报发送</button>
          </section>
        </aside>
      </div>
    </div>

    <kui-dialog v-model="urgeVisible" title="催办确认" width="520px" :loading="urgeLoading" :ok-callback="confirmUrge">
      确认对当前通报未反馈机构记录催办时间？
    </kui-dialog>

    <kui-dialog v-model="forwardedReceiptVisible" title="转发机构反馈记录" width="1100px" :show-footer="false">
      <div class="receipt-panel forwarded-dialog-panel">
        <kui-form class="receipt-toolbar" :model="forwardedReceiptQuery" :label-width="70" :col-num="-1">
          <kui-row :gutter="16" class="receipt-query-grid">
            <kui-col :span="6">
              <kui-form-item label="阅读状态" prop="readStatus">
                <kui-select v-model="forwardedReceiptQuery.readStatus" class="receipt-query-control" :options="receiptReadStatusOptions" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :span="6">
              <kui-form-item label="反馈状态" prop="feedbackStatus">
                <kui-select v-model="forwardedReceiptQuery.feedbackStatus" class="receipt-query-control" :options="receiptFeedbackStatusOptions" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :span="6">
              <kui-form-item label="机构类型" prop="orgType">
                <kui-select v-model="forwardedReceiptQuery.orgType" class="receipt-query-control" :options="receiptOrgTypeOptions" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :span="6" class="filter-actions-col">
              <div class="filter-actions">
                <kui-button type="primary" @click="queryForwardedReceiptPage">查询</kui-button>
                <kui-button type="default" @click="resetForwardedReceiptQuery">重置</kui-button>
                <kui-button class="export-button" :loading="exportLoading" @click="exportForwardedReceipts"><img class="button-icon" :src="downloadIcon" alt="" />导出数据</kui-button>
              </div>
            </kui-col>
          </kui-row>
        </kui-form>
        <div
          class="receipt-table-wrap"
          :class="{ 'is-scrollable': forwardedReceiptRows.length > 10 }"
          v-loading="forwardedReceiptLoading"
        >
          <table class="receipt-table">
            <thead>
              <tr>
                <th>机构名称</th>
                <th>机构类型</th>
                <th>阅读状态</th>
                <th>反馈状态</th>
                <th>反馈时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in forwardedReceiptRows" :key="row.receiptId">
                <td>{{ row.orgName || "-" }}</td>
                <td><span class="status-tag org-tag">{{ orgTypeText(row.orgType) }}</span></td>
                <td><span :class="['status-tag', readStatusCode(row) === 'READ' ? 'green' : 'gray']">{{ readStatusText(row) }}</span></td>
                <td><span :class="['status-tag', feedbackTagClass(row.feedbackStatus)]">{{ feedbackStatusText(row.feedbackStatus) }}</span></td>
                <td>{{ formatDateTimeText(row.submitTime) }}</td>
                <td>
                  <button type="button" class="text-action" @click="openFeedbackDetail(row)"><img :src="detailsIcon" alt="" />查看</button>
                </td>
              </tr>
              <tr v-if="!forwardedReceiptRows.length">
                <td colspan="6" class="receipt-empty">暂无机构反馈记录</td>
              </tr>
            </tbody>
          </table>
        </div>
        <el-pagination
          v-model:current-page="forwardedReceiptCurrentPage"
          v-model:page-size="forwardedReceiptPageSize"
          class="receipt-pagination"
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="receiptPageSizes"
          :total="forwardedReceiptTotal"
          @size-change="handleForwardedReceiptPageSizeChange"
          @current-change="handleForwardedReceiptCurrentChange"
        />
      </div>
    </kui-dialog>

    <kui-dialog v-model="feedbackDetailVisible" title="机构反馈详情" width="860px" :show-footer="false" v-loading="feedbackDetailLoading">
      <div class="feedback-dialog-body">
        <div class="feedback-info-grid">
          <div class="info-label">报送机构</div>
          <div class="info-value">{{ feedbackDetailDisplay.orgName || "-" }}</div>
          <div class="info-label">提交时间</div>
          <div class="info-value">{{ feedbackDetailDisplay.submitTime }}</div>
          <div class="info-label">阅读状态</div>
          <div class="info-value">
            <span :class="['status-tag', feedbackDetail.receipt?.readTime ? 'green' : 'gray']">{{ feedbackDetailDisplay.readStatus }}</span>
          </div>
          <div class="info-label">反馈状态</div>
          <div class="info-value">
            <span :class="['status-tag', feedbackTagClass(feedbackDetail.receipt?.feedbackStatus)]">{{ feedbackDetailDisplay.feedbackStatus }}</span>
          </div>
        </div>
        <div class="feedback-disposal-card">
          <div class="section-title">处置反馈</div>
          <table class="feedback-disposal-table">
            <tbody>
              <tr>
                <th>处置结论</th>
                <td>{{ optionLabel(conclusionOptions, feedbackDetail.feedback?.disposeConclusion) }}</td>
                <th>完成时间</th>
                <td>{{ formatDateTimeText(feedbackDetail.feedback?.finishTime) }}</td>
              </tr>
              <tr>
                <th>联系人</th>
                <td>{{ feedbackDetail.feedback?.contactName || "-" }}</td>
                <th>联系电话</th>
                <td>{{ feedbackDetail.feedback?.contactPhone || "-" }}</td>
              </tr>
              <tr>
                <th>反馈结论</th>
                <td colspan="3" class="feedback-conclusion">{{ feedbackDetail.feedback?.feedbackContent || "-" }}</td>
              </tr>
            </tbody>
          </table>
          <div class="feedback-attachment-title">处置附件</div>
          <attachment-list class="feedback-attachments" :model-value="feedbackDetail.feedbackAttachments" readonly />
        </div>
        <div class="feedback-dialog-footer">
          <kui-button type="primary" @click="feedbackDetailVisible = false">关闭</kui-button>
        </div>
      </div>
    </kui-dialog>

    <kui-dialog v-model="auditVisible" title="科技司审核" width="620px" :loading="auditLoading" :ok-callback="confirmAudit">
      <kui-form
        :items="auditItems"
        :model="auditModel"
        :label-width="90"
        :inline="false"
        item-width="100%"
      />
    </kui-dialog>
  </page-wrapper>
</template>

<script lang="ts" setup name="WarningNoticeRegulatorDetail">
  import { computed, onActivated, onMounted, reactive, ref, watch } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { useTabs } from "@szkingdom.koca/template/hooks";
  import { ElMessage } from "element-plus";
  import {
    exportRegulatorDetail,
    formatDateTimeText,
    getRegulatorFeedbackDetail,
    getRegulatorDetail,
    getRegulatorCcDetail,
    normalizePageResult,
    queryDictItemPage,
    queryRegulatorReceipts,
    submitAudit,
    unwrapResponseData,
    urgeNotice,
  } from "../services/api";
  import AttachmentList from "../components/AttachmentList.vue";
  import FeedbackTable from "../custom-form/FeedbackTable.vue";
  import type { NoticeForm } from "../custom-form/types";
  import {
    auditResultOptions,
    conclusionOptions,
    feedbackStatusOptions,
    noticeStatusOptions,
    noticeTypeOptions,
    optionLabel,
    readStatusOptions,
    urgencyOptions,
  } from "../constants/options";
  import { REGULATOR_CARBON_COPY_REFRESH_EVENT, REGULATOR_LIST_REFRESH_EVENT } from "../constants/events";
  import { isCsrcRegionUser, isTechDeptUser } from "../services/user";
  import detailsIcon from "../images/details.svg";
  import urgeIcon from "../images/urge.svg";
  import downloadIcon from "../images/Download.svg";

  const route = useRoute();
  const router = useRouter();
  const { getCurrentTab, close } = useTabs(router);
  const noticeId = computed(() => {
    const value = route.query.noticeId || route.params.noticeId;
    return Array.isArray(value) ? String(value[0] || "") : String(value || "");
  });
  const isCarbonCopyDetail = computed(() => String(route.query.from || "") === "CarbonCopy");
  const detailLoaded = ref(false);
  const pageLoading = ref(false);
  const urgeVisible = ref(false);
  const urgeLoading = ref(false);
  const auditVisible = ref(false);
  const auditLoading = ref(false);
  const feedbackDetailVisible = ref(false);
  const feedbackDetailLoading = ref(false);
  const forwardedReceiptVisible = ref(false);
  const forwardedReceiptLoading = ref(false);
  const forwardedReceiptCurrentPage = ref(1);
  const forwardedReceiptPageSize = ref(10);
  const forwardedReceiptTotal = ref(0);
  const forwardedReceiptRows = ref<any[]>([]);
  const receiptLoading = ref(false);
  const receiptCurrentPage = ref(1);
  const receiptPageSize = ref(10);
  const receiptPageSizes = [10, 20, 50, 100];
  const receiptPageTotal = ref(0);
  const exportLoading = ref(false);
  const customForm = computed<NoticeForm | null>(() => detail.notice.customFormJson ? JSON.parse(detail.notice.customFormJson) : null);
  const detail = reactive({
    formReviewAllowed: false,
    notice: {} as Record<string, any>,
    noticeAttachments: [] as any[],
    receipts: [] as any[],
    allReceipts: [] as any[],
    feedbacks: [] as any[],
    audits: [] as any[],
  });
  const receiptQuery = reactive({
    orgName: "",
    readStatus: "",
    feedbackStatus: "",
    orgType: "",
  });
  const forwardedReceiptQuery = reactive({
    readStatus: "",
    feedbackStatus: "",
    orgType: "",
  });
  const orgTypeOptions = ref<{ label: string; value: string }[]>([]);
  const auditModel = reactive({
    noticeId: "",
    auditResult: "PASS",
    auditOpinion: "",
  });
  const feedbackDetail = reactive({
    receipt: {} as Record<string, any>,
    feedback: null as Record<string, any> | null,
    feedbackAttachments: [] as any[],
  });
  const notice = computed(() => detail.notice as any);
  const noticeDisplay = computed(() => ({
    ...notice.value,
    publishTime: formatDateTimeText(notice.value?.publishTime),
    deadlineTime: formatDateTimeText(notice.value?.deadlineTime),
    techAuditRequired: notice.value?.techAuditRequired === "1" ? "是" : "否",
  }));
  const feedbackDetailDisplay = computed(() => ({
    ...(feedbackDetail.receipt || {}),
    ...(feedbackDetail.feedback || {}),
    readStatus: optionLabel(readStatusOptions, feedbackDetail.receipt?.readTime ? "READ" : "UNREAD"),
    feedbackStatus: optionLabel(feedbackStatusOptions, feedbackDetail.receipt?.feedbackStatus),
    submitTime: formatDateTimeText(feedbackDetail.feedback?.submitTime || feedbackDetail.receipt?.submitTime),
    finishTime: formatDateTimeText(feedbackDetail.feedback?.finishTime),
  }));
  const pendingFeedbackCount = computed(() =>
    detail.allReceipts.filter((row) => row.feedbackStatus === "PENDING" || row.feedbackStatus === "OVERDUE").length,
  );
  const receiptTotal = computed(() => Number(notice.value?.targetOrgCount || detail.allReceipts.length || 0));
  const readCount = computed(() => detail.allReceipts.filter((row) => Boolean(row.readTime)).length);
  const feedbackCount = computed(() => detail.allReceipts.filter((row) => customForm.value ? Boolean(row.submitTime) : row.feedbackStatus === "SUBMITTED").length);
  const overdueCount = computed(() => detail.allReceipts.filter((row) => ["OVERDUE","FORM_LATE"].includes(row.feedbackStatus)).length);
  const tradeRiskTracking = computed(() => {
    if (notice.value.noticeType !== "TRADE_RISK") return null;
    const targets = detail.allReceipts.filter(row => String(row.isForWard) === "1");
    return {
      forwarded: targets.length > 0 || detail.allReceipts.some(row => row.feedbackStatus === "FORWARD"),
      total: targets.length,
      // 核心机构审核后状态变为 PASS / REJECT，仍属于已提交过反馈的经营机构。
      submitted: targets.filter(row => row.submitTime || ["SUBMITTED", "PASS", "REJECT"].includes(row.feedbackStatus)).length,
      overdue: targets.filter(row => row.feedbackStatus === "OVERDUE").length,
    };
  });
  const pendingCount = computed(() => Math.max(receiptTotal.value - feedbackCount.value, 0));
  const percentOf = (count: number) => receiptTotal.value ? Math.round((count / receiptTotal.value) * 100) : 0;
  const progressItems = computed(() => [
    { label: "已读机构", count: readCount.value, percent: percentOf(readCount.value), color: "#3573f3" },
    { label: "已反馈", count: feedbackCount.value, percent: percentOf(feedbackCount.value), color: "#4fc17a" },
    { label: "未反馈机构", count: pendingCount.value, percent: percentOf(pendingCount.value), color: "#f5a623" },
    { label: "逾期机构", count: overdueCount.value, percent: percentOf(overdueCount.value), color: "#e15147" },
  ]);
  const auditStatusText = computed(() => {
    const result = detail.audits[0]?.auditResult;
    return result === "REJECT" ? "未通过" : "通过";
  });
  const isTechDept = computed(() => isTechDeptUser());
  const isUrgeRestrictedRole = computed(() => isTechDept.value || isCsrcRegionUser());
  const canUrgeNotice = computed(() => !isUrgeRestrictedRole.value && notice.value?.noticeStatus === "PUBLISHED" && pendingFeedbackCount.value > 0);
  const canAuditNotice = computed(() => isTechDept.value && notice.value?.noticeStatus === "PENDING_AUDIT");
  const receiptReadStatusOptions = [{ label: "全部阅读状态", value: "" }, ...readStatusOptions];
  const receiptFeedbackStatusOptions = [{ label: "全部状态", value: "" }, ...feedbackStatusOptions];
  const receiptOrgTypeOptions = computed(() => [{ label: "全部机构类型", value: "" }, ...orgTypeOptions.value]);
  const orgTypeQueryText = (value: string) => {
    if (!value) {
      return "";
    }
    return orgTypeOptions.value.find((item) => item.value === value)?.label || value;
  };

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

  const loadDetail = async () => {
    if (!noticeId.value) {
      return;
    }
    pageLoading.value = true;
    detailLoaded.value = false;
    Object.assign(detail, {
      notice: {},
      noticeAttachments: [],
      receipts: [],
      allReceipts: [],
      feedbacks: [],
      audits: [],
    });
    try {
      const detailRequest = (isCarbonCopyDetail.value
        ? getRegulatorCcDetail(noticeId.value)
        : getRegulatorDetail(noticeId.value)
      ).then((res) => {
        const data = unwrapResponseData(res);
        const receiptRows = Array.isArray(data.receipts)
          ? data.receipts
          : data.receipt ? [data.receipt] : [];
        Object.assign(detail, {
          ...data,
          receipts: isCarbonCopyDetail.value ? receiptRows : detail.receipts,
          allReceipts: receiptRows,
        });
        detailLoaded.value = true;
      });

      if (isCarbonCopyDetail.value) {
        await detailRequest;
        await loadReceipts(1, receiptPageSize.value);
      } else {
        await Promise.allSettled([
          detailRequest,
          loadReceipts(1, receiptPageSize.value),
        ]);
      }
    } finally {
      pageLoading.value = false;
    }
  };

  const loadReceipts = async (pageNum = receiptCurrentPage.value, pageSize = receiptPageSize.value) => {
    if (!noticeId.value) {
      return;
    }
    receiptLoading.value = true;
    try {
      if (isCarbonCopyDetail.value) {
        const orgName = receiptQuery.orgName.trim().toLowerCase();
        const filteredRows = detail.allReceipts.filter((row) => {
          const readStatus = row.readTime ? "READ" : "UNREAD";
          return (!orgName || String(row.orgName ?? "").toLowerCase().includes(orgName))
            && (!receiptQuery.readStatus || receiptQuery.readStatus === readStatus)
            && (!receiptQuery.feedbackStatus || receiptQuery.feedbackStatus === row.feedbackStatus)
            && (!receiptQuery.orgType || receiptQuery.orgType === row.orgType);
        });
        const startIndex = (pageNum - 1) * pageSize;
        detail.receipts = filteredRows.slice(startIndex, startIndex + pageSize);
        receiptPageTotal.value = filteredRows.length;
        receiptCurrentPage.value = pageNum;
        receiptPageSize.value = pageSize;
        return;
      }
      const res = await queryRegulatorReceipts({
        noticeId: noticeId.value,
        orgName: receiptQuery.orgName.trim(),
        readStatus: receiptQuery.readStatus,
        feedbackStatus: receiptQuery.feedbackStatus,
        orgType: orgTypeQueryText(receiptQuery.orgType),
        pageNum,
        pageSize,
      });
      const { rows, total } = normalizePageResult(res);
      detail.receipts = rows;
      receiptPageTotal.value = total;
      receiptCurrentPage.value = pageNum;
      receiptPageSize.value = pageSize;
    } finally {
      receiptLoading.value = false;
    }
  };

  const queryReceiptPage = () => loadReceipts(1, receiptPageSize.value);

  const resetReceiptQuery = async () => {
    Object.assign(receiptQuery, {
      orgName: "",
      readStatus: "",
      feedbackStatus: "",
      orgType: "",
    });
    await loadReceipts(1, receiptPageSize.value);
  };

  const handleReceiptPageSizeChange = (pageSize: number) => {
    loadReceipts(1, pageSize);
  };

  const handleReceiptCurrentChange = (pageNum: number) => {
    loadReceipts(pageNum, receiptPageSize.value);
  };

  const loadForwardedReceipts = async (
    pageNum = forwardedReceiptCurrentPage.value,
    pageSize = forwardedReceiptPageSize.value,
  ) => {
    if (!noticeId.value) {
      return;
    }
    forwardedReceiptLoading.value = true;
    try {
      const res = await queryRegulatorReceipts({
        noticeId: noticeId.value,
        isForWard: "hxjg",
        readStatus: forwardedReceiptQuery.readStatus,
        feedbackStatus: forwardedReceiptQuery.feedbackStatus,
        orgType: orgTypeQueryText(forwardedReceiptQuery.orgType),
        pageNum,
        pageSize,
      });
      const { rows, total } = normalizePageResult(res);
      forwardedReceiptRows.value = rows;
      forwardedReceiptTotal.value = total;
      forwardedReceiptCurrentPage.value = pageNum;
      forwardedReceiptPageSize.value = pageSize;
    } finally {
      forwardedReceiptLoading.value = false;
    }
  };

  const openForwardedReceiptDialog = () => {
    forwardedReceiptVisible.value = true;
    loadForwardedReceipts(1, forwardedReceiptPageSize.value);
  };

  const queryForwardedReceiptPage = () =>
    loadForwardedReceipts(1, forwardedReceiptPageSize.value);

  const resetForwardedReceiptQuery = () => {
    forwardedReceiptQuery.readStatus = "";
    forwardedReceiptQuery.feedbackStatus = "";
    forwardedReceiptQuery.orgType = "";
    loadForwardedReceipts(1, forwardedReceiptPageSize.value);
  };

  const handleForwardedReceiptPageSizeChange = (pageSize: number) => {
    loadForwardedReceipts(1, pageSize);
  };

  const handleForwardedReceiptCurrentChange = (pageNum: number) => {
    loadForwardedReceipts(pageNum, forwardedReceiptPageSize.value);
  };

  const closeCurrentAndGo = async (path: string, query: Record<string, any> = {}) => {
    const currentTab = getCurrentTab();
    await router.push({ path, query });
    if (currentTab) {
      await close(currentTab);
    }
  };

  const goBack = async () => {
    const returnPath = String(route.query.returnPath || "/warning-notice/regulator/List");
    const returnRoutePath = router.resolve(returnPath).path;
    await closeCurrentAndGo(returnPath);
    if (returnRoutePath === "/warning-notice/regulator/List") {
      window.dispatchEvent(new CustomEvent(REGULATOR_LIST_REFRESH_EVENT));
    } else if (returnRoutePath === "/warning-notice/regulator/CarbonCopy") {
      window.dispatchEvent(new CustomEvent(REGULATOR_CARBON_COPY_REFRESH_EVENT));
    }
  };

  const loadOrgTypeOptions = async () => {
    const res = await queryDictItemPage({
      dictCode: "ORG_TYPE",
      dictItemName: "",
      dictItem: "",
      pageSize: 100,
      pageNum: 1,
    });
    const { rows } = normalizePageResult(res);
    orgTypeOptions.value = rows.map((item) => ({
      label: item.dictItemName,
      value: item.dictItem,
    })).filter((item) => item.label && item.value);
  };

  const openUrge = () => {
    if (isCarbonCopyDetail.value) {
      return;
    }
    if (!canUrgeNotice.value) {
      ElMessage.info("当前通报没有可催办的未反馈机构");
      return;
    }
    urgeVisible.value = true;
  };

  const confirmUrge = async () => {
    if (isCarbonCopyDetail.value || isUrgeRestrictedRole.value || urgeLoading.value) {
      return;
    }
    urgeLoading.value = true;
    try {
      await urgeNotice({ noticeId: noticeId.value });
      ElMessage.success("已对未反馈机构进行催办提醒");
      urgeVisible.value = false;
      await loadDetail();
    } finally {
      urgeLoading.value = false;
    }
  };

  const urgeReceipt = async (row) => {
    if (isCarbonCopyDetail.value || isUrgeRestrictedRole.value || !row?.receiptId || urgeLoading.value) {
      return;
    }
    urgeLoading.value = true;
    try {
      await urgeNotice({ noticeId: noticeId.value, receiptIds: [row.receiptId] });
      ElMessage.success("已对未反馈机构进行催办提醒");
      await loadDetail();
    } finally {
      urgeLoading.value = false;
    }
  };

  const openFeedbackDetail = async (row) => {
    if (!row?.receiptId) {
      return;
    }
    feedbackDetailVisible.value = true;
    feedbackDetailLoading.value = true;
    try {
      const res = await getRegulatorFeedbackDetail(row.receiptId);
      Object.assign(feedbackDetail, {
        receipt: {},
        feedback: null,
        feedbackAttachments: [],
        ...unwrapResponseData(res),
      });
    } finally {
      feedbackDetailLoading.value = false;
    }
  };

  const openAudit = () => {
    if (isCarbonCopyDetail.value) {
      return;
    }
    auditModel.noticeId = noticeId.value;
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
      await loadDetail();
    } finally {
      auditLoading.value = false;
    }
  };

  const readStatusCode = (row) => (row.readTime ? "READ" : "UNREAD");

  const formatDateText = (value: any) => {
    const text = formatDateTimeText(value);
    return text === "-" ? text : text.slice(0, 10);
  };

  const readStatusText = (row) => optionLabel(readStatusOptions, readStatusCode(row));

  const feedbackStatusText = (value) => optionLabel(feedbackStatusOptions, value);

  const orgTypeText = (value) => optionLabel(orgTypeOptions.value, value);

  const feedbackTagClass = (value) => {
    if (value === "SUBMITTED"||value==="FORWARD"||value==="PASS"||value==="COMPLETED") {
      return "green";
    }
    if (value === "OVERDUE"||value==="REJECT") {
      return "red";
    }
    return "yellow";
  };

  const exportReceipts = async () => {
    if (isCarbonCopyDetail.value || !noticeId.value || exportLoading.value) {
      return;
    }
    exportLoading.value = true;
    try {
      await exportRegulatorDetail(noticeId.value, 0);
    } finally {
      exportLoading.value = false;
    }
  };

  const exportForwardedReceipts = async () => {
    if (!noticeId.value || exportLoading.value) {
      return;
    }
    exportLoading.value = true;
    try {
      await exportRegulatorDetail(noticeId.value, 1);
    } finally {
      exportLoading.value = false;
    }
  };

  const auditRecordItems = [
    { prop: "auditResult", label: "审核结果", options: auditResultOptions, minWidth: 120 },
    { prop: "auditOpinion", label: "审核意见", minWidth: 260 },
    { prop: "auditorName", label: "审核人", minWidth: 120 },
    { prop: "auditTime", label: "审核时间", minWidth: 170, formatter: (row) => formatDateTimeText(row.auditTime) },
  ];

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
    loadOrgTypeOptions();
  });
  watch(() => [noticeId.value, route.query.from], () => loadDetail(), { immediate: true });
  onActivated(() => {
    if (detailLoaded.value) {
      loadDetail();
    }
  });
</script>

<style lang="scss" scoped>
  .detail-page {
    display: flex;
    flex-direction: column;
    height: 100%;
    min-height: 0;
    overflow: hidden;
    background: #eff3fa;
    box-sizing: border-box;
    color: #606266;
    font-size: 14px;
  }

  .detail-head {
    display: flex;
    flex: none;
    align-items: center;
    justify-content: space-between;
    min-height: 56px;
    padding: 0 20px;
    background: #fff;
  }

  .detail-head h1 {
    margin: 0;
    color: #303133;
    font-size: 20px;
    font-weight: 600;
  }

  .head-actions {
    display: flex;
    align-items: center;
  }

  .detail-content {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 324px;
    flex: 1;
    gap: 10px;
    min-height: 0;
    margin-top: 10px;
    overflow: auto;
    background: #eff3fa;
  }

  .detail-main,
  .detail-side {
    display: flex;
    flex-direction: column;
    gap: 10px;
    min-width: 0;
  }

  .detail-card,
  .side-card {
    padding: 18px 20px 16px;
    background: #fff;
  }

  .card-title {
    position: relative;
    margin-bottom: 14px;
    padding-left: 10px;
    color: #303133;
    font-size: 15px;
    font-weight: 600;
    line-height: 20px;
  }

  .card-title::before {
    position: absolute;
    top: 3px;
    left: 0;
    width: 3px;
    height: 14px;
    background: #3573f3;
    content: "";
  }

  .card-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 10px;
  }

  .card-head .card-title {
    margin-bottom: 0;
  }

  .export-button {
    color: #3573f3;
  }

  .export-button :deep(.el-button),
  :deep(.export-button.el-button) {
    border-color: #3573f3;
    background: #fff;
    color: #3573f3;
  }

  .info-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    column-gap: 44px;
    row-gap: 4px;
  }

  .info-row {
    display: grid;
    grid-template-columns: 72px minmax(0, 1fr);
    align-items: center;
    min-height: 40px;
    gap: 0;
  }

  .info-row > span {
    color: #909399;
  }

  .info-row > b {
    min-width: 0;
    color: #606266;
    font-weight: 400;
  }

  .progress-summary {
    grid-column: 1 / -1;
    grid-template-columns: 72px minmax(0, 1fr);
  }

  .progress-summary i {
    color: #3573f3;
    font-style: normal;
  }

  .progress-summary strong {
    color: #e15147;
    font-weight: 500;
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
    font-style: normal;
    line-height: 24px;
  }

  .type-tag.blue { background: #edf4ff; color: #3573f3; }
  .type-tag.red { background: #fff1f0; color: #f04438; }
  .type-tag.orange { background: #fff4e8; color: #b45f06; }
  .type-tag.purple, .type-tag.violet { background: #f0edff; color: #6d4cc2; }
  .type-tag.green { background: #eaf7ef; color: #29985f; }
  .type-tag.gray { background: #eef4fb; color: #60758c; }

  .urgency-text.URGENT,
  .urgency-text.CRITICAL {
    color: #f04438;
  }

  .notice-status {
    display: inline-flex;
    align-items: center;
    gap: 7px;
    color: #606266;
    font-style: normal;
  }

  .notice-status em {
    width: 7px;
    height: 7px;
    border-radius: 50%;
    background: currentColor;
    box-shadow: 0 0 0 3px rgba(96, 102, 112, 0.12);
  }

  .notice-status.PUBLISHED { color: #24a260; }
  .notice-status.COMPLETED { color: #1f63e9; }
  .notice-status.PENDING_AUDIT { color: #c98512; }
  .notice-status.AUDIT_REJECTED { color: #e15147; }

  .notice-content {
    min-height: 150px;
    max-height: 280px;
    padding-right: 8px;
    overflow-y: auto;
    color: #606266;
    white-space: pre-wrap;
    line-height: 28px;
    word-break: break-word;
  }

  .status-timeline {
    padding: 2px 0 0 4px;
  }

  .timeline-item {
    position: relative;
    display: grid;
    gap: 5px;
    min-height: 66px;
    padding: 0 0 16px 18px;
    border-left: 1px dashed #dcdfe6;
  }

  .timeline-item:last-child {
    min-height: 42px;
    padding-bottom: 0;
    border-left-color: transparent;
  }

  .timeline-item > i {
    position: absolute;
    top: 1px;
    left: -7px;
    width: 10px;
    height: 10px;
    border: 3px solid #d9e7ff;
    border-radius: 50%;
    background: #3573f3;
    box-shadow: 0 0 0 1px #fff;
    box-sizing: content-box;
  }

  .timeline-item.orange > i { border-color: #ffebc7; background: #f5a623; }
  .timeline-item.gray > i { border-color: #e6e8eb; background: #909399; }
  .timeline-item b { color: #303133; font-size: 13px; font-weight: 500; }
  .timeline-item span { color: #909399; font-size: 12px; }

  .progress-list {
    display: grid;
    gap: 14px;
  }

  .progress-item > div:first-child {
    display: flex;
    justify-content: space-between;
    margin-bottom: 7px;
    color: #606266;
    font-size: 12px;
  }

  .progress-item b { font-weight: 400; }
  .progress-track { height: 8px; overflow: hidden; border-radius: 4px; background: #ebeef5; }
  .progress-track i { display: block; height: 100%; border-radius: 4px; }

  .quick-card {
    display: grid;
    gap: 2px;
  }

  .quick-card button {
    padding: 10px 12px;
    border: 0;
    background: transparent;
    color: #3573f3;
    cursor: pointer;
    font: inherit;
    text-align: left;
  }

  .quick-card button:disabled {
    color: #c0c4cc;
    cursor: not-allowed;
  }

  .button-icon {
    width: 14px;
    height: 14px;
    margin-right: 4px;
  }

  .text-action {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    padding: 0;
    border: 0;
    background: transparent;
    color: #3573f3;
    cursor: pointer;
    font: inherit;
  }

  .text-action img {
    width: 12px;
    height: 12px;
  }

  .text-action:disabled {
    color: #c0c4cc;
    opacity: 0.5;
    cursor: not-allowed;
  }

  .receipt-panel {
    border: 0;
    border-radius: 0;
    overflow: hidden;
    background: #fff;
  }

  .receipt-toolbar {
    width: 100%;
    padding: 0 0 12px;
    border-bottom: 0;
    background: #fff;
  }

  .receipt-query-grid,
  .receipt-query-control {
    width: 100%;
  }

  .org-receipt-grid { row-gap: 8px; }

  .receipt-toolbar :deep(.el-form-item) {
    margin-bottom: 0;
  }

  .receipt-toolbar :deep(.el-form-item__content) {
    min-width: 0;
  }

  .filter-actions-col,
  .filter-actions {
    display: flex;
    align-items: center;
    justify-content: flex-end;
  }
  .filter-actions-col{
    padding-right:0 !important;
  }

  .receipt-table-wrap {
    min-height: 160px;
    overflow-x: auto;
    overflow-y: visible;
  }

  .receipt-table-wrap.is-scrollable {
    max-height: 396px;
    overflow-y: auto;
  }

  .receipt-pagination {
    justify-content: flex-end;
    padding: 12px 0 0;
  }

  .receipt-table {
    width: 100%;
    min-width: 820px;
    border-collapse: collapse;
    table-layout: fixed;
  }

  .receipt-table th,
  .receipt-table td {
    height: 36px;
    padding: 0 10px;
    border-bottom: 1px solid #e8edf5;
    color: #606266;
    text-align: left;
    vertical-align: middle;
    word-break: break-word;
  }

  .receipt-table th {
    position: sticky;
    top: 0;
    z-index: 1;
    background: #f7f7f8;
    color: #303133;
    font-weight: 600;
  }

  .receipt-table th:nth-child(1),
  .receipt-table td:nth-child(1) {
    width: 32%;
  }

  .receipt-table th:nth-child(2),
  .receipt-table td:nth-child(2),
  .receipt-table th:nth-child(3),
  .receipt-table td:nth-child(3),
  .receipt-table th:nth-child(4),
  .receipt-table td:nth-child(4) {
    width: 13%;
  }

  .receipt-table th:nth-child(5),
  .receipt-table td:nth-child(5) {
    width: 18%;
  }

  .receipt-table th:nth-child(6),
  .receipt-table td:nth-child(6) {
    width: 11%;
  }

  .receipt-empty {
    height: 96px;
    color: #8a98a8;
    text-align: center !important;
  }

  .status-tag {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 52px;
    height: 22px;
    padding: 0 8px;
    border-radius: 2px;
    font-size: 13px;
    font-weight: 400;
    line-height: 1;
    white-space: nowrap;
  }

  .status-tag.green {
    background: #e6f7ee;
    color: #008c4a;
  }

  .status-tag.gray {
    background: #eef2f6;
    color: #607082;
  }

  .status-tag.red {
    background: #ffecec;
    color: #d93026;
  }

  .status-tag.yellow {
    background: #fff4d8;
    color: #b77900;
  }

  .org-tag {
    background: #eef5ff;
    color: #1b66c9;
  }

  .detail-card :deep(.attachment-col) {
    flex: 0 0 50%;
    max-width: 50%;
  }

  .detail-card :deep(.attachment-item) {
    min-height: 48px;
    border: 0;
    border-radius: 0;
    background: #f7f9fc;
  }

  .audit-table-wrap {
    overflow: hidden;
  }

  .audit-table-wrap :deep(.el-table th.el-table__cell) {
    height: 36px;
    padding: 0;
    background: #f7f7f8;
    color: #303133;
    font-weight: 600;
  }

  .audit-table-wrap :deep(.el-table .el-table__cell) {
    padding: 6px 0;
    border-bottom-color: #e8edf5;
    color: #606266;
  }

  .feedback-dialog-body {
    padding: 6px 0 0;
  }

  .feedback-info-grid {
    display: grid;
    grid-template-columns: 112px minmax(0, 1fr) 112px minmax(0, 1fr);
    border: 1px solid #e3eaf2;
    border-right: 0;
    border-bottom: 0;
  }

  .info-label,
  .info-value {
    min-height: 48px;
    padding: 12px 14px;
    border-right: 1px solid #e3eaf2;
    border-bottom: 1px solid #e3eaf2;
    color: #1f3552;
    box-sizing: border-box;
  }

  .info-label {
    background: #f2f6fb;
    color: #5a6f86;
    font-weight: 700;
  }

  .info-value {
    display: flex;
    align-items: center;
    min-width: 0;
    background: #fff;
  }

  .feedback-content-box {
    margin: 16px 0;
    padding: 18px 20px;
    border: 1px solid #dbe6f2;
    border-radius: 6px;
    background: #fff;
    color: #1f3552;
  }

  .feedback-disposal-card {
    margin-top: 16px;
    padding: 18px 20px 8px;
    border: 1px solid #d5e2f1;
    border-radius: 8px;
    background: #fff;
  }

  .feedback-disposal-table {
    width: 100%;
    border-collapse: collapse;
    table-layout: fixed;
  }

  .feedback-disposal-table th,
  .feedback-disposal-table td {
    min-height: 52px;
    padding: 14px 18px;
    border: 1px solid #e3eaf2;
    color: #1f3552;
    box-sizing: border-box;
    line-height: 24px;
    text-align: left;
    vertical-align: middle;
  }

  .feedback-disposal-table th {
    width: 132px;
    background: #f4f7fb;
    color: #60758e;
    font-weight: 600;
    white-space: nowrap;
  }

  .feedback-disposal-table td {
    background: #fff;
    word-break: break-word;
  }

  .feedback-disposal-table .feedback-conclusion {
    min-height: 76px;
    white-space: pre-wrap;
  }

  .feedback-attachment-title {
    margin: 18px 0 10px;
    color: #304968;
    font-weight: 600;
    line-height: 24px;
  }

  .section-title {
    position: relative;
    margin-bottom: 16px;
    padding-left: 14px;
    color: #10213a;
    font-size: 18px;
    font-weight: 700;
    line-height: 24px;
  }

  .section-title::before {
    position: absolute;
    top: 3px;
    left: 0;
    width: 4px;
    height: 18px;
    border-radius: 2px;
    background: #2b6ecb;
    content: "";
  }

  .feedback-text {
    min-height: 76px;
    color: #223a59;
    line-height: 28px;
    white-space: pre-wrap;
  }

  .feedback-attachments {
    width: 100%;
  }

  .feedback-attachments :deep(.attachment-grid) {
    row-gap: 14px;
  }

  .feedback-attachments :deep(.attachment-col) {
    flex: 0 0 100%;
    max-width: 100%;
  }

  .feedback-attachments :deep(.attachment-item) {
    width: 100%;
    height: 48px;
    padding: 0 16px;
    border: 0;
    border-radius: 0;
    background: #f7f9fc;
    box-sizing: border-box;
  }

  .feedback-attachments :deep(.file-name) {
    flex: 1;
    max-width: none;
    margin-right: auto;
  }

  .feedback-attachments :deep(.file-btn) {
    flex: none;
  }

  .feedback-dialog-footer {
    display: flex;
    justify-content: flex-end;
    margin: 18px -20px -18px;
    padding: 14px 20px 0;
    border-top: 1px solid #edf2f7;
  }

  @media (max-width: 900px) {
    .detail-content {
      grid-template-columns: 1fr;
    }

    .info-grid {
      grid-template-columns: 1fr;
    }

    .progress-summary {
      grid-column: auto;
    }

    .receipt-toolbar {
      overflow: hidden;
    }

    .receipt-query-grid :deep(.el-col) {
      max-width: 100%;
      flex: 0 0 100%;
    }

    .filter-actions {
      width: 100%;
      justify-content: flex-start;
    }

    .feedback-info-grid {
      grid-template-columns: 96px minmax(0, 1fr);
    }
  }
</style>
