<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="wn-page">
      <nav v-if="profile.mainSite" class="wn-tabs" role="tablist">
        <button
          v-for="item in tabs"
          :key="item.value"
          type="button"
          role="tab"
          :aria-selected="tab === item.value"
          :class="{ active: tab === item.value }"
          @click="tab = item.value"
          >{{ item.label }}</button
        >
      </nav>

      <schedule-panel v-if="tab === 'schedule'" />
      <template v-else>
        <section class="wn-query" @keyup.enter="table.reload(1)">
          <label
            ><span>编号标题</span>
            <el-input v-model="query.keyword" placeholder="通报编号或标题" clearable
          /></label>
          <label
            ><span>通报类型</span>
            <el-select v-model="query.noticeType" placeholder="全部" clearable>
              <el-option
                v-for="item in noticeTypeOptions"
                :key="item.value"
                v-bind="item"
              /> </el-select
          ></label>
          <label
            ><span>预警等级</span>
            <el-select v-model="query.urgencyLevel" placeholder="全部" clearable>
              <el-option v-for="item in levelOptions" :key="item.value" v-bind="item" />
            </el-select>
          </label>
          <label
            ><span>状态</span>
            <el-select
              v-model="query.noticeStatuses"
              multiple
              collapse-tags
              placeholder="全部"
              clearable
            >
              <el-option v-for="item in noticeStatusOptions" :key="item.value" v-bind="item" />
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
            <el-button type="primary" @click="table.reload(1)">查询</el-button>
            <el-button @click="reset">重置</el-button>
          </div>
        </section>

        <section class="wn-card">
          <div class="wn-toolbar">
            <el-button type="primary" @click="openForm({})">新建通报</el-button>
            <el-checkbox v-model="query.reviewPending" @change="table.reload(1)"
              >只看有待审核反馈的通报</el-checkbox
            >
          </div>
          <el-table v-loading="table.loading.value" :data="table.rows.value" row-key="noticeId">
            <el-table-column prop="noticeNo" label="通报编号" min-width="185" fixed="left" />
            <el-table-column label="通报标题" min-width="250" fixed="left" show-overflow-tooltip>
              <template #default="{ row }">
                <button type="button" class="wn-link title" @click="openDetail(row)">{{
                  row.title
                }}</button>
              </template>
            </el-table-column>
            <el-table-column label="通报类型" min-width="150">
              <template #default="{ row }"
                ><notice-tag kind="type" :value="row.noticeType"
              /></template>
            </el-table-column>
            <el-table-column label="预警等级" min-width="90">
              <template #default="{ row }"
                ><notice-tag kind="level" :value="row.urgencyLevel"
              /></template>
            </el-table-column>
            <el-table-column label="下发单位" min-width="110">
              <template #default="{ row }">{{ row.publisherName || "--" }}</template>
            </el-table-column>
            <el-table-column label="下发机构数" min-width="100">
              <template #default="{ row }">{{ row.targetOrgCount || 0 }} 家</template>
            </el-table-column>
            <el-table-column label="状态" min-width="270">
              <template #default="{ row }">
                <notice-tag kind="notice" :value="row.noticeStatus" />
                <div v-if="isSent(row)" class="progress">
                  已读 {{ row.readCount }}/{{ row.targetOrgCount }}
                  <template v-if="row.feedbackRequired === 'REQUIRED'">
                    · 已反馈 {{ row.feedbackCount }}/{{ row.targetOrgCount }} · 逾期
                    <span :class="{ 'wn-danger': row.overdueCount }">{{ row.overdueCount }}</span>
                    <template v-if="row.reviewCount && row.noticeStatus === 'PUBLISHED'">
                      · 待审核 <b>{{ row.reviewCount }}</b></template
                    >
                  </template>
                  <template v-else>· 无需反馈</template>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="下发时间" min-width="150">
              <template #default="{ row }">{{ formatMinute(row.publishTime) }}</template>
            </el-table-column>
            <el-table-column label="截止时间" min-width="150">
              <template #default="{ row }">{{ deadlineText(row, formatMinute) }}</template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" width="210">
              <template #default="{ row }">
                <el-button link type="primary" @click="openDetail(row)">查看</el-button>
                <el-button
                  v-if="canEdit(row)"
                  link
                  type="primary"
                  @click="openForm({ noticeId: row.noticeId })"
                  >编辑</el-button
                >
                <el-button link type="primary" @click="openForm({ copyId: row.noticeId })"
                  >复制</el-button
                >
                <el-button v-if="canEdit(row)" link type="danger" @click="removeDraft(row)"
                  >删除</el-button
                >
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
      </template>
    </div>
  </page-wrapper>
</template>

<script lang="ts" setup name="WarningNoticeRegulatorList">
  import { onMounted, reactive, ref, watch } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { ElMessage, ElMessageBox } from "element-plus";
  import NoticeTag from "../components/NoticeTag.vue";
  import SchedulePanel from "./SchedulePanel.vue";
  import {
    deadlineText,
    levelOptions,
    noticeStatusOptions,
    noticeTypeOptions,
  } from "../constants/options";
  import { dateRange, usePageTable } from "../hooks/useNoticePage";
  import { deleteNoticeDraft, formatMinute, getProfile, queryNoticePage } from "../services/api";
  import type { Profile } from "../types";

  const PATH = "/warning-notice/regulator/List";
  const router = useRouter();
  const route = useRoute();
  const profile = ref<Profile>({});
  const tabs = [
    { label: "通报明细管理", value: "notice" },
    { label: "定时任务管理", value: "schedule" },
  ];
  const tab = ref(route.query.tab === "schedule" ? "schedule" : "notice");

  // 工作台跳转时带类型和状态，多个状态用逗号隔开
  const statusesFromRoute = () =>
    String(route.query.noticeStatus || "")
      .split(",")
      .filter(Boolean);
  const query = reactive({
    keyword: "",
    noticeType: String(route.query.noticeType || ""),
    urgencyLevel: "",
    noticeStatuses: statusesFromRoute(),
    range: [] as string[],
    reviewPending: false,
  });

  const table = usePageTable((page) => {
    const { range, ...rest } = query;
    return queryNoticePage({ ...rest, ...dateRange(range), ...page });
  });

  function clear() {
    Object.assign(query, {
      keyword: "",
      noticeType: "",
      urgencyLevel: "",
      noticeStatuses: [],
      range: [],
      reviewPending: false,
    });
  }

  function reset() {
    clear();
    table.reload(1);
  }

  const isSent = (row: any) => ["PUBLISHED", "COMPLETED", "ARCHIVED"].includes(row.noticeStatus);
  const canEdit = (row: any) =>
    ["DRAFT", "AUDIT_REJECTED"].includes(row.noticeStatus) &&
    profile.value.units?.includes(row.publisherUnit);

  const openDetail = (row: any) =>
    router.push({ path: "/warning-notice/regulator/Detail", query: { noticeId: row.noticeId } });
  const openForm = (params: Record<string, string>) =>
    router.push({ path: "/warning-notice/regulator/Form", query: params });

  async function removeDraft(row: any) {
    const yes = await ElMessageBox.confirm(`删除“${row.title}”？删除后不能恢复。`, "删除通报", {
      type: "warning",
    }).then(
      () => true,
      () => false,
    );
    if (!yes) return;
    await deleteNoticeDraft(row.noticeId);
    ElMessage.success("已删除");
    table.reload();
  }

  onMounted(async () => {
    profile.value = await getProfile();
    if (!profile.value.mainSite) tab.value = "notice";
  });
  watch(
    () => [route.path, route.query.tab, route.query.noticeType, route.query.noticeStatus],
    ([path, nextTab, type, status]) => {
      if (path !== PATH) return;
      if (nextTab)
        tab.value = nextTab === "schedule" && profile.value.mainSite ? "schedule" : "notice";
      if (!type && !status) return;
      clear();
      query.noticeType = String(type || "");
      query.noticeStatuses = statusesFromRoute();
      tab.value = "notice";
      table.reload(1);
    },
  );
</script>

<style lang="scss" scoped>
  @import "../styles/notice.scss";

  .title {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .progress {
    margin-top: 2px;
    color: #7b8794;
    font-size: 12px;
    white-space: nowrap;

    b {
      color: #6d4cc2;
    }
  }
</style>
