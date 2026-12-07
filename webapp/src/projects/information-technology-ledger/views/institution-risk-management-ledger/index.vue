<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="ledger-page">
      <section class="query-panel">
        <kui-form :model="queryModel" :label-width="78" :col-num="-1" class="query-form">
          <kui-row :gutter="24" class="query-grid">
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="6">
              <kui-form-item label="机构名称" prop="keyword">
                <kui-input v-model="queryModel.keyword" class="query-control" placeholder="搜索机构名称、统一社会信用代码、系统名称等" clearable @keyup.enter="queryPage" />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="6">
              <kui-form-item label="机构类型" prop="orgType">
                <kui-select v-model="queryModel.orgType" :options="orgTypeOptions" class="query-control" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="6">
              <kui-form-item label="所属证监局" prop="csrcRegionName">
                <kui-select v-model="queryModel.csrcRegionName" :options="regionOptions" class="query-control" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :xs="24" :sm="12" :md="8" :lg="6" :xl="6">
              <kui-form-item label="填报年度" prop="reportYear">
                <kui-select v-model="queryModel.reportYear" :options="yearOptions" class="query-control" />
              </kui-form-item>
            </kui-col>
            <kui-col :span="24" class="query-actions-col">
              <div class="query-actions">
                <kui-button type="primary" @click="queryPage">查询</kui-button>
                <kui-button type="default" @click="resetQuery">重置</kui-button>
              </div>
            </kui-col>
          </kui-row>
        </kui-form>
      </section>

      <section class="table-panel">
        <div v-if="canExport" class="toolbar">
          <kui-button type="primary" @click="exportLedger">
            <img class="btn-icon" :src="downloadIcon" alt="" />导出台账
          </kui-button>
        </div>
        <div class="table-scroll">
          <el-table v-loading="tableLoading" :data="tableRows" class="ledger-table">
            <el-table-column prop="orgName" label="机构名称" min-width="180" fixed="left" show-overflow-tooltip>
              <template #default="{ row }">
                <button type="button" class="org-name" @click="openDetail(row)">{{ row.orgName }}</button>
              </template>
            </el-table-column>
            <el-table-column prop="csrcRegionName" label="所属证监局" min-width="130" />
            <el-table-column prop="orgType" label="机构类型" min-width="120" />
            <el-table-column prop="levelProtectionSystemCount" label="等级保护备案系统数" min-width="170" />
            <el-table-column prop="commercialCryptoAssessmentTime" label="最近一次商用密码评估时间" min-width="200" />
            <el-table-column prop="ciiProtectionAssessmentTime" label="最近一次关基保护评估时间" min-width="200">
              <template #default="{ row }">{{ row.ciiProtectionAssessmentTime || "未涉及" }}</template>
            </el-table-column>
            <el-table-column prop="attackDefenseDrillTime" label="最近一次攻防演习时间" min-width="190">
              <template #default="{ row }">{{ formatDateRange(row.attackDefenseDrillTime) }}</template>
            </el-table-column>
            <el-table-column prop="majorChangePlanReportTime" label="重大变更计划上报时间（限核心机构）" min-width="240">
              <template #default="{ row }">{{ formatDateRange(row.majorChangePlanReportTime, "不适用") }}</template>
            </el-table-column>
            <el-table-column prop="latestMajorChangeTime" label="最近一次重大变更时间（限核心机构）" min-width="240">
              <template #default="{ row }">{{ formatDateRange(row.latestMajorChangeTime, "不适用") }}</template>
            </el-table-column>
            <el-table-column prop="importantSystemStressTestTime" label="最近一次重要信息系统压力测试时间" min-width="230" />
            <el-table-column v-if="canView" label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <button type="button" class="text-action" @click="openDetail(row)">
                  <img class="action-icon" :src="detailsIcon" alt="" />查看详情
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

<script lang="ts" setup name="InstitutionRiskManagementLedger">
  import { computed, onMounted, reactive, ref } from "vue";
  import { useRouter } from "vue-router";
  import { usePermission } from "@szkingdom.koca/template/hooks";
  import { ElMessage } from "element-plus";
  import downloadIcon from "../../images/export.svg";
  import detailsIcon from "../../images/details.svg";
  import { exportRiskManagement, normalizeLedgerFilterOptions, normalizeLedgerPage, queryLedgerFilterOptions, queryRiskManagementPage } from "../services/ledger-api";

  const permission = usePermission();
  const router = useRouter();
  const canExport = computed(() => permission.isAuth(1510010201));
  const canView = computed(() => permission.isAuth(1510010202));

  interface RiskRow {
    reportVersion?: string;
    orgName: string;
    orgCode: string;
    orgType: string;
    csrcRegionName: string;
    levelProtectionSystemCount: number;
    commercialCryptoAssessmentTime: string;
    ciiProtectionAssessmentTime: string;
    attackDefenseDrillTime: string;
    majorChangePlanReportTime: string;
    latestMajorChangeTime: string;
    importantSystemStressTestTime: string;
  }

  const queryModel = reactive({ keyword: "", orgType: "", csrcRegionName: "", reportYear: "" });
  const orgTypeOptions = ref<{ label: string; value: string }[]>([]);
  const regionOptions = ref<{ label: string; value: string }[]>([]);
  const yearOptions = ref<{ label: string; value: string }[]>([]);
  const tableRows = ref<RiskRow[]>([]);
  const tableLoading = ref(false);
  const total = ref(0);
  const currentPage = ref(1);
  const pageSize = ref(10);
  const pageSizes = [10, 20, 50, 100];
  const formatDateRange = (value: unknown, emptyText = "-") => {
    if (value === undefined || value === null || value === "") return emptyText;
    const text = Array.isArray(value) ? value.join("～") : String(value);
    const dates = text.match(/\d{4}[-/]\d{1,2}[-/]\d{1,2}/g);
    if (dates && dates.length >= 2) return `${dates[0]}～${dates[1]}`;
    return text.replace(/\s*(?:,|，|至|~|～)\s*/g, "～");
  };
  const buildQueryParams = (pageNum = currentPage.value, size = pageSize.value) => ({
    reportYear: queryModel.reportYear || undefined,
    orgNameOrCode: queryModel.keyword.trim() || undefined,
    csrcRegionName: queryModel.csrcRegionName || undefined,
    orgType: queryModel.orgType || undefined,
    pageNum,
    pageSize: size,
  });
  const loadTable = async (pageNum = currentPage.value, size = pageSize.value) => {
    tableLoading.value = true;
    try {
      const result = normalizeLedgerPage(await queryRiskManagementPage(buildQueryParams(pageNum, size)));
      tableRows.value = result.rows;
      total.value = result.total;
      currentPage.value = pageNum;
      pageSize.value = size;
    } finally { tableLoading.value = false; }
  };
  const queryPage = () => loadTable(1, pageSize.value);
  const resetQuery = () => {
    Object.assign(queryModel, { keyword: "", orgType: "", csrcRegionName: "", reportYear: yearOptions.value[0]?.value || "" });
    queryPage();
  };
  const handlePageSizeChange = (size: number) => loadTable(1, size);
  const handleCurrentChange = (page: number) => loadTable(page, pageSize.value);
  const exportLedger = async () => {
    if (!canExport.value) return;
    const { pageNum: _pageNum, pageSize: _pageSize, ...params } = buildQueryParams();
    await exportRiskManagement(params);
    ElMessage.success("导出成功");
  };
  const openDetail = (row: RiskRow) => {
    router.push({
      path: "/information-technology-ledger/views/institution-risk-management-ledger/RiskDetail",
      query: { ...row, reportYear: queryModel.reportYear },
    });
  };
  const loadFilterOptions = async () => {
    const options = normalizeLedgerFilterOptions(await queryLedgerFilterOptions());
    orgTypeOptions.value = [{ label: "全部机构类型", value: "" }, ...options.orgTypes.map((value) => ({ label: value, value }))];
    regionOptions.value = [{ label: "全部证监局", value: "" }, ...options.csrcRegionNames.map((value) => ({ label: value, value }))];
    yearOptions.value = options.reportYears.map((value) => ({ label: value, value }));
    queryModel.reportYear = yearOptions.value[0]?.value || "";
  };
  onMounted(async () => { await loadFilterOptions(); await loadTable(); });
</script>

<style lang="scss" scoped>
  .ledger-page { display: flex; flex-direction: column; width: 100%; height: 100%; min-height: 0; overflow: hidden; background: #eff3fa; color: #606266; font-size: 14px; }
  .query-panel { flex: none; padding: 18px 16px 10px; background: #fff; }
  .query-form, .query-grid, .query-control { width: 100%; }
  .query-grid { align-items: center; row-gap: 12px; }
  :deep(.query-form .el-form-item) { margin-bottom: 0; }
  :deep(.query-form .el-form-item__label) { color: #606266; font-weight: 400; white-space: nowrap; }
  :deep(.query-form .el-form-item__content) { min-width: 0; }
  .query-actions-col { display: flex; align-items: center; justify-content: flex-end; }
  .query-actions { display: flex; align-items: center; justify-content: flex-end; gap: 8px; }
  .table-panel { display: flex; flex: 1; flex-direction: column; min-height: 0; margin-top: 10px; padding: 12px 16px 0; overflow: hidden; background: #fff; }
  .toolbar { display: flex; flex: none; align-items: center; gap: 8px; margin-bottom: 12px; }
  .btn-icon, .action-icon { width: 14px; height: 14px; margin-right: 4px; flex: none; }
  .table-scroll { flex: 1; min-height: 0; overflow: auto; }
  .ledger-table { width: 100%; }
  :deep(.el-table th.el-table__cell) { height: 38px; background: #fafafa; color: #303133; font-weight: 600; }
  :deep(.el-table th.el-table__cell .cell) {
    overflow: visible;
    white-space: normal;
    text-overflow: clip;
    word-break: break-word;
    line-height: 20px;
  }
  :deep(.el-table th.el-table__cell) { min-height: 46px; padding: 6px 0; }
  :deep(.el-table .el-table__cell) { padding: 9px 0; border-bottom-color: #edf1f7; color: #606266; font-size: 13px; }
  .org-name { padding: 0; border: 0; background: transparent; color: #1664ff; font: inherit; font-weight: 400; cursor: pointer; }
  .text-action { display: inline-flex; align-items: center; padding: 0; border: 0; background: transparent; color: #1664ff; font: inherit; cursor: pointer; white-space: nowrap; }
  .pagination-bar { flex: none; justify-content: flex-end; padding: 10px 0 12px; }
</style>
