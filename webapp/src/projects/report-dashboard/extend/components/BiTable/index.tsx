import { defineComponent, computed, ref } from "vue";
import { useBiProvider } from "../../../utils/useBiProvider";
import { passProps, formatCell } from "@/projects/report-dashboard/utils";
import { biComponentProps } from "../../../utils/commonProps";
import "./index.scss";

export default defineComponent({
  name: "BiTable",
  props: biComponentProps,
  setup(props, { emit, slots, expose }) {
    const currentPage = ref(1);
    const {
      data,
      dispatchDrill,
      renderDrill,
      dispatchDetail,
      renderDetailDialog,
      drillStack,
      formatterMap,
    } = useBiProvider(props, {
      emit,
      expose,
    });

    const filterHandler = (value: string, row: any, column: any) => {
      return row[column["property"]] === value;
    };

    const items = computed(() => {
      const dimensionsSet = new Set(
        [...(props.config.dimensions || []), ...(props.config.drillList || [])].map(
          (i) => i.fieldName,
        ),
      );
      const fallbackItems = (data.value.columns || []).map((i) => ({ label: i, prop: i }));
      const items = (props.config.items || fallbackItems).map((i) => {
        const target = {
          headerAlign: dimensionsSet.has(i.label) ? "left" : "right",
          align: dimensionsSet.has(i.label) ? "left" : "right",
          formatter: (_row, column, value) => {
            if (column.prop in formatterMap.value) {
              return formatCell(formatterMap.value[column.prop], value);
            }
            return value;
          },
          ...i,
        };
        if (i.filterable) {
          const existSet = new Set();
          const filters: any[] = [];
          for (const val of data.value.rows || []) {
            if (existSet.has(val[i.prop])) {
              continue;
            }
            existSet.add(val[i.prop]);
            filters.push({
              text: val[i.prop],
              value: val[i.prop],
            });
          }
          target.filterable = true;
          target.filters = filters;
          target.filterMethod = filterHandler;
        }
        if (i.prop === props.config?.dialog?.tableColumn) {
          target.renderCell = (row, value) => {
            return (
              <kui-link type="primary" onClick={() => dispatchDetail(row, value)}>
                {value}
              </kui-link>
            );
          };
        }
        return target;
      });

      // 实现索引列，但是KOCA-UI的 type index不支持插槽
      if (props.config.showIndex) {
        items.unshift({
          prop: "FAKE_INDEX",
          width: 50,
        });
      }

      return items;
    });

    const total = computed(() => {
      return data.value.rows?.length || 0;
    });

    const pageSize = computed(() => {
      return props.config.pagi?.pageSize || 10;
    });

    const shouldShowPagi = computed(() => {
      return props.config.pagi?.enable && total.value > pageSize.value;
    });

    // 前端分页
    const renderTableData = computed(() => {
      if (!shouldShowPagi.value) {
        return data.value.rows || [];
      }
      const start = (currentPage.value - 1) * pageSize.value;
      return (data.value.rows || []).slice(start, start + pageSize.value);
    });

    const handleTableRowClick = (row, _, _e) => {
      dispatchDrill(row);
    };

    const handleTableSortChange = (arg) => {
      const target = [...(props.config.dimensions || []), ...(props.config.measures || [])].find(
        (i) => i.fieldName === arg.prop,
      );
      if (!arg.order) {
        delete target.sort;
      } else if (arg.order === "ascending") {
        target.sort = "ASC";
      } else {
        target.sort = "DESC";
      }
    };

    return () => {
      const rest = passProps(props.config, ["pagi"]);
      const tableHeight = props.height - (shouldShowPagi.value || drillStack.value.length ? 30 : 6);
      const pagiLayout = props.config.pagi?.layout || "prev, pager, next";
      return (
        <div
          class={["bi-table-wrapper", !!drillStack.value.length && "with-drill"]}
          style={{ height: `${props.height}px`, width: `${props.width}px`, paddingTop: "6px" }}
        >
          <kui-table
            class="bi-table"
            height={tableHeight}
            {...rest}
            data={renderTableData.value}
            items={items.value}
            onRowClick={handleTableRowClick}
            onSortChange={handleTableSortChange}
            v-slots={{
              ...slots,
              FAKE_INDEX({ $index }) {
                if ($index <= 2) {
                  return <div class={`fake-index fake-index-${$index + 1}`}></div>;
                }
                return <div>{$index + 1}</div>;
              },
            }}
          />
          {shouldShowPagi.value && (
            <kui-pagination
              size="small"
              layout={pagiLayout}
              total={total.value}
              {...(props.config.pagi || {})}
              v-model:current-page={currentPage.value}
            />
          )}
          {renderDrill()}
          {renderDetailDialog()}
        </div>
      );
    };
  },
});
