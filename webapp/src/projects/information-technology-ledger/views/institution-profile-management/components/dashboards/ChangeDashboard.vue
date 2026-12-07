<template>
  <div class="change-board">
    <section v-for="series in statistics.series" :key="series.code" class="change-card">
      <div class="change-head"
        ><h2>{{ changeTitle(series) }}</h2>
        <span
          v-if="series.kind === 'ORG_REPORTS'"
          class="change-note"
          title="按会管单位统计报送记录条数，展示前五家及其他"
          >按会管单位统计报送记录条数，展示前五家及其他</span
        ></div
      >
      <asset-chart
        class="change-chart"
        v-bind="chartProps(find(series.code)!)"
        chart-theme="change"
        embedded
        @select="forward"
      />
    </section>
  </div>
</template>

<script setup lang="ts">
  import AssetChart from "../../AssetChart.vue";
  import type { AssetDashboardProps, AssetSeries, AssetChartEmits } from "../../types";
  import { useDashboardSeries } from "../../hooks/useDashboardSeries";
  type Props = Pick<AssetDashboardProps, "statistics" | "comparison" | "year" | "compareYear">;
  const props = defineProps<Props>();
  const emit = defineEmits<AssetChartEmits>();
  const { chartProps, find } = useDashboardSeries(props);
  const forward = (series: AssetSeries, name: string, secondary?: string) =>
    emit("select", series, name, secondary);
  const changeTitles: Record<string, string> = {
    "2020103": "重大变更计划及记录类型分布",
    "2020102": "重大变更计划及记录是否涉及关基",
    "2020208": "实际重大变更是否属于年初计划",
    "2020201": "重大变更类型分布",
    "2020205": "是否紧急变更",
  };
  const changeTitle = (series: AssetSeries) => changeTitles[series.code] || series.title;
</script>
