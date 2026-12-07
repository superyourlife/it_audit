<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="workflow-form-page" v-loading="pageLoading" element-loading-text="页面加载中">
      <div class="workflow-head">
        <div>
          <div class="workflow-breadcrumb">预警通报管理 / 流程表单</div>
          <h1>{{ notice.title || workflowTitle }}</h1>
        </div>
        <div class="workflow-status">
          <span :class="['status-pill', workflowStatusClass]">{{ workflowStatusLabel }}</span>
          <span class="node-pill">{{ workflowNodeLabel }}</span>
        </div>
      </div>

      <div class="summary-grid">
        <div class="summary-item">
          <span>业务类型</span>
          <b>{{ workflowInfo.bizType || "WARNING_NOTICE" }}</b>
        </div>
        <div class="summary-item">
          <span>业务主键</span>
          <b>{{ workflowInfo.bizKey || "-" }}</b>
        </div>
        <div class="summary-item">
          <span>流程实例</span>
          <b>{{ workflowInfo.processInstanceId || "-" }}</b>
        </div>
        <div class="summary-item">
          <span>当前节点</span>
          <b>{{ workflowNodeLabel }}</b>
        </div>
      </div>

      <kui-layout is-block>
        <kui-field title="流程信息">
          <kui-sform :model="workflowInfo" :items="workflowInfoItems" />
        </kui-field>

        <kui-field title="通报信息">
          <kui-sform :model="noticeDisplay" :items="noticeInfoItems" />
        </kui-field>

        <kui-field title="接收机构">
          <kui-table v-if="receiptRows.length" :data="receiptRows" :items="receiptItems" />
          <div v-else class="empty-line">暂无接收机构数据</div>
        </kui-field>

        <kui-field title="通报正文">
          <div class="notice-content">{{ notice.content || "-" }}</div>
        </kui-field>

        <kui-field title="通报附件">
          <attachment-list :model-value="detail.noticeAttachments" readonly />
        </kui-field>

        <kui-field title="反馈信息">
          <kui-table v-if="feedbackRows.length" :data="feedbackRows" :items="feedbackItems" />
          <div v-else class="empty-line">暂无反馈数据</div>
        </kui-field>

        <kui-field title="反馈附件">
          <attachment-list :model-value="detail.feedbackAttachments" readonly />
        </kui-field>
      </kui-layout>
    </div>
  </page-wrapper>
</template>

<script lang="ts" setup name="WarningNoticeWorkflowForm">
  import { computed, nextTick, onMounted, onUpdated, reactive, ref, watch } from "vue";
  import { useRoute } from "vue-router";
  import { formatDateTimeText, getInstitutionDetail, getRegulatorDetail, unwrapResponseData } from "../services/api";
  import { currentOrgCode } from "../services/user";
  import AttachmentList from "../components/AttachmentList.vue";
  import {
    auditStatusOptions,
    conclusionOptions,
    feedbackStatusOptions,
    noticeStatusOptions,
    noticeTypeOptions,
    optionLabel,
    readStatusOptions,
    urgencyOptions,
  } from "../constants/options";

  const route = useRoute();
  const pageLoading = ref(false);

  const detail = reactive({
    notice: {} as Record<string, any>,
    noticeAttachments: [] as any[],
    feedbackAttachments: [] as any[],
    receipts: [] as any[],
    feedbacks: [] as any[],
  });

  const workflowInfo = reactive({
    bizType: "WARNING_NOTICE",
    bizKey: "",
    noticeId: "",
    receiptId: "",
    processInstanceId: "",
    activityId: "",
    workflowStatus: "",
    workflowNode: "",
    orgCode: "",
    orgName: "",
    tenantId: "",
    formId: "",
  });

  const notice = computed(() => detail.notice || {});
  const noticeDisplay = computed(() => ({
    ...notice.value,
    publishTime: formatDateTimeText(notice.value?.publishTime),
    deadlineTime: formatDateTimeText(notice.value?.deadlineTime),
  }));
  const receiptRows = computed(() => detail.receipts || []);
  const feedbackRows = computed(() => detail.feedbacks || []);
  const workflowTitle = computed(() => {
    if (workflowInfo.orgName) {
      return `预警通报流程 - ${workflowInfo.orgName}`;
    }
    return "预警通报流程";
  });

  const workflowStatusLabel = computed(() => {
    const value = workflowInfo.workflowStatus;
    if (value === "COMPLETED" || value === "completed") {
      return "已完成";
    }
    if (value === "RUNNING" || value === "running") {
      return "运行中";
    }
    return value || "运行中";
  });

  const workflowStatusClass = computed(() => {
    const value = String(workflowInfo.workflowStatus || "").toUpperCase();
    if (value === "COMPLETED") {
      return "completed";
    }
    return "running";
  });

  const workflowNodeOptions = [
    { label: "机构处理", value: "PROCESS" },
    { label: "监管审核", value: "AUDIT" },
    { label: "流程结束", value: "END" },
  ];

  const workflowNodeLabel = computed(() => {
    const value = workflowInfo.workflowNode;
    return optionLabel(workflowNodeOptions, value);
  });

  const workflowInfoItems = [
    { prop: "bizType", label: "流程业务类型" },
    { prop: "bizKey", label: "业务主键" },
    { prop: "receiptId", label: "接收明细ID" },
    { prop: "noticeId", label: "通报ID" },
    { prop: "processInstanceId", label: "流程实例ID" },
    { prop: "activityId", label: "当前活动ID" },
    { prop: "workflowNode", label: "业务节点", options: workflowNodeOptions },
    { prop: "tenantId", label: "租户ID" },
  ];

  const noticeInfoItems = [
    { prop: "noticeNo", label: "通报编号" },
    { prop: "title", label: "通报标题" },
    { prop: "noticeType", label: "通报类型", options: noticeTypeOptions },
    { prop: "urgencyLevel", label: "紧急程度", options: urgencyOptions },
    { prop: "status", label: "通报状态", options: noticeStatusOptions },
    { prop: "publishOrg", label: "下发单位" },
    { prop: "publishTime", label: "下发时间" },
    { prop: "deadlineTime", label: "截止时间" },
  ];

  const receiptItems = [
    { prop: "orgCode", label: "机构编码", minWidth: 150 },
    { prop: "orgName", label: "机构名称", minWidth: 200 },
    { prop: "readStatus", label: "阅读状态", options: readStatusOptions, minWidth: 100 },
    { prop: "feedbackStatus", label: "反馈状态", options: feedbackStatusOptions, minWidth: 110 },
    { prop: "auditStatus", label: "审核状态", options: auditStatusOptions, minWidth: 110 },
    { prop: "workflowNode", label: "流程节点", options: workflowNodeOptions, minWidth: 110 },
    { prop: "processInstanceId", label: "流程实例ID", minWidth: 240 },
  ];

  const feedbackItems = [
    { prop: "orgName", label: "报送机构", minWidth: 180 },
    {
      prop: "disposeConclusion",
      label: "处置结论",
      minWidth: 120,
      formatter: (row) => optionLabel(conclusionOptions, row.disposeConclusion),
    },
    { prop: "feedbackContent", label: "反馈内容", minWidth: 260 },
    { prop: "auditStatus", label: "审核状态", options: auditStatusOptions, minWidth: 110 },
    { prop: "auditOpinion", label: "审核意见", minWidth: 220 },
    { prop: "submitTime", label: "提交时间", minWidth: 170, formatter: (row) => formatDateTimeText(row.submitTime) },
    { prop: "auditTime", label: "审核时间", minWidth: 170, formatter: (row) => formatDateTimeText(row.auditTime) },
  ];

  const querySnapshot = computed(() => {
    const query = {
      ...parseHrefQuery(),
      ...normalizeRouteQuery(route.query),
    };
    return query;
  });

  const loadWorkflowForm = async () => {
    const query = querySnapshot.value;
    syncWorkflowInfo(query);
    pageLoading.value = true;
    try {
      await loadBusinessDetail(query);
      syncWorkflowInfoFromDetail();
    } finally {
      pageLoading.value = false;
      postIframeHeight();
    }
  };

  const loadBusinessDetail = async (query: Record<string, string>) => {
    resetDetail();
    assignFallbackDetail(query);
    if (workflowInfo.noticeId) {
      const res = await getRegulatorDetail(workflowInfo.noticeId);
      assignBusinessDetail(unwrapResponseData(res));
      return;
    }
    const orgCode = workflowInfo.orgCode || query.orgCode || currentOrgCode();
    if (workflowInfo.receiptId && orgCode) {
      const res = await getInstitutionDetail(workflowInfo.receiptId, orgCode);
      assignBusinessDetail(unwrapResponseData(res));
    }
  };

  const assignFallbackDetail = (query: Record<string, string>) => {
    detail.notice = {
      noticeId: workflowInfo.noticeId,
      noticeNo: query.noticeNo || "",
      title: query.title || query.processInstanceName || "",
      noticeType: query.noticeType || "",
      urgencyLevel: query.urgencyLevel || "",
      status: query.noticeStatus || "",
      publishOrg: query.publishOrg || "",
      publishTime: query.publishTime || "",
      deadlineTime: query.deadlineTime || "",
      content: query.content || "",
    };
    if (workflowInfo.receiptId || workflowInfo.orgCode || workflowInfo.orgName) {
      detail.receipts = [
        {
          receiptId: workflowInfo.receiptId,
          noticeId: workflowInfo.noticeId,
          orgCode: workflowInfo.orgCode,
          orgName: workflowInfo.orgName,
          workflowStatus: workflowInfo.workflowStatus,
          workflowNode: workflowInfo.workflowNode,
          processInstanceId: workflowInfo.processInstanceId,
        },
      ];
    }
  };

  const syncWorkflowInfo = (query: Record<string, string>) => {
    workflowInfo.bizType = firstValue(query, ["bizType", "processDefinitionKey", "solutionKey"]) || "WARNING_NOTICE";
    workflowInfo.bizKey = firstValue(query, ["bizKey", "businessKey", "receiptId"]) || "";
    workflowInfo.receiptId = firstValue(query, ["receiptId", "bizKey", "businessKey"]) || "";
    workflowInfo.noticeId = firstValue(query, ["noticeId"]) || "";
    workflowInfo.processInstanceId = firstValue(query, ["processInstanceId", "procInstId"]) || "";
    workflowInfo.activityId = firstValue(query, ["activityId", "taskDefinitionKey"]) || "";
    workflowInfo.workflowStatus = firstValue(query, ["workflowStatus", "status"]) || "";
    workflowInfo.workflowNode = firstValue(query, ["workflowNode"]) || "";
    workflowInfo.orgCode = firstValue(query, ["orgCode"]) || "";
    workflowInfo.orgName = firstValue(query, ["orgName"]) || "";
    workflowInfo.tenantId = firstValue(query, ["tenantId"]) || "";
    workflowInfo.formId = firstValue(query, ["formId"]) || "";
  };

  const syncWorkflowInfoFromDetail = () => {
    const receipt = receiptRows.value.find((item) => item.receiptId === workflowInfo.receiptId) || receiptRows.value[0] || {};
    if (!workflowInfo.noticeId) {
      workflowInfo.noticeId = receipt.noticeId || notice.value.noticeId || "";
    }
    if (!workflowInfo.bizKey) {
      workflowInfo.bizKey = workflowInfo.receiptId || receipt.receiptId || "";
    }
    if (!workflowInfo.receiptId) {
      workflowInfo.receiptId = receipt.receiptId || "";
    }
    if (!workflowInfo.processInstanceId) {
      workflowInfo.processInstanceId = receipt.processInstanceId || "";
    }
    if (!workflowInfo.workflowStatus) {
      workflowInfo.workflowStatus = receipt.workflowStatus || "";
    }
    if (!workflowInfo.workflowNode) {
      workflowInfo.workflowNode = receipt.workflowNode || "";
    }
    if (!workflowInfo.orgCode) {
      workflowInfo.orgCode = receipt.orgCode || "";
    }
    if (!workflowInfo.orgName) {
      workflowInfo.orgName = receipt.orgName || "";
    }
  };

  const assignDetail = (payload: Record<string, any> = {}) => {
    Object.assign(detail, {
      notice: {},
      noticeAttachments: [],
      feedbackAttachments: [],
      receipts: [],
      feedbacks: [],
      ...payload,
    });
  };

  const assignBusinessDetail = (payload: Record<string, any> = {}) => {
    if (!hasBusinessDetail(payload)) {
      return;
    }
    Object.assign(detail, {
      notice: {
        ...detail.notice,
        ...(payload.notice || {}),
      },
      noticeAttachments: payload.noticeAttachments || detail.noticeAttachments || [],
      feedbackAttachments: payload.feedbackAttachments || detail.feedbackAttachments || [],
      receipts: payload.receipts?.length ? payload.receipts : detail.receipts || [],
      feedbacks: payload.feedbacks?.length ? payload.feedbacks : detail.feedbacks || [],
    });
  };

  const hasBusinessDetail = (payload: Record<string, any> = {}) => {
    return Boolean(
      payload.notice
      || payload.noticeAttachments?.length
      || payload.feedbackAttachments?.length
      || payload.receipts?.length
      || payload.feedbacks?.length,
    );
  };

  const resetDetail = () => {
    assignDetail();
  };

  const normalizeRouteQuery = (query: Record<string, any>) => {
    return Object.keys(query).reduce((map, key) => {
      const value = query[key];
      map[key] = Array.isArray(value) ? String(value[0] || "") : String(value || "");
      return map;
    }, {} as Record<string, string>);
  };

  const parseHrefQuery = () => {
    const result: Record<string, string> = {};
    const href = window.location.href;
    const queryParts: string[] = [];
    const searchIndex = href.indexOf("?");
    if (searchIndex >= 0) {
      queryParts.push(href.substring(searchIndex + 1).split("#")[0]);
    }
    const hashQueryIndex = href.indexOf("?", href.indexOf("#"));
    if (hashQueryIndex >= 0) {
      queryParts.push(href.substring(hashQueryIndex + 1));
    }
    queryParts.forEach((part) => {
      new URLSearchParams(part).forEach((value, key) => {
        if (value && result[key] === undefined) {
          result[key] = value;
        }
      });
    });
    return result;
  };

  const firstValue = (query: Record<string, string>, keys: string[]) => {
    for (const key of keys) {
      if (query[key]) {
        return query[key];
      }
    }
    return "";
  };

  const postIframeHeight = async () => {
    await nextTick();
    const height = Math.max(
      document.documentElement.scrollHeight,
      document.body.scrollHeight,
      640,
    );
    window.parent?.postMessage(
      {
        height,
        url: window.location.hash || window.location.pathname,
      },
      "*",
    );
  };

  onMounted(loadWorkflowForm);
  onUpdated(postIframeHeight);
  watch(() => route.fullPath, loadWorkflowForm);
</script>

<style lang="scss" scoped>
  .workflow-form-page {
    min-height: 100%;
    padding: 16px;
    background: #eff3fa;
  }

  .workflow-head {
    display: flex;
    justify-content: space-between;
    gap: 16px;
    align-items: flex-start;
    margin-bottom: 14px;
  }

  .workflow-breadcrumb {
    margin-bottom: 6px;
    color: #6b7280;
    font-size: 13px;
  }

  .workflow-head h1 {
    margin: 0;
    color: #1f2937;
    font-size: 22px;
    font-weight: 700;
    line-height: 30px;
  }

  .workflow-status {
    display: flex;
    flex-wrap: wrap;
    justify-content: flex-end;
    gap: 8px;
  }

  .status-pill,
  .node-pill {
    display: inline-flex;
    align-items: center;
    min-height: 28px;
    padding: 0 10px;
    border-radius: 4px;
    font-size: 13px;
    font-weight: 700;
    white-space: nowrap;
  }

  .status-pill.running {
    background: #eef4ff;
    color: #2454d6;
  }

  .status-pill.completed {
    background: #eaf8ef;
    color: #20945a;
  }

  .node-pill {
    background: #f1f5f9;
    color: #475569;
  }

  .summary-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 12px;
    margin-bottom: 14px;
  }

  .summary-item {
    min-height: 74px;
    padding: 12px;
    border: 1px solid #e5e7eb;
    border-radius: 6px;
    background: #fff;
  }

  .summary-item span {
    display: block;
    margin-bottom: 8px;
    color: #60758f;
    font-size: 12px;
  }

  .summary-item b {
    display: block;
    overflow: hidden;
    color: #1f2937;
    font-size: 15px;
    line-height: 22px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .notice-content {
    min-height: 120px;
    color: #1f2937;
    line-height: 24px;
    white-space: pre-wrap;
  }

  .empty-line {
    color: #909399;
    line-height: 32px;
  }

  @media (max-width: 1200px) {
    .summary-grid {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
  }

  @media (max-width: 760px) {
    .workflow-head {
      flex-direction: column;
    }

    .workflow-status {
      justify-content: flex-start;
    }

    .summary-grid {
      grid-template-columns: 1fr;
    }
  }
</style>
