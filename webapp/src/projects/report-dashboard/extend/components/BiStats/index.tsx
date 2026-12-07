import { defineComponent, computed } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { Tooltip } from "@szkingdom.koca/ui";
import { useBiProvider } from "@/projects/report-dashboard/utils/useBiProvider";
import { formatCell, formatStyle } from "@/projects/report-dashboard/utils";
import { useRenderIcon } from "@/projects/report-dashboard/utils/useRenderIcon";
import { useGrid } from "@/projects/report-dashboard/utils/useGrid";
import { useTheme } from "@/projects/report-dashboard/utils/useTheme";
import { emitSearch } from "@/projects/report-dashboard/utils/useEvents";
import { biComponentProps } from "../../../utils/commonProps";
import LinkText from "../../../components/link-text";
import "./index.scss";

export default defineComponent({
  name: "BiStats",
  directives: { Tooltip },
  props: biComponentProps,
  setup(props, { emit, expose }) {
    const { t } = useI18n();
    const { data, params, formatterMap } = useBiProvider(props, { emit, expose });
    const { renderIcon } = useRenderIcon();
    const { getColorConfig } = useTheme();
    const { containerStyle, gridStyle, getCardStyle } = useGrid(
      props,
      computed(() => data.value.rows?.length || 0),
    );

    const triggerLink = (item) => {
      Object.keys(props.config.controls || {}).forEach((nodeId) => {
        const fieldId = props.config.controls[nodeId];
        const dimension = data.value.columns[0];
        emitSearch(nodeId, [
          {
            id: fieldId,
            value: item[dimension],
            label: dimension,
            operator: "equal",
            type: "LITERAL",
          },
        ]);
      });
    };

    return () => {
      const colors = getColorConfig(props.config.colors);
      const showDimension = props.config.showDimension ?? true;
      const showMeasure = props.config.showMeasure ?? true;
      const enableIcon = props.config.enableIcon ?? false;
      const iconSize = props.config.iconSize ?? 40;
      const measures = (data.value?.columns || []).slice(1);

      if (!data.value?.rows?.length) {
        return (
          <div class="bi-stats" style={containerStyle.value}>
            <span class="bi-stats-empty-text">
              {props.config.defaultVal || t("reportDashboard.designerLayout.noData")}
            </span>
          </div>
        );
      }

      return (
        <div class="bi-stats" style={containerStyle.value}>
          <div style={gridStyle.value}>
            {(data.value.rows || []).map((item, index) => {
              const IconComp: any = enableIcon
                ? renderIcon(props.config.icons?.[index], props.config)
                : null;

              const itemStyle = getCardStyle(index, colors);

              return (
                <div class="bi-stats-item" style={itemStyle} onClick={() => triggerLink(item)}>
                  <div
                    class="bi-stats-item-left"
                    style={{
                      width: enableIcon ? `${iconSize}px` : "0px",
                      marginRight: enableIcon ? `12px` : "0px",
                      color: props.config.icons?.[index]?.color,
                    }}
                  >
                    {enableIcon && !!IconComp && <IconComp />}
                  </div>
                  <div
                    class="bi-stats-item-right"
                    style={{ width: enableIcon ? `calc(100% - ${iconSize + 12}px)` : "100%" }}
                  >
                    {!!showDimension && (
                      <LinkText
                        class="bi-stats-item-dimension"
                        config={props.config}
                        isDesign={props.isDesign}
                        id="statsDimension"
                        style={formatStyle(props.config.dimensionStyle)}
                      >
                        {item[data.value.columns[0]]}
                      </LinkText>
                    )}
                    <div class="bi-stats-item-measure-list">
                      {measures.map((measure, index) => {
                        const val = formatCell(
                          formatterMap.value[measure],
                          item[data.value.columns?.[index + 1]] ?? (props.config.defaultVal || ""),
                        );
                        return (
                          <div
                            class="bi-stats-item-measure"
                            style={{ width: `${100 / measures.length}%` }}
                          >
                            {!!showMeasure && (
                              <span style={formatStyle(props.config.measureStyle)}>{measure}</span>
                            )}
                            <span
                              key={`${measure}-${index}`}
                              class="bi-stats-item-value"
                              v-tooltip={{ content: `${val}` }}
                              style={formatStyle(props.config.measureValueStyle)}
                            >
                              {val}
                            </span>
                          </div>
                        );
                      })}
                    </div>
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
