<template>
  <el-dialog
    :model-value="modelValue"
    class="submit-audit-dialog"
    title="提交审核二次确认"
    width="50%"
    align-center
    :close-on-click-modal="false"
    @close="close"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <div class="dialog-body">
      <p class="confirm-text">本次提交会将该报送年度的完整填报详情提交监管审核。提交后，未封板年度仍可继续编辑并再次提交。</p>

      <div class="confirm-table">
        <div class="table-row">
          <div class="table-label">报送年度</div>
          <div class="table-value">{{ row?.reportYear || "-" }}</div>
        </div>
        <div class="table-row">
          <div class="table-label">当前状态</div>
          <div class="table-value">
            <span :class="['status-pill', row?.statusType || 'submitted']">{{ row?.statusText || "-" }}</span>
          </div>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <kui-button class="cancel-btn" @click="close" type="default">取消</kui-button>
        <kui-button type="primary" class="confirm-btn" :loading="loading" :disabled="loading" @click="confirm">确认提交</kui-button>
      </div>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
  interface SubmitAuditRow {
    reportYear?: string;
    statusText?: string;
    statusType?: "pending" | "submitted" | "passed" | "rejected" | "sealed";
  }

  defineProps<{
    modelValue: boolean;
    row?: SubmitAuditRow | null;
    loading?: boolean;
  }>();

  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "confirm"): void;
  }>();

  const close = () => {
    emit("update:modelValue", false);
  };

  const confirm = () => {
    emit("confirm");
  };
</script>

<style lang="scss" scoped>
  :deep(.submit-audit-dialog) {
    border-radius: 14px;
    overflow: hidden;
  }

  :deep(.submit-audit-dialog .el-dialog__header) {
    height: 72px;
    padding: 0 18px;
    margin-right: 0;
    border-bottom: 1px solid #e2e8f0;
    display: flex;
    align-items: center;
  }

  :deep(.submit-audit-dialog .el-dialog__title) {
    color: #102033;
    font-size: 18px;
    font-weight: 700;
  }

  :deep(.submit-audit-dialog .el-dialog__headerbtn) {
    top: 21px;
    right: 24px;
    width: 30px;
    height: 30px;
  }

  :deep(.submit-audit-dialog .el-dialog__body) {
    padding: 0;
  }

  :deep(.submit-audit-dialog .el-dialog__footer) {
    padding: 0;
  }

  .dialog-body {
    padding: 0px 20px;
  }

  .confirm-text {
    margin: 0 0 20px;
    color: #12243a;
    font-size: 14px;
    font-weight: 500;
    line-height: 1.55;
  }

  .confirm-table {
    overflow: hidden;
    border: 1px solid #dfe8f3;
    border-radius: 10px;
  }

  .table-row {
    display: grid;
    grid-template-columns: 160px minmax(0, 1fr);
    min-height: 64px;
    border-bottom: 1px solid #dfe8f3;
  }

  .table-row:last-child {
    border-bottom: 0;
  }

  .table-label,
  .table-value {
    display: flex;
    align-items: center;
    padding: 14px 18px;
    font-size: 14px;
    line-height: 1.45;
  }

  .table-label {
    background: #f5f8fc;
    color: #53677f;
    font-weight: 700;
  }

  .table-value {
    color: #102033;
    font-weight: 500;
  }

  .content-row {
    min-height: 88px;
  }

  .status-pill {
    display: inline-flex;
    align-items: center;
    height: 30px;
    padding: 0 14px;
    border: 1px solid var(--status-border);
    border-radius: 999px;
    background: var(--status-bg);
    color: var(--status-color);
    font-size: 14px;
    font-weight: 700;
  }

  .status-pill.pending {
    --status-color: #c07a13;
    --status-border: #f1cf93;
    --status-bg: #fff8eb;
  }

  .status-pill.submitted {
    --status-color: #3573f3;
    --status-border: #a8c8ff;
    --status-bg: #f6faff;
  }

  .status-pill.passed {
    --status-color: #28a464;
    --status-border: #b8e6ce;
    --status-bg: #f0fbf5;
  }

  .status-pill.rejected {
    --status-color: #d14343;
    --status-border: #f0b8b8;
    --status-bg: #fff4f4;
  }

  .status-pill.sealed {
    --status-color: #606a75;
    --status-border: #cfd6df;
    --status-bg: #f6f8fa;
  }

  .dialog-footer {
    display: flex;
    justify-content: flex-end;
    padding: 10px 20px;
  }

  .cancel-btn,
  .confirm-btn {
    min-width: 96px;
    height: 40px;
    border-radius: 6px;
    font-size: 14px;
    font-weight: 700;
  }

  .confirm-btn {
    border-color: #3573f3;
    background: #3573f3;
  }

  :deep(.el-button--primary:hover),
  :deep(.el-button--primary:focus) {
    border-color: #3573f3;
    background: #3573f3;
  }
</style>
