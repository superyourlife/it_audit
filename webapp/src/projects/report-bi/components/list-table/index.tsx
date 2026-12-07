import { defineComponent, ref, getCurrentInstance, computed } from "vue";
import { useI18n } from "vue-i18n";
import { merge } from "lodash-es";
import { ElMessage } from "element-plus";
import { ListTable } from "@visactor/vue-vtable";
import apiList from "/@/projects/report-bi/api";
import {
  formatCell,
  createStyle,
  defaultRowHeight,
  sortFields,
  kocaTheme,
} from "/@/projects/report-bi/utils";
import { useRedirect } from "/@/projects/report-base/redirect";
import useTable from "./useTable";
import PickFields from "../pick-fields";
import Toolbar from "../table-toolbar/index";

export default defineComponent({
  name: "list-table-wrapper",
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
    const { $http } = getCurrentInstance()?.proxy as any;
    const tableRef = ref();
    const total = ref(0);
    const currentPage = ref(1);
    const options = ref<any>({
      columns: [],
      records: [],
    });
    const loading = ref(false);
    const { processParams, createRedirectUrl } = useRedirect();
    // 记录上次表单的参数，供刷新使用
    let lastSearchForm: any = {};
    // 记录上次查询成功的参数，供导出使用
    let lastSearchParams: any = null;
    const refresh = (tableFilterList?) => getData(lastSearchForm, tableFilterList);

    const {
      onDropdownMenuClick,
      dropDownMenuHighlight,
      fieldPickerVisible,
      onPick,
      tableSortState,
      getDropDownMenu,
      getContextMenu,
    } = useTable(props, {
      refresh,
      tableRef,
    });

    // 能展示table请求数据的条件
    const canShowTable = computed(() => {
      return (
        props.state.dataset?.id &&
        (options.value.records?.length > 0 || options.value.columns?.length > 0) &&
        options.value._load
      );
    });

    const getData = async (filterForm = {}, tableFilterList = []) => {
      try {
        loading.value = true;
        const settings = props.state?.settings || {};
        const formMeta = JSON.parse(props.state.filterForm || "{}")?.__formMeta || {};
        const { columns, rightFrozenColCount, frozenColCount } = sortFields(props.state.columns);
        const formatConfig = [...columns].reduce((m, item) => {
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

        const payload = {
          datasetId: props.state.dataset.id,
          columns: columns.map((i) => ({
            fieldId: i.id,
            sort: i.sort,
          })),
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
        const { data } = await $http!.post(apiList.getAdhocData, payload);
        lastSearchParams = payload;
        lastSearchForm = filterForm;
        const redirectFn = (v, redirectConfig: any) => {
          const { params, type: targetType, targetUrl } = redirectConfig;
          const target = v[0] || v;
          if (targetType === "external") {
            return processParams(targetUrl, params, target);
          }
          const [type, id] = targetUrl.split("_");
          return createRedirectUrl(id, type, { params, target });
        };
        total.value = data.total;
        options.value = {
          _load: true,
          records: data.rows.map((row) => {
            return data.fields.reduce((m, i, j) => {
              m[i.id] = row[j];
              return m;
            }, {});
          }),
          columns: columns.map((i) => {
            const bodyStyle = merge(
              { ...(settings.bodyStyle || {}) },
              { underline: i.id in redirectMap },
            );
            if (i.fieldCategory === "METRIC") {
              bodyStyle.textAlign = "right";
            }
            return {
              field: i.id,
              caption: i.displayName || i.fieldName,
              style: conditionConfigMap[i.id]
                ? (p) => createStyle(p, conditionConfigMap[i.id], bodyStyle)
                : bodyStyle,
              headerStyle: settings.colStyle || {},
              fieldFormat: formatConfig[i.id]
                ? (v) => formatCell(formatConfig[i.id], v[i.id])
                : null,
              cellType: redirectMap[i.id] ? "link" : "text",
              templateLink: redirectMap[i.id] ? (v) => redirectFn(v, redirectMap[i.id]) : undefined,
              linkTarget: redirectMap[i.id]?.openType,
              dropDownMenu: getDropDownMenu(i),
              showSort: tableSortState.value.some((j) => j.field === i.id),
            };
          }),
          widthMode: settings.widthMode ?? "standard",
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
          sortState: tableSortState.value,
          multipleSort: true,
          defaultRowHeight,
          frozenColCount: (settings.rowIndex ? 1 : 0) + frozenColCount,
          rightFrozenColCount,
          theme: kocaTheme({ border: "row" }),
          hover: {
            highlightMode: "row",
          },
        };
      } finally {
        loading.value = false;
      }
    };

    const exportData = async (cmd) => {
      if (!lastSearchParams) {
        return ElMessage.error(t("reportBi.views.adHoc.exportError"));
      }
      await $http!.post(
        apiList.exportAdhoc,
        {
          ...lastSearchParams,
          exportType: cmd === "excel" ? "XLSX" : "CSV",
        },
        {
          downloadFile: true,
        },
      );
      ElMessage.success(t("reportBi.views.tableDialog.exportSuccess"));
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
          <ListTable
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
