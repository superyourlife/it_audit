import { computed, ref } from "vue";

/**
 * 开发模式调试开关：忽略后端 getReportFormList 返回的 onlyRead 限制。
 *
 * - 仅开发构建生效，生产构建下 isDevBuild 为常量 false，开关不渲染且不改变只读逻辑。
 * - 默认开启解除只读；只有显式关闭过（localStorage 记录 "0"）才按后端 onlyRead 处理。
 */
export const isDevBuild = import.meta.env.DEV;

const STORAGE_KEY = "DATAFILL_DEV_BYPASS_ONLY_READ";

const readInitial = (): boolean => {
  if (!isDevBuild) return false;
  try {
    return window.localStorage.getItem(STORAGE_KEY) !== "0";
  } catch {
    return true;
  }
};

/** true = 忽略后端 onlyRead（默认）；false = 按后端 onlyRead 处理 */
export const bypassOnlyRead = ref(readInitial());

export const setBypassOnlyRead = (value: boolean) => {
  bypassOnlyRead.value = value;
  try {
    window.localStorage.setItem(STORAGE_KEY, value ? "1" : "0");
  } catch {
    // 隐私模式或存储被禁用时忽略持久化异常，开关仍在本页生效
  }
};

/** 生产构建恒为 false */
export const isOnlyReadBypassed = computed(() => isDevBuild && bypassOnlyRead.value);
