import { ref, watch, computed, inject } from "vue";
import { useI18n } from "vue-i18n";

// 即席查询表头下拉菜单配置：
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

  const dropDownMenuHighlight = computed(() => {
    return Object.keys(sortState.value).reduce((arr: any[], key) => {
      arr.push({
        field: key,
        menuKey: sortState.value[key],
      });
      return arr;
    }, []);
  });

  const tableSortState = computed(() => {
    return Object.keys(sortState.value).reduce((arr: any[], key) => {
      if (sortState.value[key]) {
        arr.push({
          field: key,
          order: (sortState.value[key] || "normal").toLowerCase(),
        });
      }
      return arr;
    }, []);
  });

  watch(
    () => props.state,
    () => {
      sortState.value = (props.state.columns || []).reduce((map, item) => {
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
      {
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
      {
        text: t("reportBi.useMenu.fixed"),
        children: [
          {
            text: t("reportBi.useMenu.fixedRight"),
            menuKey: "right",
          },
          {
            text: t("reportBi.useMenu.fixedLeft"),
            menuKey: "left",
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
    const { menuKey, field } = args;
    if (menuKey === "deleteField") {
      props.state.columns = props.state.columns.filter((column) => column.id !== field);
      refresh();
    } else if (menuKey === "ASC" || menuKey === "DESC") {
      const column = props.state.columns.find((column) => column.id === field);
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
    } else if (menuKey === "left" || menuKey === "right") {
      const column = props.state.columns.find((column) => column.id === field);
      if (column.fixed === menuKey) {
        column.fixed = null;
      } else {
        column.fixed = menuKey;
      }
      refresh();
    } else {
      onContextDropdownMenuClick(args);
    }
  };

  const onPick = (v) => {
    if (!tempState || !v) return;
    const index = props.state.columns.findIndex((column) => column.id === tempState.field);
    if (index < 0) return;
    if (tempState.menuKey === "replaceField") {
      props.state.columns.splice(index, 1, v);
    } else if (tempState.menuKey === "addField") {
      props.state.columns.splice(index + 1, 0, v);
    }
    refresh();
  };

  return {
    fieldPickerVisible,
    onPick,
    dropDownMenuHighlight,
    onDropdownMenuClick,
    getDropDownMenu,
    getContextMenu,
    tableSortState,
  };
}

export function useContextMenu(props, { refresh, tableRef, t }: any) {
  // 过滤状态管理
  const filterState = ref<Record<string, { lastOp: "keepOnly" | "exclude"; value: string[] }>>({});

  const getContextMenu = (item, row) => {
    // 表头不支持右键菜单
    if (row === 0) {
      // 如果存在过滤配置，提供清除过滤菜单
      if (item in filterState.value) {
        return [
          {
            text: t("reportBi.useMenu.clearFilter"),
            menuKey: "removeFilter",
          },
        ];
      }
      return [];
    }
    const column = props.state.columns.find((column) => column.id === item);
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
    ];
  };

  const onContextDropdownMenuClick = (args: any) => {
    const { menuKey, field } = args;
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
      // 构建穿参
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
