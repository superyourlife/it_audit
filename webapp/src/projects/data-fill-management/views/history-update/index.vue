<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="history-update-page">
      <section class="query-panel" :class="{ expanded: queryExpanded }">
        <kui-form class="query-form" :model="queryModel" :label-width="70" :col-num="-1">
          <kui-row :gutter="24" class="query-grid">
            <kui-col :span="6">
              <kui-form-item label="报送年度" prop="reportYear">
                <kui-select v-model="queryModel.reportYear" class="query-control" :options="yearOptions" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :span="6">
              <kui-form-item label="任务类型" prop="versionType">
                <kui-select
                  v-model="queryModel.versionType"
                  class="query-control"
                  :options="taskTypeOptions"
                  clearable
                />
              </kui-form-item>
            </kui-col>
            <kui-col :span="6">
              <kui-form-item label="审核状态" prop="auditStatus">
                <kui-select
                  v-model="queryModel.auditStatus"
                  class="query-control"
                  :options="auditStatusOptions"
                  clearable
                />
              </kui-form-item>
            </kui-col>
            <kui-col :span="6">
              <kui-form-item label="更新时间" prop="historyTime">
                <kui-date
                  v-model="queryModel.historyTime"
                  class="query-control"
                  type="daterange"
                  start-placeholder="请选择"
                  end-placeholder="请选择"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  clearable
                />
              </kui-form-item>
            </kui-col>
            <kui-col :span="24" class="query-actions-col">
              <div class="query-actions">
                <kui-button type="primary" @click="queryPage(1)">
                  查询
                </kui-button>
                <kui-button type="default" @click="resetQuery">
                  重置
                </kui-button>
              </div>
            </kui-col>
          </kui-row>
        </kui-form>
      </section>

      <section class="table-panel">
        <div class="table-scroll">
          <el-table
            v-loading="tableLoading"
            :data="pagedRows"
            class="history-table"
            row-key="rowKey"
            :indent="18"
            :tree-props="{ children: 'children' }"
          >
            <el-table-column
              prop="versionDisplay"
              label="任务标题"
              width="260"
              fixed="left"
              class-name="version-column"
              show-overflow-tooltip
            >
              <template #default="{ row }">
                <div :class="['version-cell', { 'is-sub-version': row.isChild }]">
                  <strong>{{ row.versionName || row.versionDisplay }}</strong>
                  <span v-if="row.isChild" class="sub-version-time">{{ row.versionDisplay }}</span>
                  <span v-else class="sub-version-time">{{ row.noticeId || "—" }}</span>
                  <span v-if="row.isChild" class="sub-version-time">保存于 {{ row.createTimeDisplay }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="taskTypeDisplay" label="任务类型" width="120">
              <template #default="{ row }">
                <span class="task-type-tag">{{ row.taskTypeDisplay }}</span>
              </template>
            </el-table-column>
            <el-table-column label="报告期" width="190">
              <template #default="{ row }">{{ row.startMonth && row.endMonth
                ? `${row.startMonth} 至 ${row.endMonth}` : `${row.reportYear}年度` }}</template>
            </el-table-column>
            <el-table-column label="时间要求" width="190">
              <template #default="{ row }">
                <div class="time-requirement">
                  <span v-for="(time, index) in row.timeRequirementLines" :key="index">{{ time }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="任务表单" min-width="360">
              <template #default="{ row }">
                <div :class="['form-tags', { 'is-sub-version': row.isChild }]">
                  <span v-for="(item, index) in row.selectedFormLabels" :key="index">{{ item }}</span>
                  <i v-if="!row.selectedFormLabels.length">-</i>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="updateTime" label="更新时间" width="170" />
            <el-table-column label="审核状态" width="100">
              <template #default="{ row }">
              <span :class="['status', row.statusType]">
                <i></i>
                {{ row.statusText }}
              </span>
              </template>
            </el-table-column>
            <el-table-column prop="auditOption" label="审批意见" min-width="220">
              <template #default="{ row }"><span class="audit-opinion">{{ row.auditOption || "—" }}</span></template>
            </el-table-column>
            <el-table-column label="操作" width="240" fixed="right">
              <template #default="{ row }">
              <div class="row-actions">
                <kui-button
                  v-if="canEditAndSubmit(row)"
                  type="text"
                  @click="handleAction('编辑', row)"
                >
                  <img class="action-icon" :src="editIcon" alt="" />
                  编辑
                </kui-button>
                <kui-button type="text" @click="handleAction('查看详情', row)">
                  <img class="action-icon" :src="detailsIcon" alt="" />
                  查看详情
                </kui-button>
                <kui-button
                  v-if="canEditAndSubmit(row)"
                  type="text"
                  :disabled="submitAuditDisabled"
                  @click="handleAction('提交审核', row)"
                >
                  <img class="action-icon" :src="reviewIcon" alt="" />
                  提交审核
                </kui-button>
              </div>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <kui-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" class="pagination-bar"
          layout="total, sizes, prev, pager, next, jumper" :page-sizes="pageSizes" :total="total"
          :onCurrent-change="handleCurrentChange" :onSize-change="handlePageSizeChange"
          :onNext-change="handleCurrentChange" :onPrev-change="handleCurrentChange" />
      </section>
    </div>
    <SubmitAuditDialog
      v-model="submitAuditVisible"
      :row="submitAuditRow"
      :loading="submitAuditLoading"
      @confirm="confirmSubmitAudit"
    />
  </page-wrapper>
</template>

<script lang="ts" setup name="DataFillHistoryUpdate">
import { httpClient } from "@szkingdom.koca/template/utils/http/request";
import apiList from "./url.config";
import { selectByCategoryCode } from "../edit-fill-content/services/api";
import { computed, onActivated, onMounted, reactive, ref } from "vue";
import { reportListRevision } from "./reportListRefresh";
import { ElMessage } from "element-plus";
import editIcon from "../../images/edit.svg";
import detailsIcon from "../../images/details.svg";
import reviewIcon from "../../images/submitReview.svg";
import SubmitAuditDialog from "./SubmitAuditDialog.vue";
import {
  REPORT_AUDIT_STATUS_OPTIONS,
  reportAuditStatusMeta,
  type ReportStatusType,
} from "../report-result/reportStatus";
import { useRouter } from "vue-router";
import dayjs from "dayjs";
const router = useRouter();

interface HistoryRow {
  id: number | string;
  rowKey: string;
  reportYear: string;
  startMonth?: string;
  endMonth?: string;
  startTime?: string;
  deadlineTime?: string;
  versionName?: string;
  versionType?: string;
  taskTypeDisplay: string;
  timeRequirementLines: string[];
  auditOption: string;
  reportVersion?: string;
  noticeId?: string | null;
  updateTime: string;
  status: string;
  statusText: string;
  statusType: ReportStatusType;
  categoryCode?: string | string[];
  orgCode?: string;
  orgName?: string;
  sealed?: boolean;
  versionDisplay: string;
  createTimeDisplay: string;
  selectedFormLabels: string[];
  updateContent: string;
  isChild?: boolean;
  children?: HistoryRow[];
}

const queryExpanded = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const queriedRows = ref<HistoryRow[]>([]);
const total = ref(0);
const tableLoading = ref(false);
let latestQueryRequestId = 0;
const loadedReportListRevision = ref(reportListRevision.value);
const reportListNeedsRefresh = computed(
  () => loadedReportListRevision.value !== reportListRevision.value,
);
const submitAuditDisabled = computed(() => tableLoading.value || reportListNeedsRefresh.value);
const submitAuditVisible = ref(false);
const submitAuditLoading = ref(false);
const submitAuditRow = ref<HistoryRow | null>(null);
const queryModel = reactive({
  reportYear: "",
  versionType: "",
  auditStatus: "",
  historyTime: [] as string[],
  orgCode: "",
});

const yearOptions = ref([{ label: "全部", value: "" }]);

const auditStatusOptions = [{ label: "全部", value: "" }, ...REPORT_AUDIT_STATUS_OPTIONS];
const taskTypeOptions = [
  { label: "主动报送", value: "REALTIME" },
  { label: "年度报送", value: "NOTICE" },
];

const pageSizes = [10, 20, 50];

const pageCount = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)));
const pagedRows = computed(() => queriedRows.value);
const canEditAndSubmit = (row: HistoryRow) =>
  !row.isChild &&
  ["NON_SUBMITTED", "REJECT", "OVERDUE"].includes(String(row.status || "").trim().toUpperCase());

const selectedFormLabels = (value: unknown, namesValue: unknown): string[] => {
  const codes = typeof value === "string"
    ? value.split(";").map((code) => code.trim()).filter(Boolean)
    : [];
  // 名称与编码逐项对齐；保留空名称的位置，不能去重同名但不同编码的表单。
  const names = typeof namesValue === "string"
    ? namesValue.split(";").map((name) => name.trim())
    : [];
  return codes.map((code, index) => names[index] || code);
};

const getTimeRequirementLines = (row: Record<string, any>): string[] => {
  if (row.versionType === "REALTIME") return ["—"];
  const times = [row.startTime, row.deadlineTime]
    .map((time) => String(time ?? "").replace("T", " ").trim())
    .filter(Boolean);
  return times.length ? times.map((time, index) =>
    times.length > 1 && index === 0 ? `${time} 至` : time) : ["—"];
};

const normalizeHistoryRow = (row: Record<string, any>, index: number, parentId = ""): HistoryRow => {
  const rawStatus = String(row.status ?? "NON_SUBMITTED").trim();
  const statusKey = rawStatus.toUpperCase();
  const normalizedStatus = reportAuditStatusMeta(statusKey);
  const id = row.id ?? row.recordId ?? row.reportId ?? `${parentId || currentPage.value}-${index}`;
  // 两张快照表的自增ID可能相同；展示键包含任务归组、版本及两侧来源，业务id保持原值。
  const rowKey = row.isChild
    ? `${parentId || row.versionKey || "child"}:${row.reportVersion || ""}:${row.annualRecordId ?? ""}:${row.realtimeRecordId ?? ""}:${id}`
    : String(row.versionKey || id);
  const children = Array.isArray(row.children)
    ? row.children.map((item: Record<string, any>, childIndex: number) =>
      normalizeHistoryRow({ ...item, isChild: true }, childIndex, rowKey))
    : [];
  const versionDisplay = String((row.isChild ? row.subVersionName : row.versionName) ?? "-");
  return {
    ...row,
    id,
    rowKey,
    reportYear: String(row.reportYear ?? ""),
    versionName: String(row.versionName ?? ""),
    taskTypeDisplay: row.versionType === "NOTICE" ? "年度报送"
      : row.versionType === "REALTIME" ? "主动报送" : "—",
    timeRequirementLines: getTimeRequirementLines(row),
    auditOption: String(row.auditOption ?? ""),
    updateTime: String(row.updateTime ?? row.lastUpdateTime ?? ""),
    status: statusKey,
    statusText: normalizedStatus.text,
    statusType: normalizedStatus.type,
    sealed: statusKey === "SEALED",
    versionDisplay,
    createTimeDisplay: String(row.createTime ?? "-").replace("T", " ").slice(0, 16),
    selectedFormLabels: selectedFormLabels(row.selectedForm, row.selectedFormNames),
    updateContent: String(row.updateContent ?? row.changeContent ?? row.remark ?? row.content ?? "-"),
    isChild: row.isChild === true,
    children,
  };
};

const getPageRows = (data: any): Record<string, any>[] => {
  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.records)) return data.records;
  if (Array.isArray(data?.rows)) return data.rows;
  if (Array.isArray(data?.list)) return data.list;
  return [];
};

const getReportYears = (data: any): Array<string | Record<string, any>> => {
  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.records)) return data.records;
  if (Array.isArray(data?.rows)) return data.rows;
  if (Array.isArray(data?.list)) return data.list;
  return [];
};



const loadReportYearOptions = async () => {
  try {
    const response = await httpClient.get(apiList.GetReportYear);
    if (String(response.code) !== "0") {
      ElMessage.error(response.message || response.msg || "获取报送年度失败");
      return;
    }

    const years = getReportYears(response.data)
      .map((item) => String(typeof item === "string" ? item : item.reportYear ?? item.year ?? ""))
      .filter(Boolean);
    const uniqueYears = [...new Set(years)].sort((left, right) => right.localeCompare(left));
    yearOptions.value = [
      { label: "全部", value: "" },
      ...uniqueYears.map((year) => ({ label: year, value: year })),
    ];
    if (!queryModel.reportYear && uniqueYears.length) {
      queryModel.reportYear = uniqueYears[0];
    }
  } catch (error) {
    console.error("获取报送年度失败:", error);
    ElMessage.error("获取报送年度失败，请稍后重试");
  }
};

// 列表请求统一采用：组装参数 -> httpClient 请求 -> code 校验 -> 数据回填 -> 异常提示。
const queryPage = async (pageNum = currentPage.value, size = pageSize.value) => {
  const requestId = ++latestQueryRequestId;
  const revisionAtRequest = reportListRevision.value;
  if (reportListNeedsRefresh.value) {
    submitAuditVisible.value = false;
    submitAuditRow.value = null;
  }
  const [rangeStart = "", rangeEnd = ""] = queryModel.historyTime || [];
  const startDate = String(rangeStart).slice(0, 10);
  const endDate = String(rangeEnd).slice(0, 10);
  const startTime = startDate ? `${startDate} 00:00:00` : undefined;
  // 后端使用 updateTime < endTime，传入结束日期的次日零点以包含当天全部记录。
  const endTime = endDate
    ? dayjs(endDate).add(1, "day").format("YYYY-MM-DD 00:00:00")
    : undefined;
  tableLoading.value = true;
  try {
    const response = await httpClient.post(apiList.TableList, {
      pageNum,
      pageSize: size,
      orderBy: "",
      pageCount: true,
      reportYear: queryModel.reportYear,
      versionType: queryModel.versionType,
      auditStatus: queryModel.auditStatus,
      startTime,
      endTime,
    });

    if (requestId !== latestQueryRequestId) {
      return;
    }
    if (String(response.code) !== "0") {
      ElMessage.error(response.message || response.msg || "获取历史更新列表失败");
      return;
    }

    const rows = getPageRows(response.data);
    queriedRows.value = rows.map((row, index) => normalizeHistoryRow(row, index));
    total.value = Number(response.total ?? response.data?.total ?? rows.length);
    currentPage.value = pageNum;
    pageSize.value = size;
    loadedReportListRevision.value = revisionAtRequest;
  } catch (error) {
    if (requestId !== latestQueryRequestId) {
      return;
    }
    console.error("获取历史更新列表失败:", error);
    ElMessage.error("网络错误，请稍后重试");
  } finally {
    if (requestId === latestQueryRequestId) {
      tableLoading.value = false;
    }
  }
};

const resetQuery = () => {
  queryModel.reportYear = yearOptions.value.find((item) => item.value)?.value || "";
  queryModel.versionType = "";
  queryModel.auditStatus = "";
  queryModel.historyTime = [];
  queryModel.orgCode = "";
  queryPage(1);
};

const handlePageSizeChange = (sizeOrPage: number, maybeSize?: number) => {
  const size = maybeSize ?? sizeOrPage;
  queryPage(1, size);
};

const handleCurrentChange = (page: number) => {
  queryPage(Math.min(Math.max(page, 1), pageCount.value), pageSize.value);
};

onMounted(async () => {
  await loadReportYearOptions();
  await queryPage(1);
});

onActivated(() => {
  if (reportListNeedsRefresh.value) void queryPage();
});

const openSubmitAudit = (row: HistoryRow) => {
  if (row.sealed || submitAuditDisabled.value) {
    return;
  }
  submitAuditRow.value = row;
  submitAuditVisible.value = true;
};

const confirmSubmitAudit = async () => {
  if (!submitAuditRow.value || submitAuditLoading.value || submitAuditDisabled.value) {
    return;
  }
  submitAuditLoading.value = true;
  try {
    const response = await httpClient.post(apiList.OrgSubmit, {
      noticeId: String(submitAuditRow.value.noticeId ?? "").trim(),
      version: String(submitAuditRow.value.reportVersion ?? "").trim(),
    });
    if (String(response.code) !== "0") {
      throw new Error(response.msg || "提交审核失败");
    }
    ElMessage.success("历史更新记录已提交审核");
    submitAuditVisible.value = false;
    submitAuditRow.value = null;
    await queryPage(currentPage.value, pageSize.value);
  } catch (error) {
    console.error("提交审核失败:", error);
    ElMessage.error("提交审核失败，请稍后重试");
  } finally {
    submitAuditLoading.value = false;
  }
};

type CategoryQueryType = "save" | "select";

const queryCategoryData = async (row: HistoryRow, queryType: CategoryQueryType) => {
  try {
    const rowCategoryCode = Array.isArray(row.categoryCode) ? row.categoryCode[0] : row.categoryCode;
    const categoryCode = String(rowCategoryCode || "1010000");
    const response = await selectByCategoryCode({
      // year: row.reportYear || "",
      noticeId: row.noticeId ?? null,
      version: row.reportVersion || "",
      categoryCode,
      queryType,
      ...(row.orgCode ? { orgCode: row.orgCode } : {}),
    });

    if (String(response.code) !== "0") {
      ElMessage.error(response.message || response.msg || "查询填报数据失败");
      return null;
    }

    const responseData = response as any;
    const data = responseData.body ?? responseData.data?.body ?? responseData.data ?? {};
    sessionStorage.setItem("data-fill-category-query-result", JSON.stringify(data));
    return {
      data,
      categoryCode,
      orgCode: row.orgCode || "",
    };
  } catch (error) {
    console.error("查询填报数据失败:", error);
    ElMessage.error("网络错误，请稍后重试");
    return null;
  }
};

const handleAction = async (action: string, row: HistoryRow) => {
  if (action === "编辑" && (row.sealed || row.statusType === "submitted")) {
    return;
  }

  if (action === "提交审核") {
    openSubmitAudit(row);
    return;
  }

  const isDetail = action === "查看详情";
  const queryType: CategoryQueryType = isDetail ? "select" : "save";
  const categoryQuery = await queryCategoryData(row, queryType);
  if (!categoryQuery) {
    return;
  }
  const { data, orgCode, categoryCode } = categoryQuery;
  sessionStorage.setItem("data-fill-category-query-result", JSON.stringify(data));
  const dataToken = `${Date.now()}-${String(row.id ?? "")}-${queryType}`;
  sessionStorage.setItem(
    `data-fill-category-query-result:${dataToken}`,
    JSON.stringify(data),
  );

  if (isDetail) {
    router.push({
      path: "/data-fill-management/views/report-result/component/detail",
      query: {
        id: row.id,
        orgName: row.orgName,
        versionName: row.versionName ?? "",
        reportYear: row.reportYear,
        reportVersion: row.reportVersion,
        noticeId: row.noticeId ?? "",
        versionType: row.versionType ?? "",
        categoryCode,
        queryType,
        orgCode,
        source: "history-update",
        status: row.status,
        startTime: row.startTime ?? "",
        deadlineTime: row.deadlineTime ?? "",
        updateTime: row.updateTime ?? "",
        auditOption: row.auditOption ?? "",
        dataToken,
      },
    });
  } else {
    router.push({
      path: "/data-fill-management/views/edit-fill-content/index",
      query: {
        id: row.id,
        orgName: row.orgName,
        reportYear: row.reportYear,
        reportVersion: row.reportVersion,
        noticeId: row.noticeId ?? "",
        versionType: row.versionType ?? "",
        categoryCode,
        queryType,
        orgCode,
        source: "history-update",
        versionName: row.versionName ?? "",
        status: row.status,
        startTime: row.startTime ?? "",
        deadlineTime: row.deadlineTime ?? "",
        updateTime: row.updateTime ?? "",
        auditOption: row.auditOption ?? "",
        dataToken,
        metaignoreKeepAlive: "true",
      },
    });
  }
};
</script>

<style lang="scss" scoped>
.history-update-page {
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
  min-height: 84px;
  padding: 18px 16px;
  background: #fff;
}

.query-form {
  width: 100%;
  min-width: 0;
}

.query-grid {
  width: 100%;
  row-gap: 14px;
}

.query-control,
.query-content,
.query-range {
  width: 100%;
}

.query-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  // width: 100%;
  height: 32px;
}

.query-actions-col {
  display: flex;
  justify-content: flex-end;
  padding-right: 0px !important;
}

.query-actions-item {
  width: 100%;
  margin-bottom: 0;
}

.query-actions-item :deep(.el-form-item__content) {
  width: 100%;
  justify-content: flex-end;
}

.collapse-button {
  width: 38px;
  padding-left: 0;
  padding-right: 0;
}

.is-expanded {
  transform: rotate(180deg);
}

.table-panel {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-height: 0;
  margin-top: 10px;
  overflow: hidden;
  padding: 16px 16px 0;
  background: #fff;
}

.table-scroll {
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.history-table {
  width: 100%;
}

.history-table :deep(.el-table__header th.el-table__cell),
.history-table :deep(.el-table__body td.el-table__cell) {
  padding: 12px 0;
}

.history-table :deep(.cell) {
  padding: 0 14px;
  line-height: 24px;
}

.version-cell {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  min-width: 0;
  overflow: hidden;
  white-space: nowrap;
}

.sub-version-time {
  max-width: 100%;
  margin-top: 4px;
  overflow: hidden;
  color: #657995;
  font-size: 11px;
  font-weight: 400;
  line-height: 20px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.version-cell strong {
  color: #263c57;
  font-size: 15px;
  font-weight: 600;
  line-height: 22px;
  white-space: normal;
  overflow-wrap: anywhere;
  overflow: hidden;
  text-overflow: ellipsis;
}

.task-type-tag {
  display: inline-block;
  padding: 3px 8px;
  color: #477cc5;
  background: #edf4ff;
  border-radius: 4px;
}

.time-requirement {
  display: flex;
  flex-direction: column;
}

.audit-opinion {
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.version-cell.is-sub-version strong {
  font-size: 13px;
  line-height: 20px;
}

.form-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 7px 8px;
}

.form-tags span {
  display: inline-flex;
  align-items: center;
  min-height: 28px;
  padding: 2px 10px;
  border: 1px solid #cfe0f5;
  border-radius: 15px;
  background: #f4f8fd;
  color: #426b98;
  box-sizing: border-box;
  font-size: 10px;
  line-height: 22px;
}

.form-tags i {
  color: #909399;
  font-size: 10px;
  font-style: normal;
}

.form-tags.is-sub-version span,
.form-tags.is-sub-version i {
  font-size: 10px;
}

.form-tags.is-sub-version span {
  min-height: 24px;
  padding: 1px 8px;
  line-height: 18px;
}

.history-table :deep(.el-table__row--level-1) {
  overflow-y: visible;
}

.history-table :deep(.el-table__expand-icon) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  flex: none;
  border: 0;
  border-radius: 0;
  color: #606b78;
  font-size: 15px;
  margin-right: 2px;
}

.history-table :deep(.version-column .cell) {
  display: flex;
  align-items: center;
  min-width: 0;
  white-space: nowrap;
}

.history-table :deep(.version-column .el-table__indent) {
  flex: none;
}

.history-table :deep(.el-table__expand-icon > .el-icon) {
  font-size: 15px;
}

.status {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: var(--status-color);
  line-height: 20px;
}

.status i {
  position: relative;
  width: 10px;
  height: 10px;
  flex: none;
  border-radius: 50%;
  background: var(--status-bg);
}

.status i::after {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--status-dot);
  content: "";
  transform: translate(-50%, -50%);
}

.status.pending {
  --status-color: #c07a13;
  --status-dot: #c07a13;
  --status-bg: #f8e4bd;
}

.status.submitted {
  --status-color: #3573f3;
  --status-dot: #3573f3;
  --status-bg: #dbe7ff;
}

.status.passed {
  --status-color: #28a464;
  --status-dot: #28a464;
  --status-bg: #d9f2e5;
}

.status.rejected {
  --status-color: #d14343;
  --status-dot: #d14343;
  --status-bg: #f8dada;
}

.status.overdue {
  --status-color: #9b6bca;
  --status-dot: #9b6bca;
  --status-bg: #eee2f8;
}

.status.sealed {
  --status-color: #606a75;
  --status-dot: #606a75;
  --status-bg: #e1e5ea;
}

.row-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  white-space: nowrap;
}

.row-actions :deep(.el-button) {
  height: 20px;
  margin-left: 0;
  padding: 0;
  color: #3573f3;
  font-size: 14px;
  line-height: 20px;
}

.row-actions :deep(.el-button.is-disabled) {
  color: #b6bbc4;
}

.row-actions :deep(.el-button.is-disabled .action-icon) {
  filter: brightness(0) saturate(100%) invert(80%) sepia(8%) saturate(193%) hue-rotate(179deg) brightness(92%) contrast(88%);
}

.row-actions :deep(.el-button [class*="kui-icon-"]) {
  margin-right: 3px;
  color: inherit;
  font-size: 14px;
}

.action-icon {
  width: 12px;
  height: 12px;
  margin-right: 5px;
  flex: none;
}

.pagination-bar {
  flex: none;
  justify-content: flex-end;
  height: 50px;
}

:deep(.el-select) {
  --el-input-height: 32px;
}

:deep(.el-button) {
  height: 32px;
  border-radius: 3px;
}

:deep(.query-form .el-form-item) {
  margin-bottom: 0;
}

:deep(.query-grid .el-col) {
  margin-bottom: 0;
}

:deep(.query-form .el-form-item__label) {
  color: #606266;
}

:deep(.query-form .el-form-item__content) {
  min-width: 0;
}

:deep(.query-form .kui-select),
:deep(.query-form .el-select),
:deep(.query-form .el-input),
:deep(.query-form .el-date-editor) {
  width: 100%;
}

.query-actions :deep(.el-button--default) {
  background: #fff;
  color: #606266;
}

:deep(.el-button--primary) {
  border-color: #3573f3;
  background-color: #3573f3;
}

:deep(.el-button--primary:hover),
:deep(.el-button--primary:focus) {
  border-color: #3573f3;
  background-color: #3573f3;
}

:deep(.el-table th.el-table__cell) {
  height: 36px;
  background: #fafafa;
  color: #303133;
  font-weight: 600;
}

:deep(.el-table .el-table__cell) {
  border-right: 0;
  border-bottom: 1px solid #edf1f7;
  padding: 8px 0;
  color: #606266;
  font-size: 13px;
}

:deep(.el-table th.el-table__cell) {
  border-right: 0;
  border-top: 0;
  background: #fafafa;
}

:deep(.el-table__body tr:hover > td.el-table__cell) {
  background: #f5f8fc;
}

@media (max-width: 1100px) {
  .query-panel {
    padding: 16px 20px;
  }

  .table-scroll {
    overflow: auto;
  }
}
</style>
