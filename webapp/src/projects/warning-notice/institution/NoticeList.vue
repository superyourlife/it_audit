<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="wn-page">
      <section v-if="isReceiver" class="stat-panel">
        <div v-for="card in cards" :key="card.label" :class="['stat-card', card.tone]">
          <img :src="card.icon" alt="" />
          <div>
            <strong>{{ card.value ?? "--" }}</strong>
            <span>{{ card.label }}</span>
            <small>{{ card.note }}</small>
          </div>
        </div>
      </section>

      <section v-if="reminds.length" class="wn-card reminds">
        <div class="wn-title"
          ><span>通报提醒（{{ reminds.length }}）</span></div
        >
        <ul>
          <li v-for="item in shownReminds" :key="item.remindId">
            <button type="button" class="wn-link" @click="openReceipt(item.receiptId)">{{
              item.title
            }}</button>
            <span>{{ optionLabel(remindTypeOptions, item.remindType) }}</span>
            <time>{{ formatMinute(item.createdAt) }}</time>
          </li>
        </ul>
        <el-button
          v-if="reminds.length > 3"
          link
          type="primary"
          @click="allReminds = !allReminds"
          >{{ allReminds ? "收起" : `查看全部 ${reminds.length} 条` }}</el-button
        >
      </section>

      <nav class="wn-tabs" role="tablist">
        <button
          v-for="item in tabs"
          :key="item.value"
          type="button"
          role="tab"
          :aria-selected="tab === item.value"
          :class="{ active: tab === item.value }"
          @click="switchTab(item.value)"
          >{{ item.label }}<small v-if="item.count">{{ item.count }}</small></button
        >
      </nav>

      <section class="wn-query" @keyup.enter="search">
        <label
          ><span>编号标题</span>
          <el-input v-model="query.keyword" placeholder="通报编号或标题" clearable
        /></label>
        <label
          ><span>通报类型</span>
          <el-select v-model="query.noticeType" placeholder="全部" clearable>
            <el-option
              v-for="item in institutionNoticeTypeOptions"
              :key="item.value"
              v-bind="item"
            />
          </el-select>
        </label>
        <template v-if="tab === 'mine'">
          <label
            ><span>预警等级</span>
            <el-select v-model="query.urgencyLevel" placeholder="全部" clearable>
              <el-option v-for="item in levelOptions" :key="item.value" v-bind="item" />
            </el-select>
          </label>
          <label
            ><span>状态</span>
            <el-select
              v-model="query.feedbackStatus"
              multiple
              collapse-tags
              placeholder="全部"
              clearable
            >
              <el-option v-for="item in receiptStatusOptions" :key="item.value" v-bind="item" />
            </el-select>
          </label>
        </template>
        <label
          ><span>阅读状态</span>
          <el-select v-model="query.readStatus" placeholder="全部" clearable>
            <el-option v-for="item in readStatusOptions" :key="item.value" v-bind="item" />
          </el-select>
        </label>
        <label
          ><span>下发时间</span>
          <el-date-picker
            v-model="query.range"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
        /></label>
        <div class="wn-actions">
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </div>
      </section>

      <section class="wn-card">
        <el-table v-loading="table.loading.value" :data="table.rows.value" :row-key="rowKey">
          <el-table-column prop="noticeNo" label="通报编号" min-width="185" fixed="left" />
          <el-table-column label="通报标题" min-width="250" fixed="left" show-overflow-tooltip>
            <template #default="{ row }">
              <button type="button" class="wn-link title" @click="open(row)">
                <span v-if="isUrged(row)" class="wn-danger">【催办】</span>{{ row.title }}
              </button>
            </template>
          </el-table-column>
          <el-table-column label="通报类型" min-width="150">
            <template #default="{ row }"
              ><notice-tag kind="type" :value="receiverNoticeType(row.noticeType)"
            /></template>
          </el-table-column>
          <template v-if="tab === 'opinion'">
            <el-table-column
              prop="orgName"
              label="反馈机构"
              min-width="180"
              show-overflow-tooltip
            />
            <el-table-column label="审核意见" min-width="240" show-overflow-tooltip>
              <template #default="{ row }">{{ row.auditOpinion || "--" }}</template>
            </el-table-column>
            <el-table-column
              prop="senderName"
              label="发送人"
              min-width="150"
              show-overflow-tooltip
            />
            <el-table-column label="发送时间" min-width="150">
              <template #default="{ row }">{{ formatMinute(row.createdAt) }}</template>
            </el-table-column>
          </template>
          <template v-else>
            <el-table-column label="预警等级" min-width="90">
              <template #default="{ row }"
                ><notice-tag kind="level" :value="row.urgencyLevel"
              /></template>
            </el-table-column>
            <el-table-column label="下发单位" min-width="110">
              <template #default="{ row }">{{ row.publisherName || "--" }}</template>
            </el-table-column>
            <el-table-column label="下发时间" min-width="150">
              <template #default="{ row }">{{ formatMinute(row.publishTime) }}</template>
            </el-table-column>
            <el-table-column v-if="tab === 'mine'" label="截止时间" min-width="150">
              <template #default="{ row }"
                ><span :class="{ 'wn-danger': row.feedbackStatus === 'OVERDUE' }">{{
                  deadlineText(row, formatMinute)
                }}</span></template
              >
            </el-table-column>
          </template>
          <el-table-column label="阅读状态" min-width="90">
            <template #default="{ row }"
              ><notice-tag kind="read" :value="isRead(row) ? 'READ' : 'UNREAD'"
            /></template>
          </el-table-column>
          <el-table-column v-if="tab === 'mine'" label="状态" min-width="100">
            <template #default="{ row }"
              ><notice-tag kind="receipt" :value="row.feedbackStatus"
            /></template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="90">
            <template #default="{ row }">
              <el-button link type="primary" @click="open(row)">{{
                tab === "mine" && canHandle(row) ? "处理" : "查看"
              }}</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          v-model:current-page="table.page.pageNum"
          v-model:page-size="table.page.pageSize"
          class="wn-pager"
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="[10, 20, 50, 100]"
          :total="table.page.total"
          @size-change="table.reload(1)"
          @current-change="table.reload()"
        />
      </section>
    </div>
  </page-wrapper>
</template>

<script lang="ts" setup name="WarningNoticeInstitutionList">
  import { computed, reactive, ref } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import NoticeTag from "../components/NoticeTag.vue";
  import {
    canHandle,
    deadlineText,
    institutionNoticeTypeOptions,
    levelOptions,
    optionLabel,
    readStatusOptions,
    receiptStatusOptions,
    receiverNoticeType,
    remindTypeOptions,
  } from "../constants/options";
  import { dateRange, usePageTable } from "../hooks/useNoticePage";
  import {
    formatMinute,
    getProfile,
    normalizePageResult,
    queryCcPage,
    queryInstitutionPage,
    queryInstitutionSummary,
    queryOpinionPage,
    queryReminds,
  } from "../services/api";
  import type { Profile, Remind, Summary } from "../types";
  import noticeIcon1 from "../images/Notice1.svg";
  import noticeIcon2 from "../images/Notice2.svg";
  import noticeIcon3 from "../images/Notice3.svg";
  import noticeIcon4 from "../images/Notice4.svg";

  type Tab = "mine" | "cc" | "opinion";

  const route = useRoute();
  const router = useRouter();
  const profile = ref<Profile>();
  const summary = ref<Summary>();
  const ccTotal = ref<number>();
  const ccUnread = ref(0);
  const opinionUnread = ref(0);
  const reminds = ref<Remind[]>([]);
  const allReminds = ref(false);
  const tab = ref<Tab>("mine");

  const unit = computed(() => profile.value?.units?.[0] || "");
  /** 机构和证监局是下发对象；科技司、中证技术只收抄送。 */
  const isReceiver = computed(() => !unit.value || unit.value.startsWith("ZJJ_"));
  const readsOpinions = computed(() => unit.value === "KJS" || unit.value.startsWith("ZJJ_"));
  const tabs = computed(() => {
    const list: { label: string; value: Tab; count?: number }[] = [];
    if (isReceiver.value) list.push({ label: "我的通报", value: "mine" });
    list.push({ label: "抄送查收", value: "cc", count: ccUnread.value });
    if (readsOpinions.value)
      list.push({ label: "审核意见查收", value: "opinion", count: opinionUnread.value });
    return list;
  });

  const cards = computed(() => {
    const s = summary.value;
    return [
      {
        label: "收到通报",
        note: "仅本单位范围",
        value: s?.totalCount,
        icon: noticeIcon1,
        tone: "blue",
      },
      {
        label: "未读通报",
        note: "需确认阅读",
        value: s?.unreadCount,
        icon: noticeIcon2,
        tone: "orange",
      },
      {
        label: "待处理",
        note: "含无需反馈且未读的通报",
        value: s?.pendingCount,
        icon: noticeIcon3,
        tone: "red",
      },
      {
        label: "待审核",
        note: "已提交反馈，等待审核",
        value: s?.reviewCount,
        icon: noticeIcon4,
        tone: "green",
      },
      {
        label: "抄送给我",
        note: "仅供查阅",
        value: ccTotal.value,
        icon: noticeIcon1,
        tone: "blue",
      },
    ];
  });
  const shownReminds = computed(() =>
    allReminds.value ? reminds.value : reminds.value.slice(0, 3),
  );

  const emptyQuery = () => ({
    keyword: "",
    noticeType: "",
    urgencyLevel: "",
    feedbackStatus: [] as string[],
    readStatus: "",
    range: [] as string[],
  });
  const query = reactive(emptyQuery());

  const total = async (load: typeof queryCcPage, params: Record<string, any> = {}) =>
    (await load({ ...params, pageNum: 1, pageSize: 1 })).total;

  async function loadProfile() {
    if (profile.value) return;
    profile.value = await getProfile();
    const wanted = tabs.value.find((item) => item.value === route.query.tab);
    tab.value = (wanted || tabs.value[0]).value;
  }

  /** 卡片、提醒和页签上的未读数，和列表一起刷新，不影响列表显示。 */
  function loadCounts() {
    if (isReceiver.value) {
      queryInstitutionSummary().then((data) => (summary.value = data));
      queryReminds().then((data) => (reminds.value = data));
      total(queryCcPage).then((count) => (ccTotal.value = count));
    }
    total(queryCcPage, { readStatus: "UNREAD" }).then((count) => (ccUnread.value = count));
    if (readsOpinions.value)
      total(queryOpinionPage, { readStatus: "UNREAD" }).then(
        (count) => (opinionUnread.value = count),
      );
  }

  const table = usePageTable(async (page) => {
    await loadProfile();
    loadCounts();
    const { range, ...rest } = query;
    const params = { ...rest, ...dateRange(range), ...page };
    if (tab.value === "cc") return queryCcPage(params);
    if (tab.value === "opinion") return queryOpinionPage(params);
    return normalizePageResult(await queryInstitutionPage(params));
  });

  const search = () => table.reload(1);
  function reset() {
    Object.assign(query, emptyQuery());
    search();
  }
  function switchTab(value: Tab) {
    if (tab.value === value) return;
    tab.value = value;
    table.rows.value = [];
    reset();
  }

  const rowKey = (row: any) => row.opinionId || row.ccId || row.receiptId;
  const isRead = (row: any) => Boolean(row.readTime) || row.readStatus === "READ";
  const isUrged = (row: any) => tab.value === "mine" && row.lastUrgeTime && canHandle(row);

  const openDetail = (params: Record<string, string>) =>
    router.push({
      path: "/warning-notice/institution/Detail",
      query: { ...params, returnPath: route.path },
    });
  const openReceipt = (receiptId: string) => openDetail({ receiptId });
  function open(row: any) {
    if (tab.value === "opinion") openDetail({ opinionId: row.opinionId });
    else if (tab.value === "cc") openDetail({ ccNoticeId: row.noticeId });
    else openReceipt(row.receiptId);
  }
</script>

<style lang="scss" scoped>
  @import "../styles/notice.scss";

  .stat-panel {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 12px;
    margin-bottom: 10px;
  }

  .stat-card {
    display: flex;
    align-items: center;
    gap: 14px;
    min-width: 0;
    padding: 18px 20px;
    border-top: 2px solid #3573f3;
    background: #fff;

    img {
      flex: none;
      width: 44px;
      height: 44px;
    }

    strong,
    span,
    small {
      display: block;
    }

    strong {
      color: #1f2937;
      font-size: 24px;
      line-height: 30px;
    }

    small {
      margin-top: 2px;
      color: #7b8794;
      font-size: 12px;
    }

    &.orange {
      border-top-color: #f59e25;
    }

    &.red {
      border-top-color: #f15a5f;
    }

    &.green {
      border-top-color: #24b06a;
    }
  }

  .reminds {
    padding-bottom: 12px;

    ul {
      margin: 0;
      padding: 0;
      list-style: none;
    }

    li {
      display: grid;
      grid-template-columns: minmax(0, 1fr) auto 130px;
      gap: 16px;
      line-height: 28px;
    }

    button.wn-link {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    li span {
      color: #b4470b;
    }

    time {
      color: #909399;
      text-align: right;
    }
  }

  .wn-tabs small {
    margin-left: 6px;
    padding: 0 6px;
    border-radius: 9px;
    background: #edf4ff;
    color: #2563d9;
    font-size: 12px;
    font-weight: 400;
    line-height: 18px;
  }

  .title {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
</style>
