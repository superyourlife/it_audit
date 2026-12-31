<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div v-loading="loading" class="wn-page">
      <header class="wn-head">
        <h1>通报详情</h1>
        <div v-if="detail" class="wn-actions">
          <el-button @click="back">返回列表</el-button>
          <el-button v-if="isMine && detail.forwardable" @click="forwardVisible = true"
            >转发给本辖区机构</el-button
          >
          <template v-if="editable">
            <el-button :loading="saving" :disabled="submitting" @click="saveDraft"
              >保存草稿</el-button
            >
            <el-button type="primary" :disabled="saving" :loading="submitting" @click="submit"
              >提交反馈</el-button
            >
          </template>
        </div>
      </header>

      <div v-if="detail" :key="route.fullPath" :class="{ 'wn-layout': receipt }">
        <main>
          <section class="wn-card">
            <div class="wn-title"><span>通报信息</span></div>
            <info-grid :items="infoItems" />
          </section>
          <section class="wn-card">
            <div class="wn-title"><span>通报正文</span></div>
            <rich-content :content="notice.content" />
          </section>
          <section class="wn-card">
            <div class="wn-title"><span>附件</span></div>
            <attachment-list :model-value="detail.noticeAttachments" readonly />
          </section>

          <section v-if="editable" class="wn-card">
            <div class="wn-title"
              ><span>处置反馈</span><notice-tag kind="receipt" :value="receipt.feedbackStatus"
            /></div>
            <p v-if="receipt.feedbackStatus === 'REJECT'" class="reject"
              >下发单位驳回了上次的反馈：{{ receipt.auditOpinion || "没有填写原因" }}</p
            >
            <feedback-form
              ref="feedbackForm"
              :receipt="receipt"
              :notice-type="notice.noticeType"
              :form="form"
              :attachments="detail.feedbackAttachments"
              :profile="profile"
            />
          </section>
          <section v-else-if="receipt?.submitTime" class="wn-card">
            <div class="wn-title"
              ><span>{{ isMine ? "处置反馈" : `${receipt.orgName} 的反馈` }}</span
              ><notice-tag kind="receipt" :value="receipt.feedbackStatus"
            /></div>
            <feedback-view
              :feedback="receipt"
              :notice-type="notice.noticeType"
              :form="form"
              :attachments="detail.feedbackAttachments"
            />
          </section>

          <section v-if="detail.forwards?.length" class="wn-card">
            <div class="wn-title"><span>转发记录</span></div>
            <el-table :data="detail.forwards" row-key="noticeId">
              <el-table-column label="通报编号" min-width="185">
                <template #default="{ row }">
                  <button type="button" class="wn-link" @click="openForward(row.noticeId)">{{
                    row.noticeNo
                  }}</button>
                </template>
              </el-table-column>
              <el-table-column label="转发时间" min-width="150">
                <template #default="{ row }">{{ formatMinute(row.publishTime) }}</template>
              </el-table-column>
              <el-table-column label="转发机构" width="100">
                <template #default="{ row }">{{ row.targetOrgCount || 0 }} 家</template>
              </el-table-column>
              <el-table-column label="完成" width="110">
                <template #default="{ row }"
                  >{{ row.doneCount || 0 }}/{{ row.targetOrgCount || 0 }} 家</template
                >
              </el-table-column>
              <el-table-column label="状态" min-width="110">
                <template #default="{ row }"
                  ><notice-tag kind="notice" :value="row.noticeStatus"
                /></template>
              </el-table-column>
            </el-table>
            <p class="wn-hint">点击编号查看各机构的反馈，并进行审核、催办。</p>
          </section>
        </main>

        <aside v-if="receipt">
          <section class="wn-card">
            <div class="wn-title"><span>办理流程</span></div>
            <timeline :items="steps" />
          </section>
          <section v-if="detail.events?.length" class="wn-card">
            <div class="wn-title"><span>历次提交和审核</span></div>
            <event-list :events="detail.events" :notice-type="notice.noticeType" :form="form" />
          </section>
          <section v-if="editable && tip" class="wn-card">
            <div class="wn-title"><span>反馈提示</span></div>
            <p class="tip">{{ tip }}</p>
          </section>
        </aside>
      </div>
    </div>

    <forward-dialog
      v-if="isMine && detail?.forwardable"
      v-model="forwardVisible"
      :notice-id="notice.noticeId"
      :forwards="detail.forwards || []"
      @done="load"
    />
  </page-wrapper>
</template>

<script lang="ts" setup name="WarningNoticeInstitutionDetail">
  import { computed, ref } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { ElMessage, ElMessageBox } from "element-plus";
  import AttachmentList from "../components/AttachmentList.vue";
  import EventList from "../components/EventList.vue";
  import FeedbackView from "../components/FeedbackView.vue";
  import InfoGrid, { type InfoItem } from "../components/InfoGrid.vue";
  import NoticeTag from "../components/NoticeTag.vue";
  import RichContent from "../components/RichContent.vue";
  import Timeline, { type TimelineItem } from "../components/Timeline.vue";
  import FeedbackForm from "./FeedbackForm.vue";
  import ForwardDialog from "./ForwardDialog.vue";
  import {
    canHandle,
    conclusionOptions,
    deadlineText,
    optionLabel,
    receiverNoticeType,
  } from "../constants/options";
  import type { NoticeForm } from "../custom-form/types";
  import { useReturn, useRouteLoad } from "../hooks/useNoticePage";
  import {
    formatMinute,
    getCcDetail,
    getInstitutionDetail,
    getOpinionDetail,
    getProfile,
    saveFeedbackDraft,
    submitFeedback,
  } from "../services/api";
  import type { Profile } from "../types";

  const LIST = "/warning-notice/institution/NoticeList";
  const route = useRoute();
  const router = useRouter();
  const loading = ref(false);
  const saving = ref(false);
  const submitting = ref(false);
  const forwardVisible = ref(false);
  const profile = ref<Profile>({});
  const detail = ref<any>();
  const revision = ref(0);
  const feedbackForm = ref<InstanceType<typeof FeedbackForm>>();

  const notice = computed(() => detail.value?.notice || {});
  /** 抄送查阅时没有回执。 */
  const receipt = computed(() => detail.value?.receipt);
  /** 本单位收到的通报；另外两种是抄送查阅、审核意见查阅，只能看。 */
  const isMine = computed(() => Boolean(route.query.receiptId));
  const editable = computed(
    () =>
      isMine.value && Boolean(receipt.value) && canHandle({ ...notice.value, ...receipt.value }),
  );
  const form = computed<NoticeForm | undefined>(() =>
    notice.value.customFormJson ? JSON.parse(notice.value.customFormJson) : undefined,
  );

  const infoItems = computed<InfoItem[]>(() => {
    const n = notice.value;
    const r = receipt.value;
    const items: InfoItem[] = [
      { label: "通报编号", value: n.noticeNo },
      { label: "通报标题", value: n.title },
      { label: "通报类型", value: receiverNoticeType(n.noticeType), tag: "type" },
      { label: "预警等级", value: n.urgencyLevel, tag: "level" },
      { label: "下发时间", value: formatMinute(n.publishTime) },
      { label: "截止时间", value: deadlineText(n, formatMinute) },
      { label: "下发单位", value: detail.value.publisherName },
    ];
    if (r)
      items.push(
        { label: isMine.value ? "办理状态" : "反馈状态", value: r.feedbackStatus, tag: "receipt" },
        { label: "阅读状态", value: r.readTime ? "READ" : "UNREAD", tag: "read" },
      );
    if (r?.auditOpinion) items.push({ label: "审核意见", value: r.auditOpinion, wide: true });
    return items;
  });

  const steps = computed<TimelineItem[]>(() => {
    const n = notice.value;
    const r = receipt.value;
    const list: TimelineItem[] = [
      { title: "通报已下发", text: formatMinute(n.publishTime), done: true },
      r.readTime
        ? {
            title: "已读",
            text: [r.readUserName, formatMinute(r.readTime)].filter(Boolean).join("\n"),
            done: true,
          }
        : { title: "等待阅读", done: false },
    ];
    if (n.feedbackRequired !== "REQUIRED") {
      if (r.feedbackStatus === "ARCHIVED") list.push({ title: "通报已归档", done: true });
      return list;
    }
    if (r.submitTime)
      list.push({
        title: "提交反馈",
        text: [r.contactName, formatMinute(r.submitTime)].filter(Boolean).join("\n"),
        done: true,
      });
    const next: Record<string, string> = {
      PENDING: "等待提交反馈",
      OVERDUE: "已逾期，仍可提交反馈",
      REJECT: "被驳回，等待重新提交",
      REVIEW: "等待下发单位审核",
    };
    if (next[r.feedbackStatus]) list.push({ title: next[r.feedbackStatus], done: false });
    if (r.doneTime) list.push({ title: "已完成", text: formatMinute(r.doneTime), done: true });
    if (r.feedbackStatus === "ARCHIVED") list.push({ title: "通报已归档", done: true });
    return list;
  });

  const tip = computed(() => {
    const parts: string[] = [];
    if (notice.value.feedbackAuditRequired === "1")
      parts.push("提交后由下发单位审核，审核通过后完成。");
    if (form.value?.multiple) parts.push("在线填报表单可以填写多条明细。");
    return parts.join("");
  });

  async function load() {
    const { receiptId, ccNoticeId, opinionId } = route.query;
    if (!receiptId && !ccNoticeId && !opinionId) return;
    loading.value = true;
    try {
      let request: Promise<any>;
      if (receiptId) request = getInstitutionDetail(String(receiptId));
      else if (ccNoticeId) request = getCcDetail(String(ccNoticeId));
      else request = getOpinionDetail(String(opinionId));
      const [identity, data] = await Promise.all([getProfile(), request]);
      profile.value = identity;
      detail.value = data;
      revision.value = data.receipt?.customRevision || 0;
    } finally {
      loading.value = false;
    }
  }
  useRouteLoad("/warning-notice/institution/Detail", load, () => !editable.value);
  const back = useReturn(LIST);

  async function saveDraft() {
    if (!feedbackForm.value) return;
    saving.value = true;
    try {
      await saveFeedbackDraft(feedbackForm.value.payload(revision.value));
      // 后端每保存一次版本加一
      revision.value += 1;
      ElMessage.success("草稿已保存");
    } finally {
      saving.value = false;
    }
  }

  async function submit() {
    const view = feedbackForm.value;
    if (!view) return;
    const problem = view.problem();
    if (problem) {
      ElMessage.warning(problem);
      return;
    }
    const conclusion = view.model.disposeConclusion;
    const missing = [
      profile.value.contactName ? "" : "姓名",
      profile.value.contactPhone ? "" : "手机号",
    ].filter(Boolean);
    const message = [
      conclusion &&
        `反馈结论：${optionLabel(conclusionOptions(notice.value.noticeType), conclusion)}。`,
      missing.length && `当前账号没有维护${missing.join("和")}，提交后对应的栏目为空。`,
      "提交后不能修改，确认提交？",
    ]
      .filter(Boolean)
      .join("");
    const yes = await ElMessageBox.confirm(message, "提交反馈", {
      type: missing.length ? "warning" : "info",
      confirmButtonText: "确认提交",
    }).then(
      () => true,
      () => false,
    );
    if (!yes) return;
    submitting.value = true;
    try {
      await submitFeedback(view.payload(revision.value));
      ElMessage.success("反馈已提交");
      await load();
    } finally {
      submitting.value = false;
    }
  }

  const openForward = (noticeId: string) =>
    router.push({
      path: "/warning-notice/regulator/Detail",
      query: { noticeId, returnPath: route.fullPath },
    });
</script>

<style lang="scss" scoped>
  @import "../styles/notice.scss";

  .reject {
    margin: 0 0 14px;
    padding: 10px 14px;
    border-radius: 4px;
    background: #feecec;
    color: #b32a2f;
    overflow-wrap: anywhere;
    white-space: pre-wrap;
  }

  .tip {
    margin: 0;
    line-height: 22px;
  }
</style>
