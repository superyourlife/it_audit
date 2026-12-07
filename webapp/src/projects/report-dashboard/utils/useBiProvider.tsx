import { ref, computed, defineAsyncComponent } from "vue";
import { ArrowRight } from "@szkingdom.koca/icons-vue";
import { useRequest } from "./useRequest";
import { useVarsStoreWithOut } from "@/projects/report-dashboard/store/varsStore";
import { parseComponentType } from "./componentType";

export function useBiProvider(props, { emit, expose }, options?: any) {
  const varsStore = useVarsStoreWithOut();
  const BiView = defineAsyncComponent(() => import("../components/bi-view"));
  const params = ref<any[]>(varsStore.getEmitParams(props.id));
  const detailVisible = ref(false);
  const selfVars = ref<any>({});

  const { makeRequest, chartData, drillStack, renderDrillStack } = useRequest(
    props,
    { emit },
    {
      params,
      onSuccess: options?.onSuccess,
      showLoading: options?.showLoading,
    },
  );

  const formatterMap = computed(() => {
    const basicMap = [...(props.config.dimensions || []), ...(props.config.measures || [])].reduce(
      (map, item) => {
        map[item.displayName || item.fieldName] = item.formatter;
        return map;
      },
      {},
    );
    // 如果存在透视，长表转为宽表，最终渲染的指标发生了改变，需要调整其格式化方式
    if (props.config.pivots?.length) {
      const newMeasures = chartData.value.columns.slice(1);
      newMeasures.forEach((name) => {
        basicMap[name] =
          basicMap[props.config.measures[0]?.displayName || props.config.measures[0]?.fieldName];
      });
    }
    return basicMap;
  });

  const componentType = computed(() => {
    return parseComponentType(props.config.componentType).base;
  });

  const preset = computed(() => {
    return parseComponentType(props.config.componentType).preset;
  });

  const handleBreadCrumbClick = (index) => {
    drillStack.value = drillStack.value.slice(0, index);
    makeRequest();
  };

  const dispatchDrill = (value) => {
    if (drillStack.value.length + 1 >= props.config.drillList?.length) {
      return;
    }
    const target = props.config?.drillList?.[drillStack.value.length];
    if (!target) return;
    drillStack.value.push({
      id: target.id,
      label: target.fieldName,
      // 对于图表来说可以通过e.name获取到点击的值，对于表格来说，只能获取当行，具体的值需要根据当前的配置获取
      value: value.name || value.data?.name || value?.[target.fieldName] || value,
    });
    makeRequest();
  };

  const dispatchDetail = (row, value) => {
    selfVars.value = {
      ...(componentType.value === "BiTable" ? row : {}),
      value: row.name || row.data?.name || value,
    };
    detailVisible.value = true;
  };

  const renderDrill = () => {
    return (
      <>
        {!!renderDrillStack.value.length && (
          <kui-breadcrumb class={"bi-view-breadcrumb"} separatorIcon={ArrowRight}>
            {renderDrillStack.value.map((i, index) => (
              <kui-breadcrumb-item>
                <span
                  class={[
                    "bi-view-breadcrumb-span",
                    index === renderDrillStack.value.length - 1 && "current",
                  ]}
                  onClick={() => handleBreadCrumbClick(index)}
                >
                  {i.label}
                </span>
              </kui-breadcrumb-item>
            ))}
          </kui-breadcrumb>
        )}
      </>
    );
  };

  const renderDetailDialog = () => {
    if (!props.config.dialog?.enable) return null;
    return (
      <kui-dialog
        v-model={detailVisible.value}
        title={props.config.dialog.title}
        show-footer={false}
        destroy-on-close={true}
        width={props.config.dialog.width || "50%"}
      >
        <BiView
          isNest={true}
          config={props.config.dialog.config}
          isDesign={props.isDesign}
          id={`${props.id}_detail`}
          selfVars={selfVars.value}
          style="height: 300px; width: 100%"
        />
      </kui-dialog>
    );
  };

  expose({
    makeRequest,
    chartData,
  });

  return {
    data: chartData,
    params,
    drillStack,
    componentType,
    preset,
    formatterMap,
    makeRequest,
    renderDrill,
    renderDetailDialog,
    dispatchDrill,
    dispatchDetail,
  };
}
