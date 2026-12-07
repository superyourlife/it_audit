<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="report-detail-page">
      <header class="detail-header">
        <div class="header-info">
          <div class="institution-name">{{ institutionName }}</div>
        </div>
        <div class="header-actions">
          <kui-button type="default" :loading="exportLoading" @click="exportReportDetail"
            ><img class="btn-icon" :src="downloadIcon" alt="" />导出</kui-button
          >
          <kui-button type="default" @click="goBack">返回列表</kui-button>
        </div>
      </header>
      <TaskSummary
        v-if="showTaskSummary"
        v-bind="taskSummary"
        :status-source="taskSummaryStatusSource"
      />
      <div class="detail-layout">
        <SideNav
          :model-value="activeKey"
          :navigation="visibleNavigation"
          @update:model-value="handleCategoryChange"
        />
        <main v-loading="dataLoading" class="detail-content" :aria-busy="dataLoading">
          <div v-if="loadError" class="detail-load-error" role="alert"
            ><span>{{ loadError }}</span
            ><kui-button :disabled="dataLoading" @click="retryLoad">重新加载</kui-button></div
          >
          <el-empty
            v-else-if="navigationReady && !hasVisibleCategory"
            description="暂无可展示的表单"
          />
          <component
            :is="activeComponent"
            v-else-if="navigationReady && hasVisibleCategory"
            :key="contextKey"
            ref="activeFormRef"
            :category="activeCategory"
            readonly
            :notice-id="context.noticeId"
            :org-code="context.orgCode"
            :version="context.version"
            :report-year="reportYear"
            :organization="ownerInfo"
            :owner-info="ownerInfo"
            view-mode="detail"
          />
        </main>
      </div>
    </div>
  </page-wrapper>
</template>

<script lang="ts" setup name="DataFillReportDetail">
  import {
    computed,
    nextTick,
    onActivated,
    onBeforeUnmount,
    onDeactivated,
    onMounted,
    provide,
    ref,
    watch,
  } from "vue";
  import { ElMessage } from "element-plus";
  import { useRoute, useRouter } from "vue-router";
  import {
    downloadByCategoryCode,
    getOwnerOrg,
    getReportFormList,
    selectByCategoryCode,
  } from "../../edit-fill-content/services/api";
  import {
    formContextKey,
    queryText,
    reportNavigation,
    resolveCategory,
    type FormContext,
    type NavigationGroup,
    type ReportCategory,
  } from "../../edit-fill-content/model/categories";
  import {
    cacheCategoryData,
    isRecord,
    responseBody,
    type OrganizationContext,
  } from "../../edit-fill-content/model/formData";
  import { createCategoryQuery } from "../../edit-fill-content/model/categoryQuery";
  import { getInstitutionWorkNoticeDetail } from "../../notice-management/services/api";
  import downloadIcon from "../../../images/Download.svg";
  import SideNav from "../../edit-fill-content/components/SideNav.vue";
  import TaskSummary from "./TaskSummary.vue";
  import type { ReportAuditStatusContext } from "../reportStatus";
  import ReportForm from "../../edit-fill-content/components/ReportForm.vue";
  import Other from "../../edit-fill-content/components/forms/Other.vue";

  interface ReadonlyForm {
    setFormData: (data: unknown) => void | Promise<void>;
  }
  const route = useRoute();
  const router = useRouter();
  const ownerInfo = ref<OrganizationContext & Record<string, string>>({});
  const institutionName = computed(
    () => queryText(route.query.orgName) || ownerInfo.value.orgFullName || "机构填报详情",
  );
  const reportYear = computed(() => queryText(route.query.reportYear));
  const isAssetLedger = computed(() => route.query.source === "institution-asset-ledger");
  const taskSummaryStatusSource = computed<ReportAuditStatusContext>(() =>
    queryText(route.query.source) === "report-result" ? "report-result" : "history",
  );
  const showTaskSummary = computed(() =>
    ["history-update", "report-result"].includes(queryText(route.query.source)),
  );
  const taskSummary = computed(() => ({
    versionType: queryText(route.query.versionType),
    taskName: queryText(route.query.versionName) || queryText(route.query.title),
    reportYear: queryText(route.query.reportYear),
    startTime: queryText(route.query.startTime),
    deadlineTime: queryText(route.query.deadlineTime),
    updateTime: queryText(route.query.updateTime),
    status: queryText(route.query.status),
    auditOption: queryText(route.query.auditOption),
  }));
  const activeKey = ref(resolveCategory(route.query.categoryCode).key);
  const activeCategory = computed(() => resolveCategory(activeKey.value));
  const activeComponent = computed(() =>
    activeCategory.value.component === "attachments" ? Other : ReportForm,
  );
  const navigationReady = ref(false);
  const visibleCategoryCodes = ref<string[]>([]);
  const visibleNavigation = computed(() =>
    isAssetLedger.value
      ? reportNavigation
      : reportNavigation.flatMap((node): (ReportCategory | NavigationGroup)[] => {
          if ("children" in node) {
            const children = node.children.filter((item) =>
              visibleCategoryCodes.value.includes(item.categoryCode),
            );
            return children.length ? [{ ...node, children }] : [];
          }
          return visibleCategoryCodes.value.includes(node.categoryCode) ? [node] : [];
        }),
  );
  const visibleCategories = computed(() =>
    visibleNavigation.value.flatMap((node) => ("children" in node ? node.children : [node])),
  );
  const hasVisibleCategory = computed(() =>
    visibleCategories.value.some((item) => item.key === activeKey.value),
  );
  const activeFormRef = ref<ReadonlyForm | null>(null);
  const context = computed<FormContext>(() => ({
    categoryCode: activeCategory.value.categoryCode,
    orgCode: queryText(route.query.orgCode) || ownerInfo.value.orgCode || "",
    noticeId: queryText(route.query.noticeId),
    version: queryText(route.query.reportVersion),
    reportYear: reportYear.value,
    queryType: "select",
  }));
  const contextKey = computed(() => formContextKey(context.value));
  const categoryData = ref<unknown>(null);
  provide("readonlyCategoryData", categoryData);
  const dataLoading = ref(false);
  const exportLoading = ref(false);
  const loadError = ref("");
  let dataRequestId = 0;
  let refreshRequestId = 0;
  let noticeReadRequestKey = "";
  let initialized = false;
  let activatedOnce = false;
  let pageActive = true;
  const categoryQuery = createCategoryQuery();

  const markInstitutionNoticeRead = () => {
    if (!context.value.noticeId) return;
    const detailNoticeId =
      queryText(route.query.versionType).toUpperCase() === "REALTIME"
        ? "LAST"
        : context.value.noticeId;
    const key = JSON.stringify([detailNoticeId, context.value.orgCode]);
    if (key === noticeReadRequestKey) return;
    noticeReadRequestKey = key;
    void getInstitutionWorkNoticeDetail(detailNoticeId, context.value.orgCode)
      .then(responseBody)
      .catch((error) => console.error("写入机构通知已读时间失败:", error));
  };
  const loadCategoryData = async () => {
    if (!navigationReady.value || !hasVisibleCategory.value || !pageActive) return;
    const requestId = ++dataRequestId;
    const query = { ...context.value };
    const key = formContextKey(query);
    dataLoading.value = true;
    loadError.value = "";
    categoryData.value = null;
    try {
      const result = await categoryQuery.load(
        query,
        (params) =>
          selectByCategoryCode({
            ...params,
            ...(isAssetLedger.value ? { year: reportYear.value } : {}),
          }),
        () => contextKey.value,
      );
      if (!result.current) return;
      const data = result.data;
      if (requestId !== dataRequestId || key !== contextKey.value || !pageActive) return;
      await nextTick();
      const form = activeFormRef.value;
      if (!form) throw new Error("表单尚未准备完成");
      categoryData.value = data;
      await form.setFormData(data);
      if (requestId !== dataRequestId || key !== contextKey.value || !pageActive) return;
      cacheCategoryData(query, data);
    } catch (error) {
      if (requestId === dataRequestId && key === contextKey.value && pageActive)
        loadError.value = "详情加载失败：" + (error instanceof Error ? error.message : "请重试");
    } finally {
      if (requestId === dataRequestId) dataLoading.value = false;
    }
  };

  const refreshFromRoute = async () => {
    const requestId = ++refreshRequestId;
    categoryQuery.invalidate();
    ++dataRequestId;
    dataLoading.value = true;
    loadError.value = "";
    categoryData.value = null;
    ownerInfo.value = {};
    navigationReady.value = false;
    visibleCategoryCodes.value = [];
    try {
      const orgCode = queryText(route.query.orgCode);
      const owner = responseBody(await getOwnerOrg(orgCode ? { orgCode } : {}));
      if (requestId !== refreshRequestId || !pageActive) return;
      if (!isRecord(owner) || !queryText(owner.orgType))
        throw new Error("缺少实际机构类型，无法确定适用字段");
      ownerInfo.value = Object.fromEntries(
        Object.entries(owner).map(([key, value]) => [key, queryText(value)]),
      );
      if (!isAssetLedger.value) {
        const rows = responseBody(await getReportFormList(queryText(route.query.noticeId)));
        if (requestId !== refreshRequestId || !pageActive) return;
        if (!Array.isArray(rows)) throw new Error("表单展示配置数据不正确");
        visibleCategoryCodes.value = rows
          .filter(isRecord)
          .filter((row) => row.isShow === "Y")
          .map((row) => queryText(row.categoryCode));
      }
      const requestedKey = resolveCategory(route.query.categoryCode).key;
      activeKey.value =
        visibleCategories.value.find((item) => item.key === requestedKey)?.key ??
        visibleCategories.value[0]?.key ??
        "";
      navigationReady.value = true;
      markInstitutionNoticeRead();
      await nextTick();
      if (requestId !== refreshRequestId || !pageActive) return;
      await loadCategoryData();
    } catch (error) {
      if (requestId === refreshRequestId && pageActive)
        loadError.value = "页面加载失败：" + (error instanceof Error ? error.message : "请重试");
    } finally {
      if (requestId === refreshRequestId) {
        dataLoading.value = false;
        initialized = true;
      }
    }
  };
  const handleCategoryChange = async (key: string) => {
    if (!navigationReady.value || !ownerInfo.value.orgType || key === activeKey.value) return;
    const category = visibleCategories.value.find((item) => item.key === key);
    if (!category) return;
    ++dataRequestId;
    activeKey.value = category.key;
    document.querySelector(".report-detail-page .detail-content")?.scrollTo({ top: 0 });
    await nextTick();
    await loadCategoryData();
  };
  const retryLoad = () =>
    ownerInfo.value.orgType && navigationReady.value ? loadCategoryData() : refreshFromRoute();
  const goBack = () => {
    if (window.history.length > 1) router.back();
    else
      void router.push(
        isAssetLedger.value
          ? "/information-technology-ledger/views/institution-asset-ledger/index"
          : "/data-fill-management/views/report-result/index",
      );
  };
  const exportReportDetail = async () => {
    if (exportLoading.value) return;
    exportLoading.value = true;
    try {
      const { reportYear, ...params } = context.value;
      await downloadByCategoryCode({ ...params, year: reportYear });
      ElMessage.success("导出成功");
    } catch (error) {
      ElMessage.error(error instanceof Error ? error.message : "导出失败，请稍后重试");
    } finally {
      exportLoading.value = false;
    }
  };

  watch(
    () =>
      [
        "categoryCode",
        "noticeId",
        "reportVersion",
        "reportYear",
        "orgCode",
        "status",
        "source",
      ].map((key) => queryText(route.query[key])),
    () => {
      if (pageActive) void refreshFromRoute();
    },
  );
  onMounted(() => {
    void refreshFromRoute();
  });
  onActivated(() => {
    pageActive = true;
    if (initialized || activatedOnce) void refreshFromRoute();
    activatedOnce = true;
  });
  const deactivate = () => {
    pageActive = false;
    categoryQuery.invalidate();
    ++dataRequestId;
    ++refreshRequestId;
    noticeReadRequestKey = "";
  };
  onDeactivated(deactivate);
  onBeforeUnmount(deactivate);
</script>

<style lang="scss" scoped>
  .detail-load-error {
    display: flex;
    gap: 16px;
    align-items: center;
    padding: 24px;
    color: #d03050;
  }

  .report-detail-page {
    display: flex;
    flex-direction: column;
    height: 100%;
    min-height: 0;
    overflow: hidden;
    background: #fff;
    color: #102033;
  }

  .detail-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    min-height: 58px;
    padding: 10px 16px;
    border-bottom: 1px solid #edf1f7;
    background: #fff;
  }

  .institution-name {
    flex: none;
    max-width: 360px;
    overflow: hidden;
    color: #303133;
    font-size: 16px;
    font-weight: 700;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .header-info {
    display: flex;
    flex: 1;
    min-width: 0;
    gap: 16px;
    align-items: center;
  }

  .header-actions {
    display: flex;
    flex: none;
    gap: 10px;
    align-items: center;
  }

  .btn-icon {
    width: 14px;
    height: 14px;
    margin-right: 4px;
  }

  .detail-layout {
    display: flex;
    flex: 1;
    min-height: 0;
    overflow: hidden;
  }

  .detail-content {
    flex: 1;
    min-width: 0;
    overflow: auto;
    background: #fff;
  }

</style>
