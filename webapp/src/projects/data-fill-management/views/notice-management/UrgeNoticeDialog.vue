<template>
  <el-dialog
    :model-value="modelValue"
    class="urge-notice-dialog"
    width="50%"
    align-center
    :show-close="false"
    :close-on-click-modal="false"
    @close="close"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <div class="dialog-body">
      <h3>催办通知</h3>
      <p class="dialog-subtitle">将向尚未查收该通知的机构发送催办提醒。</p>

      <div v-if="row" class="summary-box">
        <div class="summary-row">
          <span class="summary-label">通知标题</span>
          <span class="summary-value">{{ row.noticeTitle }}</span>
        </div>
        <div class="summary-row">
          <span class="summary-label">通知对象</span>
          <span class="summary-value">{{ row.noticeTarget }}</span>
        </div>
        <div class="summary-row">
          <span class="summary-label">未读机构</span>
          <span class="summary-value">{{ unreadCount }} / {{ row.totalCount }} 家</span>
        </div>
        <div class="summary-row">
          <span class="summary-label">时间要求</span>
          <span class="summary-value">{{ deadline }}</span>
        </div>
      </div>

      <div class="urge-content">
        <div class="content-label">催办说明</div>
        <kui-input v-model="urgeText" type="textarea" :rows="5" resize="none" />
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <kui-button type="default" @click="close">取消</kui-button>
        <kui-button type="default" @click="emit('preview')">查看催办通知</kui-button>
        <kui-button type="primary" @click="emit('send')">发送催办通知</kui-button>
      </div>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
  import { computed, ref, watch } from "vue";

  interface NoticeRow {
    noticeTitle: string;
    noticeTarget: string;
    timeRequired: string;
    readCount: string;
    totalCount: string;
  }

  const props = defineProps<{
    modelValue: boolean;
    row: NoticeRow | null;
  }>();

  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "preview"): void;
    (event: "send"): void;
  }>();

  const urgeText = ref("");
  const toNumber = (value = "0") => Number(value.replace(/[,，.]/g, "")) || 0;

  const unreadCount = computed(() => {
    if (!props.row) {
      return "0";
    }
    return Math.max(toNumber(props.row.totalCount) - toNumber(props.row.readCount), 0).toLocaleString();
  });

  const deadline = computed(() => props.row?.timeRequired.slice(0, 16) || "");

  watch(() => props.modelValue, (visible) => {
    if (visible) {
      urgeText.value = `请于${deadline.value}前及时查收该通知并完成相关处理。`;
    }
  });

  const close = () => {
    emit("update:modelValue", false);
  };
</script>

<style lang="scss" scoped>
  :deep(.urge-notice-dialog) {
    border-radius: 8px;
    overflow: hidden;
  }

  :deep(.urge-notice-dialog .el-dialog__header) {
    display: none;
  }

  :deep(.urge-notice-dialog .el-dialog__body) {
    padding: 28px 32px 0;
  }

  :deep(.urge-notice-dialog .el-dialog__footer) {
    padding: 18px 32px 28px;
  }

  .dialog-body h3 {
    margin: 0;
    color: #102033;
    font-size: 24px;
    font-weight: 700;
    line-height: 34px;
  }

  .dialog-subtitle {
    margin: 8px 0 24px;
    color: #6b7f99;
    font-size: 16px;
    font-weight: 700;
    line-height: 26px;
  }

  .summary-box {
    padding: 18px 20px;
    border-radius: 8px;
    background: #f6f8fc;
  }

  .summary-row {
    display: grid;
    grid-template-columns: 150px minmax(0, 1fr);
    align-items: center;
    min-height: 38px;
    font-size: 17px;
    line-height: 26px;
  }

  .summary-label {
    color: #6b7f99;
    font-weight: 700;
  }

  .summary-value {
    color: #102033;
    font-weight: 700;
    word-break: break-all;
  }

  .urge-content {
    margin-top: 22px;
  }

  .content-label {
    margin-bottom: 12px;
    color: #6b7f99;
    font-size: 16px;
    font-weight: 700;
    line-height: 24px;
  }

  :deep(.urge-content .kui-input),
  :deep(.urge-content .el-textarea) {
    width: 100%;
  }

  :deep(.urge-content textarea) {
    border-radius: 8px;
    color: #102033;
    font-size: 16px;
    line-height: 26px;
  }

  .dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
  }

  :deep(.dialog-footer .el-button) {
    min-width: 76px;
    height: 42px;
    margin-left: 0;
    border-radius: 8px;
    font-size: 16px;
    font-weight: 700;
  }

  :deep(.dialog-footer .el-button:not(.el-button--primary)) {
    border-color: #d8e4f5;
    background: #fff;
    color: #102033;
  }

  :deep(.dialog-footer .el-button:not(.el-button--primary):hover),
  :deep(.dialog-footer .el-button:not(.el-button--primary):focus) {
    border-color: #cbd5e1;
    background: #fff;
    color: #102033;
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
