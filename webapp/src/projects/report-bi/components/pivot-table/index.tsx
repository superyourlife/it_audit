import { defineComponent, ref, computed, getCurrentInstance } from "vue";
import { merge } from "lodash-es";
import { useI18n } from "vue-i18n";
import { PivotTable } from "@visactor/vue-vtable";
import {
  downloadCsv,
  downloadExcel,
  exportVTableToCsv,
  exportVTableToExcel,
} from "@visactor/vtable-export";
import apiList from "/@/projects/report-bi/api";
import { formatCell, createStyle, defaultRowHeight, kocaTheme } from "/@/projects/report-bi/utils";
import { useRedirect } from "/@/projects/report-base/redirect";
import useTable from "./useTable";
import PickFields from "../pick-fields";
import Toolbar from "../table-toolbar";

export default defineComponent({
  name: "pivot-table-wrapper",
  props: {
    state: {
      type: Object,
      default: () => {},
    },
    isDesign: {
      type: Boolean,
      default: false,
    },
    showToolbar: {
      type: Boolean,
      default: true,
    },
  },
  setup(props, { expose }) {
    const t: any = inject("t") || useI18n().t;
    const tableRef = ref<any>();
    const { $http } = getCurrentInstance()?.proxy as any;
    const total = ref(0);
    const currentPage = ref(1);
    const options = ref<any>({
      rowTree: [],
      columnTree: [],
      records: [],
    });
    const loading = ref(false);
    const { createRedirectUrl, processParams } = useRedirect();
    let lastSearchForm: any = {};
    const refresh = (tableFilterList?) => getData(lastSearchForm, tableFilterList);

    const {
      onDropdownMenuClick,
      dropDownMenuHighlight,
      fieldPickerVisible,
      onPick,
      getDropDownMenu,
      getContextMenu,
      pivotSortState,
    } = useTable(props, {
      refresh,
      tableRef,
    });

    // 能展示table请求数据的条件
    const canShowTable = computed(() => {
      return (
        props.state.dataset?.id &&
        (options.value.rowTree?.length > 0 ||
          options.value.columnTree?.length > 0 ||
          options.value.records?.length > 0) &&
        options.value.corner
      );
    });

    const getData = async (filterForm = {}, tableFilterList = []) => {
      try {
        loading.value = true;
        const settings = props.state?.settings || {};
        const formMeta = JSON.parse(props.state.filterForm || "{}")?.__formMeta || {};
        const formatConfig = [
          ...(props.state?.rows || []),
          ...(props.state?.columns || []),
          ...(props.state?.measureList || []),
        ].reduce((m, item) => {
          m[item.id] = item.formatter;
          return m;
        }, {});
        const conditionConfigMap = (settings.conditionRules || []).reduce((m, i) => {
          m[i.id] = i.rules;
          return m;
        }, {});
        const redirectMap = (settings.redirectRules || []).reduce((m, i) => {
          m[i.id] = i;
          return m;
        }, {});
        const pagiEnable = !!settings?.pagination?.enable;
        const extraParams =
          pagiEnable && settings.pagination?.paginateByParams
            ? [
                { fieldId: settings.pagination.filedCurrentPage, value: currentPage.value },
                {
                  fieldId: settings.pagination.fieldPageSize,
                  value: settings.pagination?.pageSize || 10000,
                },
              ]
            : [];
        const virtualMap = (props.state.measureList || [])
          .filter((i) => i.isVirtual)
          .reduce((map, item) => {
            if (!(item.fieldId in map)) {
              map[item.fieldId] = [];
            }
            map[item.fieldId].push({
              calcType: item.quickCalculation.calcType,
              virtualId: item.id,
            });
            return map;
          }, {});
        const payload = {
          datasetId: props.state.dataset.id,
          rows: (props.state.rows || []).map((i) => ({
            fieldId: i.id,
            sort: i.sort,
          })),
          columns: (props.state.columns || []).map((i) => ({
            fieldId: i.id,
            sort: i.sort,
          })),
          measureList: (props.state.measureList || [])
            .filter((i) => !i.isVirtual)
            .map((i) => {
              return {
                fieldId: i.id,
                summarize: i.summarize || "sum",
                quickCalculation: virtualMap[i.id] || [],
              };
            }),
          params: [
            ...tableFilterList,
            ...Object.keys(filterForm)
              .map((key) => {
                return {
                  fieldId: key,
                  operator: formMeta[key]?.operator,
                  value: filterForm[key],
                  type: formMeta[key]?.type,
                };
              })
              .filter((i) => !!i.fieldId && !!i.value),
            ...extraParams,
          ],
          paginateByParams: pagiEnable ? !!settings.pagination?.paginateByParams : undefined,
          pageNum: pagiEnable ? currentPage.value : undefined,
          pageSize: pagiEnable ? settings.pagination?.pageSize || 10000 : undefined,
        };

        const { data } = await $http!.post(apiList.getPivotData, payload);
        lastSearchForm = filterForm;
        total.value = data.total || 0;
        const hasTotals = settings.totals?.row?.showGrandTotals;
        const hasSubTotals = settings.totals?.row?.showSubTotals;
        const subTotalsDimensions: any =
          props.state.rows?.length >= 2 ? [props.state.rows[props.state.rows.length - 2].id] : [];

        if (hasSubTotals) {
          const dfs = (item) => {
            if (item.dimensionKey === subTotalsDimensions?.[0] && Array.isArray(item.children)) {
              item.children.push({
                dimensionKey: item.children[0].dimensionKey,
                value: settings.totals?.row?.subTotalLabel,
              });
              return;
            }
            (item.children || []).forEach((i) => dfs(i));
          };
          data.rowTree.forEach((i) => dfs(i));
        }
        if (hasTotals) {
          data.rowTree.push({
            dimensionKey: data.rowTree[0].dimensionKey,
            value: settings.totals?.row?.grandTotalLabel,
          });
        }
        const redirectFn = (v, redirectConfig: any) => {
          const { params, type: targetType, targetUrl } = redirectConfig;
          const target = v[0] || v;
          if (targetType === "external") {
            return processParams(targetUrl, params, target);
          }
          const [type, id] = targetUrl.split("_");
          return createRedirectUrl(id, type, { params, target });
        };
        options.value = {
          records: data.data.map((i) => {
            const { quickCalculation = [], ...rest } = i;
            const o = quickCalculation.reduce((m, i) => {
              m[i.virtualId] = i.value;
              return m;
            }, {});
            return {
              ...rest,
              ...o,
            };
          }),
          rows: (props.state.rows || []).map((i) => ({
            dimensionKey: i.id,
            title: i.displayName || i.fieldName,
            headerFormat: formatConfig[i.id] ? (v) => formatCell(formatConfig[i.id], v) : null,
            headerType: redirectMap[i.id] ? "link" : "text",
            templateLink: redirectMap[i.id] ? (v) => redirectFn(v, redirectMap[i.id]) : undefined,
            linkTarget: redirectMap[i.id]?.openType,
            headerStyle: merge({}, settings.rowStyle, {
              underline: i.id in redirectMap,
            }),
            cornerDropDownMenu: getDropDownMenu(i),
            showSortInCorner: true,
          })),
          columns: (props.state.columns || []).map((i) => ({
            dimensionKey: i.id,
            title: i.displayName || i.fieldName,
            headerFormat: formatConfig[i.id] ? (v) => formatCell(formatConfig[i.id], v) : null,
            headerType: redirectMap[i.id] ? "link" : "text",
            templateLink: redirectMap[i.id] ? (v) => redirectFn(v, redirectMap[i.id]) : undefined,
            linkTarget: redirectMap[i.id]?.openType,
            headerStyle: merge({}, settings.colStyle, {
              underline: i.id in redirectMap,
            }),
            dropDownMenu: getDropDownMenu(i),
            cornerDropDownMenu: getDropDownMenu(i),
            showSortInCorner: true,
          })),
          indicators: (props.state.measureList || []).map((i) => ({
            indicatorKey: i.id,
            title: i.displayName || i.fieldName,
            format: formatConfig[i.id] ? (v) => formatCell(formatConfig[i.id], v) : null,
            style: conditionConfigMap[i.id]
              ? (p) =>
                  merge({}, createStyle(p, conditionConfigMap[i.id], settings.bodyStyle || {}), {
                    underline: i.id in redirectMap,
                  })
              : merge({}, settings.bodyStyle || {}, {
                  underline: i.id in redirectMap,
                }),
            cellType: redirectMap[i.id] ? "link" : "text",
            templateLink: redirectMap[i.id] ? (v) => redirectFn(v, redirectMap[i.id]) : undefined,
            linkTarget: redirectMap[i.id]?.openType,
            headerStyle: settings.indicatorsAsCol ? settings.colStyle : settings.rowStyle,
            dropDownMenu: getDropDownMenu(i),
          })),
          corner: {
            titleOnDimension: settings.corner?.titleOnDimension ?? "row",
            headerStyle:
              settings.corner?.titleOnDimension === "row" ? settings.colStyle : settings.rowStyle,
          },
          indicatorsAsCol: settings.indicatorsAsCol ?? true,
          widthMode: settings.widthMode ?? "standard",
          rowTree: data.rowTree,
          columnTree: data.columnTree,
          dataConfig: {
            totals: merge(
              { ...(settings.totals || {}) },
              {
                row: {
                  // 小计行选择的维度，默认选择到倒数第二个维度即可
                  subTotalsDimensions,
                },
              },
            ),
          },
          menu: {
            dropDownMenuHighlight: dropDownMenuHighlight.value,
            contextMenuItems: getContextMenu,
          },
          dragOrder: {
            dragHeaderMode: "all",
          },
          rowSeriesNumber: settings.rowIndex
            ? {
                title: t("reportBi.settingsPane.common.rowIndex"),
                width: "auto",
              }
            : null,
          defaultRowHeight,
          pivotSortState: pivotSortState.value,
          theme: kocaTheme({ border: "border" }),
        };
      } finally {
        loading.value = false;
      }
    };

    const exportData = async (cmd) => {
      const tableInstance = tableRef.value.vTableInstance;
      if (cmd === "excel") {
        await downloadExcel(
          await exportVTableToExcel(tableInstance, { ignoreIcon: true }),
          t("reportBi.designerLayout.pivotExportName"),
        );
      } else if (cmd === "csv") {
        await downloadCsv(
          exportVTableToCsv(tableInstance),
          t("reportBi.designerLayout.pivotExportName"),
        );
      }
    };

    expose({
      getData,
      exportData,
    });

    return () => {
      if (props.isDesign && !canShowTable.value) {
        return (
          <div style="height: 100%" v-loading={loading.value}>
            <kui-empty image />
          </div>
        );
      }
      const pagination = props.state.settings?.pagination || {};
      return (
        <div style="height: 100%;" v-loading={loading.value}>
          {props.showToolbar && (
            <Toolbar
              style={{
                display: props.isDesign ? "none" : "block",
                marginBottom: props.isDesign ? 0 : "12px",
              }}
              onRefresh={refresh}
              onExport={exportData}
            />
          )}
          <PivotTable
            ref={tableRef}
            options={options.value}
            style={{
              height: !!pagination?.enable ? "calc(100% - 32px - 36px)" : "calc(100% - 36px)",
            }}
            onOnDropdownMenuClick={onDropdownMenuClick}
          />
          {!!pagination?.enable && (
            <kui-pagination
              size="small"
              total={total.value}
              pageSize={pagination.pageSize}
              v-model:current-page={currentPage.value}
              onCurrentChange={() => getData(lastSearchForm)}
            />
          )}
          <PickFields v-model={fieldPickerVisible.value} state={props.state} onPick={onPick} />
        </div>
      );
    };
  },
});
