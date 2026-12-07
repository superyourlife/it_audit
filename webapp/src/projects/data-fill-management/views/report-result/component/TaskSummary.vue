<template>
  <section class="task-summary" aria-label="填报任务信息">
    <div class="summary-heading">
      <h1 class="task-name">{{ taskNameText }}</h1>
      <kui-tag
        class="report-type"
        size="small"
        color="#3573f3"
        bg-color="#eef4ff"
        b-color="#eef4ff"
        >{{ reportTypeText }}</kui-tag
      >
      <span :class="['audit-status', `is-${auditStatusMeta.type}`]">
        {{ auditStatusMeta.text }}
      </span>
    </div>
    <div class="summary-meta">
      <div class="meta-item">
        <span class="meta-label">报告期</span>
        <span class="meta-value">{{ reportYearText }}</span>
      </div>
      <div class="meta-item">
        <span class="meta-label">时间要求</span>
        <span class="meta-value">{{ timeRequirementText }}</span>
      </div>
      <div class="meta-item">
        <span class="meta-label">更新时间</span>
        <span class="meta-value">{{ updateTimeText }}</span>
      </div>
    </div>
    <div class="summary-opinion">
      <span class="meta-label">审批意见</span>
      <p class="opinion-text">{{ auditOptionText }}</p>
    </div>
  </section>
</template>

<script lang="ts" setup>
  import { computed } from "vue";
  import {
    reportAuditStatusMeta,
    type ReportAuditStatusContext,
  } from "../reportStatus";

  const props = withDefaults(
    defineProps<{
      taskName?: string;
      versionType?: string;
      reportYear?: string;
      startTime?: string;
      deadlineTime?: string;
      updateTime?: string;
      status?: string;
      auditOption?: string;
      statusSource?: ReportAuditStatusContext;
    }>(),
    {
      taskName: "",
      versionType: "",
      reportYear: "",
      startTime: "",
      deadlineTime: "",
      updateTime: "",
      status: "",
      auditOption: "",
      statusSource: "history",
    },
  );

  const text = (value: unknown) => String(value ?? "").trim();
  const taskNameText = computed(() => text(props.taskName) || "—");
  const reportTypeText = computed(() =>
    props.versionType === "REALTIME" ? "主动报送" : "年度报送",
  );
  const reportYearText = computed(() => {
    const year = text(props.reportYear);
    if (!year) return "—";
    return year.endsWith("年度") ? year : `${year}年度`;
  });
  const timeRequirementText = computed(() => {
    const startTime = text(props.startTime).replace("T", " ");
    const deadlineTime = text(props.deadlineTime).replace("T", " ");
    if (!startTime && !deadlineTime) return "—";
    if (startTime && deadlineTime) return `${startTime} 至 ${deadlineTime}`;
    return startTime || deadlineTime;
  });
  const updateTimeText = computed(() => text(props.updateTime).replace("T", " ") || "—");
  const auditStatusMeta = computed(() =>
    reportAuditStatusMeta(props.status, props.statusSource),
  );
  const auditOptionText = computed(() => text(props.auditOption).slice(0, 500) || "—");
</script>

<style lang="scss" scoped>
  .task-summary {
    flex: none;
    padding: 18px 24px;
    border-bottom: 1px solid #edf1f7;
    background: #fff;
  }

  .summary-heading {
    display: flex;
    align-items: center;
    gap: 12px;
    min-width: 0;
  }

  .task-name {
    flex: 0 1 auto;
    min-width: 0;
    margin: 0;
    overflow: hidden;
    color: #17304f;
    font-size: 20px;
    font-weight: 600;
    line-height: 30px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .report-type {
    flex: none;
    white-space: nowrap;
  }

  .audit-status {
    display: inline-flex;
    flex: none;
    align-items: center;
    min-height: 24px;
    padding: 2px 9px;
    border: 1px solid var(--status-border);
    border-radius: 4px;
    background: var(--status-bg);
    color: var(--status-color);
    font-size: 12px;
    font-weight: 500;
    line-height: 18px;
  }

  .audit-status.is-pending {
    --status-color: #c07a13;
    --status-border: #f1cf93;
    --status-bg: #fff8eb;
  }

  .audit-status.is-submitted {
    --status-color: #3573f3;
    --status-border: #a8c8ff;
    --status-bg: #f6faff;
  }

  .audit-status.is-passed {
    --status-color: #28a464;
    --status-border: #b8e6ce;
    --status-bg: #f0fbf5;
  }

  .audit-status.is-rejected {
    --status-color: #d14343;
    --status-border: #f0b8b8;
    --status-bg: #fff4f4;
  }

  .audit-status.is-overdue {
    --status-color: #9b6bca;
    --status-border: #d9c3ef;
    --status-bg: #faf6fe;
  }

  .audit-status.is-sealed {
    --status-color: #606a75;
    --status-border: #cfd6df;
    --status-bg: #f6f8fa;
  }

  .summary-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 10px 42px;
    margin-top: 12px;
  }

  .meta-item {
    display: inline-flex;
    min-width: 0;
    align-items: flex-start;
    gap: 8px;
  }

  .meta-label {
    flex: none;
    color: #8995a5;
    font-size: 13px;
    line-height: 22px;
  }

  .meta-value {
    min-width: 0;
    color: #53677f;
    font-size: 13px;
    line-height: 22px;
    overflow-wrap: anywhere;
  }

  .summary-opinion {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    margin-top: 10px;
  }

  .opinion-text {
    flex: 1;
    min-width: 0;
    margin: 0;
    color: #53677f;
    font-size: 13px;
    line-height: 22px;
    overflow-wrap: anywhere;
    white-space: pre-wrap;
  }
</style>
