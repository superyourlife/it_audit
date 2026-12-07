import { getCurrentInstance } from "vue";
import ApiList from "/@/projects/admin-workflow-new/url.config";

export type OperationResult<T = any> = {
  success: boolean;
  data: T | null;
  /** 后端返回的错误码 */
  code: string | null;
  /** 后端返回的错误信息 */
  msg: string | null;
  /** 后端返回的详细异常信息 */
  detail: string | null | {
    type: string; // reject:驳回， confirm: 二次确认
    title: string;
    content: string;
  };
};

export const useOperation = () => {
  const { $http } = getCurrentInstance()?.proxy!;

  /**
   * 解析 detail 字段：
   * 后端返回的 detail 直接为字符串或 JSON 字符串（如 '{"type":"","title":"","content":""}'）
   * 尝试直接 JSON.parse，成功则返回对象，失败则原样返回字符串
   */
  function parseDetail(detail: string | null): OperationResult["detail"] {
    if (!detail) return null;
    try {
      return JSON.parse(detail);
    } catch {
      // 不是 JSON，返回原始字符串
      return detail;
    }
  }

  /**
   * 包装 post 请求，捕获异常后包装为 OperationResult 返回，不 reject，不弹错误提示
   * @param url 请求地址
   * @param params 请求参数
   * @returns OperationResult
   */
  async function safePost<T = any>(url: string, params?: any): Promise<OperationResult<T>> {
    try {
      const res = await $http?.post(url, params, { silentError: true });
      return { success: true, data: res?.data ?? res ?? null, code: null, msg: null, detail: null };
    } catch (err: any) {
      return {
        success: false,
        data: null,
        code: err?.code ?? null,
        msg: err?.msg ?? null,
        detail: parseDetail(err?.detail ?? null),
      };
    }
  }

  // 发起提交
  async function handleStart(params) {
    return await $http!.post("", params);
  }
  // 批准
  async function handleApprove(params) {
    return safePost(ApiList.completeTask, params);
  }
  // 否决
  async function handleVeto(params) {
    return safePost(ApiList.veto, params);
  }
  // 移交
  async function handleHandover(params) {
    return safePost(ApiList.handover, params);
  }
  // 协助
  async function handleAssist(params) {
    return safePost(ApiList.assist, params);
  }
  // 退回
  async function handleRollback(params) {
    return safePost(ApiList.rollback, params);
  }
  // 驳回
  async function handleReject(params) {
    return safePost(ApiList.reject, params);
  }
  // 向前加签
  async function handleBeforeAddSign(params) {
    return safePost(ApiList.beforeAddSign, params);
  }
  // 向后加签
  async function handleAfterAddSign(params) {
    return safePost(ApiList.afterAddSign, params);
  }
  // 抄送
  async function handleCc(params) {
    return safePost(ApiList.cc, params);
  }
  // 自定义节点
  async function handleCanFreeFlow(params) {
    return safePost(ApiList.generateFreeFlow, params);
  }
  // 修改节点处理人
  async function handleChangeTaskAssignee(params) {
    return safePost(ApiList.changAssignee, params);
  }

  // 自由跳转
  async function handleJump(params) {
    return safePost(ApiList.jump, params);
  }

  return {
    handleStart,
    handleApprove,
    handleVeto,
    handleHandover,
    handleAssist,
    handleRollback,
    handleReject,
    handleBeforeAddSign,
    handleCc,
    handleJump,
    handleCanFreeFlow,
    handleChangeTaskAssignee,
    handleAfterAddSign,
  };
};
