<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="wn-page">
      <section class="wn-query" @keyup.enter="table.reload(1)">
        <label
          ><span>编号标题</span>
          <el-input v-model="query.keyword" placeholder="通报编号或标题" clearable
        /></label>
        <label
          ><span>提交时间</span>
          <el-select v-model="query.period" placeholder="全部" clearable>
            <el-option v-for="item in periodOptions" :key="item.value" v-bind="item" />
          </el-select>
        </label>
        <label v-if="query.period === 'CUSTOM'"
          ><span>起止日期</span>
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
        <el-table v-loading="table.loading.value" :data="table.rows.value" row-key="receiptId">
          <el-table-column prop="noticeNo" label="通报编号" min-width="185" fixed="left" />
          <el-table-column
            prop="title"
            label="通报标题"
            min-width="250"
            fixed="left"
            show-overflow-tooltip
          />
          <el-table-column label="辖区" min-width="90">
            <template #default="{ row }">{{ row.csrcRegionName || "--" }}</template>
          </el-table-column>
          <el-table-column label="提交时间" min-width="150">
            <template #default="{ row }">{{ formatMinute(row.submitTime) }}</template>
          </el-table-column>
          <el-table-column label="反馈状态" min-width="100">
            <template #default="{ row }"
              ><notice-tag kind="receipt" :value="row.feedbackStatus"
            /></template>
          </el-table-column>
          <el-table-column label="说明" min-width="240" show-overflow-tooltip>
            <template #default="{ row }">{{ explain(row) }}</template>
          </el-table-column>
          <el-table-column label="更新时间" min-width="150">
            <template #default="{ row }">{{
              formatMinute(row.updateTime || row.submitTime)
            }}</template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="80">
            <template #default="{ row }"
              ><el-button link type="primary" @click="open(row)">查看</el-button></template
            >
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

<script lang="ts" setup name="WarningNoticeInstitutionHistory">
  import { reactive } from "vue";
  import { useRouter } from "vue-router";
  import NoticeTag from "../components/NoticeTag.vue";
  import { conclusionOptions, optionLabel, type Option } from "../constants/options";
  import { dateRange, usePageTable } from "../hooks/useNoticePage";
  import { formatMinute, normalizePageResult, queryInstitutionPage } from "../services/api";

  const router = useRouter();
  const periodOptions: Option[] = [
    { label: "近 7 天", value: "7" },
    { label: "近 30 天", value: "30" },
    { label: "近 3 个月", value: "90" },
    { label: "自定义", value: "CUSTOM" },
  ];
  const query = reactive({ keyword: "", period: "", range: [] as string[] });

  function submitRange() {
    if (!query.period) return {};
    if (query.period === "CUSTOM") {
      const { startTime, endTime } = dateRange(query.range);
      return { submitStartTime: startTime, submitEndTime: endTime };
    }
    const from = new Date();
    if (query.period === "90") from.setMonth(from.getMonth() - 3);
    else from.setDate(from.getDate() - Number(query.period));
    return { submitStartTime: `${formatMinute(from).slice(0, 10)} 00:00:00` };
  }

  const table = usePageTable(async (page) =>
    normalizePageResult(
      await queryInstitutionPage({
        keyword: query.keyword,
        submitted: true,
        ...submitRange(),
        ...page,
      }),
    ),
  );

  function reset() {
    Object.assign(query, { keyword: "", period: "", range: [] });
    table.reload(1);
  }

  /** 有审核意见时显示审核意见，否则显示处置情况或反馈结论。 */
  const explain = (row: any) =>
    row.auditOpinion ||
    row.feedbackContent ||
    (row.disposeConclusion
      ? optionLabel(conclusionOptions(row.noticeType), row.disposeConclusion)
      : "在线表单已提交");

  const open = (row: any) =>
    router.push({
      path: "/warning-notice/institution/Detail",
      query: { receiptId: row.receiptId, returnPath: "/warning-notice/institution/History" },
    });
</script>

<style lang="scss" scoped>
  @import "../styles/notice.scss";
</style>
