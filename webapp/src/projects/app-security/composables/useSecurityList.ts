import { onMounted, reactive, ref, shallowRef } from "vue";
import { ElMessage } from "element-plus";
import { buildQuery, defaultDict, pageConfig } from "../config";
import { queryBureaus, queryDict, queryPage, querySummary } from "../services/api";
import { errorText } from "../services/response";
import type { AppSecurityKind, DatasetSummary, SecurityRecord } from "../types";

export function useSecurityList(kind: AppSecurityKind) {
  const filters = reactive<Record<string, string>>(
    Object.fromEntries(pageConfig[kind].filters.map((field) => [field.key, ""])),
  );
  const dates = ref<string[] | null>([]);
  const appliedFilters = shallowRef<Record<string, string>>({});
  const rows = ref<SecurityRecord[]>([]);
  const total = ref(0);
  const pageNum = ref(1);
  const pageSize = ref(10);
  const loading = ref(false);
  const tableError = ref("");
  const dict = ref<Record<string, string[]>>({ ...defaultDict });
  const summary = ref<DatasetSummary | null>(null);
  const summaryError = ref(false);
  let requestSequence = 0;

  async function loadPage(page = pageNum.value) {
    const sequence = ++requestSequence;
    loading.value = true;
    tableError.value = "";
    try {
      const result = await queryPage(kind, {
        ...appliedFilters.value,
        pageNum: page,
        pageSize: pageSize.value,
        pageCount: true,
      });
      if (sequence !== requestSequence) return;
      rows.value = result.rows;
      total.value = result.total;
      pageNum.value = page;
    } catch (error) {
      if (sequence === requestSequence) tableError.value = errorText(error);
    } finally {
      if (sequence === requestSequence) loading.value = false;
    }
  }

  async function loadSummary() {
    if (kind === "news") return;
    try {
      summary.value = await querySummary(kind);
      summaryError.value = false;
    } catch {
      summaryError.value = true;
    }
  }

  function search() {
    appliedFilters.value = buildQuery(filters, dates.value);
    return loadPage(1);
  }

  function reset() {
    Object.keys(filters).forEach((key) => {
      filters[key] = "";
    });
    dates.value = [];
    return search();
  }

  async function refresh(page = pageNum.value) {
    await Promise.all([loadPage(page), loadSummary(), loadBureaus()]);
  }

  async function loadOptions() {
    try {
      const options = await queryDict();
      dict.value = { ...dict.value, ...options };
    } catch {
      ElMessage.warning("选项加载失败，暂使用默认选项");
    }
  }

  async function loadBureaus() {
    if (kind === "news") return;
    try {
      const bureaus = await queryBureaus(kind);
      dict.value.bureaus = bureaus;
    } catch {
      ElMessage.warning("所属证监局选项加载失败，请刷新页面重试");
    }
  }

  onMounted(() => {
    void Promise.all([refresh(), loadOptions()]);
  });
  return {
    filters,
    dates,
    appliedFilters,
    rows,
    total,
    pageNum,
    pageSize,
    loading,
    tableError,
    dict,
    summary,
    summaryError,
    search,
    reset,
    refresh,
    loadPage,
  };
}
