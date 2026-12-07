import { ref, watch, computed, inject } from "vue";
import { useI18n } from "vue-i18n";
import { customAlphabet } from "nanoid";

const nanoid = customAlphabet("abcdefghijk1234567890", 10);
// 数据透视表头下拉菜单配置：
// 支持的功能：
//  维度选择：添加维度、替换维度
//  排序方式：升序、降序
//  移除列
export default function useTable(props, { refresh, tableRef }: any) {
  const t: any = inject("t") || useI18n().t;
  const { getContextMenu, onContextDropdownMenuClick } = useContextMenu(props, {
    refresh,
    tableRef,
    t,
  });
  // 排序状态管理
  const sortState = ref<Record<string, "ASC" | "DESC" | null>>({});
  // 维度选择状态管理
  const fieldPickerVisible = ref(false);
  let tempState: any = null;
  // 当前操作的数组key值
  const opArrKey = ref<"columns" | "rows" | "measureList">("columns");
  const quickCalcNameMap = {
    GLOBAL_ASC_RANK: {
      label: t("reportBi.useMenu.globalAscRank"),
    },
    GLOBAL_DESC_RANK: {
      label: t("reportBi.useMenu.globalDescRank"),
    },
    GROUP_ASC_RANK: {
      label: t("reportBi.useMenu.groupAscRank"),
    },
    GROUP_DESC_RANK: {
      label: t("reportBi.useMenu.groupDescRank"),
    },
    GLOBAL_PER: {
      label: t("reportBi.useMenu.globalProportion"),
      formatter: {
        type: "number",
        suffix: "%",
        precision: 2,
        ratio: -2,
      },
    },
    GROUP_PER: {
      label: t("reportBi.useMenu.groupProportion"),
      formatter: {
        type: "number",
        suffix: "%",
        precision: 2,
        ratio: -2,
      },
    },
  };

  const dropDownMenuHighlight = computed(() => {
    return Object.keys(sortState.value).reduce((arr: any[], key) => {
      arr.push({
        field: [{ isPivotCorner: true, dimensionKey: key }],
        menuKey: sortState.value[key],
      });
      return arr;
    }, []);
  });

  const pivotSortState = computed(() => {
    return Object.keys(sortState.value).reduce((arr: any[], key) => {
      if (sortState.value[key]) {
        arr.push({
          dimensions: [{ isPivotCorner: true, dimensionKey: key }],
          order: (sortState.value[key] || "normal").toLowerCase(),
        });
      }
      return arr;
    }, []);
  });

  watch(
    () => props.state,
    () => {
      sortState.value = [
        ...(props.state.columns || []),
        ...(props.state.rows || []),
        ...(props.state.measureList || []),
      ].reduce((map, item) => {
        if (item.sort) {
          map[item.id] = item.sort;
        }
        return map;
      }, {});
    },
    { deep: true, immediate: true },
  );

  const getDropDownMenu = (item) => {
    if (props.state.settings?.showDropDown === false) return null;
    const isVirtual = item.isVirtual;
    const isDimension = item.fieldCategory === "DIMENSION";
    return [
      isDimension && {
        text: t("reportBi.useMenu.dimensionSelect"),
        children: [
          {
            text: t("reportBi.useMenu.addDimension"),
            menuKey: "addField",
          },
          {
            text: t("reportBi.useMenu.replaceDimension"),
            menuKey: "replaceField",
          },
        ],
      },
      isDimension && {
        text: t("reportBi.useMenu.sortBy"),
        children: [
          {
            text: t("reportBi.useMenu.asc"),
            menuKey: "ASC",
          },
          {
            text: t("reportBi.useMenu.desc"),
            menuKey: "DESC",
          },
        ],
      },
      // 只能支持到二级菜单
      !isVirtual &&
        !isDimension && {
          text: t("reportBi.useMenu.quickCalcRank"),
          children: [
            {
              text: quickCalcNameMap.GLOBAL_ASC_RANK.label,
              menuKey: "GLOBAL_ASC_RANK",
            },
            {
              text: quickCalcNameMap.GLOBAL_DESC_RANK.label,
              menuKey: "GLOBAL_DESC_RANK",
            },
            {
              text: quickCalcNameMap.GROUP_ASC_RANK.label,
              menuKey: "GROUP_ASC_RANK",
            },
            {
              text: quickCalcNameMap.GROUP_DESC_RANK.label,
              menuKey: "GROUP_DESC_RANK",
            },
          ],
        },
      !isVirtual &&
        !isDimension && {
          text: t("reportBi.useMenu.quickCalcProportion"),
          children: [
            {
              text: quickCalcNameMap.GLOBAL_PER.label,
              menuKey: "GLOBAL_PER",
            },
            {
              text: quickCalcNameMap.GROUP_PER.label,
              menuKey: "GROUP_PER",
            },
          ],
        },
      {
        text: t("reportBi.useMenu.remove"),
        menuKey: "deleteField",
      },
    ].filter(Boolean);
  };

  const onDropdownMenuClick = (args: any) => {
    const { menuKey, field: _field } = args;
    const field = Array.isArray(_field)
      ? _field[_field.length - 1]?.dimensionKey || _field[_field.length - 1]?.indicatorKey
      : _field;
    if (props.state.columns.some((i) => i.id === field)) {
      opArrKey.value = "columns";
    } else if (props.state.rows.some((i) => i.id === field)) {
      opArrKey.value = "rows";
    } else if (props.state.measureList.some((i) => i.id === field)) {
      opArrKey.value = "measureList";
    }
    if (menuKey === "deleteField") {
      props.state[opArrKey.value] = props.state[opArrKey.value].filter(
        (column) => column.id !== field,
      );
      refresh();
    } else if (menuKey === "ASC" || menuKey === "DESC") {
      const column = props.state[opArrKey.value].find((column) => column.id === field);
      if (column.sort === menuKey) {
        column.sort = null;
        delete sortState.value[field];
      } else {
        sortState.value[field] = column.sort = menuKey;
      }
      refresh();
    } else if (menuKey === "addField" || menuKey === "replaceField") {
      tempState = {
        field,
        menuKey,
      };
      fieldPickerVisible.value = true;
    } else if (menuKey in quickCalcNameMap) {
      const targetMeasure = props.state[opArrKey.value].find((column) => column.id === field);
      props.state[opArrKey.value].push({
        displayName: `${targetMeasure.displayName || targetMeasure.fieldName}-${quickCalcNameMap[menuKey].label}`,
        id: nanoid(),
        isVirtual: true,
        fieldId: field,
        fieldCategory: "METRIC",
        quickCalculation: {
          calcType: menuKey,
        },
        formatter: quickCalcNameMap[menuKey].formatter,
      });
      refresh();
    } else {
      onContextDropdownMenuClick(args);
    }
  };

  const onPick = (v) => {
    if (!tempState || !v) return;
    const index = props.state[opArrKey.value].findIndex((column) => column.id === tempState.field);
    if (index < 0) return;
    if (tempState.menuKey === "replaceField") {
      props.state[opArrKey.value].splice(index, 1, v);
    } else if (tempState.menuKey === "addField") {
      props.state[opArrKey.value].splice(index + 1, 0, v);
    }
    refresh();
  };

  return {
    fieldPickerVisible,
    dropDownMenuHighlight,
    pivotSortState,
    onDropdownMenuClick,
    getDropDownMenu,
    getContextMenu,
    onPick,
  };
}

export function useContextMenu(props, { refresh, tableRef, t }: any) {
  // 过滤状态管理
  const filterState = ref<Record<string, { lastOp: "keepOnly" | "exclude"; value: string[] }>>({});

  // 只有行能过滤
  const getContextMenu = (item, row, col) => {
    const column = props.state.rows.find((column) => column.id === item);
    // 表头不支持右键菜单
    const cellValue = tableRef.value.vTableInstance.getCellOriginValue(col, row);
    if (cellValue === column.fieldName) {
      return [];
    }
    // 指标不支持右键菜单
    if (column?.fieldCategory !== "DIMENSION") return [];
    return [
      {
        text: t("reportBi.useMenu.dimensionFilter"),
        children: [
          {
            text: t("reportBi.useMenu.keepOnly"),
            menuKey: "keepOnly",
          },
          {
            text: t("reportBi.useMenu.exclude"),
            menuKey: "exclude",
          },
        ],
      },
      item in filterState.value && {
        text: t("reportBi.useMenu.clearFilter"),
        menuKey: "removeFilter",
      },
    ].filter(Boolean);
  };

  const onContextDropdownMenuClick = (args: any) => {
    const { menuKey, field: _field } = args;
    const field = Array.isArray(_field)
      ? _field[_field.length - 1]?.dimensionKey || _field[_field.length - 1]?.indicatorKey
      : _field;
    if (menuKey === "keepOnly" || menuKey === "exclude") {
      const cellValue = tableRef.value.vTableInstance.getCellOriginValue(args.col, args.row);
      // 初始化结构，如果op和上一次不同，重新初始化
      if (!(field in filterState.value) || filterState.value[field].lastOp !== menuKey) {
        filterState.value[field] = {
          lastOp: menuKey,
          value: [],
        };
      }
      filterState.value[field].lastOp = menuKey;
      filterState.value[field].value.push(cellValue);
      // 构建传参
      const filterList = Object.keys(filterState.value).reduce((arr: any[], key) => {
        arr.push({
          fieldId: key,
          operator: filterState.value[key].lastOp === "keepOnly" ? "IN" : "NOT_IN",
          value: filterState.value[key].value,
          type: "LITERAL",
        });
        return arr;
      }, []);
      refresh(filterList);
    } else if (menuKey === "removeFilter") {
      delete filterState.value[field];
      refresh();
    }
  };

  return {
    getContextMenu,
    onContextDropdownMenuClick,
  };
}
