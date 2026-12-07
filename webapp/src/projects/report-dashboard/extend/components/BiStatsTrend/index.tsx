import { defineComponent, computed, nextTick, ref } from "vue";
import Color from "color";
import { Tooltip } from "@szkingdom.koca/ui";
import { echarts } from "@szkingdom.koca/charts";
import { useBiProvider } from "@/projects/report-dashboard/utils/useBiProvider";
import { formatCell, formatStyleWithBg } from "@/projects/report-dashboard/utils";
import { useGrid } from "@/projects/report-dashboard/utils/useGrid";
import { useECharts } from "../BiChart/useEcharts";
import { useRenderIcon } from "@/projects/report-dashboard/utils/useRenderIcon";
import { useTheme } from "@/projects/report-dashboard/utils/useTheme";
import { biComponentProps } from "../../../utils/commonProps";
import LinkText from "../../../components/link-text";
import BaseChart from "../BiChart/base-chart";
import "./index.scss";

const getChartColorByBg = (backgroundColor: string) => {
  if (!backgroundColor) return undefined;
  return Color(backgroundColor).darken(0.3).string();
};

export default defineComponent({
  name: "BiStatsTrend",
  directives: { Tooltip },
  props: biComponentProps,
  setup(props, { emit, expose }) {
    const chartInstances = ref<any>([]);
    const highlightedValues = ref<Record<string, any>>({});
    const { renderIcon } = useRenderIcon();
    const { getColorConfig } = useTheme();
    const { data, formatterMap } = useBiProvider(
      props,
      { emit, expose },
      {
        onSuccess: () => {
          nextTick(() => {
            // 等待所有图表实例创建完成后再建立联动
            echarts.connect(chartInstances.value.map((i: any) => i.chart?.chart).filter(Boolean));
          });
        },
      },
    );
    const { layoutConfig, containerStyle, gridStyle, getCardStyle } = useGrid(
      props,
      computed(() => props.config.measures?.length || 0),
    );
    const { afterConfig } = useECharts();

    const chartProps = computed(() => {
      return {
        componentType:
          props.config.chartType?.indexOf("KuiVeLine") > -1 ? "KuiVeLine" : "KuiVeHistogram",
        settings: props.config.chartType === "KuiVeLine|area" ? { area: true } : {},
      };
    });


    const handleHighlight = (measure: string, params: any) => {
      const v = data.value.rows[params.batch[0].dataIndex][measure];
      highlightedValues.value[measure] = formatCell(formatterMap.value[measure], v);
    };

    const handleDownplay = (measure: string) => {
      delete highlightedValues.value[measure];
    };

    const getLabelHeight = (o: any) => {
      const { fontSize, lineHeight } = o || {};
      if (lineHeight) {
        return lineHeight;
      } else if (fontSize) {
        return fontSize * 1.5;
      } else {
        return 18;
      }
    };

    return () => {
      const enableIcon = props.config.enableIcon ?? false;
      const measures = (data.value?.columns || []).slice(1);
      const iconSize = props.config.iconSize ?? 40;
      const colors = getColorConfig(props.config.colors);
      const colNum = layoutConfig.value.colNum;
      const chartWidth = props.width / colNum - 12;
      const chartHeight =
        layoutConfig.value.minHeight -
        getLabelHeight(props.config.measureStyle) -
        getLabelHeight(props.config.measureValueStyle) -
        6;

      return (
        <div class="bi-statstrend" style={containerStyle.value}>
          <div style={gridStyle.value}>
            {measures.map((measure, index) => {
              const chartData = {
                ...data.value,
                columns: [data.value?.columns?.[0], measure],
              };
              const defaultVal = formatCell(
                formatterMap.value[measure],
                chartData.rows[chartData.rows.length - 1]?.[measure],
              );
              const displayVal = highlightedValues.value[measure] || defaultVal;
              const cardStyle = getCardStyle(index, colors);
              const bgColor = props.config.divider === "background" ? colors?.[index] : "#fff";
              const chartColor =
                props.config.divider === "background"
                  ? getChartColorByBg(bgColor)
                  : colors?.[index];
              const IconComp: any = enableIcon
                ? renderIcon(props.config.icons?.[index], props.config)
                : null;

              return (
                <div class="bi-statstrend-item" style={cardStyle}>
                  <div class="bi-statstrend-item-wrapper">
                    <div class="bi-statstrend-item-top">
                      <div
                        class="bi-stats-item-top-left"
                        style={{
                          width: enableIcon ? `${iconSize}px` : "0px",
                          marginRight: enableIcon ? `12px` : "0px",
                          color: props.config.icons?.[index]?.color,
                        }}
                      >
                        {enableIcon && !!IconComp && <IconComp />}
                      </div>
                      <div class="bi-statstrend-item-top-right">
                        <LinkText
                          class="bi-statstrend-item-measure"
                          config={props.config}
                          isDesign={props.isDesign}
                          id="statsDimension"
                          style={formatStyleWithBg(props.config.measureStyle, bgColor)}
                        >
                          {measure || "-"}
                        </LinkText>
                        <div
                          key={`${measure}-${index}`}
                          class="bi-statstrend-item-value"
                          v-tooltip={{ content: displayVal }}
                          style={formatStyleWithBg(props.config.measureValueStyle, bgColor)}
                        >
                          {displayVal || "-"}
                        </div>
                      </div>
                    </div>
                    <BaseChart
                      class="bi-statstrend-item-chart"
                      ref={(el) => {
                        if (el) chartInstances.value[index] = el;
                      }}
                      width={`${chartWidth}px`}
                      height={`${chartHeight}px`}
                      {...chartProps.value}
                      data={chartData}
                      afterConfig={(c) => {
                        return afterConfig(c, {
                          componentType: chartProps.value.componentType,
                          width: chartWidth,
                          height: chartHeight,
                          chartConfig: props.config,
                          isMini: true,
                          color: chartColor,
                        });
                      }}
                      onHighlight={(params) => handleHighlight(measure, params)}
                      onDownplay={() => handleDownplay(measure)}
                    />
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      );
    };
  },
});
