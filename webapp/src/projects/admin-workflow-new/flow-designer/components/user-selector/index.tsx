/**
 * 组件要求：
 * 1. 控制tabs的显示（控制是否显示最近选择）
 * 2. 支持静态设置tabs
 * 3. 支持后端传入新tabs
 * 4. tabs下的内容支持根据后端返回的设置listType来处理简单类型，也支持前端通过动态组件来处理
 */
import { defineComponent, getCurrentInstance, h, type PropType } from "vue";
import InputButton from "../input-button";
import s from "./index.module.scss";
import apiList from "/@/projects/admin-workflow-new/url.config";
import { useDynamicComponents } from "/@/projects/admin-workflow-new/hooks/useDynamicComponents";
import { LATEST_TAB_NAME } from "./const";
import type { Tab, UserSelectorValueItem } from "./type";
import { uniqBy, debounce, pick } from "lodash-es";
import { Tooltip } from "@szkingdom.koca/ui";
import { useTabs } from "./useTabs";
import { useLatest } from "./useLatest";
import { PAGE_SIZE } from "./const";
import UserList from "./userList";

export default defineComponent({
  name: "UserSelector",
  components: {
    InputButton,
  },
  emits: ["update:modelValue"],
  directives: { Tooltip },
  props: {
    modelValue: {
      type: Array as PropType<UserSelectorValueItem[]>,
      default: () => [],
    },
    // 缓存前缀
    storageKey: {
      type: String,
      default: "",
    },
    // 显示最近选择
    showLatest: {
      type: Boolean,
      default: true,
    },
    // 扩展的tabs
    extendTabs: {
      type: Array as PropType<Tab[]>,
      default: () => [],
    },
    // 最大选择数量
    max: Number,
    // 过滤tabPane的方法
    filterTabPane: Function,
    disabled: {
      type: Boolean,
      default: false,
    },
    multiple: {
      type: Boolean,
      default: true,
    },
  },
  setup(props, { emit, expose, attrs }) {
    const { $http, $message } = getCurrentInstance()?.proxy!;
    const { renderFirstChar } = useDynamicComponents();
    const displayValue = computed(
      () => props.modelValue?.map?.((item) => item.name).join(",") ?? "",
    );
    const dialogVisible = ref(false);
    const userVisible = ref(false);

    const isSearchInputFocus = ref(false);

    const { panes, displayPanes, isMobile, activeTab, activePane, resetActiveTab } = useTabs(props);
    const { getLatestData, setLatestData, updateLatestTabData } = useLatest(props);

    const _moduleValue = ref<UserSelectorValueItem[]>([]);

    const _moduleValueIds = computed(() => _moduleValue.value.map((item) => item.id));

    function getDefaultCheckedKeys(name) {
      return _moduleValue.value.filter((item) => item.groupType === name).map((item) => item.id);
    }

    function getDefaultExpandKeys(name) {
      if (activeTab.value !== name) return [];
      return [tabsData[activeTab.value]?.data?.[0]?.id];
    }

    const handleOpenDialog = () => {
      _moduleValue.value = Array.isArray(props.modelValue) ? props.modelValue : [];
      dialogVisible.value = true;
    };

    async function handleSelectItem(item) {
      const existFlag = _moduleValue.value.findIndex((i) => i.id === item.id);
      if (existFlag === -1) {
        await validateMaxSelectNum([..._moduleValue.value, item]);
        if (props.multiple) {
          _moduleValue.value.push(item);
        } else {
          _moduleValue.value = [item];
        }
      } else {
        _moduleValue.value.splice(existFlag, 1);
      }
    }

    // TODO:: 优化，超过max的时候，不应该让用户选中，目前没有做到
    function handleSelectTreeNode(node, data) {
      const oldCheckedNodes = paneRefs[activeTab.value]?.getCheckedNodes(true, false);
      if (props.multiple) {
        nextTick(async () => {
          const allCheckNode = paneRefs[activeTab.value]?.getCheckedNodes(true, false);
          const tempModelValue = _moduleValue.value.filter(
            (item) => item.groupType !== activeTab.value,
          );
          const newModelValue = [...tempModelValue, ...allCheckNode];
          try {
            await validateMaxSelectNum(newModelValue);
            _moduleValue.value = [...tempModelValue, ...allCheckNode];
          } catch (error) {
            paneRefs[activeTab.value]?.getCheckedNodes(false, true).forEach((node) => {
              paneRefs[activeTab.value]?.setChecked(node.id, false, true);
            });
            nextTick(() => {
              paneRefs[activeTab.value]?.setCheckedNodes(oldCheckedNodes);
            });
            return;
          }
        });
      } else {
        if (data.checkedKeys.includes(node.id)) {
          paneRefs[activeTab.value]?.setCheckedKeys([node.id], true);
          _moduleValue.value = [node];
        } else {
          _moduleValue.value = [];
        }
      }
    }

    const searchObj = reactive({});
    const searchValue = computed({
      get() {
        return searchObj[activeTab.value];
      },
      set(val) {
        searchObj[activeTab.value] = val;
      },
    });

    const currentPages = reactive({});
    const pagiCurrentPage = computed({
      get() {
        return currentPages[activeTab.value];
      },
      set(val) {
        currentPages[activeTab.value] = val;
      },
    });

    const paneRefs = reactive({});
    function getRefs(name, el) {
      paneRefs[name] = el;
    }
    const pagiRefs = reactive({});
    function getPagiRefs(name, el) {
      pagiRefs[name] = el;
    }

    const tabsData = props.showLatest
      ? reactive({
        [LATEST_TAB_NAME]: {
          data: getLatestData(),
        },
      })
      : reactive({});

    async function handleTabChange() {
      if (!tabsData[activeTab.value] && activeTab.value !== LATEST_TAB_NAME) {
        // 请求数据
        getTabData();
      }
    }

    async function getTabData(pageNum = 1) {
      if (
        !activeTab.value ||
        activePane.value?.remote === false ||
        activeTab.value === LATEST_TAB_NAME
      ) {
        return;
      }
      const isTree = activePane.value?.listType === "tree";
      pagiCurrentPage.value = pageNum;
      const params = isTree
        ? {
          groupType: activeTab.value,
        }
        : {
          pageNum,
          pageSize: PAGE_SIZE,
          groupType: activeTab.value,
          name: searchValue.value,
        };
      const { data, total } = await $http?.post(apiList.groupsPage, params);
      tabsData[activeTab.value] = {
        data,
        total: isTree ? 0 : total,
      };
    }

    function handleFilter(val) {
      if (activePane.value?.listType === "tree") {
        // 处理树形结构的搜索
        paneRefs[activeTab.value]?.filter(val);
        return;
      }
      getTabData();
    }

    function filterNodeMethod(value, data) {
      if (!value) return true;
      return data.name?.indexOf(value) !== -1;
    }

    const handleFilterDebounce = debounce(handleFilter, 300);

    async function handleConfirm() {
      // 校验
      await validateMaxSelectNum(_moduleValue.value);
      emit(
        "update:modelValue",
        _moduleValue.value.map((item) => pick(item, ["id", "name", "groupType"])),
      );
      dialogVisible.value = false;
      if (props.showLatest) {
        setLatestData(_moduleValue.value);
        updateLatestTabData(tabsData);
      }
    }

    function validateMaxSelectNum(newModelValue) {
      return new Promise((resolve, reject) => {
        if (props.max && newModelValue.length > props.max) {
          $message.warning(`选中不能超过${props.max}个`);
          reject();
        }
        resolve("");
      });
    }

    function handleDialogClosed() {
      resetActiveTab();
    }

    function isActive(config, item) {
      return (
        [item.groupType, LATEST_TAB_NAME].includes(config.name) &&
        _moduleValueIds.value.includes(item.id)
      );
    }

    const allSelcted = computed({
      get() {
        if (!tabsData[activeTab.value]?.data?.length) return false;
        const res = tabsData[activeTab.value]?.data?.every((item) =>
          _moduleValueIds.value.includes(item.id),
        );
        return res;
      },
      set() { },
    });

    const indeterminate = computed(() => {
      if (allSelcted.value || !tabsData[activeTab.value]?.data?.length) return false;
      const selectedItem = tabsData[activeTab.value]?.data?.find((item) =>
        _moduleValueIds.value.includes(item.id),
      );
      if (selectedItem) return true;
      return false;
    });

    async function handleChangeCheck(val) {
      if (val) {
        const newModuleValue = uniqBy(
          [..._moduleValue.value, ...tabsData[activeTab.value]?.data],
          "id",
        );
        await validateMaxSelectNum(newModuleValue);
        _moduleValue.value = newModuleValue;
      } else {
        _moduleValue.value = _moduleValue.value?.filter(
          (item) => !tabsData[activeTab.value]?.data?.find((i) => i.id === item.id),
        );
      }
    }

    function getItemIcon(item) {
      return panes.value.find((tab) => tab.name === item.groupType)?.itemIcon;
    }

    watch(activeTab, () => {
      getTabData();
    });

    onMounted(() => {
      getTabData();
    });

    expose({
      handleOpenDialog,
    });

    return () => {
      const renderPagePane = (config) => {
        return (
          <>
            {tabsData[activeTab.value]?.data?.map((item) => (
              <div
                class={[
                  s[isMobile ? "select-item-mobile" : "select-item"],
                  isActive(config, item) && s["active-select-item"],
                ]}
                onClick={() => handleSelectItem(item)}
              >
                {!isMobile &&
                  (getItemIcon(item) ? (
                    <kui-svg-icon
                      data={getItemIcon(item)}
                      original
                      width="32px"
                      height="32px"
                      size="32px"
                    />
                  ) : (
                    <kui-avatar autoBgColor size={32}>
                      {item.name[0]}
                    </kui-avatar>
                  ))}
                <div class={s["select-item-info"]}>
                  <span v-tooltip={{ content: item.name }} class={s["select-item-label"]}>
                    {item.name}
                  </span>
                  {item.props?.qualifier ? (
                    <span
                      v-tooltip={{ content: item.props?.qualifier }}
                      class={s["select-item-desc"]}
                    >
                      {item.props?.qualifier}
                    </span>
                  ) : null}
                </div>
              </div>
            ))}
          </>
        );
      };

      const renderTreePane = (config) => {
        const { name } = config;
        return tabsData[activeTab.value]?.data ? (
          <kui-tree
            width="100%"
            ref={(el) => getRefs(name, el)}
            data={tabsData[activeTab.value]?.data}
            show-checkbox
            node-key="id"
            props={{ label: "name", value: "id" }}
            default-checked-keys={getDefaultCheckedKeys(name)}
            default-expanded-keys={getDefaultExpandKeys(name)}
            filter-node-method={filterNodeMethod}
            onCheck={handleSelectTreeNode}
            check-strictly={!props.multiple}
          ></kui-tree>
        ) : null;
      };

      const renderPane = (config) => {
        const { name, listType, slot } = config ?? {};

        return (
          <div v-show={name === activeTab.value} class={s["user-tab"]}>
            {!slot ? (
              <div class={s["search-bar"]}>
                {listType === "pageList" && activeTab.value === name && props.multiple ? (
                  <kui-checkbox
                    label="全选"
                    modelValue={allSelcted.value}
                    indeterminate={indeterminate.value}
                    onChange={handleChangeCheck}
                  ></kui-checkbox>
                ) : null}
              </div>
            ) : null}
            <div class={s["item-wrap"]}>
              <kui-scrollbar>
                {slot
                  ? h(slot, {
                    ref: (el) => getRefs(name, el),
                    modelValue: _moduleValue.value,
                    "onUpdate:modelValue": (val) => (_moduleValue.value = val),
                  })
                  : listType === "pageList"
                    ? renderPagePane(config)
                    : renderTreePane(config)}
              </kui-scrollbar>
            </div>
            {tabsData[activeTab.value]?.total && !slot ? (
              <kui-pagination
                ref={(el) => getPagiRefs(name, el)}
                layout="prev, pager, next, total"
                total={tabsData[activeTab.value]?.total || 0}
                page-size={PAGE_SIZE}
                onCurrentChange={(val) => getTabData(val)}
                current-page={pagiCurrentPage.value}
              ></kui-pagination>
            ) : null}
          </div>
        );
      };

      return (
        <>
          <input-button
            {...attrs}
            icon="kui-icon-group"
            modelValue={displayValue.value}
            showTooltip={true}
            variant="fill"
            onBtnClick={handleOpenDialog}
            disabled={props.disabled}
          ></input-button>
          <kui-dialog
            class={s["user-selector-dialog"]}
            v-model={dialogVisible.value}
            use-scrollbar={false}
            destroy-on-close
            title="选择处理人"
            ok-callback={handleConfirm}
            onClosed={handleDialogClosed}
            append-to-body={true}
            width={isMobile ? "85%" : "60%"}
          >
            <div class={s["user-selector-dialog-wrapper"]}>
              <div class={[s["user-selector-dialog-content"]]}>
                {/* 顶部 */}
                <kui-tabs
                  v-model={activeTab.value}
                  panes={displayPanes.value}
                  onTabChange={handleTabChange}
                ></kui-tabs>
                <div
                  class={`tab-extra-content member-tab-extra ${isSearchInputFocus.value ? "full-line" : ""
                    }`}
                >
                  <div class="search-bar">
                    <kui-input
                      v-model={searchValue.value}
                      prefix-icon="kui-icon-search"
                      variant="fill"
                      onInput={handleFilterDebounce}
                      placeholder="搜索"
                      onFocus={() => {
                        isSearchInputFocus.value = true;
                      }}
                      onBlur={() => {
                        isSearchInputFocus.value = false;
                      }}
                    ></kui-input>
                  </div>
                </div>
                {/* 内容 */}
                {/* 待选择区域 */}
                <div class={[s["content-left"]]}>
                  {displayPanes.value.map((pane) => renderPane(pane))}
                </div>
              </div>
              {/* 已选择区域 */}
              {!isMobile && (
                <div class={[s["content-right"]]}>
                  <div class={s["content-right-header"]}>
                    <div class={s["content-right-header-left"]}>
                      <span class={s["content-right-title"]}>已选</span>
                      <span class={s["content-right-count"]}>{_moduleValue.value.length}</span>
                    </div>
                    <div class={s["content-right-header-right"]}>
                      <kui-button text="详情" icon="kui-icon-items" type="text" onClick={() => { userVisible.value = true }}></kui-button>
                      <kui-button
                        text="清空"
                        icon="kui-icon-broom"
                        type="text"
                        onClick={() => (_moduleValue.value = [])}
                      ></kui-button>
                    </div>
                  </div>
                  <div class={s["content-right-body"]}>
                    <kui-scrollbar>
                      {displayPanes.value.map((tab) => {
                        if (tab.name === LATEST_TAB_NAME) {
                          return null;
                        }
                        const currentTabData = _moduleValue.value.filter(
                          (item) => item.groupType === tab.name,
                        );
                        return (
                          <>
                            <div class={s["content-right-body-tit"]}>
                              <span>{tab.label}</span>
                              <span>{`(${currentTabData.length})`}</span>
                            </div>
                            {currentTabData.map((item) => (
                              <div class={s["module-value-item"]}>
                                <span v-tooltip={{ content: item.name }}>{item.name}</span>
                                <span
                                  onClick={() => handleSelectItem(item)}
                                  class="kui-icon-close"
                                ></span>
                              </div>
                            ))}
                          </>
                        );
                      })}
                    </kui-scrollbar>
                  </div>
                  <UserList
                    v-model={userVisible.value}
                    range={_moduleValue.value}
                  ></UserList>
                </div>
              )}
            </div>
          </kui-dialog>
        </>
      );
    };
  },
});
