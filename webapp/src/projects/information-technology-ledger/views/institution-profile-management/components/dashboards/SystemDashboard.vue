<template>
  <div class="sys-board">
    <div class="sys-cards">
      <div v-for="card in systemCards" :key="card.label" class="sys-card" :title="card.label">
        <span class="sys-card-label">{{ card.label }}</span>
        <strong>{{ formatAssetNumber(card.count) }}<small>个</small></strong>
        <span class="sys-card-sub" :title="card.note">{{ card.note }}</span>
      </div>
    </div>
    <div class="sys-charts">
      <section
        v-for="panel in systemPanels"
        :key="panel.code"
        class="sys-panel"
        :class="panel.className"
      >
        <h2
          >{{ panel.title
          }}<span class="unit">{{
            panel.code === "1060603"
              ? "个"
              : panel.code === "DRILL_COUNT"
                ? "个"
                : "个"
          }}</span></h2
        >
        <div v-if="panel.code === '1060102'" class="sys-distribution-toolbar">
          <span>机构类型：{{ systemType || "全部" }}</span>
        </div>
        <asset-chart
          v-if="find(panel.code)"
          class="sys-chart"
          v-bind="chartProps(find(panel.code)!)"
          chart-theme="system"
          embedded
          @select="forward"
        />
        <div v-else class="sys-empty">暂无数据</div>
        <p v-if="panel.code === '1060102'" class="sys-distribution-footer"
          ><span>滚动查看全部类别</span></p
        >
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { computed } from "vue";
  import AssetChart from "../../AssetChart.vue";
  import type { AssetDashboardProps, AssetSeries, AssetDashboardEmits } from "../../types";
  import { useDashboardSeries } from "../../hooks/useDashboardSeries";
  import { formatAssetNumber, share } from "../../utils/format";
  type Props = Pick<
    AssetDashboardProps,
    "statistics" | "comparison" | "year" | "compareYear" | "filters"
  >;
  const props = defineProps<Props>();
  const emit = defineEmits<Pick<AssetDashboardEmits, "select" | "filter">>();
  const { find, chartProps } = useDashboardSeries(props);
  const forward = (series: AssetSeries, name: string, secondary?: string) =>
    emit("select", series, name, secondary);
  const systemCards = computed(() => {
    const total = props.statistics.totals.records;
    const yes = (code: string) =>
      Number(find(code)?.data.find((item) => item.name === "是")?.value || 0);
    const drill = find("DRILL_COUNT");
    const drilled =
      drill?.data
        .filter(
          (item) => item.name === "3及以上" || (/^\d+$/.test(item.name) && Number(item.name) > 0),
        )
        .reduce((sum, item) => sum + Number(item.value), 0) || 0;
    const unknown = Number(drill?.data.find((item) => item.name === "来源待匹配")?.value || 0);
    return [
      {
        label: "重要信息系统",
        count: total,
        note: `涉及 ${props.statistics.totals.institutions} 家机构`,
        series: undefined,
        value: "",
      },
      ...[
        { code: "1060103", label: "关键信息基础设施" },
        { code: "1060104", label: "实时系统" },
        { code: "1060601", label: "交易结算类系统" },
      ].map((item) => ({
        label: item.label,
        count: yes(item.code),
        note: `占全部 ${share(yes(item.code), total)}`,
        series: find(item.code),
        value: "是",
      })),
      {
        label: "本年度完成压力测试的系统",
        count: props.statistics.totals.pressureTested,
        note: `占全部 ${share(props.statistics.totals.pressureTested, total)}`,
        series: { code: "1060603", title: "年度压力测试", kind: "POSITIVE", unit: "个", data: [] },
        value: "1",
      },
      {
        label: "本年度完成应急演练的系统",
        count: drilled,
        note: unknown ? `另有 ${unknown} 个系统来源待匹配` : `占全部 ${share(drilled, total)}`,
        series: { code: "DRILL_COUNT", title: "演练次数", kind: "POSITIVE", unit: "个", data: [] },
        value: "1",
      },
    ];
  });
  const systemType = computed(
    () => props.filters?.find((item) => item.code === "1010104")?.value || "",
  );
  const systemPanels = [
    { code: "1060102", className: "sys-distribution", title: "系统类别与机构类型数量分布" },
    { code: "1060108", className: "sys-mode", title: "开发模式分布" },
    { code: "1060302", className: "sys-recovery", title: "灾备机房分布" },
    { code: "1060105", className: "sys-level", title: "等保级别分布" },
    { code: "1060603", className: "sys-pressure", title: "压力测试次数分布" },
    { code: "DRILL_COUNT", className: "sys-drill", title: "应急演练次数分布" },
  ];
</script>
