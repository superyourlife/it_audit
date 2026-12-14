<template>
  <el-dialog
    :model-value="modelValue"
    class="create-realtime-task-dialog"
    :title="importMode ? '主动报送任务信息' : '保存更新至主动报送任务'"
    width="680px"
    align-center
    :close-on-click-modal="false"
    :close-on-press-escape="!loading"
    :show-close="!loading"
    @update:model-value="handleVisibleChange"
  >
    <div class="dialog-body">
      <p v-if="!importMode" class="dialog-intro">请填写本次主动报送任务信息。保存后，可在报送任务列表中提交审核。</p>

      <div v-if="!importMode" class="current-form">
        <span class="current-form-label">本次更新的表单</span>
        <strong class="current-form-name">{{ formName || "-" }}</strong>
      </div>

      <el-form
        ref="formRef"
        :model="formModel"
        :rules="rules"
        label-position="top"
        class="task-form"
      >
        <el-form-item label="任务标题" prop="title">
          <el-input
            v-model="formModel.title"
            maxlength="64"
            show-word-limit
            clearable
            placeholder="请输入任务标题"
          />
        </el-form-item>

        <div class="form-grid">
          <el-form-item label="报告期" prop="reportYear">
            <el-select v-model="formModel.reportYear" placeholder="请选择报告期">
              <el-option
                v-for="option in reportYearOptions"
                :key="option.value"
                :label="option.label"
                :value="option.value"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="任务类型">
            <el-input model-value="主动报送" disabled />
          </el-form-item>
        </div>
      </el-form>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <kui-button type="default" :disabled="loading" @click="close">取消</kui-button>
        <kui-button type="primary" :loading="loading" :disabled="loading" @click="submit">
          {{ importMode ? "下一步" : "创建任务并保存" }}
        </kui-button>
      </div>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
  import { nextTick, reactive, ref, watch } from "vue";
  import type { FormInstance, FormRules } from "element-plus";

  interface RealtimeTaskPayload {
    title: string;
    reportYear: string;
  }

  const props = withDefaults(
    defineProps<{
      modelValue: boolean;
      formName: string;
      loading?: boolean;
      /** 导入场景只收集任务标题和年度，上传确认后再创建任务。 */
      importMode?: boolean;
    }>(),
    {
      loading: false,
    },
  );

  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "submit", value: RealtimeTaskPayload): void;
  }>();

  const defaultTaskTitle = () => {
    const now = new Date();
    return `${now.getFullYear()}年${now.getMonth() + 1}月科技资产底数主动报送`;
  };
  const currentYear = new Date().getFullYear();
  const reportYearOptions = Array.from({ length: 5 }, (_, index) => {
    const year = String(currentYear - index);
    return { label: `${year}年度`, value: year };
  });
  const formRef = ref<FormInstance>();
  const formModel = reactive({
    title: defaultTaskTitle(),
    reportYear: String(currentYear),
  });
  const rules: FormRules = {
    title: [
      { required: true, whitespace: true, message: "请输入任务标题", trigger: "blur" },
      { max: 64, message: "任务标题不能超过64个字符", trigger: ["blur", "change"] },
    ],
    reportYear: [{ required: true, message: "请选择报告期", trigger: "change" }],
  };

  watch(
    () => props.modelValue,
    async (visible) => {
      if (!visible) return;
      formModel.title = defaultTaskTitle();
      formModel.reportYear = String(currentYear);
      await nextTick();
      formRef.value?.clearValidate();
    },
  );

  const handleVisibleChange = (visible: boolean) => {
    if (!visible && props.loading) return;
    emit("update:modelValue", visible);
  };

  const close = () => {
    if (props.loading) return;
    emit("update:modelValue", false);
  };

  const submit = async () => {
    if (props.loading) return;
    const valid = await formRef.value?.validate().catch(() => false);
    if (!valid) return;
    const title = formModel.title.trim();
    if (!title) {
      formModel.title = "";
      await formRef.value?.validateField("title").catch(() => false);
      return;
    }
    emit("submit", {
      title,
      reportYear: formModel.reportYear,
    });
  };
</script>

<style lang="scss" scoped>
  :deep(.create-realtime-task-dialog) {
    border-radius: 8px;
    overflow: hidden;
  }

  :deep(.create-realtime-task-dialog .el-dialog__header) {
    padding: 22px 24px 12px;
    margin-right: 0;
  }

  :deep(.create-realtime-task-dialog .el-dialog__title) {
    color: #102033;
    font-size: 18px;
    font-weight: 600;
  }

  :deep(.create-realtime-task-dialog .el-dialog__headerbtn) {
    top: 20px;
    right: 20px;
  }

  :deep(.create-realtime-task-dialog .el-dialog__body) {
    padding: 0 24px 8px;
  }

  :deep(.create-realtime-task-dialog .el-dialog__footer) {
    padding: 14px 24px 20px;
  }

  .dialog-body {
    color: #102033;
  }

  .dialog-intro {
    margin: 0 0 16px;
    color: #6b7f99;
    font-size: 13px;
    line-height: 20px;
  }

  .current-form {
    display: flex;
    align-items: center;
    gap: 12px;
    min-height: 52px;
    padding: 10px 16px;
    border: 1px solid #dbe6f5;
    border-radius: 4px;
    background: #f6f9ff;
  }

  .current-form-label {
    flex: none;
    color: #6b7f99;
    font-size: 13px;
  }

  .current-form-name {
    min-width: 0;
    color: #102033;
    font-size: 14px;
    font-weight: 600;
    word-break: break-all;
  }

  .task-form {
    margin-top: 18px;
  }

  .form-grid {
    display: grid;
    grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
    gap: 16px;
  }

  :deep(.task-form .el-form-item) {
    margin-bottom: 18px;
  }

  :deep(.task-form .el-form-item__label) {
    height: auto;
    margin-bottom: 8px;
    color: #303133;
    font-size: 13px;
    font-weight: 500;
    line-height: 20px;
  }

  :deep(.task-form .el-input),
  :deep(.task-form .el-select) {
    width: 100%;
  }

  :deep(.task-form .el-input__wrapper),
  :deep(.task-form .el-select__wrapper) {
    min-height: 38px;
    border-radius: 3px;
    box-shadow: 0 0 0 1px #dcdfe6 inset;
  }

  :deep(.task-form .el-input__wrapper.is-focus),
  :deep(.task-form .el-select__wrapper.is-focused) {
    box-shadow: 0 0 0 1px #3573f3 inset;
  }

  .dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
  }

  :deep(.dialog-footer .el-button) {
    min-width: 88px;
    height: 36px;
    margin-left: 0;
    border-radius: 4px;
  }

  :deep(.dialog-footer .el-button--primary:not(.is-disabled)) {
    border-color: #3573f3;
    background-color: #3573f3;
  }

  :deep(.dialog-footer .el-button--primary:not(.is-disabled):hover),
  :deep(.dialog-footer .el-button--primary:not(.is-disabled):focus) {
    border-color: #3573f3;
    background-color: #3573f3;
  }
</style>
