<template>
  <section class="wn-query" @keyup.enter="table.reload(1)">
    <label
      ><span>编号名称</span>
      <el-input v-model="query.keyword" placeholder="任务编号或名称" clearable
    /></label>
    <label
      ><span>通报类型</span>
      <el-select v-model="query.noticeType" placeholder="全部" clearable>
        <el-option v-for="item in noticeTypeOptions" :key="item.value" v-bind="item" />
      </el-select>
    </label>
    <label
      ><span>任务状态</span>
      <el-select v-model="query.noticeStatus" placeholder="全部" clearable>
        <el-option v-for="item in scheduleStatusOptions" :key="item.value" v-bind="item" />
      </el-select>
    </label>
    <div class="wn-actions">
      <el-button type="primary" @click="table.reload(1)">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>
  </section>

  <section class="wn-card">
    <div class="wn-toolbar">
      <el-button type="primary" @click="openForm({ mode: 'schedule' })">新建任务</el-button>
    </div>
    <el-table v-loading="table.loading.value" :data="table.rows.value" row-key="scheduleId">
      <el-table-column prop="taskNo" label="任务编号" min-width="185" fixed="left" />
      <el-table-column label="任务名称" min-width="240" fixed="left" show-overflow-tooltip>
        <template #default="{ row }">
          <button type="button" class="wn-link title" @click="openDetail(row)">{{
            row.title
          }}</button>
        </template>
      </el-table-column>
      <el-table-column label="通报类型" min-width="150">
        <template #default="{ row }"><notice-tag kind="type" :value="row.noticeType" /></template>
      </el-table-column>
      <el-table-column label="执行频率" min-width="130">
        <template #default="{ row }">{{ frequencyText(row) }}</template>
      </el-table-column>
      <el-table-column prop="startDate" label="开始日期" min-width="110" />
      <el-table-column prop="endDate" label="结束日期" min-width="110" />
      <el-table-column label="下次执行" min-width="150">
        <template #default="{ row }">{{ formatMinute(row.nextRunAt) }}</template>
      </el-table-column>
      <el-table-column label="任务状态" min-width="110">
        <template #default="{ row }">
          <notice-tag kind="schedule" :value="row.status" />
          <el-tooltip v-if="row.lastError" :content="`最近一次执行失败：${row.lastError}`">
            <span class="wn-danger">失败</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column label="已下发" min-width="80">
        <template #default="{ row }">{{ row.runCount || 0 }} 次</template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">查看</el-button>
          <template v-if="row.status === 'ACTIVE'">
            <el-button link type="primary" @click="openForm({ scheduleId: row.scheduleId })"
              >编辑</el-button
            >
            <el-button link type="danger" @click="terminate(row)">终止</el-button>
          </template>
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

<script lang="ts" setup>
  import { reactive } from "vue";
  import { useRouter } from "vue-router";
  import NoticeTag from "../components/NoticeTag.vue";
  import { noticeTypeOptions, scheduleStatusOptions } from "../constants/options";
  import { usePageTable } from "../hooks/useNoticePage";
  import { formatMinute, querySchedulePage } from "../services/api";
  import { confirmTerminate } from "./actions";
  import { frequencyText } from "../utils";

  const router = useRouter();
  const query = reactive({ keyword: "", noticeType: "", noticeStatus: "" });
  const table = usePageTable((page) => querySchedulePage({ ...query, ...page }));

  function reset() {
    Object.assign(query, { keyword: "", noticeType: "", noticeStatus: "" });
    table.reload(1);
  }

  const openDetail = (row: any) =>
    router.push({
      path: "/warning-notice/regulator/ScheduleDetail",
      query: { scheduleId: row.scheduleId },
    });
  const openForm = (params: Record<string, string>) =>
    router.push({
      path: "/warning-notice/regulator/Form",
      query: { ...params, returnPath: "/warning-notice/regulator/List?tab=schedule" },
    });

  async function terminate(row: any) {
    if (await confirmTerminate(row.scheduleId)) table.reload();
  }
</script>

<style lang="scss" scoped>
  @import "../styles/notice.scss";

  .title {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
</style>
