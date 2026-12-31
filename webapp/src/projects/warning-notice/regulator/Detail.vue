<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div v-loading="loading" class="wn-page">
      <header class="wn-head">
        <h1>通报详情</h1>
        <div v-if="detail" class="wn-actions">
          <el-button @click="back">返回列表</el-button>
          <el-button v-if="detail.auditable" type="primary" @click="openAudit">审核</el-button>
          <el-button v-if="canEdit" type="primary" @click="openForm({ noticeId: notice.noticeId })"
            >编辑</el-button
          >
          <el-button
            v-if="detail.reissuable"
            type="primary"
            @click="openForm({ sourceId: notice.noticeId })"
            >再次下发</el-button
          >
          <el-button v-if="canClose" @click="withdraw">撤回</el-button>
          <el-button v-if="canClose" type="danger" plain @click="archive">关闭流程</el-button>
          <el-button @click="openForm({ copyId: notice.noticeId })">复制此通报</el-button>
          <el-button v-if="isSent" :loading="exporting" @click="exportAll">导出通报详情</el-button>
        </div>
      </header>

      <template v-if="detail">
        <div class="wn-layout">
          <main>
            <section class="wn-card">
              <div class="wn-title"><span>通报信息</span></div>
              <info-grid :items="infoItems" />
            </section>

            <section v-if="related.length" class="wn-card">
              <div class="wn-title"><span>下发流水</span></div>
              <el-table :data="related" row-key="noticeId">
                <el-table-column label="关系" width="110">
                  <template #default="{ row }">{{ row.relation }}</template>
                </el-table-column>
                <el-table-column label="通报编号" min-width="185">
                  <template #default="{ row }">
                    <button
                      v-if="row.viewable"
                      type="button"
                      class="wn-link"
                      @click="openNotice(row.noticeId)"
                      >{{ row.noticeNo }}</button
                    >
                    <span v-else>{{ row.noticeNo }}</span>
                  </template>
                </el-table-column>
                <el-table-column
                  prop="title"
                  label="通报标题"
                  min-width="200"
                  show-overflow-tooltip
                />
                <el-table-column prop="publisherName" label="下发单位" min-width="110" />
                <el-table-column label="状态" width="120">
                  <template #default="{ row }"
                    ><notice-tag kind="notice" :value="row.noticeStatus"
                  /></template>
                </el-table-column>
                <el-table-column label="进度" min-width="150">
                  <template #default="{ row }"
                    >完成 {{ row.doneCount || 0 }}/{{ row.targetOrgCount || 0 }} 家</template
                  >
                </el-table-column>
                <el-table-column label="下发时间" min-width="150">
                  <template #default="{ row }">{{ formatMinute(row.publishTime) }}</template>
                </el-table-column>
              </el-table>
            </section>

            <section class="wn-card">
              <div class="wn-title"><span>通报正文</span></div>
              <rich-content :content="notice.content" />
            </section>

            <section v-if="form" class="wn-card">
              <div class="wn-title"
                ><span>在线填报表单</span>
                <span class="wn-hint"
                  >{{ form.fields.length }} 个字段{{ form.multiple ? "，可填多条明细" : "" }}</span
                ></div
              >
              <el-table :data="form.fields" size="small" max-height="320">
                <el-table-column prop="label" label="填报项名称" min-width="140" />
                <el-table-column prop="instruction" label="填报说明" min-width="220" />
                <el-table-column label="字段类型" width="100">
                  <template #default="{ row }">{{ fieldTypes[row.type] }}</template>
                </el-table-column>
                <el-table-column label="是否必填" width="90">
                  <template #default="{ row }">{{ row.required ? "必填" : "选填" }}</template>
                </el-table-column>
              </el-table>
            </section>

            <section class="wn-card">
              <div class="wn-title"><span>附件</span></div>
              <attachment-list :model-value="detail.noticeAttachments" readonly />
            </section>
          </main>

          <aside>
            <section class="wn-card">
              <div class="wn-title"><span>状态记录</span></div>
              <timeline :items="timelineItems" />
            </section>
            <section v-if="isSent" class="wn-card">
              <div class="wn-title"><span>进度分布</span></div>
              <div v-for="[label, count] in progressRows" :key="label" class="progress-row">
                <span>{{ label }}</span>
                <el-progress :percentage="percent(count)" :show-text="false" :stroke-width="8" />
                <span>{{ count }} 家</span>
              </div>
            </section>
            <section v-if="canUrge" class="wn-card">
              <div class="wn-title"><span>快捷操作</span></div>
              <el-button class="block-button" :loading="urging" @click="urgeAll"
                >批量催办未反馈机构</el-button
              >
              <p class="wn-hint">同一家机构每天最多催办一次。</p>
            </section>
          </aside>
        </div>

        <receipt-panel
          v-if="isSent"
          ref="receiptPanel"
          :key="notice.noticeId"
          :notice="notice"
          :manageable="detail.manageable"
          @changed="load"
        />
        <section v-else class="wn-card">
          <div class="wn-title"><span>下发对象</span></div>
          <p class="org-names">{{ orgNames(notice.targetJson) || "尚未选择" }}</p>
        </section>
        <section v-if="isSent && detail.ccs?.length" class="wn-card">
          <div class="wn-title"><span>抄送查阅记录</span></div>
          <el-table :data="detail.ccs" size="small" max-height="360">
            <el-table-column prop="targetName" label="抄送对象" min-width="200" />
            <el-table-column label="阅读状态" width="100">
              <template #default="{ row }"
                ><notice-tag kind="read" :value="row.readTime ? 'READ' : 'UNREAD'"
              /></template>
            </el-table-column>
            <el-table-column label="阅读时间" min-width="150">
              <template #default="{ row }">{{ formatMinute(row.readTime) }}</template>
            </el-table-column>
            <el-table-column label="已读联系人" min-width="110">
              <template #default="{ row }">{{ row.readUserName || "--" }}</template>
            </el-table-column>
            <el-table-column label="已读联系电话" min-width="130">
              <template #default="{ row }">{{ row.readUserPhone || "--" }}</template>
            </el-table-column>
          </el-table>
        </section>
      </template>
    </div>

    <el-dialog v-model="auditVisible" title="科技司审核" width="520px" append-to-body>
      <el-radio-group v-model="audit.result">
        <el-radio value="PASS">审核通过，立即下发</el-radio>
        <el-radio value="REJECT">驳回</el-radio>
      </el-radio-group>
      <el-input
        v-model="audit.opinion"
        class="audit-opinion"
        type="textarea"
        :rows="4"
        maxlength="1000"
        show-word-limit
        :placeholder="audit.result === 'REJECT' ? '请填写驳回原因' : '审核意见，选填'"
      />
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button
          type="primary"
          :disabled="!audit.result"
          :loading="audit.busy"
          @click="submitAudit"
          >确认</el-button
        >
      </template>
    </el-dialog>
  </page-wrapper>
</template>

<script lang="ts" setup name="WarningNoticeRegulatorDetail">
  import { computed, reactive, ref } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { ElMessage } from "element-plus";
  import AttachmentList from "../components/AttachmentList.vue";
  import InfoGrid, { type InfoItem } from "../components/InfoGrid.vue";
  import NoticeTag from "../components/NoticeTag.vue";
  import ReceiptPanel from "../components/ReceiptPanel.vue";
  import RichContent from "../components/RichContent.vue";
  import Timeline, { type TimelineItem } from "../components/Timeline.vue";
  import { deadlineText, feedbackRequiredOptions, optionLabel } from "../constants/options";
  import { fieldTypes, type NoticeForm } from "../custom-form/types";
  import { useReturn, useRouteLoad } from "../hooks/useNoticePage";
  import {
    auditNotice,
    exportNotice,
    formatMinute,
    getNoticeDetail,
    getProfile,
  } from "../services/api";
  import type { Org, Profile } from "../types";
  import { confirmArchive, confirmWithdraw, urge } from "./actions";

  const PATH = "/warning-notice/regulator/Detail";
  const route = useRoute();
  const router = useRouter();
  const loading = ref(false);
  const exporting = ref(false);
  const urging = ref(false);
  const profile = ref<Profile>({});
  const detail = ref<any>();
  const receiptPanel = ref<InstanceType<typeof ReceiptPanel>>();
  const auditVisible = ref(false);
  const audit = reactive({ result: "", opinion: "", busy: false });

  const notice = computed(() => detail.value?.notice || {});
  const progress = computed(() => detail.value?.progress || {});
  const isLive = computed(() => ["PUBLISHED", "COMPLETED"].includes(notice.value.noticeStatus));
  const isSent = computed(() => isLive.value || notice.value.noticeStatus === "ARCHIVED");
  const canEdit = computed(
    () =>
      detail.value?.manageable && ["DRAFT", "AUDIT_REJECTED"].includes(notice.value.noticeStatus),
  );
  /** 撤回、关闭流程只能由下发单位在证联网操作。 */
  const canClose = computed(
    () => isLive.value && detail.value?.manageable && profile.value.mainSite,
  );
  const needsFeedback = computed(() => notice.value.feedbackRequired === "REQUIRED");
  const canUrge = computed(
    () =>
      detail.value?.manageable &&
      needsFeedback.value &&
      notice.value.noticeStatus === "PUBLISHED" &&
      progress.value.feedbackCount < progress.value.targetOrgCount,
  );
  const form = computed<NoticeForm | undefined>(() =>
    notice.value.customFormJson ? JSON.parse(notice.value.customFormJson) : undefined,
  );

  const orgNames = (json?: string) =>
    json ? (JSON.parse(json) as Org[]).map((org) => org.orgName).join("、") : "";
  const yesNo = (value?: string) => (value === "1" ? "是" : "否");

  const progressText = computed(() => {
    const p = progress.value;
    const read = `已读 ${p.readCount || 0}/${p.targetOrgCount || 0}`;
    if (!needsFeedback.value) return read;
    const parts = [
      read,
      `已反馈 ${p.feedbackCount || 0}/${p.targetOrgCount || 0}`,
      `逾期 ${p.overdueCount || 0}`,
    ];
    if (notice.value.feedbackAuditRequired === "1") parts.push(`待审核 ${p.reviewCount || 0}`);
    return parts.join(" · ");
  });

  const infoItems = computed<InfoItem[]>(() => {
    const n = notice.value;
    const reminds = ["下发后 24 小时提醒未读"];
    const nodes = needsFeedback.value ? String(n.remindNodes || "") : "";
    if (nodes.includes("BEFORE_24H")) reminds.push("截止前 24 小时提醒未反馈");
    if (nodes.includes("BEFORE_1H")) reminds.push("截止前 1 小时提醒未反馈");
    return [
      { label: "通报编号", value: n.noticeNo },
      { label: "通报标题", value: n.title },
      { label: "通报类型", value: n.noticeType, tag: "type" },
      { label: "下发时间", value: formatMinute(n.publishTime) },
      { label: "预警等级", value: n.urgencyLevel, tag: "level" },
      { label: "截止时间", value: deadlineText(n, formatMinute) },
      {
        label: "是否要求机构反馈",
        value: optionLabel(feedbackRequiredOptions, n.feedbackRequired),
      },
      { label: "下发单位", value: detail.value.publisherName },
      { label: "是否审核机构反馈", value: yesNo(n.feedbackAuditRequired) },
      { label: "是否需要科技司审核", value: yesNo(n.techAuditRequired) },
      { label: "通报状态", value: n.noticeStatus, tag: "notice" },
      { label: "下发机构", value: `${n.targetOrgCount || 0} 家` },
      ...(isSent.value ? [{ label: "状态进度", value: progressText.value }] : []),
      { label: "抄送对象", value: orgNames(n.ccJson) },
      { label: "提醒", value: reminds.join("；"), wide: true },
    ];
  });

  const related = computed(() => {
    const rows: any[] = [];
    const names: Record<string, string> = { REISSUE: "再次下发", FORWARD: "证监局转发" };
    // 证监局只能打开本单位的通报
    const units = profile.value.units || [];
    const viewable = (row: any) =>
      units.includes(row.publisherUnit) || !units[0]?.startsWith("ZJJ_");
    if (detail.value?.source)
      rows.push({
        ...detail.value.source,
        relation: "首次下发",
        viewable: viewable(detail.value.source),
      });
    for (const item of detail.value?.children || [])
      rows.push({
        ...item,
        relation: names[item.sourceType] || "--",
        viewable: item.noticeStatus !== "DRAFT" && viewable(item),
      });
    return rows;
  });

  const timelineItems = computed<TimelineItem[]>(() => {
    const n = notice.value;
    const list: TimelineItem[] = [
      {
        title: "通报创建",
        text: `${n.dataSource === "HUAQING" ? "华清推送" : n.createdUserName || "--"}\n${formatMinute(n.createdAt)}`,
        done: true,
      },
    ];
    for (const item of [...(detail.value.audits || [])].reverse())
      list.push({
        title: item.auditResult === "PASS" ? "科技司审核通过" : "科技司驳回",
        text: [
          `${item.auditorAgencyName || "--"}\n${formatMinute(item.auditTime)}`,
          item.auditOpinion,
        ]
          .filter(Boolean)
          .join("\n"),
        done: true,
      });
    if (n.noticeStatus === "PENDING_AUDIT") list.push({ title: "等待科技司审核", done: false });
    if (!isSent.value) return list;
    list.push({
      title: `下发至 ${n.targetOrgCount || 0} 家机构`,
      text: formatMinute(n.publishTime),
      done: true,
    });
    if (n.completedAt)
      list.push({ title: "全部完成", text: formatMinute(n.completedAt), done: true });
    else if (n.noticeStatus !== "ARCHIVED")
      list.push({ title: "机构办理中", text: progressText.value, done: false });
    if (n.archivedAt)
      list.push({
        title: n.archiveType === "AUTO" ? "满 30 天自动归档" : "关闭流程",
        text: [n.archivedBy, formatMinute(n.archivedAt)].filter(Boolean).join("\n"),
        done: true,
      });
    return list;
  });

  const progressRows = computed<[string, number][]>(() => {
    const p = progress.value;
    const total = p.targetOrgCount || 0;
    const rows: [string, number][] = [
      ["已读", p.readCount || 0],
      ["未读", total - (p.readCount || 0)],
    ];
    if (!needsFeedback.value) return rows;
    rows.push(
      ["已反馈", p.feedbackCount || 0],
      ["未反馈", total - (p.feedbackCount || 0)],
      ["逾期", p.overdueCount || 0],
    );
    if (notice.value.feedbackAuditRequired === "1") rows.push(["待审核", p.reviewCount || 0]);
    return rows;
  });
  const percent = (count: number) =>
    progress.value.targetOrgCount ? Math.round((count / progress.value.targetOrgCount) * 100) : 0;

  async function load() {
    const noticeId = String(route.query.noticeId || "");
    if (!noticeId) return;
    loading.value = true;
    try {
      const [identity, data] = await Promise.all([getProfile(), getNoticeDetail(noticeId)]);
      profile.value = identity;
      detail.value = data;
    } finally {
      loading.value = false;
    }
  }
  useRouteLoad(PATH, load, () => true);
  const back = useReturn("/warning-notice/regulator/List");

  const openForm = (query: Record<string, string>) =>
    router.push({ path: "/warning-notice/regulator/Form", query });
  const openNotice = (noticeId: string) => router.push({ path: PATH, query: { noticeId } });

  function openAudit() {
    Object.assign(audit, { result: "", opinion: "" });
    auditVisible.value = true;
  }

  async function submitAudit() {
    const opinion = audit.opinion.trim();
    if (audit.result === "REJECT" && !opinion) {
      ElMessage.warning("请填写驳回原因");
      return;
    }
    audit.busy = true;
    try {
      await auditNotice(notice.value.noticeId, audit.result, opinion);
      ElMessage.success(audit.result === "PASS" ? "审核通过，通报已下发" : "已驳回");
      auditVisible.value = false;
      await load();
    } finally {
      audit.busy = false;
    }
  }

  async function withdraw() {
    if (await confirmWithdraw(notice.value.noticeId)) await load();
  }

  async function archive() {
    const unfinished = (progress.value.targetOrgCount || 0) - (progress.value.doneCount || 0);
    if (await confirmArchive(notice.value.noticeId, unfinished)) await load();
  }

  async function urgeAll() {
    urging.value = true;
    try {
      await urge(notice.value.noticeId);
      receiptPanel.value?.reload();
    } finally {
      urging.value = false;
    }
  }

  async function exportAll() {
    exporting.value = true;
    try {
      await exportNotice(notice.value.noticeId);
    } finally {
      exporting.value = false;
    }
  }
</script>

<style lang="scss" scoped>
  @import "../styles/notice.scss";

  .progress-row {
    display: grid;
    grid-template-columns: 52px minmax(0, 1fr) 56px;
    gap: 10px;
    align-items: center;
    line-height: 30px;

    > span:last-child {
      color: #303133;
      text-align: right;
    }
  }

  .block-button {
    width: 100%;
  }

  .org-names {
    max-height: 200px;
    margin: 0;
    overflow: auto;
    line-height: 24px;
  }

  .audit-opinion {
    margin-top: 12px;
  }
</style>
