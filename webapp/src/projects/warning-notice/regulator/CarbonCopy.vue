<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="wn-page">
      <section class="query-panel">
        <kui-form class="query-form" :model="queryModel" :label-width="70" :col-num="-1">
          <kui-row :gutter="16" class="query-grid">
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="通报编号" prop="noticeNo">
                <kui-input v-model="queryModel.noticeNo" class="query-control" placeholder="请输入" clearable @keyup.enter="queryPage" />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="通报标题" prop="title">
                <kui-input v-model="queryModel.title" class="query-control" placeholder="请输入" clearable @keyup.enter="queryPage" />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="通报类型" prop="noticeType">
                <kui-select v-model="queryModel.noticeType" class="query-control" :options="noticeTypeFilterOptions" placeholder="全部" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="阅读状态" prop="readStatus">
                <kui-select v-model="queryModel.readStatus" class="query-control" :options="readStatusFilterOptions" placeholder="全部" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
              <kui-form-item label="下发时间" prop="publishRange">
                <kui-date
                  v-model="queryModel.publishRange"
                  class="query-control"
                  type="daterange"
                  start-placeholder="请选择"
                  end-placeholder="请选择"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  clearable
                />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="{ span: 8, offset: 8 }" :lg="{ span: 6, offset: 12 }" :xl="4" class="query-actions-col">
              <div class="query-actions">
                <kui-button type="primary" @click="queryPage">查询</kui-button>
                <kui-button type="default" @click="resetQuery">重置</kui-button>
              </div>
            </kui-col>
          </kui-row>
        </kui-form>
      </section>

      <section class="table-panel">
        <div class="table-scroll">
          <el-table v-loading="tableLoading" :data="tableRows" class="carbon-table" row-key="receiptId">
            <el-table-column prop="noticeNo" label="通报编号" min-width="150" class-name="notice-no-cell" />
            <el-table-column prop="title" label="通报标题" min-width="250" show-overflow-tooltip />
            <el-table-column label="通报类型" min-width="160">
              <template #default="{ row }"><span :class="['type-tag', noticeTypeClass(row.noticeType)]">{{ optionLabel(noticeTypeOptions, row.noticeType) }}</span></template>
            </el-table-column>
            <el-table-column label="紧急程度" min-width="100">
              <template #default="{ row }"><span :class="['urgency-text', row.urgencyLevel]">{{ optionLabel(urgencyOptions, row.urgencyLevel) }}</span></template>
            </el-table-column>
            <el-table-column label="下发时间" min-width="170">
              <template #default="{ row }">{{ formatDateTimeText(row.publishTime) }}</template>
            </el-table-column>
            <el-table-column label="截止时间" min-width="170">
              <template #default="{ row }"><span :class="{ overdue: row.feedbackStatus === 'OVERDUE' }">{{ formatDateText(row.deadlineTime) }}</span></template>
            </el-table-column>
            <el-table-column label="阅读状态" min-width="110">
              <template #default="{ row }">
                <span :class="['read-status', row.readStatus==='READ' ? 'read' : 'unread']">{{ optionLabel(readStatusOptions, row.readStatus) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" min-width="90">
              <template #default="{ row }">
                <button type="button" class="text-action" @click="openDetail(row)"><img class="action-icon" :src="detailsIcon" alt="" />查看</button>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          class="pagination-bar"
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="pageSizes"
          :total="total"
          @size-change="handlePageSizeChange"
          @current-change="handleCurrentChange"
        />
      </section>
    </div>
  </page-wrapper>
</template>

<script lang="ts" setup name="WarningNoticeRegulatorCarbonCopy">
  import { onBeforeUnmount, onMounted, reactive, ref } from "vue";
  import { useRouter } from "vue-router";
  import { REGULATOR_CARBON_COPY_REFRESH_EVENT } from "../constants/events";
  import { noticeTypeOptions, optionLabel, readStatusOptions, urgencyOptions } from "../constants/options";
  import { normalizePageResult, queryRegulatorCcList } from "../services/api";
  import detailsIcon from "../images/details.svg";

  const router = useRouter();
  const tableLoading = ref(false);
  const currentPage = ref(1);
  const pageSize = ref(10);
  const pageSizes = [10, 20, 50, 100];
  const total = ref(0);
  const tableRows = ref<any[]>([]);
  const queryModel = reactive({
    noticeNo: "",
    title: "",
    noticeType: "",
    readStatus: "",
    publishRange: [] as string[],
    startTime: undefined as any,
    endTime: undefined as any,
  });
  const noticeTypeFilterOptions = [{ label: "全部", value: "" }, ...noticeTypeOptions];
  const readStatusFilterOptions = [{ label: "全部", value: "" }, ...readStatusOptions];

  const formatDateTimeText = (value: any) => {
    if (!value) {
      return "-";
    }
    return String(value).replace("T", " ").slice(0, 19);
  };
  const formatDateText = (value: any) => {
    const text = formatDateTimeText(value);
    return text === "-" ? text : text.slice(0, 10);
  };

  const buildQueryParams = (params: any = {}) => {
    const queryParams = { ...params };
    const range = queryParams.publishRange || queryModel.publishRange;
    const startDate = String(range?.[0] || "").slice(0, 10);
    const endDate = String(range?.[1] || "").slice(0, 10);
    queryParams.startTime = startDate ? `${startDate} 00:00:00` : queryParams.startTime || undefined;
    queryParams.endTime = endDate ? `${endDate} 23:59:59` : queryParams.endTime || undefined;
    queryParams.keyword = [queryParams.noticeNo, queryParams.title].filter(Boolean).join(" ");
    delete queryParams.publishRange;
    delete queryParams.noticeNo;
    delete queryParams.title;
    return queryParams;
  };

  const loadTable = async (pageNum = currentPage.value, size = pageSize.value) => {
    tableLoading.value = true;
    try {
      const res = await queryRegulatorCcList(buildQueryParams({
        ...queryModel,
        pageNum,
        pageSize: size,
      }));
      const pageResult = normalizePageResult(res);
      tableRows.value = pageResult.rows;
      total.value = pageResult.total;
      currentPage.value = pageNum;
      pageSize.value = size;
    } finally {
      tableLoading.value = false;
    }
  };

  const queryPage = () => loadTable(1, pageSize.value);
  const handleDetailBack = () => loadTable(currentPage.value, pageSize.value);

  const resetQuery = () => {
    Object.assign(queryModel, {
      noticeNo: "",
      title: "",
      noticeType: "",
      readStatus: "",
      publishRange: [],
      startTime: undefined,
      endTime: undefined,
    });
    queryPage();
  };
  const handlePageSizeChange = (size: number) => {
    loadTable(1, size);
  };
  const handleCurrentChange = (page: number) => {
    loadTable(page, pageSize.value);
  };
  const noticeTypeClass = (value: string) => {
    const map: Record<string, string> = { NETWORK_RISK: "blue", THREAT_INTEL: "orange", SOFTWARE_VULN: "red", MINISTRY_NOTICE: "gray", TRADE_RISK: "purple", APP_SECURITY: "violet", ZERO_REPORT: "green", OTHER: "gray" };
    return map[value] || "blue";
  };
  const openDetail = (row: any) => router.push({
    path: "/warning-notice/regulator/Detail",
    query: {
      noticeId: row.noticeId,
      from: "CarbonCopy",
      returnPath: "/warning-notice/regulator/CarbonCopy",
    },
  });

  onMounted(() => {
    window.addEventListener(REGULATOR_CARBON_COPY_REFRESH_EVENT, handleDetailBack);
    loadTable(1, 10);
  });
  onBeforeUnmount(() => {
    window.removeEventListener(REGULATOR_CARBON_COPY_REFRESH_EVENT, handleDetailBack);
  });

</script>

<style lang="scss" scoped>
  .wn-page { display: flex; flex-direction: column; height: 100%; min-height: 0; overflow: hidden; background: #eff3fa; color: #606266; font-size: 14px; }
  .query-panel { flex: none; padding: 16px 16px 8px; background: #fff; }
  .query-form, .query-grid, .query-control { width: 100%; }
  .query-grid { row-gap: 10px; }
  .query-actions-col { display: flex; justify-content: flex-end; padding-right: 0 !important; }
  .query-actions { display: flex; align-items: center; justify-content: flex-end; gap: 8px; height: 32px; }
  .table-panel { display: flex; flex: 1; flex-direction: column; min-height: 0; margin-top: 10px; overflow: hidden; padding: 12px 16px 0; background: #fff; }
  .table-scroll { flex: 1; min-height: 0; overflow: hidden; }
  .carbon-table { width: 100%; }
  :deep(.notice-no-cell) { white-space: nowrap; }
  .type-tag { display: inline-flex; align-items: center; justify-content: center; min-width: 72px; height: 24px; padding: 0 10px; border-radius: 2px; font-size: 13px; }
  .type-tag.blue { background: #edf4ff; color: #3573f3; }
  .type-tag.red { background: #fff1f0; color: #f04438; }
  .type-tag.orange { background: #fff4e8; color: #b45f06; }
  .type-tag.purple, .type-tag.violet { background: #f0edff; color: #6d4cc2; }
  .type-tag.green { background: #eaf7ef; color: #29985f; }
  .type-tag.gray { background: #eef4fb; color: #60758c; }
  .urgency-text.URGENT, .urgency-text.CRITICAL, .overdue { color: #f04438; }
  .read-status.read { color: #666; }
  .read-status.unread { color: #C52B20; }
  .text-action { display: inline-flex; align-items: center; padding: 0; border: 0; background: transparent; color: #3573f3; cursor: pointer; font: inherit; }
  .action-icon { width: 12px; height: 12px; margin-right: 4px; }
  .pagination-bar { flex: none; justify-content: flex-end; height: 50px; }
  :deep(.el-table th.el-table__cell) { height: 32px; padding: 0; background: #f7f7f8; color: #303133; font-weight: 600; }
  :deep(.el-table .el-table__cell) { padding: 7px 0; border-bottom-color: #e8edf5; color: #606266; font-size: 13px; }
  :deep(.el-button) { height: 32px; border-radius: 3px; }
  :deep(.query-form .el-form-item) { margin-bottom: 0; }
  :deep(.query-form .el-date-editor),
  :deep(.query-form .el-input),
  :deep(.query-form .el-input__wrapper) { width: 100%; }
</style>
