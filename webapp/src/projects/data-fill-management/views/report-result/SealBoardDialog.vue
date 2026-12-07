<template>
  <el-dialog
    :model-value="modelValue"
    class="seal-board-dialog"
    :title="step === 1 ? '任务封板' : '确认任务封板'"
    width="720px"
    align-center
    :close-on-click-modal="false"
    @close="close"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <div v-if="step === 1" class="step-body year-step">
      <kui-form :model="formModel" :label-width="0" :col-num="-1">
        <kui-form-item label="通知任务" prop="noticeId" class="year-form-item">
          <template #noticeId_label>
            <span class="field-label">通知任务</span>
          </template>
          <kui-select
            v-model="formModel.noticeId"
            class="year-select"
            :options="taskOptions"
            :loading="taskLoading"
            :disabled="taskLoading || confirmLoading"
            @change="handleTaskChange"
          />
        </kui-form-item>
      </kui-form>
    </div>

    <div v-else class="step-body confirm-step">
      <div v-loading="cardLoading" class="summary-box">
        <div class="summary-row">
          <span class="summary-label">通知任务</span>
          <span class="summary-value">{{ selectedTaskLabel }}</span>
        </div>
        <div class="summary-row">
          <span class="summary-label">报送年度</span>
          <span class="summary-value">{{ cardData?.year || "-" }}</span>
        </div>
        <div class="summary-row">
          <span class="summary-label">本年度通知机构数</span>
          <span class="summary-value">{{ formatCount(cardData?.currentYearNotifiedOrgCount) }} 家</span>
        </div>
        <div class="summary-row">
          <span class="summary-label">已提交机构数</span>
          <span class="summary-value">{{ formatCount(cardData?.submittedOrgCount) }} 家</span>
        </div>
      </div>
      <p class="confirm-tip">确认后，该通知任务进入封板状态。</p>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <kui-button type="default" @click="close">取消</kui-button>
        <kui-button v-if="step === 2" type="default" @click="step = 1">上一步</kui-button>
        <kui-button type="primary" :loading="primaryLoading" :disabled="primaryDisabled" @click="handlePrimary">
          {{ step === 1 ? "下一步" : "确认封板" }}
        </kui-button>
      </div>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
  import { computed, reactive, ref, watch } from "vue";

  interface IndicatorCardData {
    year?: string;
    currentYearNotifiedOrgCount?: number;
    submittedOrgCount?: number;
    pendingReviewUpdateCount?: number;
    overdueUnsubmittedOrgCount?: number;
    approvedOrgCount?: number;
  }

  const props = defineProps<{
    modelValue: boolean;
    taskOptions: Array<{ label: string; value: string }>;
    taskLoading?: boolean;
    cardLoading?: boolean;
    confirmLoading?: boolean;
    cardData?: IndicatorCardData | null;
  }>();

  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "confirm", noticeId: string): void;
    (event: "task-change", noticeId: string): void;
  }>();

  const step = ref(1);
  const formModel = reactive({
    noticeId: "",
  });

  const selectedTaskLabel = computed(() =>
    props.taskOptions.find((item) => item.value === formModel.noticeId)?.label || "-",
  );
  const primaryLoading = computed(() => props.taskLoading || (step.value === 2 && props.confirmLoading));
  const primaryDisabled = computed(
    () =>
      props.taskLoading ||
      props.cardLoading ||
      props.confirmLoading ||
      !formModel.noticeId ||
      (step.value === 2 && !props.cardData),
  );

  const formatCount = (value: unknown) => {
    const count = Number(value ?? 0);
    return Number.isFinite(count) ? count.toLocaleString("zh-CN") : "0";
  };

  watch(() => props.modelValue, (visible) => {
    if (visible) {
      step.value = 1;
      formModel.noticeId = props.taskOptions[0]?.value || "";
    }
  });

  watch(() => props.taskOptions, (options) => {
    if (!props.modelValue) return;
    const nextYear = options[0]?.value || "";
    if (!formModel.noticeId || !options.some((option) => option.value === formModel.noticeId)) {
      formModel.noticeId = nextYear;
    }
  });

  const close = () => {
    emit("update:modelValue", false);
  };

  const handleTaskChange = (noticeId: string) => {
    if (noticeId) {
      emit("task-change", noticeId);
    }
  };

  const handlePrimary = () => {
    if (primaryDisabled.value) return;
    if (step.value === 1) {
      step.value = 2;
      return;
    }
    emit("confirm", formModel.noticeId);
  };
</script>

<style lang="scss" scoped>
  :deep(.seal-board-dialog) {
    border-radius: 8px;
    overflow: hidden;
  }

  :deep(.seal-board-dialog .el-dialog__header) {
    padding: 22px 28px 12px;
    margin-right: 0;
  }

  :deep(.seal-board-dialog .el-dialog__title) {
    color: #102033;
    font-size: 22px;
    font-weight: 700;
  }

  :deep(.seal-board-dialog .el-dialog__headerbtn) {
    top: 18px;
    right: 22px;
  }

  :deep(.seal-board-dialog .el-dialog__body) {
    padding: 0 28px;
  }

  :deep(.seal-board-dialog .el-dialog__footer) {
    padding: 20px 28px 28px;
  }

  .step-body {
    color: #102033;
  }

  .year-step {
    padding: 8px 0 4px;
  }

  .field-label {
    display: block;
    margin-bottom: 10px;
    color: #6b7f99;
    font-size: 16px;
    font-weight: 700;
    line-height: 28px;
  }

  .year-select {
    width: 100%;
  }

  :deep(.year-form-item.el-form-item) {
    display: block;
    margin-bottom: 0;
    margin-right:0;
  }

  :deep(.year-form-item .el-form-item__label) {
    display: block;
    height: auto;
    padding: 0;
    text-align: left;
  }

  :deep(.year-form-item .el-form-item__content) {
    display: block;
  }

  :deep(.year-form-item .el-input__wrapper) {
    min-height: 40px;
    border-radius: 4px;
  }

  :deep(.year-form-item .el-input__inner) {
    color: #102033;
    font-size: 16px;
  }

  .confirm-step {
    padding-top: 10px;
  }

  .summary-box {
    padding: 18px 20px;
    border-radius: 6px;
    background: #f6f8fc;
  }

  .summary-row {
    display: grid;
    grid-template-columns: 150px minmax(0, 1fr);
    align-items: center;
    min-height: 34px;
    font-size: 16px;
    line-height: 24px;
  }

  .summary-label {
    color: #6b7f99;
    font-weight: 700;
  }

  .summary-value {
    color: #102033;
    font-weight: 700;
  }

  .confirm-tip {
    margin: 18px 0 0;
    color: #6b7f99;
    font-size: 16px;
    font-weight: 700;
    line-height: 30px;
  }

  .dialog-footer {
    display: flex;
    justify-content: flex-end;
  }

  :deep(.dialog-footer .el-button) {
    min-width: 76px;
    height: 32px;
    border-radius: 3px;
    font-size: 14px;
    font-weight: 400;
  }

  :deep(.dialog-footer .el-button:not(.el-button--primary)) {
    border-color: #dcdfe6;
    background: #fff;
    color: #606266;
  }

  :deep(.dialog-footer .el-button:not(.el-button--primary):hover),
  :deep(.dialog-footer .el-button:not(.el-button--primary):focus) {
    border-color: #cbd5e1;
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
</style>
