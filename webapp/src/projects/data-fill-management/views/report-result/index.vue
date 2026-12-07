<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="report-result-page">
      <section class="query-panel">
        <kui-form class="query-form" :model="queryModel" :label-width="110" :col-num="-1">
          <kui-row :gutter="24" class="query-grid">
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4" class="query-condition-col">
              <kui-form-item label="任务名称" prop="noticeId">
                <kui-select v-model="queryModel.noticeId" class="query-control" :options="taskNameOptions"
                  placeholder="请选择" clearable filterable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4" class="query-condition-col">
              <kui-form-item label="机构名称/代码" prop="orgName">
                <kui-input v-model="queryModel.orgName" class="query-control" placeholder="请输入机构名称/代码" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4" class="query-condition-col">
              <kui-form-item label="机构类型" prop="orgType">
                <el-select v-model="queryModel.orgType" class="query-control" popper-class="report-org-type-popper" clearable>
                  <el-option label="全部" value="" />
                  <el-option-group v-for="group in orgTypeGroups" :key="group.label" :label="group.label">
                    <el-option v-for="item in group.options" :key="item.value" :label="item.label"
                      :value="item.value" />
                  </el-option-group>
                </el-select>
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4" class="query-condition-col">
              <kui-form-item label="所属证监局" prop="regulator">
                <kui-select v-model="queryModel.regulator" class="query-control" :options="regulatorOptions"
                  clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4" class="query-condition-col">
              <kui-form-item label="报送状态" prop="submitStatus">
                <kui-select v-model="queryModel.submitStatus" class="query-control" :options="submitStatusOptions"
                  clearable />
              </kui-form-item>
            </kui-col>
            <kui-col
              :xs="24"
              :sm="12"
              :md="8"
              :lg="{ span: 6, offset: 12 }"
              :xl="{ span: 4, offset: 0 }"
              class="query-actions-col"
            >
              <div class="query-actions">
                <kui-button type="primary" @click="queryPage(1)">查询</kui-button>
                <kui-button type="default" @click="resetQuery">重置</kui-button>
              </div>
            </kui-col>
          </kui-row>
        </kui-form>
      </section>

      <section class="table-panel">
        <div class="toolbar">
          <kui-button type="primary" :auth="REPORT_RESULT_PERMISSION_IDS.batchReview" @click="batchReview">
            <img class="btn-icon" :src="batchReviewIcon" alt="" />
            批量审核
          </kui-button>
          <kui-button class="light-action" :auth="REPORT_RESULT_PERMISSION_IDS.batchUrge" plain @click="batchUrge">
            <img class="btn-icon" :src="urgeIcon" alt="" />
            批量催办
          </kui-button>
          <kui-button class="light-action" :auth="REPORT_RESULT_PERMISSION_IDS.seal" plain @click="sealRows">
            <img class="btn-icon" :src="lockIcon" alt="" />
            封板
          </kui-button>
          <kui-button class="light-action" plain :loading="exportLoading" @click="exportReportList">
            <img class="btn-icon" :src="downloadIcon" alt="" />
            批量导出
          </kui-button>
        </div>

        <div class="table-scroll">
          <el-table ref="resultTableRef" v-loading="tableLoading" :data="pagedRows" class="result-table" row-key="id"
            @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="48" reserve-selection />
            <el-table-column prop="title" label="通知任务名称" min-width="180" show-overflow-tooltip />
            <el-table-column label="报告期" min-width="190">
              <template #default="{ row }">{{ row.startMonth && row.endMonth
                ? `${row.startMonth} 至 ${row.endMonth}` : `${row.reportYear}年度` }}</template>
            </el-table-column>
            <el-table-column label="机构名称" min-width="240">
              <template #default="{ row }">
                <div class="org-name">{{ row.orgName }}</div>
                <div class="org-code">{{ row.orgCode }}</div>
              </template>
            </el-table-column>
            <el-table-column prop="orgType" label="机构类型" min-width="150" />
            <el-table-column prop="regulator" label="所属证监局" min-width="160" />
            <el-table-column prop="updateTime" label="更新时间" min-width="190" />
            <el-table-column label="报送状态" min-width="150">
              <template #default="{ row }">
                <span :class="['status', row.statusType]">
                  <i></i>
                  {{ row.statusText }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <div class="row-actions">
                  <button type="button" class="text-action" @click="openDetail(row)">
                    <img class="action-icon" :src="detailsIcon" alt="" />
                    查看详情
                  </button>
                  <button v-if="canReview(row)" type="button" class="text-action" @click="reviewRow(row)">
                    <img class="action-icon" :src="reviewIcon" alt="" />
                    审核
                  </button>
                  <button v-if="canUrge(row)" type="button" class="text-action" @click="urgeRow(row)">
                    <img class="action-icon" :src="urgeIcon" alt="" />
                    催办
                  </button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" class="pagination-bar"
          layout="total, sizes, prev, pager, next, jumper" :page-sizes="pageSizes" :total="total"
          @size-change="handlePageSizeChange" @current-change="handleCurrentChange" />
      </section>
    </div>
    <SealBoardDialog v-model="sealDialogVisible" :task-options="sealTaskOptions" :task-loading="sealTaskLoading"
      :card-loading="sealCardLoading" :confirm-loading="sealLoading" :card-data="sealCardData"
      @task-change="handleSealTaskChange" @confirm="confirmSealBoard" />
    <AuditDialog v-model="auditDialogVisible" :mode="auditDialogMode" :row="auditDialogRow" @pass="confirmAuditPass"
      @reject="confirmAuditReject" />
  </page-wrapper>
</template>

<script lang="ts" setup name="DataFillReportResult">
import { computed, nextTick, onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { httpClient } from "@szkingdom.koca/template/utils/http/request";
import { usePermission } from "@szkingdom.koca/template/hooks";
import { useRouter } from "vue-router";
import batchReviewIcon from "../../images/batchReview.svg";
import detailsIcon from "../../images/details.svg";
import downloadIcon from "../../images/Download.svg";
import lockIcon from "../../images/lock.svg";
import reviewIcon from "../../images/review.svg";
import urgeIcon from "../../images/urge.svg";
import AuditDialog from "./AuditDialog.vue";
import SealBoardDialog from "./SealBoardDialog.vue";
import apiList from "./url.config";
import {
  REPORT_RESULT_AUDIT_STATUS_OPTIONS,
  reportAuditStatusMeta,
  type ReportStatusType,
} from "./reportStatus";
import { useUserStore } from "@szkingdom.koca/template/store/modules/user";

const router = useRouter();
const userStore = useUserStore();
const permission = usePermission();

const REPORT_RESULT_PERMISSION_IDS = {
  batchReview: 2310010301,
  batchUrge: 2310010302,
  seal: 2310010303,
  review: 2310010304,
  urge: 2310010305,
} as const;

interface ReportRow {
  id: number | string;
  noticeId?: string;
  title: string;
  versionType: string;
  reportVersion: string;
  reportYear: string;
  startMonth?: string;
  endMonth?: string;
  orgName: string;
  orgCode: string;
  orgType: string;
  regulator: string;
  startTime?: string;
  deadlineTime?: string;
  updateTime: string;
  status: string;
  statusText: string;
  statusType: ReportStatusType;
  auditOption?: string;
}

interface IndicatorCardData {
  year?: string;
  currentYearNotifiedOrgCount?: number;
  submittedOrgCount?: number;
  pendingReviewUpdateCount?: number;
  overdueUnsubmittedOrgCount?: number;
  approvedOrgCount?: number;
  nonSubmittedCount?: number;
}

const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const tableLoading = ref(false);
const resultTableRef = ref<{ clearSelection: () => void } | null>(null);
const auditLoading = ref(false);
const urgeLoading = ref(false);
const sealLoading = ref(false);
const exportLoading = ref(false);
const sealTaskLoading = ref(false);
const sealCardLoading = ref(false);
const selectedRows = ref<ReportRow[]>([]);
const filteredRows = ref<ReportRow[]>([]);
const sealDialogVisible = ref(false);
const sealTaskOptions = ref<{ label: string; value: string }[]>([]);
const sealCardData = ref<IndicatorCardData | null>(null);
const auditDialogVisible = ref(false);
const auditDialogMode = ref<"single" | "batch">("single");
const auditDialogRow = ref<ReportRow | null>(null);
const auditBatchRows = ref<ReportRow[]>([]);
const queryModel = reactive({
  noticeId: "",
  orgName: "",
  orgType: "",
  regulator: "",
  submitStatus: "",
  updateRange: [] as string[],
});

const taskNameOptions = ref<{ label: string; value: string }[]>([]);
const EMPTY_NOTICE_ID_PREFIX = "__EMPTY_NOTICE_ID__";
const normalizeQueryText = (value: unknown) => String(value ?? "").trim();
const normalizeSelectedNoticeId = (value: unknown) => {
  const normalizedValue = normalizeQueryText(value);
  if (!normalizedValue.startsWith(EMPTY_NOTICE_ID_PREFIX)) return normalizedValue;
  return taskNameOptions.value.find((item) => item.value === normalizedValue)?.label || "";
};
let latestQueryRequestId = 0;

const loadTaskNameOptions = async () => {
  try {
    const response = await httpClient.get(`${apiList.GetReportVersionList}/all`);
    if (response?.code !== undefined && String(response.code) !== "0") {
      throw new Error(response.msg || "获取任务名称失败");
    }
    const payload = getResponseBody(response);
    const rows = Array.isArray(payload)
      ? payload
      : payload?.records || payload?.rows || payload?.list || payload?.data || [];
    taskNameOptions.value = (Array.isArray(rows) ? rows : [])
      .map((item: any, index: number) => {
        const noticeId = String(item?.noticeId ?? item?.id ?? "").trim();
        return {
          label: String(item?.title ?? item?.noticeTitle ?? item?.taskName ?? "").trim(),
          value: noticeId || `${EMPTY_NOTICE_ID_PREFIX}${index}`,
        };
      })
      .filter((item) => item.label);
  } catch (error) {
    taskNameOptions.value = [];
    console.error("获取任务名称失败:", error);
    ElMessage.error("获取任务名称失败，请稍后重试");
  }
};

const getResponseBody = (response: any) => {
  if (response && typeof response === "object") {
    return response.body ?? response.data?.body ?? response.data ?? [];
  }
  return response ?? [];
};

const orgTypeGroups = ref<Array<{
  label: string;
  options: Array<{ label: string; value: string }>;
}>>([]);

const normalizeOrgTypeOption = (item: any) => {
  const label = String(item?.itemName ?? item?.dictItemName ?? item?.orgTypeName ?? item?.name ?? item ?? "").trim();
  const value = String(item?.itemCode ?? item?.dictValue ?? item?.value ?? label).trim();
  return label && value ? { label, value } : null;
};

const loadOrgTypeOptions = async () => {
  try {
    const response = await httpClient.get(apiList.GetOrgTypeDict);
    if (String(response.code) !== "0") {
      throw new Error(response.msg || "获取机构类型失败");
    }
    const data = response.data as any;
    if (Array.isArray(data)) {
      const groupMap = new Map<string, Array<{ label: string; value: string }>>();
      data.forEach((item) => {
        const option = normalizeOrgTypeOption(item);
        if (!option) return;
        const groupName = String(item?.groupName ?? item?.categoryName ?? item?.parentItemName ?? "机构类型").trim();
        const options = groupMap.get(groupName) ?? [];
        options.push(option);
        groupMap.set(groupName, options);
      });
      orgTypeGroups.value = [...groupMap].map(([label, options]) => ({ label, options }));
    } else if (data && typeof data === "object") {
      orgTypeGroups.value = Object.entries(data)
        .map(([label, items]) => ({
          label,
          options: (Array.isArray(items) ? items : [])
            .map(normalizeOrgTypeOption)
            .filter((item): item is { label: string; value: string } => item !== null),
        }))
        .filter((group) => group.options.length);
    } else {
      orgTypeGroups.value = [];
    }
  } catch (error) {
    orgTypeGroups.value = [];
    console.error("获取机构类型失败:", error);
    ElMessage.error("获取机构类型失败，请稍后重试");
  }
};

const regulatorOptions = ref([{ label: "全部", value: "" }]);

const loadCsrcRegionOptions = async () => {
  try {
    const response = await httpClient.get<string[]>(apiList.GetCsrcRegionName);
    if (String(response.code) !== "0") {
      throw new Error(response.msg || "获取所属证监局失败");
    }
    const names = (Array.isArray(response.data) ? response.data : [])
      .map((name) => String(name ?? "").trim())
      .filter(Boolean);
    const uniqueNames = [...new Set(names)];
    regulatorOptions.value = [
      { label: "全部", value: "" },
      ...uniqueNames.map((name) => ({ label: name, value: name })),
    ];
  } catch (error) {
    regulatorOptions.value = [{ label: "全部", value: "" }];
    console.error("获取所属证监局失败:", error);
    ElMessage.error("获取所属证监局失败，请稍后重试");
  }
};

const submitStatusOptions = [{ label: "全部", value: "" }, ...REPORT_RESULT_AUDIT_STATUS_OPTIONS];

const pageCount = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)));
const pagedRows = computed(() => filteredRows.value);

const queryPage = async (pageNum = currentPage.value, size = pageSize.value) => {
  const requestId = ++latestQueryRequestId;
  tableLoading.value = true;
  filteredRows.value = [];
  try {
    const response = await httpClient.post(apiList.GetRegulatorReportList, {
      pageNum,
      pageSize: size,
      orderBy: "",
      pageCount: true,
      noticeId: normalizeSelectedNoticeId(queryModel.noticeId),
      orgNameOrCode: normalizeQueryText(queryModel.orgName),
      orgType: normalizeQueryText(queryModel.orgType),
      csrcRegionName: normalizeQueryText(queryModel.regulator),
      auditStatus: normalizeQueryText(queryModel.submitStatus),
      idIssAgcy: "",
    });
    if (String(response.code) !== "0") {
      throw new Error(response.msg || "获取报送结果列表失败");
    }
    if (requestId !== latestQueryRequestId) {
      return;
    }
    const rows = Array.isArray(response.data) ? response.data : [];
    filteredRows.value = rows.map((row: Record<string, any>, index: number) => {
      const rawStatus = String(row.status ?? row.auditStatus ?? "NON_SUBMITTED").trim().toUpperCase();
      const status = reportAuditStatusMeta(rawStatus, "report-result");
      const noticeId = String(row.noticeId ?? row.id ?? `${pageNum}-${index}`);
      return {
        id: `${row.versionType || ""}:${noticeId}:${row.orgCode || ""}`,
        noticeId,
        title: String(row.title ?? "-"),
        versionType: String(row.versionType ?? "").trim().toUpperCase(),
        reportVersion: String(row.reportVersion ?? ""),
        reportYear: String(row.reportYear ?? ""),
        startMonth: row.startMonth || "",
        endMonth: row.endMonth || "",
        orgName: String(row.orgName ?? ""),
        orgCode: String(row.orgCode ?? ""),
        orgType: String(row.orgType ?? ""),
        regulator: String(row.csrcRegionName ?? ""),
        startTime: String(row.startTime ?? ""),
        deadlineTime: String(row.deadlineTime ?? ""),
        updateTime: String(row.updateTime ?? ""),
        status: rawStatus,
        statusText: status.text,
        statusType: status.type,
        auditOption: String(row.auditOption ?? ""),
      };
    });
    total.value = Number(response.total ?? rows.length);
    currentPage.value = pageNum;
    pageSize.value = size;
    selectedRows.value = [];
    await nextTick();
    resultTableRef.value?.clearSelection();
  } catch (error) {
    if (requestId !== latestQueryRequestId) {
      return;
    }
    filteredRows.value = [];
    total.value = 0;
    selectedRows.value = [];
    await nextTick();
    resultTableRef.value?.clearSelection();
    console.error("获取报送结果列表失败:", error);
    ElMessage.error("获取报送结果列表失败，请稍后重试");
  } finally {
    if (requestId === latestQueryRequestId) {
      tableLoading.value = false;
    }
  }
};

const resetQuery = () => {
  queryModel.noticeId = "";
  queryModel.orgName = "";
  queryModel.orgType = "";
  queryModel.regulator = "";
  queryModel.submitStatus = "";
  queryModel.updateRange = [];
  queryPage(1);
};

const handlePageSizeChange = (size: number) => {
  queryPage(1, size);
};

const handleCurrentChange = (page: number) => {
  queryPage(Math.min(Math.max(page, 1), pageCount.value), pageSize.value);
};

const handleSelectionChange = (rows: ReportRow[]) => {
  selectedRows.value = rows;
};

const batchReview = () => {
  if (!selectedRows.value.length) {
    ElMessage.warning("请选择待审核记录");
    return;
  }

  const invalidRows = selectedRows.value.filter((row) => !canReviewByStatus(row));
  if (invalidRows.length) {
    ElMessage.warning("只能选择报送状态为待审核的数据");
    return;
  }

  auditDialogMode.value = "batch";
  auditDialogRow.value = null;
  auditBatchRows.value = [...selectedRows.value];
  auditDialogVisible.value = true;
};
const canReviewByStatus = (row: ReportRow) => row.status === "SUBMITTED";
const canReview = (row: ReportRow) =>
  canReviewByStatus(row) && permission.isAuth(REPORT_RESULT_PERMISSION_IDS.review);
const canUrgeByStatus = (row: ReportRow) =>
  row.versionType === "NOTICE" && ["NON_SUBMITTED", "OVERDUE"].includes(row.status);
const canUrge = (row: ReportRow) => canUrgeByStatus(row) && permission.isAuth(REPORT_RESULT_PERMISSION_IDS.urge);

const submitUrge = async (rows: ReportRow[]) => {
  if (urgeLoading.value) return;
  urgeLoading.value = true;
  try {
    const response = await httpClient.post(
      apiList.RegulatorBatchUrge,
      rows.map((row) => ({
        versionType: row.versionType,
        noticeId: row.noticeId,
        reportYear: row.reportYear,
        orgCode: row.orgCode,
        reportVersion: row.reportVersion,
      })),
    );
    if (String(response.code) !== "0") {
      throw new Error(response.msg || "催办失败");
    }
    ElMessage.success(rows.length > 1 ? `已向 ${rows.length} 家机构发送催办提醒` : "已发送催办提醒");
    selectedRows.value = [];
    await queryPage(currentPage.value, pageSize.value);
  } catch (error) {
    console.error("催办失败:", error);
    ElMessage.error("催办失败，请稍后重试");
  } finally {
    urgeLoading.value = false;
  }
};

const batchUrge = async () => {
  if (!selectedRows.value.length) {
    ElMessage.warning("请选择待提交或已延期的数据");
    return;
  }

  const invalidRows = selectedRows.value.filter((row) => !canUrgeByStatus(row));
  if (invalidRows.length) {
    ElMessage.warning("批量催办只能选择版本类型为通知且报送状态为待提交或已延期的数据");
    return;
  }

  await submitUrge(selectedRows.value);
};
const loadSealCardByTask = async (noticeId: string) => {
  if (!noticeId) {
    sealCardData.value = null;
    return;
  }
  sealCardLoading.value = true;
  try {
    const response = await httpClient.post<IndicatorCardData>(
      `${apiList.GetCardByYear}/${encodeURIComponent(noticeId)}`,
      {},
    );
    const responseData = response as any;
    if (responseData.code !== undefined && String(responseData.code) !== "0") {
      throw new Error(responseData.msg || "获取封板指标卡失败");
    }
    sealCardData.value = (getResponseBody(responseData) ?? {}) as IndicatorCardData;
  } catch (error) {
    sealCardData.value = null;
    console.error("获取封板指标卡失败:", error);
    ElMessage.error("获取封板指标卡失败，请稍后重试");
  } finally {
    sealCardLoading.value = false;
  }
};

const loadSealTaskOptions = async () => {
  sealTaskLoading.value = true;
  sealCardData.value = null;
  try {
    const response = await httpClient.get(`${apiList.GetReportVersionList}/fb`);
    const responseData = response as any;
    if (responseData.code !== undefined && String(responseData.code) !== "0") {
      throw new Error(responseData.msg || "获取通知任务失败");
    }
    const payload = getResponseBody(responseData);
    const rows = Array.isArray(payload)
      ? payload
      : payload?.records || payload?.rows || payload?.list || payload?.data || [];
    sealTaskOptions.value = (Array.isArray(rows) ? rows : []).map((item: any) => ({
      label: String(item?.title ?? item?.noticeTitle ?? item?.taskName ?? "").trim(),
      value: String(item?.noticeId ?? item?.id ?? "").trim(),
    })).filter((item) => item.label && item.value);
    const defaultNoticeId = sealTaskOptions.value[0]?.value || "";
    if (!defaultNoticeId) {
      ElMessage.warning("暂无可封板通知任务");
      return;
    }
    await loadSealCardByTask(defaultNoticeId);
  } catch (error) {
    sealTaskOptions.value = [];
    console.error("获取封板通知任务失败:", error);
    ElMessage.error("获取通知任务失败，请稍后重试");
  } finally {
    sealTaskLoading.value = false;
  }
};

const sealRows = async () => {
  sealDialogVisible.value = true;
  await loadSealTaskOptions();
};

const exportReportList = async () => {
  if (exportLoading.value) {
    return;
  }

  exportLoading.value = true;
  try {
    await httpClient.post(
      apiList.DownloadRegulatorReportList,
      {
        pageNum: 0,
        pageSize: 0,
        orderBy: "",
        pageCount: true,
        noticeId: normalizeSelectedNoticeId(queryModel.noticeId),
        orgNameOrCode: normalizeQueryText(queryModel.orgName),
        orgType: normalizeQueryText(queryModel.orgType),
        csrcRegionName: normalizeQueryText(queryModel.regulator),
        auditStatus: normalizeQueryText(queryModel.submitStatus),
        idIssAgcy: "",
      },
      { downloadFile: true },
    );
    ElMessage.success("导出成功");
  } catch (error) {
    console.error("导出报送结果列表失败:", error);
    ElMessage.error("导出失败，请稍后重试");
  } finally {
    exportLoading.value = false;
  }
};

const handleSealTaskChange = (noticeId: string) => {
  loadSealCardByTask(noticeId);
};

const confirmSealBoard = async (noticeId: string) => {
  if (sealLoading.value) return;
  if (!noticeId) {
    ElMessage.warning("请选择通知任务");
    return;
  }

  sealLoading.value = true;
  try {
    const response = await httpClient.post(apiList.RegulatorSeal, { noticeId });
    const responseData = response as any;
    if (responseData.code !== undefined && String(responseData.code) !== "0") {
      throw new Error(responseData.msg || "封板失败");
    }
    ElMessage.success("任务封板成功");
    sealDialogVisible.value = false;
    selectedRows.value = [];
    await queryPage(currentPage.value);
  } catch (error) {
    console.error("封板失败:", error);
    ElMessage.error("封板失败，请稍后重试");
  } finally {
    sealLoading.value = false;
  }
};
const openDetail = (row: ReportRow) => {
  router.push({
    path: "/data-fill-management/views/report-result/component/detail",
    query: {
      id: row.id,
      orgName: row.orgName,
      title: row.title,
      orgCode: row.orgCode,
      reportVersion:row.reportVersion,
      noticeId:row.noticeId,
      versionType: row.versionType,
      reportYear: row.reportYear,
      source: "report-result",
      startTime: row.startTime ?? "",
      deadlineTime: row.deadlineTime ?? "",
      updateTime: row.updateTime ?? "",
      status: row.status,
      auditOption: row.auditOption ?? "",
    },
  });
};
const reviewRow = (row: ReportRow) => {
  auditDialogMode.value = "single";
  auditDialogRow.value = row;
  auditBatchRows.value = [];
  auditDialogVisible.value = true;
};
const currentUserId = () => {
  const store = userStore as any;
  const userInfo = store.getUserInfo ?? store.userInfo ?? {};
  const detail = store.detail ?? {};
  return String(userInfo.userId ?? userInfo.userNo ?? detail.userId ?? detail.userNo ?? "");
};

const submitAudit = async (auditStatus: "REJECT" | "PASS", opinion: string) => {
  if (auditLoading.value) return;
  const rows = auditDialogMode.value === "batch"
    ? auditBatchRows.value
    : auditDialogRow.value
      ? [auditDialogRow.value]
      : [];
  if (!rows.length) {
    ElMessage.warning("请选择需要审核的数据");
    return;
  }

  auditLoading.value = true;
  try {
    const response = await httpClient.post(apiList.RegulatorBatchAudit, {
      auditList: rows.map((row) => ({
        versionType: row.versionType,
        noticeId: row.noticeId,
        orgCode: row.orgCode,
        reportYear: row.reportYear,
        reportVersion: row.reportVersion,
      })),
      auditStatus,
      opinion,
      userId: currentUserId(),
    });
    if (String(response.code) !== "0") {
      throw new Error(response.msg || "审核失败");
    }
    ElMessage.success(auditStatus === "PASS" ? "审核通过成功" : "审核驳回成功");
    auditDialogVisible.value = false;
    auditBatchRows.value = [];
    auditDialogRow.value = null;
    selectedRows.value = [];
    await queryPage(currentPage.value);
  } catch (error) {
    console.error("审核失败:", error);
    ElMessage.error("审核失败，请稍后重试");
  } finally {
    auditLoading.value = false;
  }
};
const confirmAuditPass = (opinion: string) => submitAudit("PASS", opinion);
const confirmAuditReject = (opinion: string) => submitAudit("REJECT", opinion);
const urgeRow = async (row: ReportRow) => {
  if (!canUrgeByStatus(row)) {
    ElMessage.warning("只能催办报送状态为待提交或已延期的数据");
    return;
  }

  await submitUrge([row]);
};

onMounted(() => {
  loadCsrcRegionOptions();
  loadOrgTypeOptions();
  loadTaskNameOptions();
  queryPage(1);
});
</script>

<style lang="scss" scoped>
.report-result-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  overflow: hidden;
  color: #606266;
  font-size: 14px;
}


.query-panel {
  flex: none;
  padding: 18px 16px;
  background: #fff;
}

.query-grid,
.query-form {
  width: 100%;
}

.query-grid {
  row-gap: 14px;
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
  overflow: hidden;
  margin-top: 10px;
  padding: 18px 20px 0;
  background: #fff;
}

.toolbar {
  display: flex;
  flex: none;
  margin-bottom: 12px;
}

.btn-icon {
  width: 14px;
  height: 14px;
  margin-right: 4px;
}

.light-action {
  border-color: #d7e4ff !important;
  background: #e8f0ff !important;
  color: #3573f3;
}

.table-scroll {
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.result-table {
  width: 100%;
  min-width: 1200px;
}

.org-name {
  color: #303133;
  font-weight: 600;
  line-height: 22px;
}

.org-code {
  margin-top: 2px;
  color: #606266;
  line-height: 20px;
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

.status.rejected,
.status.overdue {
  --status-color: #d14343;
  --status-dot: #d14343;
  --status-bg: #f8dada;
}

.status.sealed {
  --status-color: #606a75;
  --status-dot: #606a75;
  --status-bg: #e1e5ea;
}

.row-actions {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 14px;
  white-space: nowrap;
}

.text-action {
  display: inline-flex;
  align-items: center;
  padding: 0;
  border: 0;
  background: transparent;
  color: #3573f3;
  font: inherit;
  cursor: pointer;
}

.action-icon {
  width: 14px;
  height: 14px;
  margin-right: 4px;
}

.pagination-bar {
  flex: none;
  justify-content: flex-end;
  height: 50px;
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

:deep(.el-button) {
  height: 32px;
  border-radius: 3px;
}

:deep(.query-form .el-form-item) {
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

:deep(.el-table th.el-table__cell) {
  height: 38px;
  background: #fafafa;
  color: #303133;
  font-weight: 600;
}

:deep(.el-table .el-table__cell) {
  padding: 9px 0;
  border-bottom-color: #edf1f7;
}

:deep(.el-checkbox__input.is-checked .el-checkbox__inner),
:deep(.el-checkbox__input.is-indeterminate .el-checkbox__inner) {
  border-color: #3573f3;
  background-color: #3573f3;
}

:global(.report-org-type-popper .el-select-dropdown__item) {
  height: 34px;
  padding-left: 28px;
  color: #606266;
  font-size: 15px;
  line-height: 34px;
}

:global(.report-org-type-popper .el-select-dropdown__item.is-selected) {
  color: #3573f3;
  font-weight: 700;
}

:global(.report-org-type-popper .el-select-dropdown__item.is-selected::before) {
  margin-right: 8px;
  color: #303133;
  content: "✓";
}

:global(.report-org-type-popper .el-select-group__title) {
  height: 32px;
  padding-left: 28px;
  color: #b6bbc4;
  font-size: 15px;
  font-weight: 700;
  line-height: 32px;
}

</style>
