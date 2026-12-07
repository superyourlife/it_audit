<template>
  <div class="news-attachments">
    <template v-if="!readonly">
      <input
        ref="fileInput"
        type="file"
        multiple
        class="file-input"
        aria-label="选择资讯附件"
        @change="uploadFiles"
      />
      <kui-button :loading="uploading" :disabled="disabled || uploading" @click="fileInput?.click()"
        >上传附件</kui-button
      >
      <p class="attachment-hint">文件先保存到文件管理模块，保存资讯时记录附件关联。</p>
    </template>
    <div v-for="(file, index) in modelValue" :key="file.fileId" class="news-attachment-row">
      <AttachmentList :model-value="[file]" readonly layout="list" />
      <el-button
        v-if="!readonly"
        type="danger"
        link
        :disabled="disabled || uploading"
        @click="remove(index)"
        >移除</el-button
      >
    </div>
    <div v-if="!modelValue.length" class="attachment-hint">暂无附件</div>
  </div>
</template>

<script setup lang="ts">
  import { ref } from "vue";
  import { ElMessage } from "element-plus";
  import AttachmentList from "/@/projects/warning-notice/components/AttachmentList.vue";
  import {
    uploadErrorMessage,
    uploadFileInChunks,
  } from "/@/projects/admin-file-manage-new/utils/chunk-upload";
  import type { Attachment } from "../types";

  const props = defineProps<{ modelValue: Attachment[]; readonly?: boolean; disabled?: boolean }>();
  const emit = defineEmits<{
    (event: "update:modelValue", value: Attachment[]): void;
    (event: "busy-change", value: boolean): void;
  }>();
  const fileInput = ref<HTMLInputElement>();
  const uploading = ref(false);
  function remove(index: number) {
    emit(
      "update:modelValue",
      props.modelValue.filter((_, itemIndex) => itemIndex !== index),
    );
  }

  async function uploadFiles(event: Event) {
    const input = event.target as HTMLInputElement;
    const files = Array.from(input.files || []);
    if (!files.length || uploading.value || props.disabled) return;
    uploading.value = true;
    emit("busy-change", true);
    let attachments = [...props.modelValue];
    try {
      for (const file of files) {
        // nginx 单次请求体上限 1MB，附件必须走分片，整文件提交会直接 413
        const uploaded = await uploadFileInChunks(file, { source: "APP_SECURITY" });
        attachments = [
          ...attachments,
          {
            fileId: uploaded.fileCode,
            fileName: uploaded.fileName,
            fileType: uploaded.fileType,
            fileSize: uploaded.fileSize,
          },
        ];
        emit("update:modelValue", attachments);
      }
      ElMessage.success("附件上传成功");
    } catch (error) {
      ElMessage.error(uploadErrorMessage(error));
    } finally {
      uploading.value = false;
      emit("busy-change", false);
      input.value = "";
    }
  }
</script>
