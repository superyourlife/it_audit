import type { IRange } from "@univerjs/core";
import type { Ref, UnwrapNestedRefs } from "vue";
import { computed } from "vue";
import {
  excelColumnZeroBasedToName,
  isSelectAll,
  isSelectArea,
  isSelectColumn,
  isSelectRow,
  isSelectSingleCell,
  rowColZeroBasedToExcelAddress,
} from "../sheet/utils";
import { useI18n } from "@szkingdom.koca/template/hooks";

export interface ISettingContext {
  selections: IRange[];
  univerAPI: Ref<any>;
  univer: Ref<any>;
  selectionsInfo: Ref<ISelectionsInfo | undefined | null>;
  isSelecting: ComputedRef<Boolean>;
  isPickCell: boolean; // 这是父格
  parentCell: IRange[]; // 父格
}

export const SETTING_CONTEXT_SYMBOL = Symbol("settingContext");

export enum SelectionType {
  CELL = "cell",
  ROW = "row",
  COL = "col",
  AREA = "area",
  ALL = "all",
}

export interface ISelectionsInfo {
  type: SelectionType;
  title: string;
}

export function useProvideSettingContext({ univerAPI, univer }) {
  const selectionsInfo = ref<ISelectionsInfo>();
  const isSelecting = computed(() => {
    return !!selectionsInfo.value;
  });
  const { t } = useI18n();
  const settingContext = reactive<ISettingContext>({
    selections: [],
    parentCell: [],
    univerAPI,
    univer,
    selectionsInfo,
    isSelecting,
    isPickCell: false, // 设置父格
  });

  const stopWatch = watch(
    () => univerAPI.value,
    (nv) => {
      if (nv) {
        const activeWorkbook = univerAPI.value.getActiveWorkbook();
        activeWorkbook.onSelectionChange((selections) => {
          if (settingContext.isPickCell) {
            settingContext.parentCell = selections;
            const worksheet = activeWorkbook.getActiveSheet();
            const fSelection = worksheet.getSelection();
            fSelection.updatePrimaryCell(
              worksheet.getRange(
                settingContext.selections[0].startRow,
                settingContext.selections[0].startColumn,
              ),
            );
          } else {
            settingContext.selections = selections;
            const worksheet = activeWorkbook.getActiveSheet().getSheet();
            if (isSelectSingleCell(selections[0], worksheet)) {
              selectionsInfo.value = {
                type: SelectionType.CELL,
                title: `${t("attr.context.cell")}${worksheet.getRange(selections[0].startRow, selections[0].startColumn).getA1Notation()}`,
              };
            } else if (isSelectRow(selections[0])) {
              selectionsInfo.value = {
                type: SelectionType.ROW,
                title: `${t("attr.context.row")}${selections[0].startRow + 1}`,
              };
            } else if (isSelectColumn(selections[0])) {
              selectionsInfo.value = {
                type: SelectionType.COL,
                title: `${t("attr.context.column")}${excelColumnZeroBasedToName(selections[0].startColumn)}`,
              };
            } else if (isSelectArea(selections[0], worksheet)) {
              selectionsInfo.value = {
                type: SelectionType.AREA,
                title: `${t("attr.context.area")}${rowColZeroBasedToExcelAddress(selections[0].startRow, selections[0].startColumn)}:${rowColZeroBasedToExcelAddress(selections[0].endRow, selections[0].endColumn)}`,
              };
            } else if (isSelectAll(selections[0])) {
              selectionsInfo.value = {
                type: SelectionType.ALL,
                title: t("attr.context.all"),
              };
            }
          }
        });

        stopWatch();
      }
    },
  );

  provide(SETTING_CONTEXT_SYMBOL, settingContext);

  return { settingContext, selectionsInfo, isSelecting };
}

export function useSettingContext() {
  return inject(SETTING_CONTEXT_SYMBOL) as UnwrapNestedRefs<ISettingContext>;
}
