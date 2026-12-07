/**
 * 平台文件服务分片上传（it-file/file/resumeUpload）。
 *
 * 为什么要分片：部署环境的 nginx 单次请求体上限是 1MB（client_max_body_size 1m），
 * 超过后不会进入后端，而是直接返回 `413 Request Entity Too Large`。把整个文件塞进
 * 一次请求时，1MB 以上的附件必然失败，且 nginx 的 413 页面也不会带业务错误码。
 *
 * 因此这里统一按 1MB 以内顺序分片，并在仍然收到 413 时自动减半重传，
 * 以兼容限制更小的环境。分片参数与 admin-file-manage-new 的 KuiChunkUpload 保持一致：
 * file、fileName、chunk、taskId、size、totalSize、chunkTotal，业务参数走 bizParam[KEY]。
 */
import { httpClient } from "@szkingdom.koca/template/utils";
import FileApi from "../url.config";

/**
 * 单片字节数。不能取 1024 * 1024：加上 multipart 头后会超过 nginx 的 1m 限制。
 * 1,000,000 与 software-vulnerability 模块既有实现保持一致。
 */
const DEFAULT_CHUNK_SIZE = 1_000_000;
/** 最小单片，再小就没有继续拆的意义，直接提示文件超限。 */
const MIN_CHUNK_SIZE = 125_000;
/** 单片失败重试次数（不含首次）。 */
const CHUNK_RETRY_TIMES = 2;
const DEFAULT_TIMEOUT = 60_000;

export interface ChunkUploadOptions {
  /** 业务来源，写入 bizParam[SOURCE] */
  source?: string;
  /** 其他业务参数，按 bizParam[KEY] 提交 */
  bizParams?: Record<string, string | number | null | undefined>;
  /** 单次分片请求超时，默认 60 秒 */
  timeout?: number;
  /** 整体上传进度，0-100 */
  onProgress?: (percent: number) => void;
}

export interface ChunkUploadResult {
  /** 文件服务返回的文件标识，提交业务表单时使用 */
  fileCode: string;
  fileName: string;
  fileType: string;
  fileSize: number;
  taskId: string;
  /** 文件服务返回的原始数据（已解包 body/data） */
  raw: Record<string, any>;
}

export class FileUploadError extends Error {
  status?: number;

  constructor(message: string, status?: number) {
    super(message);
    this.name = "FileUploadError";
    this.status = status;
  }
}

const suffixOf = (fileName = "") => {
  const index = fileName.lastIndexOf(".");
  return index >= 0 ? fileName.slice(index + 1).toLowerCase() : "";
};

/** 兼容 httpClient 的 IKocaResponse 与原始响应。 */
function responseData(res: any): Record<string, any> {
  let current = res;
  for (let i = 0; i < 6; i += 1) {
    if (current == null) {
      return {};
    }
    const next = current.body ?? current.data ?? current.result;
    if (next === undefined || next === current) {
      return typeof current === "object" ? current : {};
    }
    current = next;
  }
  return current && typeof current === "object" ? current : {};
}

/** 文件服务可能把文件信息放在 file/item/attachment 字段里。 */
function pickFileRecord(payload: Record<string, any>) {
  const nested = payload.file ?? payload.item ?? payload.attachment;
  if (nested && typeof nested === "object" && !Array.isArray(nested)) {
    return { ...payload, ...nested };
  }
  return payload;
}

function errorStatus(error: any): number | undefined {
  return error?.response?.status ?? error?.status ?? error?.response?.data?.status;
}

/** 是否因请求体超过网关/nginx 限制被拒绝。 */
export function isPayloadTooLarge(error: any) {
  return errorStatus(error) === 413;
}

function createTaskId(file: File) {
  return `${Date.now()}_${Math.random().toString(36).slice(2, 8)}_${file.size}_${file.name.slice(
    -100,
  )}`;
}

function buildFormData(
  file: File,
  taskId: string,
  chunk: number,
  chunkTotal: number,
  chunkSize: number,
  options: ChunkUploadOptions,
) {
  const start = chunk * chunkSize;
  const blob = file.slice(start, Math.min(start + chunkSize, file.size));
  const form = new FormData();
  form.append("file", blob, file.name);
  form.append("fileName", file.name);
  form.append("chunk", String(chunk));
  form.append("taskId", taskId);
  form.append("size", String(blob.size));
  form.append("totalSize", String(file.size));
  form.append("chunkTotal", String(chunkTotal));
  if (options.source) {
    form.append("bizParam[SOURCE]", options.source);
  }
  Object.entries(options.bizParams || {}).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== "") {
      form.append(`bizParam[${key}]`, String(value));
    }
  });
  return form;
}

function toResult(payload: Record<string, any>, file: File, taskId: string): ChunkUploadResult {
  const data = pickFileRecord(payload);
  return {
    fileCode: String(data.fileCode || data.fileId || data.itemCode || data.fileNo || ""),
    fileName: String(data.fileName || data.itemName || file.name),
    fileType: String(data.fileType || data.itemTypeName || suffixOf(file.name)),
    fileSize: Number(data.fileSize || data.itemOriginSize || file.size || 0),
    taskId,
    raw: payload,
  };
}

function normalizeError(error: any, file: File): FileUploadError {
  if (error instanceof FileUploadError) {
    return error;
  }
  const status = errorStatus(error);
  if (status === 413) {
    return new FileUploadError(
      "文件过大，服务端拒绝了上传请求（413）。请压缩文件后重试，或联系管理员调整 nginx 的 client_max_body_size。",
      status,
    );
  }
  if (status === 401 || status === 403) {
    return new FileUploadError("登录状态已失效或没有上传权限，请重新登录后重试。", status);
  }
  if (error?.code === "ECONNABORTED" || String(error?.message || "").includes("timeout")) {
    return new FileUploadError(`文件「${file.name}」上传超时，请检查网络后重试。`);
  }
  return new FileUploadError(
    error?.msg || error?.message || `文件「${file.name}」上传失败，请重试。`,
  );
}

/** 上传失败时给用户看的提示文案。 */
export function uploadErrorMessage(error: any) {
  return error instanceof FileUploadError
    ? error.message
    : error?.msg || error?.message || "文件上传失败，请重试。";
}

/**
 * 分片上传单个文件，返回文件服务生成的文件标识。
 *
 * 小文件仍只有一次请求；大文件按 DEFAULT_CHUNK_SIZE 顺序上传，遇到 413 会把分片
 * 减半并用新的 taskId 重新上传，避免半途分片数量对不上。
 */
export async function uploadFileInChunks(
  file: File,
  options: ChunkUploadOptions = {},
): Promise<ChunkUploadResult> {
  if (!file || file.size <= 0) {
    throw new FileUploadError("文件为空，无法上传");
  }

  let chunkSize = DEFAULT_CHUNK_SIZE;
  let lastError: any;

  while (chunkSize >= MIN_CHUNK_SIZE) {
    const taskId = createTaskId(file);
    const chunkTotal = Math.max(1, Math.ceil(file.size / chunkSize));
    let payload: Record<string, any> = {};

    try {
      for (let chunk = 0; chunk < chunkTotal; chunk += 1) {
        let attempt = 0;
        for (;;) {
          try {
            const response = await httpClient.post(
              FileApi.chunkUpload,
              buildFormData(file, taskId, chunk, chunkTotal, chunkSize, options),
              {
                headers: { contentType: false, processData: false },
                config: {
                  timeout: options.timeout ?? DEFAULT_TIMEOUT,
                  onUploadProgress: (event: any) => {
                    if (!options.onProgress) {
                      return;
                    }
                    const loaded = chunk * chunkSize + Number(event.loaded || 0);
                    options.onProgress(Math.min(99, Math.round((loaded * 100) / file.size)));
                  },
                },
                // KOCA 默认会对每个失败请求弹一次错误提示；上传失败由调用方统一提示，避免重复弹窗。
                errorFormatter: (error: any) => {
                  throw error;
                },
              } as any,
            );
            const data = responseData(response);
            if (Object.keys(data).length) {
              // 文件标识可能只在某一片的响应里返回，逐片合并避免最后一片为空时丢失
              payload = { ...payload, ...data };
            }
            options.onProgress?.(
              Math.min(100, Math.round(((chunk + 1) * chunkSize * 100) / file.size)),
            );
            break;
          } catch (error) {
            if (isPayloadTooLarge(error) || attempt >= CHUNK_RETRY_TIMES) {
              throw error;
            }
            attempt += 1;
          }
        }
      }

      const result = toResult(payload, file, taskId);
      if (!result.fileCode) {
        throw new FileUploadError("文件上传成功，但文件服务未返回文件编码，请重新上传。");
      }
      options.onProgress?.(100);
      return result;
    } catch (error) {
      lastError = error;
      if (isPayloadTooLarge(error) && chunkSize > MIN_CHUNK_SIZE) {
        chunkSize = Math.max(MIN_CHUNK_SIZE, Math.floor(chunkSize / 2));
        continue;
      }
      throw normalizeError(error, file);
    }
  }

  throw normalizeError(lastError, file);
}
