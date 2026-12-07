<template>
  <div
    v-loading="loading"
    class="attachment-list"
    :class="`attachment-list--${layout}`"
    element-loading-text="文件处理中"
  >
    <div
      v-if="(!readonly || showReadonlyActions) && (!singleFile || !normalizedAttachments.length)"
      class="attachment-toolbar"
    >
      <kui-upload
        :key="uploadKey"
        class="upload-demo"
        action="#"
        :http-request="uploadFileFunc"
        :disabled="uploadDisabled"
        :multiple="!singleFile"
        :limit="singleFile ? 1 : 50"
        :show-file-list="false"
        accept=".doc,.docx,.xls,.xlsx,.excel,.pdf,.txt,.log,.json,.xml,.csv,.md,.png,.jpg,.jpeg,.gif,.bmp,.webp"
      >
        <kui-tooltip content="文件大小不能超过30MB">
          <kui-button
            type="outline"
            icon="kui-icon-upload"
            :stop-click="false"
            :disabled="uploadDisabled"
          >
            点击上传
          </kui-button>
        </kui-tooltip>
      </kui-upload>
    </div>

    <kui-row v-if="normalizedAttachments.length" :gutter="20" class="attachment-grid">
      <kui-col
        v-for="item in normalizedAttachments"
        :key="item.rowKey"
        :span="layout === 'list' ? 24 : 6"
        class="attachment-col"
      >
        <div class="attachment-item">
          <span class="file-icon" :class="`file-icon--${fileIconType(item.fileType)}`">
            {{ fileIconText(item.fileType) }}
          </span>
          <kui-tooltip :content="item.fileName">
            <div class="file-name ellipsis">{{ item.fileName || "" }}</div>
          </kui-tooltip>
          <kui-button
            v-if="showPreview"
            type="text"
            class="file-btn"
            icon="kui-icon-view"
            @click="previewClick(item)"
          >
            预览
          </kui-button>
          <kui-button type="text" class="file-btn" icon="kui-icon-down" @click="handleDown(item)">
            下载
          </kui-button>
          <kui-button
            v-if="!readonly || showReadonlyActions"
            type="text"
            class="file-btn file-btn--delete"
            icon="kui-icon-delete"
            :disabled="readonly"
            @click="handleRemove(item)"
          >
            删除
          </kui-button>
        </div>
      </kui-col>
    </kui-row>
    <div v-else class="attachment-empty">暂无附件</div>

    <kui-preview v-if="showPreview" ref="preview" :data="filedata" @loaded="handlePreviewLoaded" />
  </div>
</template>

<script lang="ts" setup name="WarningNoticeAttachmentList">
  import { computed, nextTick, onBeforeUnmount, ref, type PropType } from "vue";
  import axios from "axios";
  import { ElMessage, ElMessageBox } from "element-plus";
  import FileApiList from "/@/projects/admin-file-manage-new/url.config.ts";
  import {
    uploadErrorMessage,
    uploadFileInChunks,
  } from "/@/projects/admin-file-manage-new/utils/chunk-upload";
  import { getJWT, getLocalStorage } from "@szkingdom.koca/template/utils";
  import { KuiPreview } from "@szkingdom.koca.pro/preview";
  import "@szkingdom.koca.pro/preview/dist/es/style.css";

  const props = defineProps({
    modelValue: {
      type: Array,
      default: () => [],
    },
    readonly: {
      type: Boolean,
      default: false,
    },
    showReadonlyActions: {
      type: Boolean,
      default: false,
    },
    layout: {
      type: String as PropType<"grid" | "list">,
      default: "grid",
    },
    source: {
      type: String,
      default: "WARNING_NOTICE",
    },
    singleFile: {
      type: Boolean,
      default: false,
    },
    showPreview: {
      type: Boolean,
      default: true,
    },
  });

  const emit = defineEmits(["update:modelValue"]);

  const loading = ref(false);
  const uploadKey = ref(0);
  const uploadDisabled = computed(() => props.readonly || (props.singleFile && loading.value));
  let unmounted = false;
  const preview = ref<any>(null);
  const filedata = ref<{ type: string; src: Blob | ArrayBuffer | string }>({
    type: "",
    src: "",
  });
  let previewFallbackTimer: ReturnType<typeof window.setTimeout> | null = null;

  const MAX_SIZE = 30 * 1024 * 1024;

  const filePreviewTypes: Record<string, string> = {
    pdf: "pdf",
    doc: "docx",
    docx: "docx",
    xls: "excel",
    xlsx: "excel",
  };

  const browserPreviewTypes = new Set([
    "txt",
    "log",
    "json",
    "xml",
    "csv",
    "md",
    "properties",
    "yaml",
    "yml",
    "jpg",
    "jpeg",
    "png",
    "gif",
    "bmp",
    "webp",
    "svg",
    "ico",
    "html",
    "htm",
  ]);

  const mimeTypeMap: Record<string, string> = {
    pdf: "application/pdf",
    doc: "application/msword",
    docx: "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
    xls: "application/vnd.ms-excel",
    xlsx: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    txt: "text/plain;charset=UTF-8",
    log: "text/plain;charset=UTF-8",
    json: "application/json;charset=UTF-8",
    xml: "application/xml;charset=UTF-8",
    csv: "text/csv;charset=UTF-8",
    md: "text/markdown;charset=UTF-8",
    properties: "text/plain;charset=UTF-8",
    yaml: "text/yaml;charset=UTF-8",
    yml: "text/yaml;charset=UTF-8",
    html: "text/html;charset=UTF-8",
    htm: "text/html;charset=UTF-8",
    jpg: "image/jpeg",
    jpeg: "image/jpeg",
    png: "image/png",
    gif: "image/gif",
    bmp: "image/bmp",
    webp: "image/webp",
    svg: "image/svg+xml",
    ico: "image/x-icon",
  };

  const normalizedAttachments = computed(() =>
    (props.modelValue as Record<string, any>[]).map((item, index) => {
      const attachment = normalizeAttachmentRow(item);
      return {
        ...attachment,
        rowKey: attachment.fileCode || attachment.fileId || attachment.attachmentId || `${attachment.fileName}_${index}`,
      };
    }),
  );

  // 上传
  //
  // 平台文件服务走 resumeUpload 分片协议：nginx 单次请求体上限 1MB（client_max_body_size 1m），
  // 整个文件一次提交时超过限制会直接返回 413，所以统一交给分片上传工具处理。
  const uploadFileFunc = async (uploadFile) => {
    if (uploadDisabled.value || (props.singleFile && normalizedAttachments.value.length)) return;
    const file = uploadFile?.file;
    if (!file) {
      return;
    }
    loading.value = true;
    try {
      if (file.size > MAX_SIZE) {
        ElMessage.error("文件大小不能超过30MB");
        return;
      }
      const uploaded = await uploadFileInChunks(file, { source: props.source });
      if (unmounted || props.readonly) return;
      const attachment = normalizeAttachment(uploaded.raw, file, uploaded.taskId);
      if (!attachment.fileCode) {
        ElMessage.warning("附件上传成功，但文件模块未返回文件编码，无法保存到通报附件");
        return;
      }
      emit("update:modelValue", [...(props.modelValue as any[]), attachment]);
      ElMessage.success("上传成功");
    } catch (error) {
      if (unmounted) return;
      console.error(error);
      ElMessage.error(uploadErrorMessage(error));
    } finally {
      loading.value = false;
      if (props.singleFile) uploadKey.value++;
    }
  };

  // 预览
  const previewClick = async (filef) => {
    const attachment = normalizeAttachmentRow(filef);
    const fileType = normalizedFileType(attachment);
    if (!isPreviewSupported(fileType)) {
      ElMessageBox.confirm(`${fileType || "当前"}文件类型不支持预览`, "预览", {
        confirmButtonText: "确定",
        type: "info",
      });
      return;
    }

    loading.value = true;
    try {
      const blob = await requestFileBlob(attachment);
      const previewType = filePreviewTypes[fileType];
      loading.value = false;
      if (previewType) {
        filedata.value = {
          type: previewType,
          src: await resolvePreviewSource(blob, previewType),
        };
        await nextTick();
        startPreviewFallbackTimer(blob, attachment);
        preview.value?.handleShow(true);
        return;
      }
      openBlob(blob, attachment);
    } catch (error) {
      console.error(error);
      ElMessage.error("文件预览失败");
    } finally {
      loading.value = false;
    }
  };

  // 下载
  const handleDown = async (filef) => {
    const attachment = normalizeAttachmentRow(filef);
    if (!attachment.fileCode) {
      ElMessage.warning("附件缺少文件编码，无法下载");
      return;
    }
    loading.value = true;
    try {
      const blob = await requestFileBlob(attachment);
      downloadBlob(blob, attachment.fileName);
    } catch (error) {
      console.error(error);
      ElMessage.error("文件不存在或服务器错误");
    } finally {
      loading.value = false;
    }
  };

  // 删除
  const handleRemove = async (file) => {
    if (props.readonly) return;
    await ElMessageBox.confirm("确定要删除此文件吗", "删除", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    if (unmounted || props.readonly) return;
    emit(
      "update:modelValue",
      (props.modelValue as any[]).filter((item) => item !== file && normalizeAttachmentRow(item).fileCode !== file.fileCode),
    );
    ElMessage.success("删除成功");
  };

  const requestFileBlob = async (attachment: Record<string, any>) => {
    const fileSize = Number(attachment.fileSize || 0);
    const response = await axios({
      url: buildPreviewUrl(attachment),
      method: "get",
      params: {
        fileCode: attachment.fileCode,
        fileName: attachment.fileName,
        fileType: normalizedFileType(attachment),
        fileSize,
        previewTs: Date.now(),
      },
      headers: buildPreviewHeaders(),
      responseType: "blob",
      timeout: 60000,
      validateStatus: (status) => status >= 200 && status < 300,
    });
    if (response.status === 304) {
      throw new Error("文件预览接口返回304，未获取到文件内容");
    }
    if (!response.data || Number(response.data.size || 0) <= 0) {
      throw new Error("文件预览接口未返回有效文件内容");
    }
    const contentType = response.headers?.["content-type"] || "";
    const mimeType = resolveMimeType(attachment, contentType);
    return response.data?.type && response.data.type !== "application/octet-stream"
      ? response.data
      : new Blob([response.data], { type: mimeType });
  };

  const buildPreviewUrl = (_attachment: Record<string, any>) => {
    const url = FileApiList.preview || FileApiList.chunkDownload.replace(/file\/chunkDownload$/, "file/preview");
    if (import.meta.env.DEV) {
      return `${normalizeUrlPrefix(import.meta.env.VITE_PROXY_API_URL_PREFIX || "/api")}${trimLeadingSlash(url)}`;
    }
    return `${normalizeUrlPrefix(import.meta.env.VITE_PREVIEW_PATH || "/api")}${trimLeadingSlash(url)}`;
  };

  const buildPreviewHeaders = () => {
    const token = getJWT() || getLocalStorage("token") || sessionStorage.getItem("token") || localStorage.getItem("token");
    const headers: Record<string, string> = {
      "Cache-Control": "no-cache, no-store, must-revalidate",
      Pragma: "no-cache",
      Expires: "0",
    };
    if (!token) {
      return headers;
    }
    return {
      ...headers,
      Authorization: String(token).startsWith("Bearer ") ? String(token) : `Bearer ${token}`,
    };
  };

  const normalizeAttachment = (data: Record<string, any>, file: File, taskId: string) => {
    const payload = normalizeFilePayload(data);
    const fileCode = payload.fileCode || payload.fileId || payload.itemCode || payload.fileNo;
    const fileName = payload.fileName || payload.itemName || file.name;
    const fileType = payload.fileType || payload.itemTypeName || suffix(fileName);
    const fileSize = Number(payload.fileSize || payload.itemOriginSize || file.size || 0);
    return normalizeAttachmentRow({
      ...payload,
      taskId,
      fileId: fileCode,
      fileCode,
      itemCode: fileCode,
      fileName,
      itemName: fileName,
      fileType,
      fileSize,
      itemOriginSize: fileSize,
      fileSizeShow: payload.fileSizeShow || payload.itemSize || formatSize(fileSize),
      fileUrl: payload.fileUrl || payload.url || payload.link || "",
    });
  };

  const normalizeFilePayload = (data: Record<string, any> = {}) => {
    const body = (data as any).body || (data as any).data || data || {};
    return body.file || body.item || body;
  };

  const normalizeAttachmentRow = (row: Record<string, any> = {}) => {
    const fileCode = row.fileCode || row.fileId || row.itemCode || row.fileNo;
    const fileName = row.fileName || row.itemName || row.name || "附件";
    const fileType = row.fileType || row.itemTypeName || suffix(fileName);
    const fileSize = Number(row.fileSize || row.itemOriginSize || 0);
    return {
      ...row,
      fileId: fileCode,
      fileCode,
      itemCode: fileCode,
      fileName,
      itemName: fileName,
      fileType,
      fileSize,
      itemOriginSize: fileSize,
      fileSizeShow: row.fileSizeShow || row.itemSize || formatSize(fileSize),
    };
  };

  const suffix = (fileName = "") => {
    const index = fileName.lastIndexOf(".");
    return index >= 0 ? fileName.substring(index + 1).toLowerCase() : "";
  };

  const normalizedFileType = (attachment: Record<string, any>) => {
    return String(attachment.fileType || suffix(attachment.fileName) || "").toLowerCase();
  };

  const isPreviewSupported = (fileType = "") => {
    return Boolean(filePreviewTypes[fileType] || browserPreviewTypes.has(fileType));
  };

  const resolvePreviewSource = async (blob: Blob, previewType: string) => {
    if (previewType === "excel" || previewType === "docx") {
      return blob.arrayBuffer();
    }
    return blob;
  };

  const handlePreviewLoaded = () => {
    clearPreviewFallbackTimer();
  };

  const startPreviewFallbackTimer = (blob: Blob, attachment: Record<string, any>) => {
    clearPreviewFallbackTimer();
    previewFallbackTimer = window.setTimeout(() => {
      preview.value?.handleShow(false);
      filedata.value = { type: "", src: "" };
      ElMessage.warning("文件预览组件解析超时，已使用浏览器方式打开");
      openBlob(blob, attachment);
    }, 8000);
  };

  const clearPreviewFallbackTimer = () => {
    if (previewFallbackTimer) {
      window.clearTimeout(previewFallbackTimer);
      previewFallbackTimer = null;
    }
  };

  onBeforeUnmount(() => {
    unmounted = true;
    clearPreviewFallbackTimer();
  });

  const resolveMimeType = (attachment: Record<string, any>, contentType = "") => {
    const normalizedContentType = String(contentType || "").trim();
    if (normalizedContentType && normalizedContentType !== "application/octet-stream") {
      return normalizedContentType;
    }
    return mimeTypeMap[normalizedFileType(attachment)] || normalizedContentType || "application/octet-stream";
  };

  const openBlob = (blob: Blob, attachment: Record<string, any>) => {
    const url = URL.createObjectURL(blob);
    const previewWindow = window.open("", "_blank");
    if (!previewWindow) {
      window.open(url, "_blank");
      window.setTimeout(() => URL.revokeObjectURL(url), 60000);
      return;
    }
    previewWindow.document.write(`
      <!DOCTYPE html>
      <html lang="zh-CN">
        <head>
          <meta charset="UTF-8" />
          <title>${escapeHtml(attachment.fileName || "文件预览")}</title>
          <style>
            html, body { margin: 0; height: 100%; background: #111827; }
            iframe { width: 100%; height: 100%; border: 0; background: #fff; }
          </style>
        </head>
        <body>
          <iframe src="${url}"></iframe>
        </body>
      </html>
    `);
    previewWindow.document.close();
    window.setTimeout(() => URL.revokeObjectURL(url), 60000);
  };

  const downloadBlob = (blob: Blob, fileName = "附件") => {
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.setAttribute("download", fileName);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    window.setTimeout(() => URL.revokeObjectURL(url), 60000);
  };

  const escapeHtml = (value: string) => {
    return String(value || "")
      .replaceAll("&", "&amp;")
      .replaceAll("<", "&lt;")
      .replaceAll(">", "&gt;")
      .replaceAll("\"", "&quot;");
  };

  const normalizeUrlPrefix = (value = "") => {
    if (!value) {
      return "";
    }
    return value.endsWith("/") ? value : `${value}/`;
  };

  const trimLeadingSlash = (value = "") => String(value).replace(/^\/+/, "");

  const formatSize = (size?: number) => {
    const value = Number(size || 0);
    if (value >= 1024 * 1024) {
      return `${(value / 1024 / 1024).toFixed(2)}MB`;
    }
    if (value >= 1024) {
      return `${(value / 1024).toFixed(2)}KB`;
    }
    return `${value}B`;
  };

  const fileIconType = (fileType = "") => {
    if (["doc", "docx"].includes(fileType)) {
      return "doc";
    }
    if (["xls", "xlsx", "excel"].includes(fileType)) {
      return "excel";
    }
    if (fileType === "pdf") {
      return "pdf";
    }
    if (["png", "jpg", "jpeg", "gif", "bmp", "webp", "svg", "ico"].includes(fileType)) {
      return "image";
    }
    return "other";
  };

  const fileIconText = (fileType = "") => {
    const type = fileIconType(fileType);
    if (type === "doc") {
      return "W";
    }
    if (type === "excel") {
      return "X";
    }
    if (type === "pdf") {
      return "P";
    }
    if (type === "image") {
      return "I";
    }
    return "F";
  };
</script>

<style lang="scss" scoped>
  .attachment-toolbar {
    display: flex;
    justify-content: flex-start;
    margin-bottom: 12px;
  }

  .attachment-grid {
    row-gap: 10px;
  }

  .attachment-list--list .file-name {
    max-width: none;
  }

  .attachment-col {
    margin-bottom: 10px;
  }

  .attachment-item {
    display: flex;
    align-items: center;
    min-width: 0;
    height: 34px;
  }

  .file-icon {
    flex: 0 0 24px;
    width: 24px;
    height: 24px;
    margin-right: 6px;
    border-radius: 3px;
    color: #fff;
    font-size: 12px;
    font-weight: 600;
    line-height: 24px;
    text-align: center;
  }

  .file-icon--doc {
    background: #2f6fd6;
  }

  .file-icon--excel {
    background: #1f8f4d;
  }

  .file-icon--pdf {
    background: #d93026;
  }

  .file-icon--image {
    background: #7a45d1;
  }

  .file-icon--other {
    background: #6b7280;
  }

  .file-name {
    flex: 1;
    min-width: 0;
    max-width: 220px;
  }

  .file-btn {
    flex: 0 0 auto;
    margin-left: 6px;
  }

  .file-btn--delete:not(.is-disabled) {
    color: red;
  }

  .ellipsis {
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .attachment-empty {
    color: #909399;
    line-height: 32px;
  }
</style>
