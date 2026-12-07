import { defineComponent, ref } from "vue";
import { useBiProvider } from "../../../utils/useBiProvider";
import { useEChartsClick } from "../../../utils/useEChartsClick";
import { useAnchorRedirect } from "../../../utils/useAnchorRedirect";
import { emitSearch } from "../../../utils/useEvents";
import { useECharts } from "./useEcharts";
import { getGeoValueByName } from "../../../utils";
import { biComponentProps } from "../../../utils/commonProps";
import BaseChart from "./base-chart";

export default defineComponent({
  name: "BiChart",
  props: biComponentProps,
  emits: ["update:loading", "setParams"],
  setup(props, { emit, expose }) {
    const chartSettings = ref<any>({});
    const {
      renderDrill,
      dispatchDrill,
      renderDetailDialog,
      dispatchDetail,
      data,
      drillStack,
      componentType,
      preset,
    } = useBiProvider(
      props,
      { emit, expose },
      {
        onSuccess: () => {
          setChartSettings();
        },
      },
    );
    const { handleRedirect } = useAnchorRedirect(props.config, props.isDesign);
    const { handleChartClick, renderDropdown } = useEChartsClick(props.config, {
      dispatchDrill,
      dispatchRedirect: (e) => {
        const possibleRow =
          data.value.rows.find((i) => i.__biRowId === e.__biRowId || e.data?.__biRowId) ||
          data.value.rows[e.dataIndex] ||
          {};
        return handleRedirect("chart", possibleRow);
      },
      dispatchConnect: (e) => {
        const possibleRow =
          data.value.rows.find((i) => i.__biRowId === e.__biRowId || e.data?.__biRowId) ||
          data.value.rows[e.dataIndex] ||
          {};
        Object.keys(props.config.controls || {}).forEach((nodeId) => {
          const fieldId = props.config.controls[nodeId];
          const label = data.value.fieldsMap[fieldId];
          emitSearch(nodeId, [
            {
              id: fieldId,
              value: possibleRow[label],
              label: label,
              operator: "equal",
              type: "LITERAL",
            },
          ]);
        });
      },
      dispatchDetail,
    });
    const { afterConfig } = useECharts();

    const setChartSettings = () => {
      const fieldId2Label = (id) => data.value.fieldsMap?.[id];
      const getStackValue = () => {
        if (data.value.isPivot) {
          return data.value.columns.slice(1);
        }
        return (props.config.measures || []).map((i) => fieldId2Label(i.id));
      };
      chartSettings.value = {};
      if (
        ["KuiVeHistogram", "KuiVeBar"].includes(componentType.value) &&
        preset.value === "stack"
      ) {
        // 不支持分组堆叠，直接堆叠所有指标
        chartSettings.value = {
          stack: { all: getStackValue() },
        };
      } else if (componentType.value === "KuiVePie" && preset.value === "rose") {
        chartSettings.value = {
          roseType: "radius",
        };
      } else if (componentType.value === "KuiVeLine" && preset.value === "area") {
        chartSettings.value = {
          area: true,
        };
      } else if (componentType.value === "KuiVeLine" && preset.value === "stackArea") {
        chartSettings.value = {
          stack: { all: getStackValue() },
          area: true,
        };
      } else if (componentType.value === "KuiVeLine" && preset.value === "percentStackArea") {
        chartSettings.value = {
          area: true,
        };
      } else if (componentType.value === "KuiVeHistogram" && preset.value === "combine") {
        chartSettings.value = {
          showLine: (props.config.measures || [])
            .filter((i) => i.isLine)
            .map((i) => fieldId2Label(i.id))
            .filter(Boolean),
          axisSite: {
            right: (props.config.measures || [])
              .filter((i) => i.isRight)
              .map((i) => fieldId2Label(i.id))
              .filter(Boolean),
          },
        };
      } else if (componentType.value === "KuiVeMap") {
        chartSettings.value = {
          is3D: !!props.config.is3D,
          position: String(props.config?.series?.position || "china"),
          mapURLProfix: `${location.origin}${window.__PRODUCTION__KOCA__CONF__.BI_CONFIG.publicPrefix}/echarts-map-offline/`,
        };
        // 如果下钻，需要调整position参数
        if (drillStack.value.length) {
          const name = drillStack.value[drillStack.value.length - 1].value;
          chartSettings.value.position = getGeoValueByName(name);
        }
      } else if (componentType.value === "KuiVeSankey") {
        chartSettings.value = {
          links: JSON.parse(props.config.links?.data || "[]"),
        };
      }
    };
    setChartSettings();

    const handleAfterConfig = (echartsConf) => {
      const getFinalConfig =
        typeof props.config?.afterConfig === "function" ? props.config.afterConfig : (a) => a;
      return getFinalConfig(
        afterConfig(echartsConf, {
          componentType: componentType.value,
          preset: preset.value,
          width: props.width,
          height: props.height,
          chartConfig: props.config,
        }),
      );
    };

    return () => {
      return (
        <div class={[!!drillStack.value.length && "with-drill"]}>
          <BaseChart
            componentType={componentType.value}
            data={data.value}
            width={`${props.width}px`}
            height={`${props.height - (!!drillStack.value.length ? 16 : 0)}px`}
            settings={chartSettings.value}
            afterConfig={handleAfterConfig}
            onClick={handleChartClick}
          />
          {renderDrill()}
          {renderDropdown()}
          {renderDetailDialog()}
        </div>
      );
    };
  },
});
