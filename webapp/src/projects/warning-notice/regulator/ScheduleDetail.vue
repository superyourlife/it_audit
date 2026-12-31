<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div v-loading="loading" class="wn-page">
      <header class="wn-head">
        <h1>定时任务详情</h1>
        <div v-if="detail" class="wn-actions">
          <el-button @click="back">返回任务列表</el-button>
          <template v-if="detail.schedule.status === 'ACTIVE'">
            <el-button type="primary" @click="edit">编辑</el-button>
            <el-button type="danger" plain @click="terminate">终止</el-button>
          </template>
        </div>
      </header>

      <div v-if="detail" class="wn-layout">
        <main>
          <section class="wn-card">
            <div class="wn-title"><span>任务信息</span></div>
            <info-grid :items="infoItems" />
          </section>
          <section class="wn-card">
            <div class="wn-title"><span>通报正文</span></div>
            <rich-content :content="detail.notice.content" />
          </section>
          <section class="wn-card">
            <div class="wn-title"><span>附件</span></div>
            <attachment-list :model-value="detail.attachments" readonly />
          </section>
          <section class="wn-card">
            <div class="wn-title"><span>已生成的通报</span></div>
            <el-table :data="detail.runs" max-height="420" row-key="noticeId">
              <el-table-column label="通报编号" min-width="185">
                <template #default="{ row }">
                  <button type="button" class="wn-link" @click="openNotice(row.noticeId)">{{
                    row.noticeNo
                  }}</button>
                </template>
              </el-table-column>
              <el-table-column label="状态" min-width="120">
                <template #default="{ row }"
                  ><notice-tag kind="notice" :value="row.noticeStatus"
                /></template>
              </el-table-column>
              <el-table-column label="生成时间" min-width="150">
                <template #default="{ row }">{{ formatMinute(row.createdAt) }}</template>
              </el-table-column>
              <el-table-column label="下发时间" min-width="150">
                <template #default="{ row }">{{ formatMinute(row.publishTime) }}</template>
              </el-table-column>
              <el-table-column label="完成" min-width="100">
                <template #default="{ row }"
                  >{{ row.doneCount || 0 }}/{{ row.targetOrgCount || 0 }} 家</template
                >
              </el-table-column>
            </el-table>
          </section>
        </main>
        <aside>
          <section class="wn-card">
            <div class="wn-title"><span>执行记录</span></div>
            <timeline :items="timelineItems" />
          </section>
          <section class="wn-card">
            <div class="wn-title"><span>任务说明</span></div>
            <p class="wn-hint">
              修改任务从下一次下发开始生效。终止后不再生成新的通报，已经生成的通报仍在通报列表里，撤回或关闭其中一条不影响后面的任务。
            </p>
          </section>
        </aside>
      </div>
    </div>
  </page-wrapper>
</template>

<script lang="ts" setup name="WarningNoticeScheduleDetail">
  import { computed, ref } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import AttachmentList from "../components/AttachmentList.vue";
  import InfoGrid, { type InfoItem } from "../components/InfoGrid.vue";
  import NoticeTag from "../components/NoticeTag.vue";
  import RichContent from "../components/RichContent.vue";
  import Timeline, { type TimelineItem } from "../components/Timeline.vue";
  import { feedbackRequiredOptions, optionLabel } from "../constants/options";
  import { useReturn, useRouteLoad } from "../hooks/useNoticePage";
  import { formatMinute, getScheduleDetail } from "../services/api";
  import type { Org } from "../types";
  import { frequencyText, spanText } from "../utils";
  import { confirmTerminate } from "./actions";

  const PATH = "/warning-notice/regulator/ScheduleDetail";
  const LIST = "/warning-notice/regulator/List?tab=schedule";
  const route = useRoute();
  const router = useRouter();
  const loading = ref(false);
  const detail = ref<any>();

  const orgNames = (json?: string) =>
    json ? (JSON.parse(json) as Org[]).map((org) => org.orgName).join("、") : "";
  const yesNo = (value?: string) => (value === "1" ? "是" : "否");

  const infoItems = computed<InfoItem[]>(() => {
    const { schedule: s, notice: n } = detail.value;
    let deadline = "长期有效";
    if (n.feedbackRequired === "OPTIONAL") deadline = "无需反馈";
    else if (n.deadlineMinutes) deadline = `每次下发后 ${spanText(n.deadlineMinutes * 60000)}`;
    return [
      { label: "任务编号", value: s.taskNo },
      { label: "通报标题", value: s.title },
      { label: "通报类型", value: s.noticeType, tag: "type" },
      { label: "执行频率", value: frequencyText(s) },
      { label: "预警等级", value: n.urgencyLevel, tag: "level" },
      { label: "起止日期", value: `${s.startDate} 至 ${s.endDate}` },
      {
        label: "是否要求机构反馈",
        value: optionLabel(feedbackRequiredOptions, n.feedbackRequired),
      },
      { label: "单次反馈截止", value: deadline },
      { label: "是否审核机构反馈", value: yesNo(n.feedbackAuditRequired) },
      { label: "是否需要科技司审核", value: yesNo(n.techAuditRequired) },
      { label: "任务状态", value: s.status, tag: "schedule" },
      { label: "下发单位", value: detail.value.publisherName },
      {
        label: `下发机构（${n.targetOrgCount || 0} 家）`,
        value: orgNames(n.targetJson),
        wide: true,
      },
      { label: "抄送对象", value: orgNames(n.ccJson), wide: true },
    ];
  });

  const timelineItems = computed<TimelineItem[]>(() => {
    const s = detail.value.schedule;
    const list: TimelineItem[] = [
      {
        title: "任务创建",
        text: `${s.createdUserName || "--"}\n${formatMinute(s.createdAt)}`,
        done: true,
      },
    ];
    if (s.runCount)
      list.push({
        title: `已下发 ${s.runCount} 次`,
        text: `最近一次 ${formatMinute(s.lastRunAt)}`,
        done: true,
      });
    if (s.lastError) list.push({ title: "最近一次执行失败", text: s.lastError, done: false });
    if (s.status === "ACTIVE")
      list.push({ title: "等待下一次下发", text: formatMinute(s.nextRunAt), done: false });
    else if (s.status === "TERMINATED")
      list.push({
        title: "任务已终止",
        text: `${s.terminatedBy || "--"}\n${formatMinute(s.terminatedAt)}`,
        done: true,
      });
    else list.push({ title: "任务已结束", done: true });
    return list;
  });

  async function load() {
    const scheduleId = String(route.query.scheduleId || "");
    if (!scheduleId) return;
    loading.value = true;
    try {
      detail.value = await getScheduleDetail(scheduleId);
    } finally {
      loading.value = false;
    }
  }
  useRouteLoad(PATH, load, () => true);
  const back = useReturn(LIST);

  const edit = () =>
    router.push({
      path: "/warning-notice/regulator/Form",
      query: { scheduleId: detail.value.schedule.scheduleId, returnPath: LIST },
    });
  const openNotice = (noticeId: string) =>
    router.push({ path: "/warning-notice/regulator/Detail", query: { noticeId } });

  async function terminate() {
    if (await confirmTerminate(detail.value.schedule.scheduleId)) await load();
  }
</script>

<style lang="scss" scoped>
  @import "../styles/notice.scss";
</style>
