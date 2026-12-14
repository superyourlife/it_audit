<template>
  <NoticePageShell
    title="新建任务"
    primary-text="下发任务"
    :primary-disabled="pageLoading || saving || !reportFormOptionsLoaded"
    @back="goBack"
    @primary="sendNotice"
  >
    <div v-loading="pageLoading" class="create-notice-page">
      <section class="section-block notice-info">
        <div class="section-title">任务信息</div>
        <kui-form :model="formModel" label-position="top" class="notice-form">
          <kui-row :gutter="32">
            <kui-col :span="8">
              <kui-form-item label="任务名称" prop="title" required>
                <kui-input
                  v-model="formModel.title"
                  class="form-control"
                  placeholder="请输入"
                  maxlength="32"
                  show-word-limit
                  clearable
                />
              </kui-form-item>
            </kui-col>
            <kui-col :span="8">
              <kui-form-item label="报告期类型" required>
                <el-radio-group v-model="reportPeriodType" @change="changeReportPeriodType">
                  <el-radio-button value="YEAR" label="YEAR">年度</el-radio-button>
                  <el-radio-button value="MONTH" label="MONTH">月度</el-radio-button>
                </el-radio-group>
              </kui-form-item>
            </kui-col>
            <kui-col v-if="reportPeriodType === 'YEAR'" :span="8">
              <kui-form-item label="报送年度" prop="reportYear" required>
                <kui-date
                  v-model="formModel.reportYear"
                  class="form-control"
                  type="year"
                  format="YYYY"
                  value-format="YYYY"
                  placeholder="请选择"
                  :disabled-date="disableFutureYear"
                  clearable
                />
              </kui-form-item>
            </kui-col>
            <kui-col v-if="reportPeriodType === 'MONTH'" :span="8">
              <kui-form-item label="开始月份" prop="startMonth" required>
                <kui-date v-model="formModel.startMonth" class="form-control" type="month"
                  format="YYYY-MM" value-format="YYYY-MM" placeholder="请选择开始月份"
                  :disabled-date="disableStartMonth" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col v-if="reportPeriodType === 'MONTH'" :span="8">
              <kui-form-item label="结束月份" prop="endMonth" required>
                <kui-date v-model="formModel.endMonth" class="form-control" type="month"
                  format="YYYY-MM" value-format="YYYY-MM" placeholder="请选择结束月份"
                  :disabled-date="disableEndMonth" clearable />
              </kui-form-item>
            </kui-col>
            <kui-col :span="8">
              <kui-form-item label="任务时间范围" prop="taskTimeRange" required>
                <kui-date
                  v-model="formModel.taskTimeRange"
                  class="form-control"
                  type="datetimerange"
                  format="YYYY-MM-DD HH:mm:ss"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  start-placeholder="开始时间"
                  end-placeholder="结束时间"
                  range-separator="至"
                  placement="bottom-start"
                  :teleported="false"
                  popper-class="task-time-range-popper"
                  clearable
                />
              </kui-form-item>
            </kui-col>
            <kui-col :span="24">
              <kui-form-item
                label="填报表单"
                prop="categoryCodes"
                required
                class="report-form-item"
              >
                <div class="report-form-panel" aria-label="填报表单（可多选，勾选分组可全选）">
                  <el-tabs v-model="activeFormFrequency" class="report-form-tabs">
                    <el-tab-pane label="定期" name="定期" />
                    <el-tab-pane label="变更" name="变更" />
                  </el-tabs>
                  <div
                    class="report-form-grid"
                    :class="{ 'change-form-horizontal': activeFormFrequency === '变更' }"
                  >
                    <div
                      v-for="column in reportFormColumns"
                      :key="column[0].code"
                      class="report-form-column"
                    >
                      <div
                        v-for="group in column"
                        :key="group.code"
                        class="report-form-card"
                        :class="{ 'standalone-row': group.standalone }"
                      >
                        <template v-if="group.standalone">
                          <el-checkbox
                            size="small"
                            :model-value="formModel.categoryCodes.includes(group.code)"
                            :disabled="requiredCodes.has(group.code)"
                            @change="toggleCodes([group.code], $event === true)"
                            >{{ group.label }}</el-checkbox
                          >
                          <el-button
                            v-if="group.code === OTHER_REPORT_FORM_CODE"
                            link
                            size="small"
                            type="primary"
                            @click="openOtherAttachments"
                            >上传附件</el-button
                          >
                        </template>
                        <template v-else>
                          <el-checkbox
                            class="group-title"
                            size="small"
                            :model-value="groupChecked(group.code)"
                            :indeterminate="groupIndeterminate(group.code)"
                            @change="toggleGroup(group.code, $event === true)"
                            >{{ group.label }}</el-checkbox
                          >
                          <el-checkbox-group
                            v-model="checkedFormCodes"
                            class="group-children"
                            size="small"
                          >
                            <el-checkbox
                              v-for="item in group.options"
                              :key="item.value"
                              :label="item.value"
                              :value="item.value"
                              :disabled="requiredCodes.has(item.value)"
                              >{{ item.label }}</el-checkbox
                            >
                          </el-checkbox-group>
                        </template>
                      </div>
                    </div>
                  </div>
                  <div
                    v-if="isOtherFormSelected && formModel.customFormAttachments.length"
                    class="custom-form-attachment"
                  >
                    <div class="attachment-label">
                      <span>自定义表单附件</span>
                      <small>支持 Excel、Word、PDF 等自定义表单附件。</small>
                    </div>
                    <AttachmentList v-model="formModel.customFormAttachments" readonly />
                  </div>
                </div>
              </kui-form-item>
            </kui-col>
            <kui-col :span="24">
              <kui-form-item label="任务说明" prop="content" required>
                <kui-input
                  v-model="formModel.content"
                  class="form-control"
                  type="textarea"
                  :rows="4"
                  resize="none"
                  maxlength="256"
                  show-word-limit
                  clearable
                />
              </kui-form-item>
            </kui-col>
          </kui-row>
        </kui-form>
      </section>

      <section class="section-block target-section">
        <ForwardTargetSelector v-model="formModel.targetOrgs" />
      </section>

      <el-dialog v-model="attachmentDialogVisible" title="上传自定义表单附件" width="760px">
        <div class="attachment-dialog-list">
          <AttachmentList v-model="formModel.customFormAttachments" layout="list" />
        </div>
        <template #footer>
          <kui-button type="primary" @click="attachmentDialogVisible = false">完成</kui-button>
        </template>
      </el-dialog>

      <el-dialog
        v-model="confirmDialogVisible"
        class="send-confirm-dialog"
        title="确认下发通知"
        width="560px"
      >
        <div class="confirm-summary">
          <div class="confirm-row">
            <span>任务名称</span>
            <b>{{ formModel.title || "-" }}</b>
          </div>
          <div class="confirm-row">
            <span>报告期</span>
            <b>{{ reportPeriodText }}</b>
          </div>
          <div class="confirm-row">
            <span>任务时间范围</span>
            <b>{{ taskTimeRangeText }}</b>
          </div>
          <div class="confirm-row">
            <span>填报表单</span>
            <b>{{ selectedReportFormText }}</b>
          </div>
          <div class="confirm-row">
            <span>通知机构</span>
            <b>{{
              formModel.targetOrgs.length
                ? `${formModel.targetOrgs.length.toLocaleString()} 家`
                : "全市场机构"
            }}</b>
          </div>
        </div>
        <template #footer>
          <div class="confirm-footer">
            <kui-button type="default" @click="confirmDialogVisible = false">取消</kui-button>
            <kui-button type="primary" :loading="saving" @click="confirmSendNotice"
              >确认下发</kui-button
            >
          </div>
        </template>
      </el-dialog>
    </div>
  </NoticePageShell>
</template>

<script lang="ts" setup name="DataFillCreateNotice">
  import { computed, onMounted, reactive, ref } from "vue";
  import { useRouter } from "vue-router";
  import { useTabs } from "@szkingdom.koca/template/hooks";
  import { ElMessage, ElMessageBox } from "element-plus";
  import AttachmentList from "/@/projects/warning-notice/components/AttachmentList.vue";
  import ForwardTargetSelector from "/@/projects/warning-notice/institution/ForwardTargetSelector.vue";
  import NoticePageShell from "../components/NoticePageShell.vue";
  import {
    normalizeNoticeFormGroups,
    OTHER_REPORT_FORM_CODE,
    queryNoticeFormOptions,
    saveWorkNotice,
  } from "../services/api";
  import type { ReportFormFrequency, ReportFormGroup } from "../services/api";

  const router = useRouter();
  const { getCurrentTab, close } = useTabs(router);
  const pageLoading = ref(true);
  const reportFormOptionsLoaded = ref(false);
  const saving = ref(false);
  const confirmDialogVisible = ref(false);
  const attachmentDialogVisible = ref(false);

  const formModel = reactive({
    title: "",
    reportYear: String(new Date().getFullYear()),
    startMonth: "",
    endMonth: "",
    taskTimeRange: [] as string[],
    categoryCodes: [] as string[],
    customFormAttachments: [] as Record<string, any>[],
    content: "",
    targetOrgs: [] as Record<string, any>[],
  });

  const reportPeriodType = ref("YEAR");
  const changeReportPeriodType = () => {
    formModel.startMonth = "";
    formModel.endMonth = "";
  };
  const reportPeriodText = computed(() => reportPeriodType.value === "MONTH"
    ? `${formModel.startMonth || "-"} 至 ${formModel.endMonth || "-"}`
    : `${formModel.reportYear || "-"}年度`);
  const disableStartMonth = (date: Date) => !!formModel.endMonth && (
    String(date.getFullYear()) !== formModel.endMonth.slice(0, 4)
    || date.getMonth() + 1 > Number(formModel.endMonth.slice(5)));
  const disableEndMonth = (date: Date) => !!formModel.startMonth && (
    String(date.getFullYear()) !== formModel.startMonth.slice(0, 4)
    || date.getMonth() + 1 < Number(formModel.startMonth.slice(5)));

  const activeFormFrequency = ref<ReportFormFrequency>("定期");
  const periodicReportFormGroups = ref<ReportFormGroup[]>([]);
  const changeReportFormGroups = ref<ReportFormGroup[]>([]);
  const reportFormGroups = computed(() =>
    activeFormFrequency.value === "定期"
      ? periodicReportFormGroups.value
      : changeReportFormGroups.value,
  );
  const reportFormOptions = computed(() =>
    [...periodicReportFormGroups.value, ...changeReportFormGroups.value].flatMap(
      (group) => group.options,
    ),
  );
  // 仅定义UI列位置；名称、可选子项仍来自目录，新增分组追加展示，不作为业务白名单。
  const preferredColumnCodes = [
    ["1010000", "1060000", "1090000", "1100000"],
    ["1030000", OTHER_REPORT_FORM_CODE],
    ["1020000", "1120000"],
    ["2010000"],
    ["2020000"],
  ];
  const changeColumnCodes = [
    ["1080000"],
    ["1020000"],
    ["1120000"],
    ["2010000"],
    ["2020000"],
  ];
  const reportFormColumns = computed(() => {
    const groups = new Map(reportFormGroups.value.map((group) => [group.code, group]));
    const columnCodes =
      activeFormFrequency.value === "定期" ? preferredColumnCodes : changeColumnCodes;
    const columns = columnCodes
      .map((codes) => codes.flatMap((code) => (groups.has(code) ? [groups.get(code)!] : [])))
      .filter((column) => column.length);
    const placedCodes = new Set(columnCodes.flat());
    return columns.concat(
      reportFormGroups.value
        .filter((group) => !placedCodes.has(group.code))
        .map((group) => [group]),
    );
  });
  const groupCodes = (code: string) =>
    reportFormGroups.value
      .find((group) => group.code === code)
      ?.options.map((item) => item.value) || [];
  const groupChecked = (code: string) =>
    groupCodes(code).every((value) => formModel.categoryCodes.includes(value));
  const groupIndeterminate = (code: string) =>
    !groupChecked(code) &&
    groupCodes(code).some((value) => formModel.categoryCodes.includes(value));
  const dependencies = new Map<string, string[]>([
    ["1060000", ["1120100", "1120200", "2010100"]], // 重要信息系统 → 机房、云平台、网络安全等级保护
    ["2010200", ["2010100"]], // 商用密码应用安全评估 → 网络安全等级保护
  ]);
  const requiredFor = (codes: string[]) => new Set(codes.flatMap((code) => dependencies.get(code) || []));
  const requiredCodes = computed(() => requiredFor(formModel.categoryCodes));
  const checkedFormCodes = computed({
    get: () => formModel.categoryCodes,
    set: (codes: string[]) => {
      const selected = new Set(codes);
      for (const code of requiredFor(codes)) {
        if (!reportFormOptions.value.some((item) => item.value === code)) {
          ElMessage.warning("关联表单未在可选目录中，请检查表单配置");
          return;
        }
        selected.add(code);
      }
      formModel.categoryCodes = [...selected];
    },
  });
  const toggleCodes = (codes: string[], checked: boolean) => {
    const selected = new Set(formModel.categoryCodes);
    codes.forEach((code) => (checked ? selected.add(code) : selected.delete(code)));
    checkedFormCodes.value = [...selected];
  };
  const toggleGroup = (code: string, checked: boolean) => toggleCodes(groupCodes(code), checked);
  const openOtherAttachments = () => {
    toggleCodes([OTHER_REPORT_FORM_CODE], true);
    attachmentDialogVisible.value = true;
  };
  const isOtherFormSelected = computed(() =>
    formModel.categoryCodes.includes(OTHER_REPORT_FORM_CODE),
  );
  const selectedReportFormText = computed(
    () =>
      reportFormOptions.value
        .filter((item) => formModel.categoryCodes.includes(item.value))
        .map((item) => item.label)
        .join("、") || "-",
  );
  const disableFutureYear = (date: Date) => date.getFullYear() > new Date().getFullYear();
  const taskTimeRangeText = computed(() => {
    const [startTime, endTime] = formModel.taskTimeRange;
    return startTime && endTime ? `${startTime} 至 ${endTime}` : "-";
  });

  const loadReportFormOptions = async () => {
    const res = await queryNoticeFormOptions();
    periodicReportFormGroups.value = normalizeNoticeFormGroups(res, "定期");
    changeReportFormGroups.value = normalizeNoticeFormGroups(res, "变更");
    reportFormOptionsLoaded.value = true;
  };

  const sendNotice = async () => {
    const message = validateForm();
    if (message) {
      ElMessage.warning(message);
      return;
    }
    if (!formModel.targetOrgs.length) {
      try {
        await ElMessageBox.confirm("没有选择下发机构，是否默认发送全市场机构？", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        });
      } catch {
        return;
      }
    }
    confirmDialogVisible.value = true;
  };

  const confirmSendNotice = async () => {
    if (saving.value) {
      return;
    }
    const message = validateForm();
    if (message) {
      ElMessage.warning(message);
      return;
    }
    saving.value = true;
    try {
      await saveWorkNotice({
        reportYear: reportPeriodType.value === "MONTH"
          ? formModel.startMonth.slice(0, 4) : formModel.reportYear,
        startMonth: reportPeriodType.value === "MONTH" ? formModel.startMonth : null,
        endMonth: reportPeriodType.value === "MONTH" ? formModel.endMonth : null,
        noticeType: "BS_NOTICE",
        title: formModel.title.trim(),
        content: formModel.content.trim(),
        noticeStatus: "YXF",
        startTime: formModel.taskTimeRange[0] || undefined,
        deadlineTime: formModel.taskTimeRange[1] || undefined,
        selectedForm: formModel.categoryCodes.join(";"),
        attachments: isOtherFormSelected.value ? formModel.customFormAttachments : [],
        targetOrgs: formModel.targetOrgs.map((org) => ({
          orgCode: org.orgCode,
          orgName: org.orgName,
          orgType: org.orgType || "",
          csrcRegionName: org.csrcRegionName || "",
        })),
      });
      confirmDialogVisible.value = false;
      ElMessage.success("通知已下发");
      await closeCurrentAndGo("/data-fill-management/views/notice-management/index", {
        refresh: Date.now(),
      });
    } finally {
      saving.value = false;
    }
  };

  const validateForm = () => {
    if (!reportFormOptionsLoaded.value) {
      return "填报表单尚未加载成功，请刷新页面后重试";
    }
    if (!formModel.title.trim()) {
      return "请输入任务名称";
    }
    if (reportPeriodType.value === "MONTH") {
      const { startMonth, endMonth } = formModel;
      if (!startMonth || !endMonth) return "请选择开始月份和结束月份";
      const monthPattern = /^[0-9]{4}-(0[1-9]|1[0-2])$/;
      if (!monthPattern.test(startMonth) || !monthPattern.test(endMonth)
        || startMonth.startsWith("0000") || endMonth.startsWith("0000")) return "请选择有效月份";
      if (startMonth.slice(0, 4) !== endMonth.slice(0, 4)) return "报告期起止月份不能跨年";
      if (startMonth > endMonth) return "开始月份不能晚于结束月份";
    }
    if (reportPeriodType.value === "YEAR" && !formModel.reportYear) {
      return "请选择报送年度";
    }
    if (formModel.taskTimeRange.length !== 2) {
      return "请选择任务时间范围";
    }
    if (!formModel.categoryCodes.length) {
      return "请至少选择一个填报表单";
    }
    if (
      formModel.categoryCodes.some(
        (code) => !reportFormOptions.value.some((item) => item.value === code),
      )
    ) {
      return "所选填报表单已失效，请刷新页面后重新选择";
    }
    for (const code of requiredCodes.value) {
      if (!formModel.categoryCodes.includes(code)) {
        const label = reportFormOptions.value.find((item) => item.value === code)?.label || code;
        return `请同时勾选关联表单「${label}」`;
      }
    }
    if (isOtherFormSelected.value && !formModel.customFormAttachments.length) {
      return "请上传自定义表单附件";
    }
    if (!formModel.content.trim()) {
      return "请输入任务说明";
    }
    return "";
  };

  const closeCurrentAndGo = async (path: string, query: Record<string, any> = {}) => {
    const currentTab = getCurrentTab();
    await router.push({ path, query });
    if (currentTab) {
      await close(currentTab);
    }
  };

  const goBack = () => {
    closeCurrentAndGo("/data-fill-management/views/notice-management/index");
  };

  onMounted(async () => {
    pageLoading.value = true;
    try {
      await loadReportFormOptions();
    } catch {
      ElMessage.error("填报表单加载失败，请刷新页面后重试");
    } finally {
      pageLoading.value = false;
    }
  });
</script>

<style lang="scss" scoped>
  .create-notice-page {
    min-height: calc(100% - 66px);
  }

  .section-block {
    margin-top: 10px;
    padding: 18px 20px 16px;
    background: #fff;
  }

  .target-section {
    border-bottom: 0;
  }

  .section-title {
    position: relative;
    margin-bottom: 14px;
    padding-left: 10px;
    color: #303133;
    font-size: 15px;
    font-weight: 600;
    line-height: 20px;
  }

  .section-title::before {
    position: absolute;
    top: 3px;
    left: 0;
    width: 3px;
    height: 14px;
    background: #3573f3;
    content: "";
  }

  .notice-form :deep(.el-form-item) {
    margin-bottom: 12px;
  }

  .notice-form :deep(.el-form-item__label) {
    justify-content: flex-start;
    padding-right: 12px;
    color: #606266;
    font-size: 14px;
    white-space: nowrap;
  }

  .notice-form :deep(.el-form-item.is-required .el-form-item__label::before) {
    margin-right: 3px;
  }

  .notice-form :deep(.el-form-item__content) {
    min-width: 0;
  }

  .form-control,
  :deep(.form-control .el-input__wrapper),
  :deep(.form-control .el-textarea__inner),
  :deep(.form-control.el-date-editor) {
    width: 100% !important;
  }

  .report-form-item {
    align-items: flex-start;
  }

  .report-form-panel {
    width: 100%;
    padding: 12px 16px;
    border-radius: 4px;
    background: #f7f7f7;
    box-sizing: border-box;
  }

  .report-form-tabs :deep(.el-tabs__header) {
    margin-bottom: 12px;
  }

  .report-form-tabs :deep(.el-tabs__content) {
    display: none;
  }

  .attachment-label small {
    color: #909399;
    font-size: 12px;
    font-weight: 400;
  }

  .report-form-grid {
    display: grid;
    grid-template-columns: repeat(5, minmax(0, 1fr));
    gap: 16px;
    width: 100%;
    align-items: start;
  }

  .report-form-card {
    min-width: 0;
    padding: 6px 12px;
    border: 1px solid #e4e7ed;
    border-radius: 4px;
    background: #fff;
    box-sizing: border-box;
  }

  .report-form-column {
    display: grid;
    min-width: 0;
    gap: 10px;
    align-content: start;
  }

  .group-children {
    display: flex;
    flex-direction: column;
    padding-left: 0;
  }

  .group-title {
    font-weight: 500;
  }

  .standalone-row {
    display: flex;
    align-items: center;
    gap: 8px;
    padding-top: 0;
    padding-bottom: 0;
  }

  .standalone-row :deep(.el-button) {
    padding: 0;
    flex: none;
    border: 0;
    background: transparent;
    color: #3573f3;
    font-size: 12px;
    font-weight: 400;
  }

  .report-form-grid :deep(.el-checkbox) {
    display: flex;
    align-items: center;
    width: 100%;
    height: auto;
    min-height: 28px;
    margin: 0;
    padding: 2px 0;
    box-sizing: border-box;
    line-height: 20px;
    white-space: normal;
  }

  .report-form-grid .standalone-row :deep(.el-checkbox) {
    flex: 0 1 auto;
    width: auto;
    min-width: 0;
    min-height: 32px;
  }

  .report-form-grid :deep(.el-checkbox__input) {
    flex: none;
  }

  .report-form-grid :deep(.el-checkbox__label) {
    min-width: 0;
    padding-left: 4px;
    color: #606266;
    line-height: 20px;
    white-space: normal;
  }

  .report-form-grid :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
    color: #303133;
  }

  .group-title :deep(.el-checkbox__label),
  .standalone-row :deep(.el-checkbox__label) {
    color: #303133;
  }

  .change-form-horizontal {
    display: flex;
    flex-wrap: wrap;
    align-items: flex-start;

    .report-form-column {
      display: contents;
    }

    .report-form-card {
      max-width: 100%;
    }

    .group-children {
      flex-direction: row;
      flex-wrap: wrap;
      column-gap: 16px;
    }

    :deep(.el-checkbox) {
      width: auto;
      max-width: 100%;
    }
  }

  .custom-form-attachment {
    margin-top: 12px;
    padding: 12px;
    border: 1px solid #edf1f7;
    border-radius: 3px;
    background: #fff;
  }

  .attachment-label {
    display: flex;
    align-items: center;
    gap: 14px;
    margin-bottom: 10px;
    color: #606266;
    font-weight: 600;
  }

  .custom-form-attachment :deep(.attachment-list) {
    width: 100%;
  }

  .custom-form-attachment :deep(.attachment-empty) {
    min-height: 38px;
    padding: 8px 0 0;
    color: #909399;
  }

  .attachment-dialog-list {
    max-height: min(55vh, 520px);
    padding-right: 6px;
    overflow-y: auto;
  }

  @media (max-width: 1280px) {
    .report-form-grid {
      grid-template-columns: repeat(3, minmax(0, 1fr));
    }
  }

  @media (max-width: 800px) {
    .report-form-grid {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
  }

  @media (max-width: 560px) {
    .report-form-grid {
      grid-template-columns: minmax(0, 1fr);
    }
  }

  :global(.task-time-range-popper .el-button--primary),
  :global(.task-time-range-popper .el-button--primary:hover),
  :global(.task-time-range-popper .el-button--primary:focus) {
    color: #fff !important;
  }

  :deep(.el-input__wrapper),
  :deep(.el-textarea__inner) {
    border-radius: 4px;
    box-shadow: 0 0 0 1px #dcdfe6 inset;
  }

  .target-top {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 14px;
  }

  .target-tabs {
    display: flex;
    overflow: hidden;
    border-radius: 4px;
  }

  .target-tabs button {
    position: relative;
    height: 32px;
    padding: 0 16px;
    margin-left: -1px;
    border: 1px solid #dcdfe6;
    background: #fff;
    color: #909399;
    font-size: 14px;
    cursor: pointer;
  }

  .target-tabs button:first-child {
    margin-left: 0;
    border-radius: 4px 0 0 4px;
  }

  .target-tabs button:last-child {
    border-radius: 0 4px 4px 0;
  }

  .target-tabs button.active {
    z-index: 1;
    border-color: #3573f3;
    color: #3573f3;
  }

  .target-body {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 378px;
    gap: 22px;
  }

  .target-main {
    min-width: 0;
  }

  .import-paste-grid {
    display: grid;
    width: 100%;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20px;
    margin-bottom: 10px;
  }

  .upload-card {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 190px;
    border: 1px dashed #3573f3;
    border-radius: 8px;
    background: #edf4ff;
    color: #606266;
    font: inherit;
    cursor: pointer;
  }

  .upload-card small {
    margin-top: 8px;
    color: #909399;
  }

  .upload-icon {
    width: 34px;
    height: 34px;
    margin-bottom: 12px;
  }

  .file-input {
    display: none;
  }

  .paste-box :deep(textarea) {
    width: 100%;
    height: 190px;
    min-height: 190px !important;
    padding: 12px;
    font-size: 14px;
  }

  .paste-box,
  .paste-box :deep(.el-textarea) {
    width: 100%;
  }

  .list-actions {
    display: flex;
    margin: 0 0 10px;
  }

  .button-icon {
    width: 14px;
    height: 14px;
    margin-right: 4px;
    vertical-align: -2px;
  }

  .search-line {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 10px;
  }

  .search-line span {
    color: #606266;
  }

  .search-input {
    width: 304px;
  }

  :deep(.plain-table.el-table) {
    color: #606266;
    font-size: 14px;
  }

  :deep(.plain-table .el-table__header th) {
    height: 38px;
    background: #fafafa;
    color: #303133;
    font-weight: 600;
  }

  :deep(.plain-table .el-table__row td) {
    height: 40px;
    padding: 10px 0;
    border-bottom: 1px solid #edf1f7;
  }

  .pagination-bar {
    justify-content: flex-end;
    height: 50px;
  }

  .summary-panel {
    min-height: 560px;
    border: 1px solid #dcdfe6;
    border-radius: 8px;
    background: #fff;
  }

  .summary-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 36px;
    padding: 0 16px;
    border-bottom: 1px solid #ebeef5;
    color: #303133;
  }

  .summary-head button {
    border: 0;
    background: transparent;
    color: #3573f3;
    cursor: pointer;
  }

  .summary-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    padding: 16px;
  }

  .summary-tags span {
    display: inline-flex;
    align-items: center;
    min-height: 26px;
    padding: 4px 8px;
    border-radius: 2px;
    font-size: 12px;
    line-height: 18px;
  }

  .summary-tags button {
    margin-left: 8px;
    padding: 0;
    border: 0;
    background: transparent;
    color: inherit;
    font: inherit;
    line-height: 1;
    cursor: pointer;
  }

  .summary-tags .blue {
    background: #e8f0ff;
    color: #3573f3;
  }

  .summary-tags .green {
    background: #dff3e8;
    color: #24a260;
  }

  .confirm-summary {
    padding: 16px;
    border-radius: 8px;
    background: #f5f8fd;
  }

  .confirm-row {
    display: grid;
    grid-template-columns: 130px minmax(0, 1fr);
    align-items: center;
    min-height: 38px;
    color: #7a8aa0;
    font-size: 16px;
    line-height: 24px;
  }

  .confirm-row b {
    color: #10213d;
    font-size: 16px;
    font-weight: 700;
    word-break: break-all;
  }

  .confirm-footer {
    display: flex;
    justify-content: flex-end;
  }

  /* 与通知详情页保持一致 */
  .section-title {
    margin-bottom: 18px;
  }

  .target-top {
    margin-bottom: 12px;
  }

  .target-top .section-title {
    margin-bottom: 0;
  }

  .search-line {
    gap: 10px;
    margin-bottom: 0;
  }

  .search-line span {
    white-space: nowrap;
  }

  .table-scroll {
    min-height: 0;
    overflow: auto;
  }

  .notice-detail-table {
    width: 100%;
    min-width: 980px;
  }

  :deep(.el-button--primary) {
    border-color: #3573f3;
    background-color: #3573f3;
  }

  :deep(.el-button) {
    height: 32px;
    border-radius: 3px;
  }

  :deep(.el-input),
  :deep(.el-select),
  :deep(.kui-select) {
    width: 100%;
  }

  :deep(.el-table th.el-table__cell) {
    height: 38px;
    background: #fafafa;
    color: #303133;
    font-weight: 600;
  }

  :deep(.el-table .el-table__cell) {
    padding: 10px 0;
    border-bottom-color: #edf1f7;
  }
</style>
