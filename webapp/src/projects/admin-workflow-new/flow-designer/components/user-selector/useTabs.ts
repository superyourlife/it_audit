import { getCurrentInstance, ref, onMounted, watch } from "vue";
import type { Tab } from "./type";
import apiList from "/@/projects/admin-workflow-new/url.config";
import { uniqBy, isFunction } from "lodash-es";
import { TABS_CONFIG, LATEST_TAB } from "./const";
import { isMobileFlow } from "/@/projects/admin-workflow-new/hooks/usePlatform";
export const useTabs = (props) => {
  const isMobile = isMobileFlow();
  const { $http } = getCurrentInstance()?.proxy!;
  const panes = ref<Tab[]>([]);

  const displayPanes = computed(() => {
    return isMobile ? panes.value.filter((pane: any) => pane.id === "u") : panes.value;
  });

  watch(displayPanes, (n) => {
    activeTab.value = n[0].name;
  });

  const activeTab = ref("");

  const activePane = computed(() => {
    const res = displayPanes.value.find((pane) => pane.name === activeTab.value);
    return res;
  });

  function resetActiveTab() {
    activeTab.value = displayPanes.value[0].name;
  }

  function filterTabPane(pane) {
    if (pane.id === "__latest__") {
      return props.showLatest;
    }
    if (isFunction(props.filterTabPane)) {
      return props.filterTabPane(pane);
    }
    return true;
  }

  async function getTabs() {
    // 获取后端返回的tab数据
    let { data } = await $http!.get(apiList.groupTypes);
    // 拼接静态的数据
    data = [...data, ...props.extendTabs];
    if (props.showLatest) {
      data = [LATEST_TAB, ...data];
    }
    panes.value = uniqBy([...data], "id")
      .map((tab) => {
        return {
          ...(TABS_CONFIG[tab.id] ?? {}),
          ...tab,
          name: tab.id,
          label: tab.name,
        };
      })
      .filter((pane) => filterTabPane(pane));
  }

  onMounted(async () => {
    await getTabs();
  });

  return {
    panes,
    displayPanes,
    isMobile,
    activeTab,
    activePane,
    resetActiveTab,
  };
};
