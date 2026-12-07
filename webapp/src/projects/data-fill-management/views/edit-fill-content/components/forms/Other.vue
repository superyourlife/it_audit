<template>
  <div v-loading="taskLoading" class="other-form">
    <section class="attachment-section">
      <div class="section-head">
        <div>
          <h2>任务文件</h2>
          <p>监管端下发的任务文件，请下载后按要求填写。</p>
        </div>
      </div>
      <AttachmentList :model-value="taskAttachments" readonly layout="list" />
    </section>

    <section ref="returnSection" class="attachment-section">
      <div class="section-head">
        <div>
          <h2
            ><span v-if="viewMode === 'edit' && noticeId" class="required-mark" aria-hidden="true"
              >*</span
            >回传文件</h2
          >
          <p>下载任务文件并填写后，在这里上传回传文件。支持上传多个文件。</p>
        </div>
        <span class="long-term-tag">长期有效</span>
      </div>
      <AttachmentList
        v-model="returnAttachments"
        :readonly="readonly || !noticeId"
        :show-readonly-actions="viewMode === 'edit'"
        layout="list"
        source="DATA_REPORT"
      />
      <p v-if="attachmentError" class="attachment-error" role="alert">{{ attachmentError }}</p>
    </section>
  </div>
</template>

<script lang="ts" setup>
  import { inject, nextTick, onMounted, ref, watch, type Ref } from "vue";
  import AttachmentList from "/@/projects/warning-notice/components/AttachmentList.vue";
  import { getWorkNoticeDetail, unwrapResponseData } from "../../../notice-management/services/api";
  import type { FormViewMode } from "../../model/formPresentation";

  interface AttachmentItem {
    attachmentId?: string;
    fileCode?: string;
    fileId?: string;
    itemCode?: string;
    fileName?: string;
    itemName?: string;
    fileType?: string;
    itemTypeName?: string;
    fileSize?: number;
    itemOriginSize?: number;
    fileSizeShow?: string;
    fileUrl?: string;
    [key: string]: unknown;
  }

  interface ReportAttachmentDto {
    attachmentId?: string;
    fileId: string;
    fileName: string;
    fileType: string;
    fileSize: number;
    fileUrl: string;
  }

  const props = withDefaults(
    defineProps<{
      readonly?: boolean;
      noticeId?: string | null;
      orgCode?: string;
      viewMode?: FormViewMode;
    }>(),
    {
      readonly: false,
      noticeId: null,
      orgCode: "",
      viewMode: "edit",
    },
  );

  const taskAttachments = ref<AttachmentItem[]>([]);
  const returnAttachments = ref<AttachmentItem[]>([]);
  const taskLoading = ref(false);
  const readonlyCategoryData = inject<Ref<unknown> | null>("readonlyCategoryData", null);
  let taskRequestId = 0;

  const normalizeTaskAttachment = (item: unknown): AttachmentItem => {
    if (typeof item === "string" || typeof item === "number") {
      const fileCode = String(item).trim();
      return {
        fileCode,
        fileId: fileCode,
        itemCode: fileCode,
        fileName: "附件",
      };
    }

    const row = item && typeof item === "object" ? (item as AttachmentItem) : {};
    const fileCode = String(row.fileCode ?? row.fileId ?? row.itemCode ?? "").trim();
    const fileName = String(row.fileName ?? row.itemName ?? "附件").trim() || "附件";
    return {
      ...row,
      fileCode,
      fileId: fileCode || row.fileId,
      itemCode: fileCode || row.itemCode,
      fileName,
      itemName: row.itemName ?? fileName,
    };
  };

  const normalizeFileSize = (value: unknown) => {
    const fileSize = Number(value ?? 0);
    return Number.isFinite(fileSize) && fileSize >= 0 ? fileSize : 0;
  };

  const normalizeReportAttachment = (item: unknown): AttachmentItem | null => {
    if (!item || typeof item !== "object" || Array.isArray(item)) {
      return null;
    }

    const row = item as Record<string, unknown>;
    const fileId = String(row.fileId ?? "").trim();
    if (!fileId) {
      return null;
    }

    const attachmentId = String(row.attachmentId ?? "").trim();
    const fileName = String(row.fileName ?? "附件").trim() || "附件";
    const fileType = String(row.fileType ?? "").trim();
    const fileSize = normalizeFileSize(row.fileSize);
    const fileUrl = String(row.fileUrl ?? "").trim();
    return {
      ...(attachmentId ? { attachmentId } : {}),
      fileId,
      fileCode: fileId,
      itemCode: fileId,
      fileName,
      itemName: fileName,
      fileType,
      itemTypeName: fileType,
      fileSize,
      itemOriginSize: fileSize,
      fileUrl,
    };
  };

  const toReportAttachmentDto = (item: AttachmentItem): ReportAttachmentDto | null => {
    const fileId = String(item.fileId ?? item.fileCode ?? item.itemCode ?? "").trim();
    if (!fileId) {
      return null;
    }

    const attachmentId = String(item.attachmentId ?? "").trim();
    return {
      ...(attachmentId ? { attachmentId } : {}),
      fileId,
      fileName: String(item.fileName ?? item.itemName ?? "").trim(),
      fileType: String(item.fileType ?? item.itemTypeName ?? "").trim(),
      fileSize: normalizeFileSize(item.fileSize ?? item.itemOriginSize),
      fileUrl: String(item.fileUrl ?? "").trim(),
    };
  };

  const normalizeList = (value: unknown): unknown[] => {
    if (Array.isArray(value)) {
      return value;
    }
    if (value === undefined || value === null || value === "") {
      return [];
    }
    return [value];
  };

  const loadTaskAttachments = async () => {
    const requestId = ++taskRequestId;
    taskAttachments.value = [];
    const noticeId = String(props.noticeId ?? "").trim();
    if (!noticeId) {
      return;
    }

    taskLoading.value = true;
    try {
      const response = await getWorkNoticeDetail(noticeId, props.orgCode);
      const detail = unwrapResponseData(response) as any;
      const notice = detail?.notice ?? {};
      const attachments =
        detail?.noticeAttachments ??
        notice.noticeAttachments ??
        detail?.attachments ??
        notice.attachments ??
        [];
      if (requestId === taskRequestId) {
        taskAttachments.value = normalizeList(attachments)
          .map(normalizeTaskAttachment)
          .filter((item) => item.fileCode);
      }
    } catch (error) {
      console.error("查询任务文件失败:", error);
    } finally {
      if (requestId === taskRequestId) {
        taskLoading.value = false;
      }
    }
  };

  const loadReturnAttachments = (data: unknown) => {
    let normalizedData = data;
    if (typeof data === "string") {
      try {
        normalizedData = JSON.parse(data);
      } catch {
        normalizedData = [];
      }
    }

    returnAttachments.value = (Array.isArray(normalizedData) ? normalizedData : [])
      .map(normalizeReportAttachment)
      .filter((item): item is AttachmentItem => item !== null);
  };

  const getSaveData = (): ReportAttachmentDto[] =>
    returnAttachments.value
      .map(toReportAttachmentDto)
      .filter((item): item is ReportAttachmentDto => item !== null);

  const returnSection = ref<HTMLElement | null>(null);
  const attachmentError = ref("");
  let validationAttempted = false;
  const updateValidation = () => {
    attachmentError.value = getSaveData().length ? "" : "请上传回传文件后再保存";
    return !attachmentError.value;
  };
  const validateForSave = async () => {
    if (props.readonly || !props.noticeId) return false;
    validationAttempted = true;
    const valid = updateValidation();
    if (!valid) {
      await nextTick();
      returnSection.value?.scrollIntoView({ behavior: "smooth", block: "center" });
    }
    return valid;
  };
  const clearValidate = () => {
    validationAttempted = false;
    attachmentError.value = "";
  };

  const setFormData = (data: unknown) => {
    loadReturnAttachments(data);
    clearValidate();
  };
  watch(
    returnAttachments,
    () => {
      if (validationAttempted) updateValidation();
    },
    { deep: true },
  );

  watch(() => [props.noticeId, props.orgCode], loadTaskAttachments);

  watch(
    () => readonlyCategoryData?.value,
    (data) => {
      if (props.readonly) {
        loadReturnAttachments(data);
      }
    },
    { deep: true, immediate: true },
  );

  onMounted(loadTaskAttachments);

  defineExpose({ clearValidate, getSaveData, setFormData, validateForSave });
</script>

<style lang="scss" scoped>
  .required-mark,
  .attachment-error {
    color: #e34d59;
  }
  .required-mark {
    margin-right: 4px;
  }
  .other-form {
    min-height: 100%;
    padding: 20px 24px 36px;
    background: #f5f7fa;
  }

  .attachment-section {
    margin-bottom: 16px;
    padding: 20px 24px;
    border: 1px solid #e6ebf2;
    border-radius: 4px;
    background: #fff;
  }

  .section-head {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16px;
    margin-bottom: 18px;
  }

  h2 {
    margin: 0;
    color: #102033;
    font-size: 16px;
    font-weight: 600;
    line-height: 24px;
  }

  p {
    margin: 6px 0 0;
    color: #8492a6;
    font-size: 13px;
    line-height: 20px;
  }

  .long-term-tag {
    flex: none;
    padding: 3px 10px;
    border: 1px solid #dce8fb;
    border-radius: 3px;
    background: #f2f7ff;
    color: #3573f3;
    font-size: 12px;
    line-height: 18px;
  }
</style>
