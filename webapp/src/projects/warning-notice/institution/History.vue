<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="wn-page">
      <section class="query-panel">
        <kui-form class="query-form" :model="queryModel" :label-width="70" :col-num="-1">
          <kui-row :gutter="24" class="query-grid">
            <kui-col :span="queryModel.timeRangeType === 'CUSTOM'?6:8">
              <kui-form-item label="关键字" prop="keyword">
                <kui-input v-model="queryModel.keyword" class="query-control" placeholder="搜索通报标题、编号..." clearable @keyup.enter="queryPage" />
              </kui-form-item>
            </kui-col>
            <kui-col :span="queryModel.timeRangeType === 'CUSTOM'?6:8">
              <kui-form-item label="提交时间" prop="timeRangeType">
                <kui-select v-model="queryModel.timeRangeType" class="query-control" :options="timeRangeOptions" placeholder="全部" clearable @change="handleTimeRangeChange" />
              </kui-form-item>
            </kui-col>
            <kui-col v-if="queryModel.timeRangeType === 'CUSTOM'" :span="queryModel.timeRangeType === 'CUSTOM'?6:8">
              <kui-form-item label="时间范围" prop="submitRange">
                <kui-date-picker
                  v-model="queryModel.submitRange"
                  class="query-control"
                  type="daterange"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  range-separator="至"
                  start-placeholder="开始时间"
                  end-placeholder="结束时间"
                  clearable
                  @change="queryPage"
                />
              </kui-form-item>
            </kui-col>
            <kui-col :span="queryModel.timeRangeType === 'CUSTOM'?6:8" class="query-actions-col">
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
          <el-table v-loading="tableLoading" :data="tableRows" class="history-table" row-key="receiptId">
            <el-table-column prop="noticeNo" label="通报编号" min-width="180" class-name="notice-no-cell" fixed="left"/>
            <el-table-column label="通报标题" min-width="250" show-overflow-tooltip fixed="left">
              <template #default="{ row }">{{ row.title || "-" }}</template>
            </el-table-column>
            <el-table-column label="提交时间" min-width="170">
              <template #default="{ row }">{{ formatDateTimeText(row.submitTime) }}</template>
            </el-table-column>
            <el-table-column :label="tableRows.some(row => row.customTask) ? '反馈结果' : '处置结论'" min-width="130">
              <template #default="{ row }">
                <span>
                  {{ row.customTask ? institutionFeedbackStatus(row.feedbackStatus).label : conclusionText(row.disposeConclusion) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="说明" min-width="300" show-overflow-tooltip>
              <template #default="{ row }">{{ row.feedbackContent || row.description || row.remark || row.title || "-" }}</template>
            </el-table-column>
            <el-table-column label="更新时间" min-width="170">
              <template #default="{ row }">{{ formatDateTimeText(row.updateTime || row.submitTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" min-width="100">
              <template #default="{ row }">
                <button type="button" class="text-action" @click="openDetail(row)">
                  <img class="action-icon" :src="detailsIcon" alt="" />查看
                </button>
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

<script lang="ts" setup name="WarningNoticeInstitutionHistory">
  import { onActivated, onMounted, reactive, ref } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { httpClient } from "@szkingdom.koca/template/utils";
  import ApiList from "../services/url.config";
  import { formatDateTimeText, normalizePageResult } from "../services/api";
  import { conclusionOptions, optionLabel } from "../constants/options";
  import { expandFeedbackStatuses, institutionFeedbackStatus } from "../constants/institutionFeedback";
  import { currentOrgCode } from "../services/user";
  import detailsIcon from "../images/details.svg";

  const router = useRouter();
  const route = useRoute();
  const tableLoading = ref(false);
  const currentPage = ref(1);
  const pageSize = ref(10);
  const pageSizes = [10, 20, 50, 100];
  const total = ref(0);
  const tableRows = ref<any[]>([]);
  const queryModel = reactive({
    keyword: "",
    timeRangeType: "THREE_MONTHS",
    submitRange: [] as string[],
    submitStartTime: undefined as any,
    submitEndTime: undefined as any,
    orgCode: currentOrgCode(),
  });

  const timeRangeOptions = [
    { label: "提交时间：近3个月", value: "THREE_MONTHS" },
    { label: "近7天", value: "SEVEN_DAYS" },
    { label: "近30天", value: "THIRTY_DAYS" },
    { label: "自定义", value: "CUSTOM" },
  ];

  const formatDateTime = (date: Date) => {
    const pad = (value: number) => String(value).padStart(2, "0");
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
  };

  const dateBefore = (amount: number, unit: "day" | "month") => {
    const date = new Date();
    if (unit === "month") {
      date.setMonth(date.getMonth() - amount);
    } else {
      date.setDate(date.getDate() - amount);
    }
    date.setHours(0, 0, 0, 0);
    return date;
  };

  const resolveTimeRange = () => {
    if (queryModel.timeRangeType === "CUSTOM") {
      const startDate = String(queryModel.submitRange?.[0] || "").slice(0, 10);
      const endDate = String(queryModel.submitRange?.[1] || "").slice(0, 10);
      return {
        submitStartTime: startDate ? `${startDate} 00:00:00` : undefined,
        submitEndTime: endDate ? `${endDate} 23:59:59` : undefined,
      };
    }
    const end = new Date();
    end.setHours(23, 59, 59, 0);
    if (queryModel.timeRangeType === "SEVEN_DAYS") {
      return { submitStartTime: formatDateTime(dateBefore(7, "day")), submitEndTime: formatDateTime(end) };
    }
    if (queryModel.timeRangeType === "THIRTY_DAYS") {
      return { submitStartTime: formatDateTime(dateBefore(30, "day")), submitEndTime: formatDateTime(end) };
    }
    return { submitStartTime: formatDateTime(dateBefore(3, "month")), submitEndTime: formatDateTime(end) };
  };

  const buildQueryParams = (params: any = {}) => {
    const queryParams = {
      ...params,
      keyword: queryModel.keyword,
      orgCode: currentOrgCode(),
      feedbackStatus: expandFeedbackStatuses(["SUBMITTED", "PASS", "REJECT"]),
      ...resolveTimeRange(),
    };
    delete queryParams.submitRange;
    delete queryParams.timeRangeType;
    return queryParams;
  };

  const queryHistoryPage = (params: any) => httpClient.post(ApiList.institutionPage, params);

  const loadTable = async (pageNum = currentPage.value, size = pageSize.value) => {
    tableLoading.value = true;
    try {
      const res = await queryHistoryPage({ ...buildQueryParams({ pageNum, pageSize: size }) });
      const pageResult = normalizePageResult(res);
      tableRows.value = pageResult.rows;
      total.value = pageResult.total;
      currentPage.value = pageNum;
      pageSize.value = size;
    } finally {
      tableLoading.value = false;
    }
  };

  const queryPage = () => {
    loadTable(1);
  };

  const handleTimeRangeChange = () => {
    if (queryModel.timeRangeType !== "CUSTOM") {
      queryModel.submitRange = [];
      queryPage();
    }
  };

  const resetQuery = () => {
    Object.assign(queryModel, {
      keyword: "",
      timeRangeType: "THREE_MONTHS",
      submitRange: [],
      submitStartTime: undefined,
      submitEndTime: undefined,
      orgCode: currentOrgCode(),
    });
    queryPage();
  };

  const handlePageSizeChange = (size: number) => {
    loadTable(1, size);
  };

  const handleCurrentChange = (page: number) => {
    loadTable(page, pageSize.value);
  };

  const openDetail = (row: any) => {
    router.push({
      path: "/warning-notice/institution/Detail",
      query: {
        receiptId: row.receiptId,
        mode: "readonly",
        from: "History",
        returnPath: route.fullPath,
      },
    });
  };

  const conclusionText = (value?: string) => optionLabel(conclusionOptions, value)  || "-";


  onMounted(() => {
    loadTable(1);
  });
  onActivated(() => {
    if (window.sessionStorage.getItem("warning-notice:refresh-source") === "History") {
      window.sessionStorage.removeItem("warning-notice:refresh-source");
      queryPage();
    }
  });
</script>

<style lang="scss" scoped>
  .wn-page {
    display: flex;
    flex-direction: column;
    height: 100%;
    min-height: 0;
    overflow: hidden;
    background: #eff3fa;
    color: #606266;
    font-size: 14px;
  }

  .query-panel {
    flex: none;
    padding: 16px 18px 8px;
    background: #fff;
  }

  .query-form,
  .query-grid {
    width: 100%;
  }

  .query-grid {
    row-gap: 12px;
  }

  .query-control {
    width: 100%;
  }

  .query-actions-col {
    display: flex;
    justify-content: flex-end;
    padding-right: 0 !important;
  }

  .query-actions {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    height: 32px;
  }

  .table-panel {
    display: flex;
    flex: 1;
    flex-direction: column;
    min-height: 0;
    margin-top: 10px;
    overflow: hidden;
    padding: 12px 16px 0;
    background: #fff;
  }

  .table-scroll {
    flex: 1;
    min-height: 0;
    overflow: hidden;
  }

  .history-table {
    width: 100%;
  }

  :deep(.notice-no-cell) {
    white-space: nowrap;
  }

  .status-line {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    --status-ring: rgba(96, 102, 112, 0.16);
    color: #606266;
  }

  .status-line i {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: currentColor;
    box-shadow: 0 0 0 3px var(--status-ring);
  }

  .status-line.processing {
    --status-ring: rgba(229, 72, 77, 0.18);
    color: #f04438;
  }

  .status-line.done {
    --status-ring: rgba(36, 162, 96, 0.18);
    color: #24a260;
  }

  .status-line.gray {
    --status-ring: rgba(96, 102, 112, 0.16);
    color: #606266;
  }

  .text-action {
    display: inline-flex;
    align-items: center;
    padding: 0;
    border: 0;
    background: transparent;
    color: #1664ff;
    font: inherit;
    cursor: pointer;
  }

  .text-action:disabled {
    color: #c0c4cc;
    cursor: not-allowed;
  }

  .text-action:disabled .action-icon {
    filter: grayscale(1);
    opacity: 0.45;
  }

  .action-icon {
    width: 14px;
    height: 14px;
    margin-right: 4px;
    flex: none;
  }

  :deep(.el-table th.el-table__cell) {
    height: 32px;
    background: #fafafa;
    color: #303133;
    font-weight: 600;
  }

  :deep(.el-table .el-table__cell) {
    padding: 8px 0;
    border-bottom-color: #edf1f7;
    color: #606266;
    font-size: 13px;
  }

  .pagination-bar {
    flex: none;
    justify-content: flex-end;
    padding: 10px 0 12px;
  }
</style>
