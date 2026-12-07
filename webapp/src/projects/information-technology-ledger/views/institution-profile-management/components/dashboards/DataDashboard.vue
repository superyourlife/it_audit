<template>
  <div class="data-board">
    <section class="data-card data-stack">
      <div class="data-head"
        ><h2>数据总量分布</h2
        ><span class="data-unit">按数据分类汇总，条内按数据存储的云平台堆叠</span></div
      >
      <asset-chart
        v-if="find('1100102')"
        class="data-chart"
        v-bind="chartProps(find('1100102')!)"
        chart-theme="data"
        embedded
        @select="forward"
      />
    </section>
    <div class="data-pair"
      ><section class="data-card data-personal">
        <div class="data-head"
          ><h2>个人信息总量分布</h2><span class="data-unit">按机构类型，万条</span></div
        >
        <asset-chart
          v-if="find('1010104')"
          class="data-chart"
          v-bind="chartProps(find('1010104')!)"
          chart-theme="data"
          embedded
          @select="forward"
        /> </section
    ></div>
    <div class="data-assess">
      <section v-for="series in dataStatusCards" :key="series.code" class="data-card data-metric">
        <div class="data-head"
          ><h2>{{ series.title }}</h2
          ><span class="data-unit">{{ series.unit }}</span></div
        >
        <asset-chart
          class="data-chart"
          v-bind="chartProps(find(series.code)!)"
          chart-theme="data"
          embedded
          @select="forward"
        />
        <p v-if="previous(series.code)" class="board-note"
          >{{ compareYear }}年同口径：{{ formatAssetNumber(positiveCount(previous(series.code)!))
          }}{{ series.unit }}</p
        >
      </section>
      <section class="data-card">
        <div class="data-head"><h2>数据存储位置总量</h2><span class="data-unit">GB</span></div>
        <asset-chart
          v-if="find('1100204')"
          class="data-chart"
          v-bind="chartProps(find('1100204')!)"
          chart-theme="data"
          embedded
          @select="forward"
        />
        <p v-if="previous('1100204')" class="board-note"
          >{{ compareYear }}年：{{
            previous("1100204")
              ?.data.map((item) => item.name + " " + formatAssetNumber(item.value) + "GB")
              .join(" / ")
          }}</p
        >
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { computed } from "vue";
  import AssetChart from "../../AssetChart.vue";
  import type { AssetDashboardProps, AssetSeries, AssetChartEmits } from "../../types";
  import { useDashboardSeries } from "../../hooks/useDashboardSeries";
  import { formatAssetNumber } from "../../utils/format";
  import { positiveCount } from "../../utils/statistics";
  type Props = Pick<AssetDashboardProps, "statistics" | "comparison" | "year" | "compareYear">;
  const props = defineProps<Props>();
  const emit = defineEmits<AssetChartEmits>();
  const { find, previous, chartProps } = useDashboardSeries(props);
  const forward = (series: AssetSeries, name: string, secondary?: string) =>
    emit("select", series, name, secondary);
  const dataStatusCards = computed(() =>
    ["1100401", "1100302"].map(find).filter((series): series is AssetSeries => Boolean(series)),
  );
</script>
