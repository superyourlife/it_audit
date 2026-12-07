<template>
  <el-dialog
    :model-value="modelValue"
    class="audit-dialog"
    title="审核机构报送更新"
    width="760px"
    align-center
    :close-on-click-modal="false"
    @close="close"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <div class="dialog-body">
      <p v-if="mode === 'single'" class="dialog-subtitle">监管人员对机构提交的本次更新进行审核。</p>

      <div v-if="mode === 'single' && row" class="info-box">
        <div class="info-row">
          <span class="info-label">机构</span>
          <span class="info-value">{{ row.orgName }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">报送年度</span>
          <span class="info-value">{{ row.reportYear }}</span>
        </div>
      </div>

      <kui-form :model="formModel" :label-width="0" class="audit-form">
        <kui-form-item prop="auditOpinion" class="opinion-form-item">
          <template #auditOpinion_label>
            <span class="field-label">审核意见</span>
          </template>
          <kui-input
            v-model="formModel.auditOpinion"
            type="textarea"
            :rows="5"
            resize="none"
            placeholder="通过可不填，驳回需填写原因"
          />
        </kui-form-item>
      </kui-form>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <kui-button type="default" @click="close">取消</kui-button>
        <kui-button type="default" @click="reject">驳回</kui-button>
        <kui-button type="primary" @click="pass">通过</kui-button>
      </div>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
  import { reactive, watch } from "vue";
  import { ElMessage } from "element-plus";

  interface AuditRow {
    orgName: string;
    reportYear: string;
    latestUpdateRange: string;
    updateFields: string;
  }

  const props = defineProps<{
    modelValue: boolean;
    mode: "single" | "batch";
    row?: AuditRow | null;
  }>();

  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "pass", opinion: string): void;
    (event: "reject", opinion: string): void;
  }>();

  const formModel = reactive({
    auditOpinion: "",
  });

  watch(() => props.modelValue, (visible) => {
    if (visible) {
      formModel.auditOpinion = "";
    }
  });

  const close = () => {
    emit("update:modelValue", false);
  };

  const reject = () => {
    const opinion = formModel.auditOpinion.trim();
    if (!opinion) {
      ElMessage.warning("驳回需填写审核意见");
      return;
    }
    emit("reject", opinion);
  };

  const pass = () => {
    emit("pass", formModel.auditOpinion.trim());
  };
</script>

<style lang="scss" scoped>
  :deep(.audit-dialog) {
    border-radius: 8px;
    overflow: hidden;
  }

  :deep(.audit-dialog .el-dialog__header) {
    padding: 22px 28px 8px;
    margin-right: 0;
  }

  :deep(.audit-dialog .el-dialog__title) {
    color: #102033;
    font-size: 22px;
    font-weight: 700;
  }

  :deep(.audit-dialog .el-dialog__headerbtn) {
    top: 18px;
    right: 22px;
  }

  :deep(.audit-dialog .el-dialog__body) {
    padding: 0 28px;
  }

  :deep(.audit-dialog .el-dialog__footer) {
    padding: 18px 28px 28px;
  }

  .dialog-body {
    color: #102033;
  }

  .dialog-subtitle {
    margin: 0 0 16px;
    color: #6b7f99;
    font-size: 15px;
    line-height: 24px;
  }

  .info-box {
    padding: 14px 20px;
    border-radius: 6px;
    background: #f6f8fc;
  }

  .info-row {
    display: grid;
    grid-template-columns: 128px minmax(0, 1fr);
    align-items: start;
    min-height: 34px;
    font-size: 15px;
    line-height: 24px;
  }

  .info-label {
    color: #6b7f99;
    font-weight: 700;
  }

  .info-value {
    color: #102033;
    font-weight: 700;
    word-break: break-all;
  }

  .audit-form {
    width: 100%;
    margin-top: 18px;
  }

  .field-label {
    display: block;
    margin-bottom: 10px;
    color: #102033;
    font-size: 16px;
    font-weight: 700;
    line-height: 24px;
  }

  :deep(.opinion-form-item.el-form-item) {
    display: block;
    width: 100%;
    margin-bottom: 0;
  }

  :deep(.opinion-form-item .el-form-item__label) {
    display: block;
    height: auto;
    padding: 0;
    text-align: left;
  }

  :deep(.opinion-form-item .el-form-item__content) {
    display: block;
    width: 100%;
  }

  :deep(.opinion-form-item .kui-input),
  :deep(.opinion-form-item .el-textarea) {
    width: 100%;
  }

  :deep(.opinion-form-item textarea) {
    border-radius: 4px;
    color: #303133;
    font-size: 14px;
    line-height: 22px;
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
