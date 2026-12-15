import { computed, onBeforeUnmount, onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import {
  assetCatalog,
  assetExport,
  assetMetadata,
  assetFilterDefinitions,
  assetPage,
  assetStatistics,
} from "../services/asset-api";
import type {
  AssetFilter,
  AssetGroup,
  AssetQuery,
  AssetRow,
  AssetSortChange,
  AssetStatistics,
  AssetSeries,
  AssetFilterDefinition,
  AssetFilterOption,
} from "../types";
import { categoryPresentation } from "../config";
import { draftFilters } from "../utils/query";
import { useAssetColumns } from "./useAssetColumns";
import { useAssetDetail } from "./useAssetDetail";

export function useAssetClassification() {
  const initialLoading = ref(true);
  const pageError = ref("");
  const groups = ref<AssetGroup[]>([]);
  const years = ref<string[]>([]);
  const groupCode = ref("");
  const year = ref("");
  const regionLocked = ref(false);
  const group = computed(() => groups.value.find((item) => item.code === groupCode.value));
  const category = computed(() => group.value?.category || "");
  const presentation = computed(() => categoryPresentation(category.value));
  const categories = computed(() => [...new Set(groups.value.map((item) => item.category))]);
  const productTabs = computed(() => groups.value.filter((item) => item.code.startsWith("11205")));
  const tabs = computed(() =>
    groups.value.filter(
      (item) =>
        item.category === category.value &&
        (!item.code.startsWith("11205") || item.code === "1120501"),
    ),
  );
  const compareYear = computed(() => {
    if (category.value !== "人员和资金投入" || !year.value) return "";
    const previousYear = String(Number(year.value) - 1);
    return years.value.includes(previousYear) ? previousYear : "";
  });
  const tableTitle = computed(() => `${group.value?.name || ""}${presentation.value.titleSuffix}`);
  const detailTitle = computed(() => (group.value?.name ? tableTitle.value : "资产填报明细"));

  const draft = ref<Record<string, string>>({});
  const definitions = ref<Record<string, AssetFilterDefinition>>({});
  const optionsLoading = ref(false);
  const optionsError = ref("");
  const optionCache = new Map<
    string,
    { expires: number; fields: Record<string, AssetFilterDefinition> }
  >();
  const pendingOptions = new Map<string, Promise<Record<string, AssetFilterDefinition>>>();
  let optionsId = 0;
  const applied = ref<AssetFilter[]>([]);
  function optionLabel(
    options: AssetFilterOption[],
    value: string,
    parents: string[] = [],
  ): string {
    for (const option of options) {
      const path = [...parents, option.label];
      if (option.value === value) return path.join(" / ");
      const label = optionLabel(option.children, value, path);
      if (label) return label;
    }
    return "";
  }
  const displayedFilters = computed(() =>
    applied.value.map((filter) => ({
      ...filter,
      value:
        filter.match === "OPTION"
          ? optionLabel(definitions.value[filter.code]?.options || [], filter.value) || filter.value
          : filter.value,
    })),
  );
  const province = ref("");
  const roomMode = ref("");
  const launchBucket = ref("");
  const rows = ref<AssetRow[]>([]);
  const total = ref(0);
  const institutions = ref(0);
  const pageNum = ref(1);
  const pageSize = ref(20);
  const sortCode = ref("");
  const descending = ref(false);
  const tableLoading = ref(false);
  const statistics = ref<AssetStatistics>();
  const comparison = ref<AssetStatistics>();
  const statisticsLoading = ref(false);
  const statisticsError = ref("");
  const exportLoading = ref(false);
  let scopeId = 0;
  let tableId = 0;
  let statisticsId = 0;
  let disposed = false;

  const fields = useAssetColumns(groupCode, category);
  const detail = useAssetDetail(query);

  function query(): AssetQuery {
    return {
      groupCode: groupCode.value,
      reportYear: year.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      filters: [
        ...applied.value.filter((filter) => !roomMode.value || filter.code !== "1120103"),
        ...(launchBucket.value ? [{ code: "1090110", value: launchBucket.value, match: "HALF_YEAR" as const }] : []),
        ...(roomMode.value
          ? [{ code: "1120103", value: roomMode.value, match: "EQUAL" as const }]
          : []),
      ],
      province: groupCode.value === "1120100" ? province.value || undefined : undefined,
      sortCode: sortCode.value || undefined,
      descending: descending.value,
    };
  }

  async function loadTable() {
    if (!year.value || !groupCode.value) return;
    const id = ++tableId;
    tableLoading.value = true;
    try {
      const page = await assetPage(query());
      if (id !== tableId) return;
      rows.value = page.rows;
      total.value = page.total;
      institutions.value = page.institutions;
    } catch {
      if (id === tableId) {
        rows.value = [];
        total.value = 0;
        institutions.value = 0;
        ElMessage.error("列表查询失败，请重试");
      }
    } finally {
      if (id === tableId) tableLoading.value = false;
    }
  }

  async function loadStatistics() {
    if (!year.value || !groupCode.value) return;
    const id = ++statisticsId;
    statisticsLoading.value = true;
    statisticsError.value = "";
    const params = query();
    if (launchBucket.value) params.filters = params.filters?.filter((filter) => filter.match !== "HALF_YEAR");
    const compare = compareYear.value;
    try {
      let current = await assetStatistics(params);
      if (params.groupCode === "1120100" && params.province) {
        const nationwide = await assetStatistics({ ...params, province: undefined });
        current = {
          ...current,
          series: current.series.map((series) =>
            ["PROVINCE", "CABINETS", "ROOM_SUMMARY"].includes(series.code)
              ? nationwide.series.find((item) => item.code === series.code) || series
              : series,
          ),
        };
      }
      if (id !== statisticsId) return;
      let previous: AssetStatistics | undefined;
      if (compare && compare !== params.reportYear) {
        try {
          previous = await assetStatistics({ ...params, reportYear: compare });
        } catch {
          if (id === statisticsId) statisticsError.value = "当前年度统计已加载，对比年度查询失败";
        }
      }
      if (id !== statisticsId) return;
      statistics.value = current;
      comparison.value = previous;
    } catch {
      if (id === statisticsId) {
        statistics.value = undefined;
        comparison.value = undefined;
        statisticsError.value = "统计查询失败，请重试";
      }
    } finally {
      if (id === statisticsId) statisticsLoading.value = false;
    }
  }

  const refreshResults = () => Promise.all([loadTable(), loadStatistics()]);

  async function reloadScope() {
    launchBucket.value = "";
    province.value = "";
    roomMode.value = "";
    const id = ++scopeId;
    ++tableId;
    ++statisticsId;
    detail.invalidate();
    // 等待新数据期间保留统计图表，避免卸载后页面高度塌缩。
    tableLoading.value = true;
    statisticsLoading.value = true;
    rows.value = [];
    total.value = 0;
    institutions.value = 0;
    definitions.value = {};
    pageNum.value = 1;
    pageError.value = "";
    statisticsError.value = "";
    try {
      const metadataRequest = assetMetadata(query());
      const optionsRequest = loadFilterDefinitions();
      const metadata = await metadataRequest;
      if (id !== scopeId) return;
      fields.setMetadata(metadata);
      await Promise.all([refreshResults(), optionsRequest]);
    } catch {
      if (id === scopeId) {
        statistics.value = undefined;
        comparison.value = undefined;
        pageError.value = "指标定义加载失败，请重新选择页签重试";
        tableLoading.value = false;
        statisticsLoading.value = false;
      }
    }
  }

  async function selectGroup(code: string) {
    if (groupCode.value === code) return;
    if (groupCode.value) fields.saveColumns();
    groupCode.value = code;
    draft.value = {};
    applied.value = [];
    sortCode.value = "";
    await reloadScope();
  }

  function selectCategory(value: string) {
    const target = groups.value.find((item) => item.category === value);
    if (target) void selectGroup(target.code);
  }

  function activeTab(item: AssetGroup) {
    return (
      item.code === groupCode.value ||
      (item.code === "1120501" && groupCode.value.startsWith("11205"))
    );
  }

  function applyQuery() {
    if (optionsLoading.value || optionsError.value) return;
    launchBucket.value = "";
    roomMode.value = "";
    applied.value = draftFilters(draft.value, definitions.value);
    pageNum.value = 1;
    void refreshResults();
  }

  function resetQuery() {
    launchBucket.value = "";
    province.value = "";
    roomMode.value = "";
    draft.value = {};
    applied.value = [];
    pageNum.value = 1;
    void refreshResults();
  }

  function selectDistribution(series: AssetSeries, name: string) {
    if (groupCode.value === "1090000" && series.code === "1090110") {
      launchBucket.value = launchBucket.value === name ? "" : name;
      pageNum.value = 1;
      void loadTable();
      return;
    }
    if (groupCode.value !== "1120100") return;
    if (series.code === "PROVINCE" && name && name !== "未识别") province.value = name;
    else if (series.code === "1120103") roomMode.value = name;
    else if (series.code === "ROOM_ALL") roomMode.value = "";
    else return;
    pageNum.value = 1;
    void refreshResults();
  }

  function clearProvince() {
    if (groupCode.value !== "1120100" || !province.value) return;
    province.value = "";
    pageNum.value = 1;
    void refreshResults();
  }

  function onEscape(event: KeyboardEvent) {
    if (event.key === "Escape") clearProvince();
  }

  async function loadFilterDefinitions(force = false) {
    const id = scopeId;
    const requestId = ++optionsId;
    const code = groupCode.value;
    optionsLoading.value = true;
    optionsError.value = "";
    try {
      let cached = optionCache.get(code);
      if (force || !cached || cached.expires <= Date.now()) {
        let pending = pendingOptions.get(code);
        if (!pending) {
          pending = assetFilterDefinitions(query())
            .then((result) => {
              const fields = Object.fromEntries(result.fields.map((field) => [field.code, field]));
              if (!disposed) optionCache.set(code, { fields, expires: Date.now() + 60_000 });
              return fields;
            })
            .finally(() => pendingOptions.delete(code));
          pendingOptions.set(code, pending);
        }
        const loaded = await pending;
        cached = { fields: loaded, expires: Date.now() + 60_000 };
      }
      if (id === scopeId && requestId === optionsId) definitions.value = cached.fields;
    } catch {
      if (id === scopeId && requestId === optionsId)
        optionsError.value = "筛选选项加载失败，请重试";
    } finally {
      if (id === scopeId && requestId === optionsId) optionsLoading.value = false;
    }
  }

  function resizePage() {
    pageNum.value = 1;
    void loadTable();
  }

  function sortChange(event: AssetSortChange) {
    sortCode.value = event.order ? event.prop || "" : "";
    descending.value = event.order === "descending";
    pageNum.value = 1;
    void loadTable();
  }

  async function exportAll() {
    exportLoading.value = true;
    try {
      await assetExport({ ...query(), visibleCodes: [...fields.visibleCodes.value] });
    } catch {
      ElMessage.error("导出失败，请重试");
    } finally {
      exportLoading.value = false;
    }
  }

  onMounted(async () => {
    window.addEventListener("keydown", onEscape);
    try {
      const catalog = await assetCatalog();
      if (disposed) return;
      groups.value = catalog.groups;
      years.value = catalog.years;
      regionLocked.value = catalog.regionLocked;
      year.value = years.value[0] || "";
      if (year.value && groups.value.length) await selectGroup(groups.value[0].code);
    } catch {
      if (!disposed) pageError.value = "资产分类目录加载失败，请刷新重试";
    } finally {
      if (!disposed) initialLoading.value = false;
    }
  });

  onBeforeUnmount(() => {
    window.removeEventListener("keydown", onEscape);
    disposed = true;
    ++scopeId;
    ++tableId;
    ++statisticsId;
    ++optionsId;
    optionCache.clear();
  });

  return {
    initialLoading,
    pageError,
    scope: reactive({
      groups,
      years,
      year,
      groupCode,
      group,
      category,
      presentation,
      categories,
      productTabs,
      tabs,
      compareYear,
      selectCategory,
      selectGroup,
      activeTab,
      reloadScope,
    }),
    filters: reactive({
      draft,
      definitions,
      loading: optionsLoading,
      error: optionsError,
      applied,
      displayed: displayedFilters,
      regionLocked,
      applyQuery,
      resetQuery,
      retry: () => loadFilterDefinitions(true),
    }),
    fields: reactive(fields),
    table: reactive({
      rows,
      total,
      institutions,
      pageNum,
      pageSize,
      title: tableTitle,
      loading: tableLoading,
      exportLoading,
      load: loadTable,
      resizePage,
      sortChange,
      exportAll,
    }),
    dashboard: reactive({
      province,
      select: selectDistribution,
      clearProvince,
      statistics,
      comparison,
      loading: statisticsLoading,
      error: statisticsError,
    }),
    detail: reactive({ ...detail, title: detailTitle }),
  };
}
