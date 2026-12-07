<template>
  <div
    class="chart-grid"
    :class="{
      three: visibleSeries.length + statusCards.length === 3,
      'vendor-stack-grid': visibleSeries.some((series) => series.kind === 'VENDOR_STACK'),
    }"
  >
    <asset-chart
      v-for="series in visibleSeries"
      :key="series.code"
      :series="series"
      :comparison="previous(series.code)"
      :year="year"
      :compare-year="compareYear"
      :chart-theme="category === '网络和基础设施' ? 'network' : undefined"
      @select="forward"
    />
    <section
      v-for="series in statusCards"
      :key="series.code"
      class="chart-card assessment-card data-metric"
    >
      <h2 class="chart-title">{{ series.title }}</h2>
      <div class="data-metric-main"
        ><b>{{ formatAssetNumber(positiveCount(series)) }}</b
        ><span>{{ series.unit }}</span
        ><span class="data-metric-share">{{
          share(positiveCount(series), seriesTotal(series))
        }}</span></div
      >
      <div class="data-meter"
        ><i :style="{ width: segmentWidth(positiveCount(series), seriesTotal(series)) }"></i
      ></div>
      <div class="data-state-legend"
        ><button
          v-for="item in series.data"
          :key="item.name"
          type="button"
          @click="emit('select', series, item.name)"
          >{{ statusLabel(series, item.name) }} {{ formatAssetNumber(item.value)
          }}{{ series.unit }}</button
        ></div
      >
      <p v-if="previous(series.code)" class="board-note"
        >{{ compareYear }}年同口径：{{ formatAssetNumber(positiveCount(previous(series.code)!))
        }}{{ series.unit }}</p
      >
    </section>
  </div>
</template>

<script setup lang="ts">
  import { computed } from "vue";
  import AssetChart from "../../AssetChart.vue";
  import type { AssetDashboardProps, AssetSeries, AssetChartEmits } from "../../types";
  import { useDashboardSeries } from "../../hooks/useDashboardSeries";
  import {
    formatAssetNumber,
    share,
    segmentWidth,
    dashboardStatusLabel as statusLabel,
  } from "../../utils/format";
  import { positiveCount, seriesTotal } from "../../utils/statistics";
  type Props = Pick<
    AssetDashboardProps,
    "statistics" | "comparison" | "year" | "compareYear" | "category"
  >;
  const props = defineProps<Props>();
  const emit = defineEmits<AssetChartEmits>();
  const { previous } = useDashboardSeries(props);
  const forward = (series: AssetSeries, name: string, secondary?: string) =>
    emit("select", series, name, secondary);
  const isStatusCard = (series: AssetSeries) =>
    ["1100401", "1100302", "2010101", "2010202", "2010303"].includes(series.code);
  const statusCards = computed(() => props.statistics.series.filter(isStatusCard));
  const visibleSeries = computed(() =>
    props.statistics.series.filter((series) => !isStatusCard(series)),
  );
</script>
