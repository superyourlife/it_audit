import { watch, onMounted, onUnmounted, ref, computed, getCurrentInstance } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { debounce, cloneDeep } from "lodash-es";
import apiList from "@/projects/report-dashboard/api";
import { pivotTable, replaceStr } from "./tool";
import { useEvents } from "./useEvents";

function bindRowId(list) {
  list.forEach((item) => {
    item.__biRowId = Math.random();
  });
}

export function useRequest(props, { emit }, { params, onSuccess, showLoading }) {
  const { t } = useI18n();
  const { $http } = getCurrentInstance()?.proxy!;
  const chartData = ref<any>({});
  const drillStack = ref<any[]>([]);

  useEvents(props.id, {
    handleSearch: async (data) => {
      params.value = data;
      await debounceRequest();
      emit(
        "setParams",
        data.map((i) => ({
          label: i.label,
          value: i.value,
          operator: i.operator,
        })),
      );
    },
    refreshChart() {
      makeRequest();
    },
    updateChart() {
      chartData.value = {
        ...chartData.value,
      };
      onSuccess?.();
    },
  });

  const renderDrillStack = computed(() => {
    if (!drillStack.value.length) return [];
    return [
      {
        label: t("reportDashboard.common.all"),
      },
      ...drillStack.value.map((i) => ({ label: i.label })),
    ];
  });

  const loading = computed({
    get() {
      return props.loading;
    },
    set(v) {
      emit("update:loading", v);
    },
  });

  const processDrill = (dimensions: any[], drillList: any[], drillStack: any[]) => {
    // 不存在下钻
    if (!drillStack.length) {
      return {
        finalDimensions: dimensions,
        finalDrillList: [],
      };
    }
    // 存在下钻
    const newDimensions = [...dimensions];
    let passDrillList: any[] = [];
    // 1. 下钻记录栈中最后一项添加进维度列表，其他项从维度列表删除
    for (let i = 0; i < drillStack.length; i++) {
      const index = newDimensions.findIndex((j) => j.id === drillStack[i].id);
      if (i !== drillStack.length - 1) {
        newDimensions.splice(index, 1);
      } else {
        if (index === -1) {
          newDimensions.push({
            id: drillStack[i].id,
          });
        }
        passDrillList = [drillStack[i]];
      }
    }
    // 2. drillStack最后一项对应id的下一项，添加进维度列表
    const id = drillStack[drillStack.length - 1].id;
    for (let i = 1; i < drillList.length; i++) {
      if (drillList[i - 1].id === id) {
        newDimensions.push({
          id: drillList[i].id,
        });
      }
    }
    return {
      finalDimensions: newDimensions,
      finalDrillList: passDrillList,
    };
  };

  const makeRequest = async (sid?: number) => {
    try {
      const {
        datasetId,
        dimensions = [],
        measures = [],
        drillList = [],
        pivots = [],
      } = props.config;
      if (props.config.mockData?.enable && props.config.mockData?.data?.length) {
        chartData.value = JSON.parse(props.config.mockData.data);
        if (sid) {
          // 模拟数据定时请求时进行数据递增
          chartData.value.rows = chartData.value.rows.map((row) => {
            return Object.keys(row).reduce((newRow, key) => {
              if (typeof row[key] === "number" && row[key] > 10) {
                newRow[key] = row[key] + 50 * sid;
              } else {
                newRow[key] = row[key];
              }
              return newRow;
            }, {});
          });
        }
        bindRowId(chartData.value.rows);
        emit("update:setupState", true);
        onSuccess?.();
        return;
      }
      if (!datasetId || !dimensions.length || !measures.length) {
        chartData.value = {};
        emit("update:setupState", false);
        return;
      }
      emit("update:setupState", true);
      if (showLoading !== false) {
        loading.value = true;
      }
      // 计算最终传递的维度、下钻条件
      const { finalDimensions, finalDrillList } = processDrill(
        dimensions,
        drillList,
        drillStack.value,
      );
      let finalQueryValues: any[] = [...params.value];
      if (props.config?.customParams?.enable && Array.isArray(props.config?.customParams?.data)) {
        finalQueryValues = [
          ...props.config?.customParams?.data.map((i) => ({
            ...i,
            value: replaceStr(i.value, props.selfVars),
            value1: replaceStr(i.value1, props.selfVars),
          })),
          ...params.value,
        ];
      }
      finalQueryValues = cloneDeep(finalQueryValues);
      // 修正operator参数传递
      finalQueryValues.forEach((i: any) => {
        // value用数组
        if (["between", "not_between"].includes(i.operator)) {
          if (!Array.isArray(i.value)) {
            // 自定义过滤条件分支
            i.value = [
              { type: "LITERAL", value: Number(i.value) },
              { type: "LITERAL", value: Number(i.value1) },
            ];
          } else {
            // 目前只有表单-时间范围选择器分支
            i.value = [
              { type: "LITERAL", value: i.value[0] },
              { type: "LITERAL", value: i.value[1] },
            ];
          }
        }
        // value用,分割
        if (["in", "not_in"].includes(i.operator)) {
          if (Array.isArray(i.value)) {
            i.value = i.value.join(",");
          }
        }
      });
      const { data } = await $http!.post(apiList.getData, {
        pageNum: 1,
        pageSize: props.config.limit || 20,
        datasetId: datasetId,
        dimensionList: [
          ...finalDimensions.map((i) => ({
            id: i.id,
            sort: i.sort || undefined,
          })),
          ...pivots.map((i) => ({
            id: i.id,
          })),
        ],
        measureList: measures.map((i) => ({
          id: i.id,
          sort: i.sort || undefined,
          aggregate: i.summarize || "sum",
        })),
        drillList: finalDrillList.map((i) => ({
          operator: "in",
          id: i.id,
          value: i.value,
        })),
        queryValues: finalQueryValues,
      });

      const fieldsMap = (data.columns || []).reduce((o, i) => {
        o[i.id] = i.name;
        return o;
      }, {});
      // 如果设置上存在displayName，优先
      [...dimensions, ...measures].forEach((i) => {
        if (i.displayName) {
          fieldsMap[i.id] = i.displayName;
        }
      });

      const drillSet = new Set(finalDrillList.map((i) => i.id));
      let columns = cloneDeep(data.columns || []);
      // 最终的列数据需要排除 finalDrillList 中的数据，同时需要避免排除后失去维度列，导致某个指标充当了维度列的情况
      if (finalDimensions.length > 1) {
        columns = columns.filter((i) => !drillSet.has(i.id));
      }
      columns = columns.map((i) => fieldsMap[i.id]);
      const rows = (data.rows || []).map((row) => {
        return row.reduce((o, value, index) => {
          o[data.columns?.[index].name] = value;
          //o[data.columns?.[index]?.id] = value;
          return o;
        }, {});
      });
      if (!pivots.length) {
        chartData.value = {
          rows: rows,
          columns: columns,
          fieldsMap,
        };
      } else {
        chartData.value = {
          fieldsMap,
          ...pivotTable({
            rows,
            pivotColumn: fieldsMap[pivots[0].id],
            valueColumn: fieldsMap[measures[0].id],
            indexColumns: finalDimensions.map((i) => fieldsMap[i.id]),
            valueFormatter: measures[0].formatter as any,
          }),
          isPivot: true,
        };
      }
      bindRowId(chartData.value.rows);
      onSuccess?.();
    } finally {
      loading.value = false;
    }
  };

  const debounceRequestForDesign = debounce(makeRequest, 1000);
  const debounceRequest = debounce(makeRequest, 50);

  watch(
    [
      () => props.config.componentType,
      () => props.config.limit,
      () => props.config.datasetId,
      () => props.config.measures,
      () => props.config.dimensions,
      () => props.config.drillList,
      () => props.config.pivots,
    ],
    () => {
      debounceRequestForDesign();
    },
    { deep: true },
  );

  onMounted(() => {
    debounceRequest();
  });

  usePolling(props.config, makeRequest);

  return {
    chartData,
    makeRequest,
    drillStack,
    renderDrillStack,
  };
}

// usePolling hooks
export function usePolling(config: any, makeRequest: (sid: number) => void) {
  // 仅在模拟数据时存在实际意义
  let sid = 0;
  let pollingTimer: any = null;

  const startPolling = () => {
    const interval = config.interval;
    if (!interval?.enable || !interval.time) return;

    stopPolling(); // 清除之前的定时器

    const intervalMs = interval.unit === "sec" ? interval.time * 1000 : interval.time * 60 * 1000;

    pollingTimer = setInterval(() => {
      makeRequest(sid++);
    }, intervalMs);
  };

  const stopPolling = () => {
    if (pollingTimer) {
      clearInterval(pollingTimer);
      pollingTimer = null;
    }
  };

  // 监听配置变化
  watch(
    () => config.interval,
    (newInterval) => {
      if (newInterval?.enable) {
        startPolling();
      } else {
        stopPolling();
      }
    },
    { deep: true, immediate: true },
  );

  // 组件卸载时清理定时器
  onUnmounted(() => {
    stopPolling();
  });
}
