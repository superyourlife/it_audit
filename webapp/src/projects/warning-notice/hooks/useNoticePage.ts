import { onActivated, onMounted, reactive, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useTabs } from "@szkingdom.koca/template/hooks";

/** 关闭当前页签并回到来源页。 */
export function useReturn(fallback: string) {
  const route = useRoute();
  const router = useRouter();
  const { getCurrentTab, close } = useTabs(router);
  return async () => {
    const tab = getCurrentTab();
    await router.push(String(route.query.returnPath || fallback));
    if (tab) await close(tab);
  };
}

/** 列表页的分页查询：进入页面和从详情返回时都重新加载。 */
export function usePageTable(
  load: (page: { pageNum: number; pageSize: number }) => Promise<{ rows: any[]; total: number }>,
) {
  const rows = ref<any[]>([]);
  const loading = ref(false);
  const page = reactive({ pageNum: 1, pageSize: 10, total: 0 });
  let latest = 0;

  const reload = async (pageNum = page.pageNum) => {
    const current = ++latest;
    loading.value = true;
    try {
      const result = await load({ pageNum, pageSize: page.pageSize });
      // 连续点击查询时只采用最后一次的结果
      if (current !== latest) return;
      rows.value = result.rows;
      page.total = result.total;
      page.pageNum = pageNum;
    } finally {
      if (current === latest) loading.value = false;
    }
  };

  let mounted = false;
  onMounted(() => reload(1));
  // keepAlive 时首次进入会同时触发 mounted 和 activated，只加载一次
  onActivated(() => {
    if (mounted) reload();
    mounted = true;
  });

  return { rows, loading, page, reload };
}

/**
 * 按路由参数加载页面内容。页签被缓存时，切走再切回来不重新加载，避免丢掉没保存的输入；
 * 换了参数、或调用返回的 reset 之后才重新加载。refresh 返回 true 时切回也重新加载，用于只读内容。
 */
export function useRouteLoad(path: string, load: () => void, refresh = () => false) {
  const route = useRoute();
  let loaded = "";
  const check = () => {
    if (route.path !== path || route.fullPath === loaded) return;
    loaded = route.fullPath;
    load();
  };
  let mounted = false;
  onMounted(check);
  onActivated(() => {
    if (mounted && refresh()) loaded = "";
    mounted = true;
    check();
  });
  watch(() => route.fullPath, check);
  return () => {
    loaded = "";
  };
}

/** 日期范围控件的值转成查询的起止时间。 */
export const dateRange = (range?: string[] | null) => ({
  startTime: range?.[0] ? `${range[0]} 00:00:00` : undefined,
  endTime: range?.[1] ? `${range[1]} 23:59:59` : undefined,
});
