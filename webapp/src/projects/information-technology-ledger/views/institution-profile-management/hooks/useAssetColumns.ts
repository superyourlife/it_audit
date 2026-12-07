import { computed, ref, type Ref } from "vue";
import type { AssetColumn, AssetMetadata } from "../types";
import { defaultVisibleCodes, filterColumnsFor } from "../config";

export function useAssetColumns(groupCode: Ref<string>, category: Ref<string>) {
  const columns = ref<AssetColumn[]>([]);
  const allowedFilters = ref<AssetColumn[]>([]);
  const visibleCodes = ref<string[]>([]);
  const fieldSettingsVisible = ref(false);
  const savedColumns = new Map<string, string[]>();
  const filterColumns = computed(() =>
    filterColumnsFor(groupCode.value, category.value, columns.value, allowedFilters.value),
  );
  const visibleColumns = computed(() =>
    columns.value.filter((column) => visibleCodes.value.includes(column.code)),
  );

  function saveColumns() {
    savedColumns.set(groupCode.value, [...visibleCodes.value]);
  }

  function restoreColumns() {
    visibleCodes.value = defaultVisibleCodes(columns.value, category.value);
    saveColumns();
  }

  function setMetadata(metadata: AssetMetadata) {
    columns.value = metadata.columns;
    allowedFilters.value = metadata.filterColumns;
    visibleCodes.value =
      savedColumns
        .get(groupCode.value)
        ?.filter((code) => columns.value.some((column) => column.code === code)) || [];
    if (!visibleCodes.value.length) restoreColumns();
  }

  function selectFilterColumns() {
    const codes = new Set(filterColumns.value.map((column) => column.code));
    visibleCodes.value = columns.value
      .filter((column) => codes.has(column.code))
      .map((column) => column.code);
    if (!visibleCodes.value.length) restoreColumns();
    else saveColumns();
  }

  function selectAllColumns() {
    visibleCodes.value = columns.value.map((column) => column.code);
    saveColumns();
  }

  const columnNames = computed(() =>
    Object.fromEntries(allowedFilters.value.map((column) => [column.code, column.name])),
  );

  return {
    columns,
    visibleCodes,
    visibleColumns,
    filterColumns,
    fieldSettingsVisible,
    setMetadata,
    saveColumns,
    restoreColumns,
    selectAllColumns,
    selectFilterColumns,
    columnNames,
  };
}
