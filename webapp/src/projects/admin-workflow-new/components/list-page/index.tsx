import { defineComponent } from "vue";
import listItem from "./listItem";
import { emptySvg } from "../../assets/icons";
import "./index.scss";
import { props, emits } from "./props";
import { omit } from "lodash-es";
import { useSelection } from "./useSelection";
import { useExpand } from "./hooks/useExpand";
import { LIST_PAGE_INJECTION_KEY } from "./token";
import { toReactive } from "@vueuse/core";
import { isFunction } from "lodash-es";
export default defineComponent({
  name: "ListPage",
  components: { listItem },
  props: props,
  emits: emits,
  setup(props, { attrs, slots, emit, expose }) {
    const instance = getCurrentInstance()!;
    provide(LIST_PAGE_INJECTION_KEY, instance);
    const { $http } = getCurrentInstance()?.proxy!;
    const { handleExpand, clearExpand, expandedRows } = useExpand(props, { emit });
    const showFullSearchForm = ref(true);
    const searchInputValue = ref("");
    const listData = ref([]);
    const total = ref(0);
    const pagiProp = reactive({
      total: 0,
      pageSize: 10,
      pageNum: 1,
      layout: "prev, pager, next, sizes, total",
    });

    const formPropBtns = [
      {
        key: "reset",
        type: "default",
        text: "重置",
        icon: null,
      },
      {
        key: "collapsed",
        type: "default",
        text: "更多搜索",
      },
    ];

    const {
      selectable,
      isSelected,
      handleRowSelectedChange,
      isAllSelected,
      toggleAllSelection,
      selectionList,
      clearSelection,
      getSelection,
    } = useSelection(
      toReactive({
        ...props,
        data: listData,
      }),
      { emit },
    );

    const store = toReactive({
      isSelected,
      ...props,
      data: listData.value,
    });
    instance.store = store;

    watch(
      () => listData.value,
      () => {
        emit("update:list-data", listData.value);
      },
    );

    watch(
      () => props.formProp?.defaultSearch,
      (val) => {
        if (val) {
          showFullSearchForm.value = false;
        } else {
          showFullSearchForm.value = true;
        }
      },
      {
        immediate: true,
      },
    );

    function currentChange(val) {
      pagiProp.pageNum = val;
      const { pageNum, pageSize } = pagiProp;
      queryPage(pageNum, pageSize);
      emit("current-change", pageNum, pageSize);
    }

    function sizeChange(val) {
      pagiProp.pageSize = val;
      const { pageNum, pageSize } = pagiProp;
      queryPage(pageNum, pageSize);
      emit("size-change", pageNum, pageSize);
    }

    function loadData(data, total, pageNum, pageSize) {
      listData.value = data;
      pagiProp.total = total;
      pagiProp.pageNum = pageNum;
      pagiProp.pageSize = pageSize;
    }

    async function queryPage(pageNum = 1, pageSize?) {
      // 重置选择
      clearSelection();
      // 重置展开
      clearExpand();
      pageSize = pageSize ?? pagiProp.pageSize;
      const params = {
        pageNum,
        pageSize,
        ...props.queryParams,
      };
      if (props.formProp?.defaultSearch && !showFullSearchForm.value) {
        params[props.formProp.defaultSearch] = searchInputValue.value;
      }
      if (typeof props.beforeQuery === "function") {
        props.beforeQuery?.(params);
      }
      let { data, total: _total } = await $http.post(props.queryUrl, params);
      if (isFunction(props.transData)) {
        data = props.transData(data);
      }
      loadData(data, _total, pageNum, pageSize);
      total.value = _total;
    }

    function handleQuery() {
      queryPage();
      emit("query");
    }

    function keydown(e) {
      if (e.key === "Enter") {
        handleQuery();
      }
    }

    function handleCommand(btn) {
      btn.click?.();
    }

    function getRowKey(row, ind) {
      return row[props.rowKey] ?? ind;
    }

    onMounted(() => {
      props.autoQuery && queryPage();
    });

    expose({
      total,
      loadData,
      queryPage,
      pageSize: ref(pagiProp.pageSize),
      getSelection,
    });

    const renderToolbar = () => {
      if (!props.btns?.length && !slots.toolbarRight) return null;
      return (
        <div class="list-toolbar">
          <div class="list-toolbar-left">
            {props.btns.map((btn) => {
              if (btn.isDropdown) {
                const dropdownList = btn.items.map((item) => {
                  return {
                    ...omit(item, ["text"]),
                    label: item.text,
                    value: item,
                  };
                });
                return (
                  <kui-dropdown
                    items={dropdownList}
                    onCommand={handleCommand}
                    popper-class="list-page-popper"
                  >
                    {{
                      default: () => (
                        <kui-button
                          icon="kui-icon-arrow-down"
                          icon-float="right"
                          {...omit(btn, ["isDropdown", "click", "items"])}
                        ></kui-button>
                      ),
                    }}
                  </kui-dropdown>
                );
              } else {
                return (
                  <kui-button
                    {...omit(btn, ["click"])}
                    onClick={() => {
                      btn.click();
                    }}
                  ></kui-button>
                );
              }
            })}
          </div>
          {slots.toolbarRight ? <div class="list-toolbar-right">{slots.toolbarRight()}</div> : null}
        </div>
      );
    };

    const renderPageHeader = () => (
      <div class="list-page-header">
        {selectable.value ? (
          <div class="list-page-header-checkbox">
            <kui-checkbox
              modelValue={isAllSelected.value}
              onUpdate:modelValue={toggleAllSelection}
              indeterminate={selectionList.value.length !== 0 && !isAllSelected.value}
            ></kui-checkbox>
          </div>
        ) : null}

        {slots.headerTitle || props.headerTitle ? (
          <div class="list-page-header-title">
            {slots.headerTitle ? slots.headerTitle() : props.headerTitle}
          </div>
        ) : null}
        {props.formProp?.defaultSearch && renderDefaultSearch()}
      </div>
    );

    const renderPagination = () => (
      <div class="list-page-footer">
        <kui-pagination
          {...pagiProp}
          onCurrentChange={currentChange}
          onSizeChange={sizeChange}
        ></kui-pagination>
      </div>
    );

    const renderList = () => {
      return (
        <div class="k-list">
          <kui-scrollbar>
            {listData.value.map((item, ind) => {
              const rowKey = getRowKey(item, ind);
              return (
                <listItem
                  class={[expandedRows.value.has(rowKey) ? "is-expanded" : ""]}
                  data={item}
                  items={props.items}
                  key={rowKey}
                  row-key={rowKey}
                  selectable={selectable.value}
                  onRow-selected-change={handleRowSelectedChange}
                  onClick-title={(data) => emit("click-title", data)}
                  onExpand={handleExpand}
                  v-slots={slots}
                />
              );
            })}
          </kui-scrollbar>
        </div>
      );
    };

    const renderEmpty = () => (
      <div class="k-list k-empty">
        <kui-svg-icon data={emptySvg} original={true} width={68} height={68}></kui-svg-icon>
        <span>无数据</span>
      </div>
    );

    const toggleSearchForm = () => {
      showFullSearchForm.value = !showFullSearchForm.value;
    };

    const renderDefaultSearch = () => {
      const searchItem = props.formProp?.items.find(
        (item) => item.prop === props.formProp.defaultSearch,
      );

      return (
        <div class="ml-16px">
          <kui-input
            width="240px"
            suffix-icon="kui-icon-search"
            {...searchItem.moldProps}
            disabled={showFullSearchForm.value}
            v-model={searchInputValue.value}
            onKeydown={keydown}
          />
          <kui-button
            icon="kui-icon-filter"
            class="ml-10px"
            type=""
            outline
            onClick={toggleSearchForm}
          ></kui-button>
        </div>
      );
    };

    return () => (
      <div class="list-page-layout">
        <div class="list-main">
          {renderToolbar()}
          {props.showPageHeader ? renderPageHeader() : null}
          {props.formProp && showFullSearchForm.value ? (
            <kui-form-page
              class="list-form-page"
              reset-num={1}
              btns={formPropBtns}
              {...(props.formProp || {})}
              onQuery={handleQuery}
            ></kui-form-page>
          ) : null}
          {listData.value.length ? renderList() : renderEmpty()}
          {listData.value.length ? <div class="list-footer">{renderPagination()}</div> : null}
        </div>
      </div>
    );
  },
});
