<template>
  <el-dialog
    :model-value="modelValue"
    title="Excel 导入"
    width="760px"
    :show-close="!busy"
    :close-on-click-modal="false"
    :close-on-press-escape="!busy"
    @update:model-value="close"
  >
    <el-upload
      :key="uploadKey"
      :auto-upload="false"
      :limit="1"
      :disabled="busy"
      accept=".xlsx"
      @change="selectFile"
      @remove="clearFile"
      @exceed="ElMessage.warning('请先移除已选文件')"
    >
      <kui-button :disabled="busy" :stop-click="false">选择 Excel 文件</kui-button>
      <template #tip>
        <div class="el-upload__tip">上传一份 .xlsx，保留本次填报及其必需的关联页签。</div>
      </template>
    </el-upload>
    <div v-if="preview" class="preview">
      <p v-if="preview.message" role="status">{{ preview.message }}</p>
      <section v-if="preview.errors.length" role="alert">
        <h3>预检错误（{{ preview.errors.length }}）</h3>
        <ul>
          <li v-for="(error, index) in preview.errors" :key="index">
            {{ describeProblem(error) }}
          </li>
        </ul>
      </section>
      <section v-if="preview.warnings?.length" aria-label="缺少页签">
        <h3>缺少页签（{{ preview.warnings.length }}）</h3>
        <ul>
          <li v-for="warning in preview.warnings" :key="warning.sheetName">
            {{ warning.sheetName }}
          </li>
        </ul>
      </section>
      <section v-if="preview.importId">
        <h3>新草稿记录数</h3>
        <ul class="counts">
          <li v-for="(count, code) in preview.recordCounts" :key="code">
            {{ categoryName(code) }} {{ count }} 条
          </li>
        </ul>
      </section>
      <section v-if="preview.importId && preview.impacts.length">
        <h3>替换与清空范围</h3>
        <ul>
          <li v-for="(impact, index) in preview.impacts" :key="index">
            {{ impact.sheetName }} {{ impactLabel(impact.type) }}
            <span v-if="impact.record">{{ impact.record }}</span>
          </li>
        </ul>
      </section>
      <section v-if="preview.importId && preview.incompleteForms.length">
        <h3>提交前需补填</h3>
        <ul>
          <li v-for="(problem, index) in preview.incompleteForms" :key="index">
            {{ describeProblem(problem) }}
          </li>
        </ul>
      </section>
    </div>
    <template #footer>
      <kui-button :disabled="busy" @click="close(false)">关闭</kui-button>
      <kui-button :loading="checking" :disabled="busy || !file" @click="preflight">预检</kui-button>
      <kui-button
        v-if="preview?.importId"
        type="primary"
        :loading="confirming"
        :disabled="busy"
        @click="confirm"
        >确认导入</kui-button
      >
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
  import { computed, ref, watch } from "vue";
  import { ElMessage, ElMessageBox } from "element-plus";
  import type { UploadFile } from "element-plus";
  import {
    confirmReportImport,
    validateReportImport,
    type ImportDraft,
    type ImportPreview,
    type ImportProblem,
    type ImportTask,
  } from "../services/api";
  import { reportNavigation } from "../model/categories";
  import { responseBody } from "../model/formData";
  import { markReportListForRefresh } from "../../history-update/reportListRefresh";

  /** 导入弹窗沿用编辑页的任务上下文，并在确认前查询是否存在未保存的手填修改。 */
  const props = defineProps<{
    modelValue: boolean;
    task: ImportTask;
    hasUnsavedChanges: () => boolean;
  }>();
  const emit = defineEmits<{
    (event: "update:modelValue", visible: boolean): void;
    (event: "saved", draft: ImportDraft): void;
  }>();

  const file = ref<File>();
  const preview = ref<ImportPreview>();
  const checking = ref(false);
  const confirming = ref(false);
  const uploadKey = ref(0);
  const busy = computed(() => checking.value || confirming.value);
  let request = 0;

  /** 清除所选文件和对应预检结果，确保确认只针对当前文件。 */
  function clearFile() {
    file.value = undefined;
    preview.value = undefined;
  }

  watch(() => props.modelValue, (visible) => {
    if (!visible) {
      request++;
      clearFile();
      uploadKey.value++;
    }
  });

  /** 预检或确认请求进行中保持弹窗打开。 */
  function close(visible: boolean) {
    if (!busy.value) emit("update:modelValue", visible);
  }

  /** 选择单个 .xlsx 文件，并使先前预检结果失效。 */
  function selectFile(upload: UploadFile) {
    clearFile();
    if (!upload.raw || !/\.xlsx$/i.test(upload.name)) {
      uploadKey.value++;
      ElMessage.warning("请选择一份 .xlsx 文件");
      return;
    }
    file.value = upload.raw;
  }

  /** 使用导航中的表单名称展示预检结果，未映射的编码原样显示。 */
  function categoryName(code: string) {
    const categories = reportNavigation.flatMap((node) => ("children" in node ? node.children : [node]));
    return categories.find((category) => category.categoryCode === code)?.label ?? code;
  }

  /** 将预检的影响类型转换成界面展示文字。 */
  function impactLabel(type: string) {
    return ({ REPLACE: "替换", REMOVE: "移除", CLEAR: "清空" } as Record<string, string>)[type] ?? type;
  }

  /** 优先展示请求抛出的业务错误，其他错误使用默认提示。 */
  function messageOf(error: unknown, fallback: string) {
    return error instanceof Error ? error.message : fallback;
  }

  /** 拼接页签、Excel 坐标和指标信息，兼容没有坐标的任务或底稿问题。 */
  function describeProblem(problem: ImportProblem) {
    const location = [
      problem.sheetName,
      problem.column && problem.row ? problem.column + problem.row : problem.column,
      problem.indicatorCode && categoryName(problem.indicatorCode),
    ].filter(Boolean).join(" ");
    return [location, problem.message].filter(Boolean).join("　");
  }

  /** 上传当前文件并展示预检结果，忽略已关闭或重新打开弹窗后的旧请求结果。 */
  async function preflight() {
    if (!file.value || busy.value) return;
    const id = ++request;
    checking.value = true;
    preview.value = undefined;
    try {
      const result = responseBody(await validateReportImport(file.value, props.task)) as ImportPreview;
      if (id === request && props.modelValue) preview.value = result;
    } catch (error) {
      if (id === request) ElMessage.error(messageOf(error, "预检失败"));
    } finally {
      checking.value = false;
    }
  }

  /** 在必要时提示手填修改将被覆盖，再确认批次并通知编辑页切换草稿。 */
  async function confirm() {
    const importId = preview.value?.importId;
    if (!importId || busy.value) return;
    const id = request;
    confirming.value = true;
    try {
      if (props.hasUnsavedChanges()) {
        const accepted = await ElMessageBox.confirm(
          "当前页面有尚未保存的手填修改，导入成功后这些修改会被新草稿覆盖。",
          "确认覆盖",
          { confirmButtonText: "继续导入", cancelButtonText: "返回", type: "warning" },
        ).then(() => true, () => false);
        if (!accepted || id !== request) return;
      }
      const draft = responseBody(await confirmReportImport(importId)) as ImportDraft;
      markReportListForRefresh();
      if (id !== request || !props.modelValue) return;
      emit("update:modelValue", false);
      emit("saved", draft);
      ElMessage.success("导入成功，已生成草稿");
    } catch (error) {
      if (id === request) ElMessage.error(messageOf(error, "确认导入失败"));
    } finally {
      confirming.value = false;
    }
  }
</script>

<style scoped>
  .preview {
    max-height: 48vh;
    overflow: auto;
    margin-top: 16px;
  }

  .preview h3 {
    margin: 12px 0 4px;
    font-size: 14px;
  }

  .preview ul {
    margin: 4px 0 12px;
    padding-left: 22px;
    overflow-wrap: anywhere;
  }

  .counts {
    columns: 2;
  }
</style>

