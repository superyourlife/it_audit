<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="edit-fill-page">
      <header class="top-bar">
        <div class="page-title">编辑填报内容</div>
        <div class="top-actions">
          <kui-button
            type="default"
            :loading="clearLoading"
            :disabled="cannotEdit"
            @click="handleClear"
            >置空</kui-button
          >
          <kui-button
            plain
            class="light-action"
            :loading="downloadLoading"
            :disabled="
              downloadLoading ||
              contextLoading ||
              permissionLoading ||
              !hasVisibleCategory ||
              activeKey === 'other'
            "
            @click="handleDownload"
            >下载数据</kui-button
          >
          <kui-button
            plain
            class="light-action"
            :loading="downloadTemplateLoading"
            :disabled="downloadTemplateLoading"
            @click="handleDownloadTemplate"
            >下载模板</kui-button
          >
          <kui-button
            plain
            class="light-action"
            :loading="importStarting"
            :disabled="!canImport"
            @click="startImport"
            >Excel 导入</kui-button
          >
          <kui-button
            type="primary"
            :class="{ 'read-only-save': isReadOnly }"
            :loading="saveLoading"
            :disabled="cannotEdit"
            @click="handleSave"
            >保存更新</kui-button
          >
        </div>
      </header>
      <TaskSummary v-if="isHistoryEntry" v-bind="taskSummary" />
      <div class="content-layout">
        <SideNav
          :model-value="activeKey"
          :navigation="visibleNavigation"
          @update:model-value="handleCategoryChange"
        />
        <main
          v-loading="dataLoading || contextLoading"
          class="content-main"
          :aria-busy="dataLoading || contextLoading"
        >
          <div v-if="loadError" class="form-load-error" role="alert">
            <span>{{ loadError }}</span
            ><kui-button :disabled="dataLoading || contextLoading" @click="retryLoad"
              >重新加载</kui-button
            >
          </div>
          <el-empty
            v-else-if="!permissionLoading && !contextLoading && !hasVisibleCategory"
            description="暂无可展示的表单"
          />
          <component
            :is="activeComponent"
            v-else-if="hasVisibleCategory && !permissionLoading"
            :key="contextKey"
            ref="activeFormRef"
            :category="activeCategory"
            :readonly="isReadOnly || unavailable || dataLoading || saveLoading || clearLoading"
            :notice-id="topModel.noticeId"
            :org-code="actualOrgCode"
            :version="reportVersion"
            :report-year="topModel.reportYear"
            :organization="ownerInfo"
            :owner-info="ownerInfo"
          />
        </main>
      </div>
      <CreateRealtimeTaskDialog
        v-model="realtimeTaskVisible"
        :form-name="realtimeTaskFormName"
        :loading="saveLoading"
        :import-mode="importTaskDialog"
        @submit="handleTaskDialogSubmit"
      />
      <ReportImportDialog
        v-model="importVisible"
        :task="importTask"
        :has-unsaved-changes="hasUnsavedChanges"
        @saved="applyImportDraft"
      />
      <DevReadOnlySwitch
        v-if="isDevBuild"
        :model-value="bypassOnlyRead"
        @update:model-value="setBypassOnlyRead"
      />
    </div>
  </page-wrapper>
</template>

<script lang="ts" setup name="EditFillContent">
  import {
    computed,
    nextTick,
    onActivated,
    onBeforeUnmount,
    onDeactivated,
    onMounted,
    reactive,
    ref,
    watch,
  } from "vue";
  import { onBeforeRouteLeave, onBeforeRouteUpdate, useRoute, useRouter } from "vue-router";
  import { ElMessage, ElMessageBox } from "element-plus";
  import SideNav from "./components/SideNav.vue";
  import ReportForm from "./components/ReportForm.vue";
  import Other from "./components/forms/Other.vue";
  import DevReadOnlySwitch from "./components/DevReadOnlySwitch.vue";
  import ReportImportDialog from "./components/ReportImportDialog.vue";
  import type { ImportDraft, ImportTask } from "./services/api";
  import CreateRealtimeTaskDialog from "./components/CreateRealtimeTaskDialog.vue";
  import { markReportListForRefresh } from "../history-update/reportListRefresh";
  import TaskSummary from "../report-result/component/TaskSummary.vue";
  import {
    bypassOnlyRead,
    isDevBuild,
    isOnlyReadBypassed,
    setBypassOnlyRead,
  } from "./model/devReadOnly";
  import {
    formContextKey,
    queryText,
    reportNavigation,
    resolveCategory,
    type FormContext,
    type NavigationGroup,
    type ReportCategory,
  } from "./model/categories";
  import {
    cacheCategoryData,
    categoryApplicable,
    isRecord,
    normalizeCategoryData,
    responseBody,
  } from "./model/formData";
  import type { OrganizationContext } from "./model/formData";
  import { createCategoryQuery } from "./model/categoryQuery";
  import {
    clearCryptoAssessmentSystems,
    syncCryptoAssessmentSystems,
  } from "./model/cryptoAssessmentSystems";
  import {
    downloadByCategoryCode,
    downloadReportTemplate,
    getOwnerOrg,
    getReportData,
    getReportFormList,
    needCreateRealtimeTask,
    saveIndicator,
    selectByCategoryCode,
  } from "./services/api";
  import { getInstitutionWorkNoticeDetail } from "../notice-management/services/api";

  interface CategoryForm {
    validateForSave: () => boolean | Promise<boolean>;
    getSaveData: () => unknown;
    setFormData: (data: unknown) => void | Promise<void>;
    clearValidate: () => void;
  }
  interface RealtimeTaskPayload {
    title: string;
    reportYear: string;
  }
  interface PendingRealtimeSave {
    key: string;
    form: CategoryForm;
    query: FormContext;
    category: ReportCategory;
    data: unknown;
    snapshot: string;
  }
  const route = useRoute();
  const router = useRouter();
  const topModel = reactive({ reportYear: "", noticeId: null as string | null });
  const reportVersion = ref("");
  const activeKey = ref(resolveCategory(route.query.categoryCode).key);
  const activeCategory = computed(() => resolveCategory(activeKey.value));
  const activeComponent = computed(() =>
    activeCategory.value.component === "attachments" ? Other : ReportForm,
  );
  const pageOrgCode = computed(() => queryText(route.query.orgCode));
  const ownerInfo = ref<OrganizationContext & Record<string, string>>({});
  const actualOrgCode = computed(() => pageOrgCode.value || ownerInfo.value.orgCode || "");
  const context = computed<FormContext>(() => ({
    orgCode: actualOrgCode.value,
    noticeId: topModel.noticeId,
    version: reportVersion.value,
    reportYear: topModel.reportYear,
    categoryCode: activeCategory.value.categoryCode,
    queryType: "save",
  }));
  const contextKey = computed(() => formContextKey(context.value));
  const isHistoryEntry = computed(() => queryText(route.query.source) === "history-update");
  const taskSummary = computed(() => ({
    versionType: queryText(route.query.versionType),
    taskName: queryText(route.query.versionName),
    reportYear: queryText(route.query.reportYear),
    startTime: queryText(route.query.startTime),
    deadlineTime: queryText(route.query.deadlineTime),
    updateTime: queryText(route.query.updateTime),
    status: queryText(route.query.status),
    auditOption: queryText(route.query.auditOption),
  }));
  const activeFormRef = ref<CategoryForm | null>(null);
  const formReadOnlyMap = ref<Record<string, boolean>>({});
  const visibleCategoryCodes = ref<string[]>([]);
  const visibleNavigation = computed(() =>
    reportNavigation.flatMap((node): (ReportCategory | NavigationGroup)[] => {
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
  const permissionLoading = ref(true);
  const contextLoading = ref(false);
  const dataLoading = ref(false);
  const saveLoading = ref(false);
  const clearLoading = ref(false);
  const realtimeTaskVisible = ref(false);
  const realtimeTaskFormName = ref("");
  const pendingRealtimeSave = ref<PendingRealtimeSave | null>(null);
  const importVisible = ref(false);
  const importStarting = ref(false);
  const importTaskDialog = ref(false);
  const importTask = ref<ImportTask>({});
  const downloadLoading = ref(false);
  const downloadTemplateLoading = ref(false);
  const loadError = ref("");
  const loadedContext = ref("");
  const savedSnapshot = ref<{ key: string; data: string } | null>(null);
  const unavailable = computed(() => loadedContext.value !== contextKey.value);
  const isReadOnly = computed(
    () =>
      permissionLoading.value ||
      !hasVisibleCategory.value ||
      (!isOnlyReadBypassed.value &&
        formReadOnlyMap.value[activeCategory.value.categoryCode] !== false) ||
      !categoryApplicable(activeCategory.value.categoryCode, ownerInfo.value),
  );
  /** 按整个任务判断是否有可编辑的业务表单，自定义附件沿用附件入口。 */
  const canImport = computed(
    () =>
      !permissionLoading.value &&
      !contextLoading.value &&
      !saveLoading.value &&
      !clearLoading.value &&
      !importStarting.value &&
      !importVisible.value &&
      !realtimeTaskVisible.value &&
      visibleCategories.value.some(
        ({ categoryCode }) =>
          categoryCode !== "3010000" &&
          formReadOnlyMap.value[categoryCode] === false &&
          categoryApplicable(categoryCode, ownerInfo.value),
      ),
  );
  const cannotEdit = computed(
    () =>
      isReadOnly.value ||
      unavailable.value ||
      contextLoading.value ||
      dataLoading.value ||
      saveLoading.value ||
      clearLoading.value ||
      realtimeTaskVisible.value ||
      !activeFormRef.value,
  );
  let dataRequestId = 0;
  let refreshRequestId = 0;
  let permissionRequestId = 0;
  let pageActive = true;
  let initialized = false;
  let activatedOnce = false;
  let noticeReadRequestKey = "";
  const categoryQuery = createCategoryQuery();

  const invalidateData = () => {
    ++dataRequestId;
    categoryQuery.invalidate();
    loadedContext.value = "";
    savedSnapshot.value = null;
  };
  const serializeForm = () => {
    try {
      return JSON.stringify(activeFormRef.value?.getSaveData()) ?? "";
    } catch {
      return "";
    }
  };
  const hasUnsavedChanges = () =>
    savedSnapshot.value?.key === contextKey.value && savedSnapshot.value.data !== serializeForm();
  const confirmDiscardChanges = async () => {
    if (saveLoading.value || clearLoading.value) {
      ElMessage.info("正在处理当前表单，请稍后切换");
      return false;
    }
    if (!hasUnsavedChanges()) return true;
    try {
      await ElMessageBox.confirm("当前数据未保存，是否丢弃修改并继续切换？", "提示", {
        confirmButtonText: "丢弃修改",
        cancelButtonText: "继续编辑",
        type: "warning",
      });
      return true;
    } catch {
      return false;
    }
  };
  const markInstitutionNoticeRead = () => {
    const noticeId = topModel.noticeId;
    if (!noticeId) return;
    const detailNoticeId =
      queryText(route.query.versionType).toUpperCase() === "REALTIME" ? "LAST" : noticeId;
    const key = JSON.stringify([detailNoticeId, actualOrgCode.value]);
    if (key === noticeReadRequestKey) return;
    noticeReadRequestKey = key;
    void getInstitutionWorkNoticeDetail(detailNoticeId, actualOrgCode.value)
      .then(responseBody)
      .catch((error) => console.error("写入机构通知已读时间失败:", error));
  };

  const messageOf = (error: unknown, fallback: string) =>
    error instanceof Error ? error.message : fallback;
  /** 已被新的刷新、上下文切换或页面失活取代的请求。 */
  const isStale = (requestId: number) => requestId !== refreshRequestId || !pageActive;
  /** 已切到其它分类或已离开页面时，本次分类数据请求不再生效。 */
  const isStaleData = (requestId: number, key: string) =>
    requestId !== dataRequestId || key !== contextKey.value || !pageActive;

  const loadPermissions = async () => {
    const requestId = ++permissionRequestId;
    const noticeId = topModel.noticeId;
    permissionLoading.value = true;
    formReadOnlyMap.value = {};
    visibleCategoryCodes.value = [];
    try {
      const rows = responseBody(await getReportFormList(noticeId));
      if (!Array.isArray(rows)) throw new Error("表单编辑权限数据不正确");
      if (requestId !== permissionRequestId || noticeId !== topModel.noticeId || !pageActive)
        return;
      const permissions: Record<string, boolean> = {};
      const visibleCodes: string[] = [];
      for (const row of rows.filter(isRecord)) {
        const code = queryText(row.categoryCode);
        if (code) {
          permissions[code] = row.onlyRead !== "N";
          if (row.isShow === "Y") visibleCodes.push(code);
        }
      }
      formReadOnlyMap.value = permissions;
      visibleCategoryCodes.value = visibleCodes;
      if (!hasVisibleCategory.value) activeKey.value = visibleCategories.value[0]?.key ?? "";
    } finally {
      if (requestId === permissionRequestId) permissionLoading.value = false;
    }
  };

  const loadActiveCategoryData = async () => {
    if (!hasVisibleCategory.value || permissionLoading.value) {
      dataLoading.value = false;
      loadError.value = "";
      return;
    }
    const requestId = ++dataRequestId;
    const query = { ...context.value };
    const key = formContextKey(query);
    const stillCurrent = (form?: CategoryForm) =>
      !isStaleData(requestId, key) && (!form || form === activeFormRef.value);
    dataLoading.value = true;
    loadedContext.value = "";
    savedSnapshot.value = null;
    loadError.value = "";
    try {
      const result = await categoryQuery.load(query, selectByCategoryCode, () => contextKey.value);
      if (!result.current || !stillCurrent()) return;
      let data = result.data;
      // 后端只读表单会返回空名单，不能因开发模式解除只读而同步删除历史记录。
      if (
        query.categoryCode === "2010200" &&
        !isReadOnly.value &&
        formReadOnlyMap.value[query.categoryCode] === false
      ) {
        const systems = await getReportData({
          queryType: "LEVEL3",
          categoryCode: query.categoryCode,
          noticeId: query.noticeId,
          orgCode: query.orgCode,
        });
        if (!stillCurrent()) return;
        data = syncCryptoAssessmentSystems(data, systems);
      }
      await nextTick();
      const form = activeFormRef.value;
      if (!form) throw new Error("表单尚未准备完成，请重新加载");
      await form.setFormData(data);
      if (!stillCurrent(form)) return;
      await nextTick();
      loadedContext.value = key;
      savedSnapshot.value = { key, data: serializeForm() };
      cacheCategoryData(query, form.getSaveData());
    } catch (error) {
      if (!isStaleData(requestId, key))
        loadError.value = "填报数据加载失败：" + messageOf(error, "请重试");
    } finally {
      if (requestId === dataRequestId) dataLoading.value = false;
    }
  };

  /** 三条刷新路径共用：刷新展示及编辑权限 → 按需标记通知已读 → 加载可见分类数据。 */
  const reloadCurrentCategory = async (requestId: number, markNoticeRead: boolean) => {
    await loadPermissions();
    if (isStale(requestId)) return;
    if (markNoticeRead) markInstitutionNoticeRead();
    await nextTick();
    await loadActiveCategoryData();
  };

  /** 统一页面上下文加载开关，并保证只有当前请求能写 loadError。 */
  const withContextLoading = async (
    requestId: number,
    describeError: (error: unknown) => string,
    task: () => Promise<void>,
  ) => {
    contextLoading.value = true;
    try {
      await task();
    } catch (error) {
      if (!isStale(requestId)) loadError.value = describeError(error);
    } finally {
      if (requestId === refreshRequestId) contextLoading.value = false;
    }
  };

  const refreshFromRoute = async () => {
    const markNoticeRead = router.options.history.state.skipImportNoticeReadFor !== route.fullPath;
    const requestId = ++refreshRequestId;
    invalidateData();
    ++permissionRequestId;
    permissionLoading.value = true;
    visibleCategoryCodes.value = [];
    loadError.value = "";
    ownerInfo.value = {};
    await withContextLoading(
      requestId,
      (error) => "页面加载失败：" + messageOf(error, "请重试"),
      async () => {
        const owner = responseBody(
          await getOwnerOrg(pageOrgCode.value ? { orgCode: pageOrgCode.value } : {}),
        );
        if (isStale(requestId)) return;
        if (!isRecord(owner)) throw new Error("机构基础信息数据不正确");
        if (!queryText(owner.orgType)) throw new Error("缺少实际机构类型，无法确定适用字段");
        ownerInfo.value = Object.fromEntries(
          Object.entries(owner).map(([key, value]) => [key, queryText(value)]),
        );
        topModel.reportYear = queryText(route.query.reportYear);
        topModel.noticeId =
          route.query.noticeId === undefined ? null : queryText(route.query.noticeId) || null;
        reportVersion.value = queryText(route.query.reportVersion);
        activeKey.value = resolveCategory(route.query.categoryCode).key;
        await reloadCurrentCategory(requestId, markNoticeRead);
      },
    );
    if (requestId === refreshRequestId) initialized = true;
  };

  const handleCategoryChange = async (key: string) => {
    const category = visibleCategories.value.find((item) => item.key === key);
    if (
      !category ||
      key === activeKey.value ||
      contextLoading.value ||
      !(await confirmDiscardChanges())
    )
      return;
    invalidateData();
    activeKey.value = category.key;
    document.querySelector(".edit-fill-page .content-main")?.scrollTo({ top: 0 });
    await nextTick();
    await loadActiveCategoryData();
  };
  const retryLoad = async () => {
    if (!ownerInfo.value.orgType) {
      await refreshFromRoute();
      return;
    }
    const requestId = ++refreshRequestId;
    await withContextLoading(
      requestId,
      (error) => messageOf(error, "重新加载失败，请重试"),
      () => reloadCurrentCategory(requestId, false),
    );
  };
  const handleClear = async () => {
    if (cannotEdit.value) return;
    const form = activeFormRef.value;
    if (!form) return;
    const rollback = form.getSaveData();
    clearLoading.value = true;
    try {
      const data =
        activeCategory.value.categoryCode === "2010200"
          ? clearCryptoAssessmentSystems(rollback)
          : activeCategory.value.dataKind === "list"
            ? []
            : {};
      await form.setFormData(data);
      form.clearValidate();
    } catch (error) {
      await form.setFormData(rollback);
      ElMessage.error(error instanceof Error ? error.message : "置空失败");
    } finally {
      clearLoading.value = false;
    }
  };
  const saveCurrentForm = async (pending: PendingRealtimeSave, task?: RealtimeTaskPayload) => {
    responseBody(
      await saveIndicator({
        categoryCode: pending.category.categoryCode,
        categoryName: pending.category.categoryName,
        noticeId: pending.query.noticeId,
        data: pending.data,
        ...(task ? { title: task.title, reportYear: task.reportYear } : {}),
      }),
    );
    markReportListForRefresh();
    if (pending.key === contextKey.value && pending.form === activeFormRef.value && pageActive) {
      savedSnapshot.value = { key: pending.key, data: pending.snapshot };
      cacheCategoryData(pending.query, pending.data);
    }
  };
  const handleSave = async () => {
    if (cannotEdit.value) return;
    const form = activeFormRef.value;
    if (!form) return;
    const key = contextKey.value;
    const query = { ...context.value };
    const category = activeCategory.value;
    try {
      if (!(await form.validateForSave())) {
        ElMessage.warning(
          category.component === "attachments"
            ? "请上传回传文件后再保存"
            : "请完善必填项，并检查填写格式、联动要求及选项加载状态",
        );
        return;
      }
      if (key !== contextKey.value || form !== activeFormRef.value) return;
      const data = normalizeCategoryData(category.categoryCode, form.getSaveData());
      const pending: PendingRealtimeSave = {
        key,
        form,
        query,
        category,
        data,
        snapshot: JSON.stringify(data),
      };
      saveLoading.value = true;
      const shouldCreateTask =
        (pending.query.noticeId === null || pending.query.noticeId === "") &&
        responseBody(await needCreateRealtimeTask()) === true;
      if (key !== contextKey.value || form !== activeFormRef.value) return;
      if (shouldCreateTask) {
        pendingRealtimeSave.value = pending;
        realtimeTaskFormName.value = category.label;
        realtimeTaskVisible.value = true;
        return;
      }
      await saveCurrentForm(pending);
      ElMessage.success("保存成功");
    } catch (error) {
      ElMessage.error(error instanceof Error ? error.message : "保存失败，请重试");
    } finally {
      saveLoading.value = false;
    }
  };
  const handleRealtimeTaskSubmit = async (task: RealtimeTaskPayload) => {
    const pending = pendingRealtimeSave.value;
    if (!pending || saveLoading.value) return;
    if (pending.key !== contextKey.value || pending.form !== activeFormRef.value) {
      realtimeTaskVisible.value = false;
      ElMessage.warning("当前表单已变化，请重新点击保存更新");
      return;
    }
    saveLoading.value = true;
    try {
      await saveCurrentForm(pending, task);
      realtimeTaskVisible.value = false;
      ElMessage.success("任务创建并保存成功");
    } catch (error) {
      ElMessage.error(error instanceof Error ? error.message : "任务创建失败，请重试");
    } finally {
      saveLoading.value = false;
    }
  };
  /** 确定本次导入的任务参数。需要首次主动报送时先填写标题和年度，再选择文件。 */
  const startImport = async () => {
    if (!canImport.value) return;
    const requestId = refreshRequestId;
    importStarting.value = true;
    try {
      if (topModel.noticeId) {
        importTask.value = {
          noticeId: topModel.noticeId,
          versionType: queryText(route.query.versionType) || "REALTIME",
        };
      } else {
        const create = responseBody(await needCreateRealtimeTask()) === true;
        if (isStale(requestId)) return;
        if (create) {
          importTaskDialog.value = true;
          realtimeTaskVisible.value = true;
          return;
        }
        importTask.value = {};
      }
      importVisible.value = true;
    } catch (error) {
      ElMessage.error(messageOf(error, "无法读取主动报送任务"));
    } finally {
      importStarting.value = false;
    }
  };
  /** 复用首次报送弹窗提交结果，按入口继续在线保存或进入 Excel 导入。 */
  const handleTaskDialogSubmit = (task: RealtimeTaskPayload) => {
    if (!importTaskDialog.value) {
      void handleRealtimeTaskSubmit(task);
      return;
    }
    importTask.value = task;
    realtimeTaskVisible.value = false;
    importVisible.value = true;
  };
  /** 以确认结果切换到新草稿并触发数据重载，避免再次弹出手填修改提示。 */
  const applyImportDraft = async (draft: ImportDraft) => {
    savedSnapshot.value = null;
    const query = {
      ...route.query,
      noticeId: draft.noticeId,
      reportVersion: draft.reportVersion,
      reportYear: importTask.value.reportYear || route.query.reportYear,
      status: "NON_SUBMITTED",
    };
    const target = { path: route.path, query };
    const markNoticeRead = isHistoryEntry.value && queryText(route.query.versionType) === "NOTICE";
    if (markNoticeRead) noticeReadRequestKey = "";
    // 切换草稿版本可能重新挂载页面，按目标路由记录是否跳过本次已读请求。
    await router.replace({
      ...target,
      state: {
        skipImportNoticeReadFor: markNoticeRead ? null : router.resolve(target).fullPath,
      },
    });
  };
  watch(realtimeTaskVisible, (visible) => {
    if (!visible) {
      pendingRealtimeSave.value = null;
      importTaskDialog.value = false;
    }
  });
  const handleDownload = async () => {
    if (
      downloadLoading.value ||
      contextLoading.value ||
      permissionLoading.value ||
      !hasVisibleCategory.value ||
      activeKey.value === "other"
    )
      return;
    downloadLoading.value = true;
    try {
      await downloadByCategoryCode({
        ...context.value,
        version: reportVersion.value,
        noticeId: topModel.noticeId,
      });
    } catch (error) {
      ElMessage.error(error instanceof Error ? error.message : "下载失败");
    } finally {
      downloadLoading.value = false;
    }
  };

  /** 报送任务列表入口使用任务的通知 ID 和类型，菜单入口传两个空字符串。 */
  const handleDownloadTemplate = async () => {
    if (downloadTemplateLoading.value) return;
    downloadTemplateLoading.value = true;
    try {
      await downloadReportTemplate({
        noticeId: isHistoryEntry.value ? queryText(route.query.noticeId) : "",
        versionType: isHistoryEntry.value ? queryText(route.query.versionType) : "",
      });
    } catch (error) {
      ElMessage.error(messageOf(error, "下载模板失败"));
    } finally {
      downloadTemplateLoading.value = false;
    }
  };

  const routeContext = () =>
    [
      "categoryCode",
      "noticeId",
      "reportYear",
      "reportVersion",
      "orgCode",
      "source",
      "versionName",
      "status",
      "startTime",
      "deadlineTime",
      "updateTime",
      "auditOption",
    ].map((key) => queryText(route.query[key]));
  watch(routeContext, () => {
    if (pageActive) void refreshFromRoute();
  });
  onBeforeRouteUpdate(async (to, from) => {
    if (
      [
        "categoryCode",
        "noticeId",
        "reportYear",
        "reportVersion",
        "orgCode",
        "source",
        "versionName",
        "status",
        "startTime",
        "deadlineTime",
        "updateTime",
        "auditOption",
      ].some((key) => queryText(to.query[key]) !== queryText(from.query[key]))
    )
      return confirmDiscardChanges();
    return true;
  });
  onBeforeRouteLeave(confirmDiscardChanges);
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
    realtimeTaskVisible.value = false;
    importVisible.value = false;
    pendingRealtimeSave.value = null;
    ++refreshRequestId;
    ++permissionRequestId;
    invalidateData();
    noticeReadRequestKey = "";
  };
  onDeactivated(deactivate);
  onBeforeUnmount(deactivate);
</script>

<style lang="scss" scoped>
  .form-load-error {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 24px;
    color: #c45656;
    font-size: 13px;
  }

  .edit-fill-page {
    display: flex;
    flex-direction: column;
    height: 100%;
    min-height: 0;
    overflow: hidden;
    background: #fff;
    color: #102033;
    font-size: 14px;
  }

  .top-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 12px 16px;
    flex: none;
    min-height: 58px;
    padding: 10px 16px;
    border-bottom: 1px solid #edf1f7;
    background: #fff;
  }

  .page-title {
    color: #17304f;
    font-size: 16px;
    font-weight: 600;
    line-height: 24px;
  }

  .top-actions {
    display: flex;
    gap: 12px;
    margin-left: auto;
  }

  .top-actions :deep(.el-button + .el-button) {
    margin-left: 0;
  }

  .content-layout {
    display: flex;
    flex: 1;
    min-height: 0;
    overflow: hidden;
  }

  .content-main {
    flex: 1;
    min-width: 0;
    overflow: auto;
  }

  :deep(.side-nav .nav-item.active) {
    background: #edf3ff;
  }

  .content-main :deep(.other-form) {
    box-sizing: border-box;
    padding: 16px 20px 24px;
    background: #fff;
  }

  .content-main :deep(.attachment-section) {
    padding: 16px 20px;
    border: 0;
    background: #f7f7f7;
  }

  .content-main :deep(.attachment-section h2) {
    color: #606266;
    font-size: 14px;
  }

  :deep(.el-button--primary:not(.is-plain):not(.is-disabled)) {
    border-color: #3573f3;
    background-color: #3573f3;
  }

  :deep(.el-button--primary:not(.is-plain):not(.is-disabled):hover),
  :deep(.el-button--primary:not(.is-plain):not(.is-disabled):focus) {
    border-color: #3573f3;
    background-color: #3573f3;
  }

  :deep(.el-button--primary.read-only-save),
  :deep(.el-button--primary.read-only-save:hover),
  :deep(.el-button--primary.read-only-save:focus) {
    border-color: #c8c9cc;
    background-color: #c8c9cc;
    color: #fff;
    cursor: not-allowed;
  }

  .light-action {
    border-color: #e8f0ff !important;
    background: #e8f0ff !important;
    color: #3573f3;
  }
</style>
