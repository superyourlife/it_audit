<template>
  <el-dialog
    :model-value="modelValue"
    class="urge-preview-dialog"
    width="45%"
    align-center
    :show-close="false"
    :close-on-click-modal="false"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <div class="preview-header">
      <div>
        <h3>催办通知预览</h3>
        <p>以下为将要下发给机构的催办通知样式。</p>
      </div>
      <kui-button type="default" class="close-button" @click="close">关闭</kui-button>
    </div>

    <div v-if="row" class="preview-card">
      <h4>关于尽快查收并处理《{{ row.noticeTitle }}》的催办通知</h4>
      <p class="preview-meta">发起部门：监管一处 · 催办对象：{{ row.noticeTarget }} · 未读机构：{{ unreadCount }} 家</p>

      <div class="preview-content">
        <p>各相关机构：</p>
        <p>你机构针对《{{ row.noticeTitle }}》的通知目前仍存在未读情况，请及时登录系统查收通知内容，并按要求完成后续处理。</p>
        <p>
          时间要求：{{ deadline }}<br />
          当前未读机构数：{{ unreadCount }} 家
        </p>
        <p>请于{{ deadline }}前及时查收该通知并完成相关处理。</p>
        <p>
          监管端<br />
          监管一处
        </p>
      </div>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
  import { computed } from "vue";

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
  }>();

  const toNumber = (value = "0") => Number(value.replace(/[,，.]/g, "")) || 0;

  const unreadCount = computed(() => {
    if (!props.row) {
      return "0";
    }
    return Math.max(toNumber(props.row.totalCount) - toNumber(props.row.readCount), 0).toLocaleString();
  });

  const deadline = computed(() => props.row?.timeRequired.slice(0, 16) || "");

  const close = () => {
    emit("update:modelValue", false);
  };
</script>

<style lang="scss" scoped>
  :deep(.urge-preview-dialog) {
    border-radius: 8px;
    overflow: hidden;
  }

  :deep(.urge-preview-dialog .el-dialog__header) {
    display: none;
  }

  :deep(.urge-preview-dialog .el-dialog__body) {
    padding: 28px 32px 30px;
  }

  .preview-header {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 24px;
    margin-bottom: 28px;
  }

  .preview-header h3 {
    margin: 0;
    color: #102033;
    font-size: 24px;
    font-weight: 700;
    line-height: 34px;
  }

  .preview-header p {
    margin: 6px 0 0;
    color: #6b7f99;
    font-size: 16px;
    font-weight: 700;
    line-height: 26px;
  }

  .close-button {
    font-size: 16px;
    font-weight: 700;
  }

  .preview-card {
    padding: 24px;
    border: 1px solid #d8e4f5;
    border-radius: 8px;
    background: #f8fbff;
    color: #102033;
  }

  .preview-card h4 {
    margin: 0;
    color: #102033;
    font-size: 21px;
    font-weight: 700;
    line-height: 34px;
  }

  .preview-meta {
    margin: 10px 0 22px;
    color: #6b7f99;
    font-size: 16px;
    font-weight: 700;
    line-height: 26px;
  }

  .preview-content {
    color: #102033;
    font-size: 17px;
    font-weight: 500;
    line-height: 32px;
  }

  .preview-content p {
    margin: 0 0 22px;
  }

  .preview-content p:last-child {
    margin-bottom: 0;
  }
</style>
