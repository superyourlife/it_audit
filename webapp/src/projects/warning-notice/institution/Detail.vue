<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="institution-detail-page" v-loading="pageLoading" element-loading-text="页面加载中...">
      <header class="detail-header">
        <h2>通报详情</h2>
        <div class="detail-actions">
          <kui-button @click="goBack" type="default">返回列表</kui-button>
          <kui-button v-if="isForwardMode" type="primary" @click="openForwardDialog">转发</kui-button>
          <kui-button v-if="showDisposalFeedback && !isReadonlyMode" type="primary" :loading="submitLoading" @click="openSubmit">提交反馈</kui-button>
        </div>
      </header>

      <div class="detail-layout">
        <main class="detail-main">
          <section class="detail-section">
            <div class="section-title">通报信息</div>
            <div :class="['notice-info-grid', { readonly: isReadonlyMode }]">
              <div v-for="item in noticeInfoDisplayItems" :key="item.label" class="info-cell">
                <span class="info-label">{{ item.label }}</span>
                <span v-if="item.status" :class="['info-value', 'feedback-status-text', item.status]"><i></i>{{ item.value }}</span>
                <span v-else :class="['info-value', item.className]">{{ item.value }}</span>
              </div>
            </div>
          </section>

          <section class="detail-section">
            <div class="section-title">通报正文</div>
            <div class="notice-content">{{ notice.content || "-" }}</div>
          </section>

          <section class="detail-section">
            <div class="section-title">附件</div>
            <attachment-list class="notice-attachments" :model-value="detail.noticeAttachments" readonly />
          </section>

          <institution-form v-if="customForm" class="detail-section" :form="customForm" :receipt="receipt" :draft="detail.draftJson" :events="detail.formEvents" :readonly="isReadonlyMode" @refresh="loadDetail"/>
          <section v-if="showDisposalFeedback" class="detail-section">
            <div class="section-title">处置反馈</div>
            <template v-if="isReadonlyMode">
              <div class="feedback-readonly-grid">
                <div class="feedback-readonly-item">
                  <span>处置结论</span>
                  <b>{{ optionText(conclusionOptions, feedbackModel.disposeConclusion) }}</b>
                </div>
                <div class="feedback-readonly-item">
                  <span>完成时间</span>
                  <b>{{ formatDateTimeText(feedbackModel.finishTime) }}</b>
                </div>
                <div class="feedback-readonly-item">
                  <span>联系人</span>
                  <b>{{ feedbackModel.contactName || "-" }}</b>
                </div>
                <div class="feedback-readonly-item">
                  <span>联系电话</span>
                  <b>{{ feedbackModel.contactPhone || "-" }}</b>
                </div>
                <div class="feedback-readonly-item full">
                  <span>反馈结论</span>
                  <b>{{ feedbackModel.feedbackContent || "-" }}</b>
                </div>
                <div class="feedback-readonly-item full">
                  <span>处置附件</span>
                  <attachment-list class="feedback-attachments" v-model="feedbackModel.attachments" readonly />
                </div>
              </div>
              <!-- <div class="readonly-attachments">
                <span class="attachment-label">处置附件</span>
                <attachment-list class="feedback-attachments" v-model="feedbackModel.attachments" readonly />
              </div> -->
            </template>
            <template v-else>
              <div class="feedback-form-grid">
                <label class="feedback-field">
                  <span class="field-label required">处置结论</span>
                  <kui-select v-model="feedbackModel.disposeConclusion" class="field-control" :options="conclusionOptions" placeholder="请选择" clearable />
                </label>
                <label class="feedback-field">
                  <span class="field-label required">完成时间</span>
                  <kui-date
                    v-model="feedbackModel.finishTime"
                    class="field-control"
                    type="datetime"
                    format="YYYY-MM-DD HH:mm:ss"
                    value-format="YYYY-MM-DD HH:mm:ss"
                    placeholder="请选择"
                    clearable
                    style="width:100%"
                  />
                </label>
                <label class="feedback-field">
                  <span class="field-label required">联系人</span>
                  <kui-input v-model="feedbackModel.contactName" class="field-control" placeholder="请输入" clearable />
                </label>
                <label class="feedback-field">
                  <span class="field-label required">联系电话</span>
                  <kui-input v-model="feedbackModel.contactPhone" class="field-control" placeholder="请输入" clearable />
                </label>
                <label class="feedback-field full">
                  <span class="field-label required">反馈结论</span>
                  <kui-input
                    v-model="feedbackModel.feedbackContent"
                    class="field-control feedback-textarea"
                    type="textarea"
                    :rows="5"
                    maxlength="2000"
                    show-word-limit
                    placeholder="请输入"
                  />
                </label>
              </div>
              <div class="feedback-upload-row">
                <span class="attachment-label">处置附件</span>
                <attachment-list class="feedback-attachments" v-model="feedbackModel.attachments" :readonly="isReadonlyMode" />
              </div>
            </template>
          </section>

          <section v-if="isForwarded" class="detail-section forwarded-receipt-section">
            <div class="section-title">转发机构反馈记录</div>
            <div class="receipt-panel">
              <kui-form class="receipt-toolbar" :model="forwardedReceiptQuery" :label-width="70" :col-num="-1">
                <kui-row :gutter="16" class="receipt-query-grid">
                  <kui-col :span="6">
                    <kui-form-item label="阅读状态" prop="readStatus">
                      <kui-select v-model="forwardedReceiptQuery.readStatus" class="receipt-query-control" :options="forwardedReadStatusOptions" clearable />
                    </kui-form-item>
                  </kui-col>
                  <kui-col :span="6">
                    <kui-form-item label="反馈状态" prop="feedbackStatus">
                      <kui-select v-model="forwardedReceiptQuery.feedbackStatus" class="receipt-query-control" :options="forwardedFeedbackStatusOptions" clearable />
                    </kui-form-item>
                  </kui-col>
                  <kui-col :span="6">
                    <kui-form-item label="机构类型" prop="orgType">
                      <kui-select v-model="forwardedReceiptQuery.orgType" class="receipt-query-control" :options="forwardedOrgTypeOptions" clearable />
                    </kui-form-item>
                  </kui-col>
                  <kui-col :span="6" class="filter-actions-col">
                    <div class="filter-actions">
                      <kui-button type="primary" @click="queryForwardedReceipts">查询</kui-button>
                      <kui-button type="default" @click="resetForwardedReceiptQuery">重置</kui-button>
                      <kui-button class="export-button" :loading="forwardedExportLoading" @click="exportForwardedReceipts"><img class="button-icon" :src="downloadIcon" alt="" />导出数据</kui-button>
                    </div>
                  </kui-col>
                </kui-row>
              </kui-form>
              <div
                class="receipt-table-wrap"
                :class="{ 'is-scrollable': forwardedReceipts.length > 10 }"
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
                  <tr v-for="row in forwardedReceipts" :key="row.receiptId">
                    <td>{{ row.orgName || "-" }}</td>
                    <td><span class="status-tag org-tag">{{ forwardedOrgTypeText(row) }}</span></td>
                    <td><span :class="['status-tag', row.readTime ? 'green' : 'gray']">{{ optionText(readStatusOptions, row.readTime ? "READ" : "UNREAD") }}</span></td>
                    <td><span :class="['status-tag', forwardedFeedbackTagClass(row.feedbackStatus)]">{{ optionText(feedbackStatusOptions, row.feedbackStatus) }}</span></td>
                    <td>{{ formatDateTimeText(row.submitTime) }}</td>
                    <td>
                      <button v-if="row.feedbackStatus != 'SUBMITTED'" type="button" class="text-action" @click="openForwardedReceiptDetail(row)">
                        <img :src="detailsIcon" alt="" />查看
                      </button>
                      <button v-else type="button" class="text-action" @click="openForwardedAudit(row)">
                        <img :src="auditIcon" alt="" />审核
                      </button>
                    </td>
                  </tr>
                  <tr v-if="!forwardedReceipts.length">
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
              :page-sizes="forwardedReceiptPageSizes"
              :total="forwardedReceiptTotal"
              @size-change="handleForwardedReceiptPageSizeChange"
              @current-change="handleForwardedReceiptCurrentChange"
            />
            </div>
          </section>
        </main>

        <aside class="detail-aside">
          <section class="side-section workflow-card">
            <div class="section-title">办理流程</div>
            <div class="workflow-list">
              <div v-for="step in workflowSteps" :key="step.key" :class="['workflow-item', step.status]">
                <span class="workflow-dot"></span>
                <div class="workflow-content">
                  <b>{{ step.label }}</b>
                  <span>{{ step.desc }}</span>
                  <em v-if="step.timestamp">{{ step.timestamp }}</em>
                </div>
              </div>
            </div>
          </section>

          <section v-if="!customForm" class="side-section tip-card">
            <div class="section-title">反馈提示</div>
            <div class="feedback-tip">
              反馈材料需包含自查结论、整改措施、完成时间和联系人。提交后系统记录为已反馈。
            </div>
          </section>
        </aside>
      </div>
    </div>
    <kui-dialog class="dialog-xf" v-model="forwardVisible" title="转发通报" width="1180px"  :show-footer="false">
      <forward-target-selector ref="forwardSelectorRef" v-model="forwardTargetOrgs" />
      <div class="forward-dialog-footer">
        <kui-button type="default" @click="forwardVisible = false">取消</kui-button>
        <kui-button type="primary" @click="openForwardConfirm">转发</kui-button>
      </div>
    </kui-dialog>
    <kui-dialog class="dialog-qr" v-model="forwardConfirmVisible" title="转发确认" width="760px"  :show-footer="false" v-loading="forwardLoading">
      <div class="forward-confirm-body">
        <p>确认后系统将把该{{ noticeTypeLabel }}通报下发至选定机构，并记录转发时间和操作人。</p>
        <div class="forward-confirm-grid">
          <div><span>通报编号</span><b>{{ notice.noticeNo || "-" }}</b></div>
          <div><span>通报类型</span><b>{{ noticeTypeLabel }}</b></div>
          <div><span>下发截止时间</span><b>{{ formatDateTimeText(notice.deadlineTime) }}</b></div>
          <div><span>预计机构数</span><b>{{ forwardTargetOrgs.length }} 家</b></div>
        </div>
      </div>
      <div class="forward-dialog-footer confirm-footer">
        <kui-button type="default" @click="forwardConfirmVisible = false">取消</kui-button>
        <kui-button type="primary" :loading="forwardLoading" @click="confirmForward">确认下发</kui-button>
      </div>
    </kui-dialog>
    <kui-dialog v-model="forwardedFeedbackDetailVisible" title="机构反馈详情" width="860px" :show-footer="false" v-loading="forwardedFeedbackDetailLoading">
      <div class="feedback-dialog-body">
        <table class="feedback-info-table">
          <tbody>
            <tr>
              <th>报送机构</th>
              <td>{{ forwardedFeedbackDetailDisplay.orgName || "-" }}</td>
              <th>提交时间</th>
              <td>{{ forwardedFeedbackDetailDisplay.submitTime }}</td>
            </tr>
            <tr>
              <th>阅读状态</th>
              <td><span :class="['status-tag', forwardedFeedbackDetail.receipt?.readTime ? 'green' : 'gray']">{{ forwardedFeedbackDetailDisplay.readStatus }}</span></td>
              <th>反馈状态</th>
              <td><span :class="['status-tag', forwardedFeedbackTagClass(forwardedFeedbackDetail.receipt?.feedbackStatus)]">{{ forwardedFeedbackDetailDisplay.feedbackStatus }}</span></td>
            </tr>
          </tbody>
        </table>
        <div class="feedback-disposal-card">
          <div class="section-title">处置反馈</div>
          <table class="feedback-disposal-table">
            <tbody>
              <tr>
                <th>处置结论</th>
                <td>{{ optionText(conclusionOptions, forwardedFeedbackDetail.feedback?.disposeConclusion) }}</td>
                <th>完成时间</th>
                <td>{{ formatDateTimeText(forwardedFeedbackDetail.feedback?.finishTime) }}</td>
              </tr>
              <tr>
                <th>联系人</th>
                <td>{{ forwardedFeedbackDetail.feedback?.contactName || "-" }}</td>
                <th>联系电话</th>
                <td>{{ forwardedFeedbackDetail.feedback?.contactPhone || "-" }}</td>
              </tr>
              <tr>
                <th>反馈结论</th>
                <td colspan="3" class="feedback-conclusion">{{ forwardedFeedbackDetail.feedback?.feedbackContent || "-" }}</td>
              </tr>
            </tbody>
          </table>
          <div class="feedback-attachment-title">处置附件</div>
          <attachment-list class="feedback-attachments" :model-value="forwardedFeedbackDetail.feedbackAttachments" readonly />
        </div>
        <div class="feedback-dialog-footer">
          <kui-button type="primary" @click="forwardedFeedbackDetailVisible = false">关闭</kui-button>
        </div>
      </div>
    </kui-dialog>
    <kui-dialog v-model="forwardedAuditVisible" title="审核" width="860px" :loading="forwardedAuditLoading" :ok-callback="confirmForwardedAudit">
      <div class="feedback-dialog-body" v-loading="forwardedAuditDetailLoading">
        <table class="feedback-info-table">
          <tbody>
            <tr>
              <th>报送机构</th>
              <td>{{ forwardedFeedbackDetailDisplay.orgName || "-" }}</td>
              <th>提交时间</th>
              <td>{{ forwardedFeedbackDetailDisplay.submitTime }}</td>
            </tr>
            <tr>
              <th>阅读状态</th>
              <td><span :class="['status-tag', forwardedFeedbackDetail.receipt?.readTime ? 'green' : 'gray']">{{ forwardedFeedbackDetailDisplay.readStatus }}</span></td>
              <th>反馈状态</th>
              <td><span :class="['status-tag', forwardedFeedbackTagClass(forwardedFeedbackDetail.receipt?.feedbackStatus)]">{{ forwardedFeedbackDetailDisplay.feedbackStatus }}</span></td>
            </tr>
          </tbody>
        </table>
        <div class="feedback-disposal-card">
          <div class="section-title">处置反馈</div>
          <table class="feedback-disposal-table">
            <tbody>
              <tr>
                <th>处置结论</th>
                <td>{{ optionText(conclusionOptions, forwardedFeedbackDetail.feedback?.disposeConclusion) }}</td>
                <th>完成时间</th>
                <td>{{ formatDateTimeText(forwardedFeedbackDetail.feedback?.finishTime) }}</td>
              </tr>
              <tr>
                <th>联系人</th>
                <td>{{ forwardedFeedbackDetail.feedback?.contactName || "-" }}</td>
                <th>联系电话</th>
                <td>{{ forwardedFeedbackDetail.feedback?.contactPhone || "-" }}</td>
              </tr>
              <tr>
                <th>反馈结论</th>
                <td colspan="3" class="feedback-conclusion">{{ forwardedFeedbackDetail.feedback?.feedbackContent || "-" }}</td>
              </tr>
            </tbody>
          </table>
          <div class="feedback-attachment-title">处置附件</div>
          <attachment-list class="feedback-attachments" :model-value="forwardedFeedbackDetail.feedbackAttachments" readonly />
        </div>
        <div class="forwarded-audit-form">
          <div class="section-title">审核信息</div>
          <kui-form
            ref="forwardedAuditFormRef"
            :items="forwardedAuditItems"
            :model="forwardedAuditModel"
            :label-width="90"
            :inline="false"
            item-width="100%"
          />
        </div>
      </div>
    </kui-dialog>
    <kui-dialog v-model="submitVisible" title="提交反馈确认" width="560px" :loading="submitLoading" :ok-callback="handleSubmit">
      <kui-sform :model="submitPreviewModel" :items="submitPreviewItems" />
    </kui-dialog>
  </page-wrapper>
</template>

<script lang="ts" setup name="WarningNoticeInstitutionDetail">
  import { computed, nextTick, onMounted, reactive, ref, watch } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { useTabs } from "@szkingdom.koca/template/hooks";
  import { ElMessage } from "element-plus";
  import { exportRegulatorDetail, formatDateTimeText, forwardInstitutionNotice, getInstitutionDetail, getRegulatorFeedbackDetail, normalizePageResult, queryDictItemPage, queryRegulatorReceipts, submitFeedback, submitInstitutionAudit, unwrapResponseData } from "../services/api";
  import AttachmentList from "../components/AttachmentList.vue";
  import ForwardTargetSelector from "./ForwardTargetSelector.vue";
  import detailsIcon from "../images/details.svg";
  import downloadIcon from "../images/Download.svg";
  import auditIcon from "../images/audit.svg";
  import { currentOrgCode, currentOrgName, isCoreInstitutionUser } from "../services/user";
  import InstitutionForm from "../custom-form/InstitutionForm.vue";
  import type { NoticeForm } from "../custom-form/types";
  import { auditResultOptions, conclusionOptions, feedbackStatusOptions, noticeTypeOptions, optionLabel, readStatusOptions, urgencyOptions } from "../constants/options";

  const route = useRoute();
  const router = useRouter();
  const { getCurrentTab, close } = useTabs(router);
  const receiptId = computed(() => (route.query.receiptId as string) || "");
  const detailMode = computed(() => (route.query.mode as string) || "edit");
  const orgCode = currentOrgCode();
  const pageLoading = ref(false);
  const submitVisible = ref(false);
  const submitLoading = ref(false);
  const forwardVisible = ref(false);
  const forwardConfirmVisible = ref(false);
  const forwardLoading = ref(false);
  const forwardTargetOrgs = ref<any[]>([]);
  const forwardSelectorRef = ref<{ reset: () => void }>();
  const forwardedReceiptLoading = ref(false);
  const forwardedExportLoading = ref(false);
  const forwardedAuditVisible = ref(false);
  const forwardedAuditLoading = ref(false);
  const forwardedAuditDetailLoading = ref(false);
  const forwardedFeedbackDetailVisible = ref(false);
  const forwardedFeedbackDetailLoading = ref(false);
  const forwardedReceiptCurrentPage = ref(1);
  const forwardedReceiptPageSize = ref(10);
  const forwardedReceiptPageSizes = [10, 20, 50, 100];
  const forwardedReceiptTotal = ref(0);
  const forwardedReceipts = ref<any[]>([]);
  const forwardedFeedbackDetail = reactive({
    receipt: {} as Record<string, any>,
    feedback: null as Record<string, any> | null,
    feedbackAttachments: [] as any[],
  });
  const forwardedOrgTypeOptions = ref([{ label: "全部机构类型", value: "" }]);
  const detail = reactive({
    draftJson: "", formEvents: [] as Record<string,string>[],
    notice: {} as Record<string, any>,
    receipt: {} as Record<string, any>,
    feedback: null as Record<string, any> | null,
    noticeAttachments: [] as any[],
    feedbackAttachments: [] as any[],
  });
  const notice = computed(() => detail.notice as any);
  const customForm = computed<NoticeForm | null>(() => notice.value?.customFormJson ? JSON.parse(notice.value.customFormJson) : null);
  const noticeTypeLabel = computed(() => {
    const type = notice.value?.noticeType;
    return optionLabel(noticeTypeOptions, type === "MINISTRY_NOTICE" ? "NETWORK_RISK" : type);
  });
  const receipt = computed(() => detail.receipt as any);
  const feedback = computed(() => detail.feedback as any);
  const isForwardMode = computed(() => detailMode.value === "forward");
  const isCoreInstitution = computed(() => isCoreInstitutionUser());
  const showDisposalFeedback = computed(() =>
    !customForm.value && !(isCoreInstitution.value && notice.value?.noticeType === "TRADE_RISK"),
  );
  const isPendingForward = computed(() =>
    isCoreInstitution.value
    && receipt.value?.feedbackStatus === "PENDING"
    && notice.value?.noticeType === "TRADE_RISK",
  );
  const isForwarded = computed(() => receipt.value?.feedbackStatus === "FORWARD");
  const forwardedFeedbackDetailDisplay = computed(() => ({
    ...(forwardedFeedbackDetail.receipt || {}),
    ...(forwardedFeedbackDetail.feedback || {}),
    readStatus: optionLabel(
      readStatusOptions,
      forwardedFeedbackDetail.receipt?.readTime ? "READ" : "UNREAD",
    ),
    feedbackStatus: optionLabel(
      feedbackStatusOptions,
      forwardedFeedbackDetail.receipt?.feedbackStatus,
    ),
    submitTime: formatDateTimeText(
      forwardedFeedbackDetail.feedback?.submitTime
      || forwardedFeedbackDetail.receipt?.submitTime,
    ),
  }));
  const isReadonlyMode = computed(() =>
    detailMode.value === "readonly"
    || isForwardMode.value
    || receipt.value?.feedbackStatus === "SUBMITTED",
  );
  const optionText = optionLabel;

  const feedbackModel = reactive({
    receiptId: receiptId.value,
    orgCode,
    disposeConclusion: "FIXED",
    finishTime: "",
    contactName: "",
    contactPhone: "",
    feedbackContent: "",
    attachments: [] as any[],
  });
  const forwardedReceiptQuery = reactive({
    readStatus: "",
    feedbackStatus: "",
    orgType: "",
  });
  const forwardedAuditModel = reactive({
    noticeId: "",
    orgCode: "",
    auditResult: "PASS",
    auditOpinion: "",
  });
  const forwardedReadStatusOptions = [{ label: "全部阅读状态", value: "" }, ...readStatusOptions];
  const forwardedFeedbackStatusOptions = [{ label: "全部状态", value: "" }, ...feedbackStatusOptions];
  const forwardedOrgTypeQueryText = (value: string) => {
    if (!value) {
      return "";
    }
    return forwardedOrgTypeOptions.value.find((item) => item.value === value)?.label || value;
  };

  const workflowSteps = computed(() => {
    const published = Boolean(notice.value?.publishTime || receipt.value?.receiptId);
    const read = Boolean(receipt.value?.readTime);
    const submitted = customForm.value ? Boolean(receipt.value?.submitTime) : receipt.value?.feedbackStatus === "SUBMITTED";
    return [
      buildStep("publish", "通报已下发", published, false, notice.value?.publishTime, published ? "监管端已下发通报" : "等待下发"),
      buildStep("read", "机构已读", read, published && !read, receipt.value?.readTime, read ? "机构已查看通报" : "等待机构查看"),
      buildStep("feedback", "提交反馈", submitted, read && !submitted, receipt.value?.submitTime || feedback.value?.submitTime, submitted ? "机构已提交处置反馈" : "等待机构提交反馈"),
    ];
  });

  const noticeInfoDisplayItems = computed(() => [
    { label: "通报编号：", value: notice.value?.noticeNo || "-" },
    { label: "通报标题：", value: notice.value?.title || "-" },
    { label: "通报类型：", value: noticeTypeLabel.value, className: "blue-text" },
    {
      label: "紧急程度：",
      value: optionLabel(urgencyOptions, notice.value?.urgencyLevel),
      className: ["URGENT", "CRITICAL"].includes(notice.value?.urgencyLevel) ? "danger-text" : "",
    },
    { label: "下发时间：", value: formatDateTimeText(notice.value?.publishTime) },
    { label: "截止时间：", value: formatDateTimeText(notice.value?.deadlineTime) },
    { label: "阅读状态：", value: optionLabel(readStatusOptions, receipt.value?.readTime ? "READ" : "UNREAD") },
    {
      label: "通报状态：",
      value: isPendingForward.value
        ? "待转发"
        : optionLabel(feedbackStatusOptions, receipt.value?.feedbackStatus),
      status: receipt.value?.feedbackStatus || "PENDING",
    },
  ]);

  const submitPreviewModel = computed(() => ({
    ...feedbackModel,
    noticeNo: notice.value?.noticeNo || "",
  }));

  const submitPreviewItems = [
    { prop: "noticeNo", label: "通报编号" },
    { prop: "disposeConclusion", label: "处置结论", options: conclusionOptions },
    { prop: "contactName", label: "联系人" },
    { prop: "finishTime", label: "完成时间" },
  ];

  const buildStep = (key: string, label: string, done: boolean, active: boolean, timestamp: string | undefined, desc: string) => {
    const status = done ? "done" : active ? "active" : "pending";
    return {
      key,
      label,
      desc,
      timestamp: timestamp ? formatDateTimeText(timestamp) : "",
      status,
      type: done ? "success" : active ? "primary" : "info",
      hollow: !done,
    };
  };

  const resetFeedbackModel = () => {
    feedbackModel.receiptId = receiptId.value;
    feedbackModel.orgCode = currentOrgCode();
    feedbackModel.disposeConclusion = "FIXED";
    feedbackModel.finishTime = "";
    feedbackModel.contactName = "";
    feedbackModel.contactPhone = "";
    feedbackModel.feedbackContent = "";
    feedbackModel.attachments = [];
  };

  const loadDetail = async () => {
    if (!receiptId.value) {
      return;
    }
    pageLoading.value = true;
    resetFeedbackModel();
    try {
      const res = await getInstitutionDetail(receiptId.value, orgCode);
      Object.assign(detail, {
        draftJson: "", formEvents: [],
        notice: {},
        receipt: {},
        feedback: null,
        noticeAttachments: [],
        feedbackAttachments: [],
        ...unwrapResponseData(res),
      });
      if (detail.feedback) {
        feedbackModel.disposeConclusion = detail.feedback.disposeConclusion || "FIXED";
        feedbackModel.finishTime = detail.feedback.finishTime || "";
        feedbackModel.contactName = detail.feedback.contactName || "";
        feedbackModel.contactPhone = detail.feedback.contactPhone || "";
        feedbackModel.feedbackContent = detail.feedback.feedbackContent || "";
        feedbackModel.attachments = detail.feedbackAttachments || [];
      }
      if (isForwarded.value) {
        await Promise.allSettled([loadForwardedReceipts(1, forwardedReceiptPageSize.value)]);
      } else {
        forwardedReceipts.value = [];
        forwardedReceiptTotal.value = 0;
      }
    } finally {
      pageLoading.value = false;
    }
  };

  const loadForwardedReceipts = async (
    pageNum = forwardedReceiptCurrentPage.value,
    pageSize = forwardedReceiptPageSize.value,
  ) => {
    const noticeId = notice.value?.noticeId || receipt.value?.noticeId;
    if (!noticeId) {
      return;
    }
    forwardedReceiptLoading.value = true;
    try {
      const res = await queryRegulatorReceipts({
        noticeId,
        isForWard: "hxjg",
        readStatus: forwardedReceiptQuery.readStatus,
        feedbackStatus: forwardedReceiptQuery.feedbackStatus,
        orgType: forwardedOrgTypeQueryText(forwardedReceiptQuery.orgType),
        pageNum,
        pageSize,
      });
      const { rows, total } = normalizePageResult(res);
      forwardedReceipts.value = rows;
      forwardedReceiptTotal.value = total;
      forwardedReceiptCurrentPage.value = pageNum;
      forwardedReceiptPageSize.value = pageSize;
    } finally {
      forwardedReceiptLoading.value = false;
    }
  };

  const queryForwardedReceipts = () => loadForwardedReceipts(1, forwardedReceiptPageSize.value);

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

  const openForwardedReceiptDetail = async (row: any) => {
    if (!row?.receiptId) {
      return;
    }
    forwardedFeedbackDetailVisible.value = true;
    forwardedFeedbackDetailLoading.value = true;
    try {
      const res = await getRegulatorFeedbackDetail(row.receiptId);
      Object.assign(forwardedFeedbackDetail, {
        receipt: {},
        feedback: null,
        feedbackAttachments: [],
        ...unwrapResponseData(res),
      });
    } finally {
      forwardedFeedbackDetailLoading.value = false;
    }
  };

  const forwardedOrgTypeText = (row: any) =>
    forwardedOrgTypeOptions.value.find((item) => item.value === row.orgType)?.label
    || row.orgTypeName
    || row.orgType
    || "-";

  const forwardedFeedbackTagClass = (value: string) => {
    if (value === "SUBMITTED"||value==="FORWARD"||value==="PASS"||value==="COMPLETED") {
      return "green";
    }
    if (value === "OVERDUE"||value==="REJECT") {
      return "red";
    }
    return "yellow";
  };
  const loadForwardedOrgTypeOptions = async () => {
    const res = await queryDictItemPage({
      dictCode: "ORG_TYPE",
      dictItemName: "",
      dictItem: "",
      pageSize: 100,
      pageNum: 1,
    });
    const { rows } = normalizePageResult(res);
    forwardedOrgTypeOptions.value = [
      { label: "全部机构类型", value: "" },
      ...rows.map((item) => ({ label: item.dictItemName, value: item.dictItem })),
    ];
  };

  const exportForwardedReceipts = async () => {
    const noticeId = notice.value?.noticeId || receipt.value?.noticeId;
    if (!noticeId || forwardedExportLoading.value) {
      return;
    }
    forwardedExportLoading.value = true;
    try {
      await exportRegulatorDetail(noticeId, 1);
    } finally {
      forwardedExportLoading.value = false;
    }
  };

  const openForwardedAudit = async (row: any) => {
    if (row?.feedbackStatus !== "SUBMITTED" || !row?.receiptId) {
      return;
    }
    forwardedAuditModel.noticeId = String(notice.value?.noticeId || receipt.value?.noticeId || "");
    forwardedAuditModel.orgCode = String(row.orgCode || "");
    forwardedAuditModel.auditResult = "PASS";
    forwardedAuditModel.auditOpinion = "";
    forwardedAuditVisible.value = true;
    forwardedAuditDetailLoading.value = true;
    try {
      const res = await getRegulatorFeedbackDetail(row.receiptId);
      Object.assign(forwardedFeedbackDetail, {
        receipt: {},
        feedback: null,
        feedbackAttachments: [],
        ...unwrapResponseData(res),
      });
    } finally {
      forwardedAuditDetailLoading.value = false;
    }
  };

  const confirmForwardedAudit = async () => {
    if (forwardedAuditLoading.value) {
      return;
    }
    if (forwardedAuditModel.auditResult === "REJECT" && !forwardedAuditModel.auditOpinion.trim()) {
      ElMessage.warning("审核退回时请填写审核意见");
      return;
    }
    forwardedAuditLoading.value = true;
    try {
      await submitInstitutionAudit({
        noticeId: forwardedAuditModel.noticeId,
        orgCode: forwardedAuditModel.orgCode,
        auditResult: forwardedAuditModel.auditResult,
        auditOpinion: forwardedAuditModel.auditOpinion,
      });
      ElMessage.success("审核处理完成");
      forwardedAuditVisible.value = false;
      await loadForwardedReceipts();
    } finally {
      forwardedAuditLoading.value = false;
    }
  };

  const forwardedAuditItems = [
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

  const openSubmit = () => {
    const message = validateFeedbackSubmit();
    if (message) {
      ElMessage.warning(message);
      return;
    }
    submitVisible.value = true;
  };

  const openForwardDialog = async () => {
    forwardTargetOrgs.value = [];
    forwardVisible.value = true;
    await nextTick();
    forwardSelectorRef.value?.reset();
  };

  const openForwardConfirm = () => {
    if (!forwardTargetOrgs.value.length) {
      ElMessage.warning("请选择转发机构");
      return;
    }
    forwardVisible.value = false;
    forwardConfirmVisible.value = true;
  };

  const confirmForward = async () => {
    if (forwardLoading.value) {
      return;
    }
    const noticeId = String(notice.value?.noticeId || receipt.value?.noticeId || "");
    if (!noticeId) {
      ElMessage.warning("缺少通知ID，无法转发");
      return;
    }
    forwardLoading.value = true;
    try {
      await forwardInstitutionNotice({
        noticeId,
        orgCode: String(receipt.value?.orgCode || currentOrgCode() || ""),
        orgName: String(receipt.value?.orgName || currentOrgName() || ""),
        orgType: String(receipt.value?.orgType || ""),
        targetOrgs: forwardTargetOrgs.value.map((org) => ({
          orgCode: org.orgCode,
          orgName: org.orgName,
          orgType: org.orgType || "",
          csrcRegionName: org.csrcRegionName || "",
        })),
        csrcRegionName: "",
      });
      ElMessage.success("通报转发成功");
      forwardConfirmVisible.value = false;
      await closeCurrentAndRefreshSource();
    } finally {
      forwardLoading.value = false;
    }
  };


  const handleSubmit = async () => {
    if (submitLoading.value) {
      return;
    }
    submitLoading.value = true;
    try {
      await submitFeedback(buildFeedbackPayload());
      ElMessage.success("反馈已提交");
      submitVisible.value = false;
      await closeCurrentAndRefreshSource();
    } finally {
      submitLoading.value = false;
    }
  };

  const buildFeedbackPayload = () => ({
    ...feedbackModel,
    noticeId: notice.value?.noticeId || receipt.value?.noticeId || "",
    orgCode: currentOrgCode(),
    finishTime: formatDateTime(feedbackModel.finishTime),
  });

  const validateFeedbackSubmit = () => {
    if (!String(feedbackModel.disposeConclusion || "").trim()) {
      return "请选择处置结论";
    }
    if (!feedbackModel.finishTime) {
      return "请选择完成时间";
    }
    if (!String(feedbackModel.contactName || "").trim()) {
      return "请填写联系人";
    }
    if (!String(feedbackModel.contactPhone || "").trim()) {
      return "请填写联系电话";
    }
    if (!String(feedbackModel.feedbackContent || "").trim()) {
      return "请填写反馈说明";
    }
    return "";
  };

  const formatDateTime = (value: any) => {
    if (!value) {
      return undefined;
    }
    if (typeof value === "string") {
      return value.replace("T", " ").slice(0, 19);
    }
    if (value instanceof Date && !Number.isNaN(value.getTime())) {
      const pad = (num: number) => String(num).padStart(2, "0");
      return `${value.getFullYear()}-${pad(value.getMonth() + 1)}-${pad(value.getDate())} ${pad(value.getHours())}:${pad(value.getMinutes())}:${pad(value.getSeconds())}`;
    }
    return String(value).replace("T", " ").slice(0, 19);
  };

  const closeCurrentAndRefreshSource = async () => {
    const from = String(route.query.from || "");
    const returnPath = String(route.query.returnPath || "");
    if (returnPath) {
      window.sessionStorage.setItem("warning-notice:refresh-source", from);
      const currentTab = getCurrentTab();
      await router.push(returnPath);
      if (currentTab) {
        await close(currentTab);
      }
      return;
    }
    const currentTab = getCurrentTab();
    if (currentTab) {
      await close(currentTab);
    } else {
      router.back();
    }
  };

  const goBack = async () => {
    await closeCurrentAndRefreshSource();
  };

  onMounted(() => {
    Promise.allSettled([loadDetail(), loadForwardedOrgTypeOptions()]);
  });
  watch(() => [route.query.receiptId, route.query.mode], loadDetail);
</script>

<style lang="scss" scoped>
  .institution-detail-page {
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

  .detail-header {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    flex: none;
    min-height: 64px;
    padding: 0 20px;
    background: #fff;
  }

  .detail-header h2 {
    margin: 0 auto 0 0;
    color: #303133;
    font-size: 18px;
    font-weight: 700;
    line-height: 24px;
  }

  .detail-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .forward-dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    margin: 18px -20px -18px;
    padding: 14px 20px 0;
    border-top: 1px solid #edf2f7;
  }

  .forward-confirm-body > p {
    margin: 8px 0 20px;
    color: #405a78;
    font-size: 16px;
    line-height: 28px;
  }

  .forward-confirm-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 14px;
  }

  .forward-confirm-grid > div {
    display: grid;
    gap: 12px;
    min-height: 92px;
    padding: 18px 20px;
    border: 1px solid #e3eaf2;
    border-radius: 8px;
    background: #f7f9fc;
  }

  .forward-confirm-grid span {
    color: #8491a3;
  }

  .forward-confirm-grid b {
    color: #405a78;
    font-size: 16px;
    font-weight: 500;
  }

  .detail-layout {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 324px;
    gap: 10px;
    flex: 1;
    min-height: 0;
    margin-top: 10px;
    overflow: hidden;
  }

  .detail-main {
    min-width: 0;
    min-height: 0;
    overflow: auto;
  }

  .detail-aside {
    display: flex;
    flex-direction: column;
    gap: 10px;
    min-height: 0;
    overflow: auto;
  }

  .detail-section,
  .side-section {
    padding: 18px 20px;
    background: #fff;
  }

  .detail-section + .detail-section {
    margin-top: 10px;
  }

  .section-title {
    position: relative;
    margin-bottom: 16px;
    padding-left: 10px;
    color: #303133;
    font-size: 15px;
    font-weight: 700;
    line-height: 22px;
  }

  .section-title::before {
    position: absolute;
    top: 4px;
    left: 0;
    width: 3px;
    height: 14px;
    border-radius: 2px;
    background: #1664ff;
    content: "";
  }

  .notice-info-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    column-gap: 40px;
    row-gap: 22px;
    padding: 4px 10px 8px;
  }

  .notice-info-grid.readonly {
    gap: 0;
    padding: 0;
    border-top: 1px solid #e8edf4;
    border-left: 1px solid #e8edf4;
  }

  .info-cell {
    display: flex;
    align-items: center;
    min-width: 0;
    line-height: 22px;
  }

  .notice-info-grid.readonly .info-cell {
    min-height: 40px;
    border-right: 1px solid #e8edf4;
    border-bottom: 1px solid #e8edf4;
  }

  .info-label {
    flex: none;
    width: 74px;
    color: #606266;
  }

  .notice-info-grid.readonly .info-label {
    align-self: stretch;
    width: 160px;
    padding: 9px 10px;
    background: #f7f9fc;
    box-sizing: border-box;
    text-align: right;
  }

  .info-value {
    min-width: 0;
    color: #303133;
    word-break: break-all;
  }

  .notice-info-grid.readonly .info-value {
    padding: 9px 10px;
  }

  .blue-text {
    display: inline-flex;
    align-items: center;
    min-height: 22px;
    padding: 5px !important;
    border-radius: 2px;
    background: #edf4ff;
    color: #1664ff;
  }

  .danger-text {
    color: #e5484d;
  }

  .feedback-status-text {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    --status-ring: rgba(96, 102, 112, 0.16);
    color: #606266;
  }

  .feedback-status-text i {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: currentColor;
    box-shadow: 0 0 0 3px var(--status-ring);
  }

  .feedback-status-text.PENDING {
    --status-ring: rgba(201, 133, 18, 0.2);
    color: #c98512;
  }

  .feedback-status-text.OVERDUE {
    --status-ring: rgba(229, 72, 77, 0.18);
    color: #e5484d;
  }

  .feedback-status-text.SUBMITTED {
    --status-ring: rgba(36, 162, 96, 0.18);
    color: #24a260;
  }

  .feedback-status-text.FORWARD,
  .feedback-status-text.PASS,
  .feedback-status-text.COMPLETED {
    --status-ring: rgba(36, 162, 96, 0.18);
    color: #24a260;
  }

  .feedback-status-text.REJECT {
    --status-ring: rgba(229, 72, 77, 0.18);
    color: #e5484d;
  }

  .notice-content {
    min-height: 150px;
    max-height: 280px;
    padding-right: 8px;
    overflow-y: auto;
    color: #606266;
    white-space: pre-wrap;
    line-height: 30px;
    word-break: break-word;
  }

  .notice-attachments,
  .feedback-attachments {
    width: 100%;
  }

  :deep(.attachment-toolbar) {
    margin-bottom: 8px;
  }

  :deep(.attachment-grid) {
    row-gap: 14px;
  }

  :deep(.attachment-col) {
    max-width: 50%;
    flex: 0 0 50%;
  }

  :deep(.attachment-item) {
    height: 48px;
    border: 0;
    border-radius: 0;
    background: #f7f9fc;
  }

  :deep(.file-name) {
    color: #606266;
  }

  .feedback-form-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    column-gap: 32px;
    row-gap: 14px;
    padding-right: 8px;
  }

  .feedback-field {
    display: grid;
    grid-template-columns: 78px minmax(0, 1fr);
    align-items: center;
    min-width: 0;
  }

  .feedback-field.full {
    grid-column: 1 / -1;
    align-items: flex-start;
  }

  .field-label {
    position: relative;
    padding-right: 12px;
    color: #606266;
    line-height: 32px;
    text-align: right;
    white-space: nowrap;
  }

  .field-label.required::before {
    margin-right: 4px;
    color: #f56c6c;
    content: "*";
  }

  .field-control {
    width: 100%;
    min-width: 0;
  }

  .field-control :deep(.el-date-editor),
  .field-control :deep(.el-input),
  .field-control :deep(.kui-date),
  .field-control :deep(.kui-input),
  .field-control :deep(.kui-select) {
    width: 100%;
  }

  .feedback-textarea :deep(.el-textarea__inner),
  .feedback-textarea :deep(textarea) {
    min-height: 96px !important;
  }

  .feedback-upload-row,
  .readonly-attachments {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    margin-top: 8px;
  }

  .attachment-label {
    flex: none;
    width: 78px;
    padding-right: 12px;
    padding-top: 8px;
    color: #606266;
    box-sizing: border-box;
    text-align: right;
  }

  .readonly-attachments .attachment-label {
    width: 64px;
    padding-right: 0;
  }

  .feedback-readonly-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    column-gap: 80px;
    row-gap: 24px;
    padding: 4px 10px 2px;
  }

  .feedback-readonly-item {
    display: flex;
    align-items: flex-start;
    gap: 18px;
    line-height: 22px;
  }
.feedback-readonly-item .feedback-attachments {
    width: 100%;
  }
  .feedback-readonly-item.full {
    grid-column: 1 / -1;
  }

  .feedback-readonly-item span {
    flex: none;
    width: 64px;
    color: #606266;
    text-align: right;
  }

  .feedback-readonly-item b {
    color: #303133;
    font-size: 14px;
    font-weight: 400;
    word-break: break-all;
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
    overflow: hidden;
    background: #fff;
  }

  .receipt-toolbar {
    width: 100%;
    padding: 0 0 12px;
  }

  .receipt-query-grid,
  .receipt-query-control {
    width: 100%;
  }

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

  .filter-actions-col {
    padding-right: 0 !important;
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

  .feedback-dialog-body {
    padding: 6px 0 0;
  }

  .feedback-info-table {
    width: 100%;
    border: 1px solid #e3eaf2;
    border-collapse: collapse;
    table-layout: fixed;
  }

  .feedback-info-table th,
  .feedback-info-table td {
    height: 48px;
    padding: 12px 14px;
    border: 1px solid #e3eaf2;
    color: #1f3552;
    box-sizing: border-box;
    text-align: left;
    vertical-align: middle;
  }

  .feedback-info-table th {
    width: 112px;
    background: #f2f6fb;
    color: #5a6f86;
    font-weight: 700;
    white-space: nowrap;
  }

  .feedback-info-table td {
    background: #fff;
    word-break: break-word;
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

  .feedback-disposal-card .feedback-attachments :deep(.attachment-col) {
    flex: 0 0 100%;
    max-width: 100%;
  }

  .feedback-disposal-card .feedback-attachments :deep(.attachment-item) {
    width: 100%;
    padding: 0 16px;
    box-sizing: border-box;
  }

  .feedback-disposal-card .feedback-attachments :deep(.file-name) {
    flex: 1;
    max-width: none;
    margin-right: auto;
  }

  .feedback-disposal-card .feedback-attachments :deep(.file-btn) {
    flex: none;
  }

  .feedback-text {
    min-height: 76px;
    color: #223a59;
    line-height: 28px;
    white-space: pre-wrap;
  }

  .feedback-dialog-footer {
    display: flex;
    justify-content: flex-end;
    margin: 18px -20px -18px;
    padding: 14px 20px 0;
    border-top: 1px solid #edf2f7;
  }

  .forwarded-audit-form {
    margin-top: 20px;
    padding-top: 18px;
    border-top: 1px solid #edf2f7;
  }

  .forwarded-audit-form :deep(.el-row),
  .forwarded-audit-form :deep(.el-col),
  .forwarded-audit-form :deep(.el-form-item),
  .forwarded-audit-form :deep(.el-form-item__content),
  .forwarded-audit-form :deep(.kui-form-item),
  .forwarded-audit-form :deep(.el-textarea),
  .forwarded-audit-form :deep(textarea) {
    width: 100% !important;
    max-width: 100% !important;
  }

  .forwarded-audit-form :deep(.el-col) {
    flex: 0 0 100% !important;
  }

  .workflow-card {
    flex: none;
  }

  .workflow-list {
    padding: 2px 0 2px 4px;
  }

  .workflow-item {
    position: relative;
    display: flex;
    gap: 10px;
    min-height: 66px;
  }

  .workflow-item:not(:last-child)::before {
    position: absolute;
    top: 14px;
    bottom: 2px;
    left: 4px;
    border-left: 1px dashed #d8dee8;
    content: "";
  }

  .workflow-dot {
    position: relative;
    z-index: 1;
    width: 8px;
    height: 8px;
    flex: none;
    margin-top: 4px;
    border-radius: 50%;
    background: #b6beca;
    box-shadow: 0 0 0 3px #eef1f6;
  }

  .workflow-item.done .workflow-dot {
    background: #1664ff;
    box-shadow: 0 0 0 3px #dce8ff;
  }

  .workflow-item.active .workflow-dot {
    background: #f2a51a;
    box-shadow: 0 0 0 3px #fff3d8;
  }

  .workflow-content {
    display: grid;
    gap: 5px;
    min-width: 0;
  }

  .workflow-content b {
    color: #303133;
    font-size: 14px;
    font-weight: 700;
    line-height: 18px;
  }

  .workflow-content span,
  .workflow-content em {
    color: #606266;
    font-size: 12px;
    line-height: 18px;
    font-style: normal;
  }

  .tip-card {
    flex: none;
  }

  .feedback-tip {
    padding: 16px 14px;
    border: 1px solid #f0c36e;
    border-radius: 4px;
    background: #fff4df;
    color: #c47a00;
    font-size: 13px;
    line-height: 26px;
  }

  @media (max-width: 1200px) {
    .detail-layout {
      grid-template-columns: 1fr;
      overflow: auto;
    }

    .detail-main,
    .detail-aside {
      overflow: visible;
    }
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
  :deep(.dialog-qr){
    --kui-dialog-height: 420px !important;
    --kui-dialog-max-height: calc(440px - 80px) !important;
  }
  :deep(.dialog-xf){
    --kui-dialog-height: 700px !important;
    --kui-dialog-max-height: calc(720px - 80px) !important;
  }
</style>
