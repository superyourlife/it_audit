<template>
  <div class="audit-board">
    <section v-for="panel in auditPanels" :key="panel.code" class="audit-card">
      <div class="audit-head">
        <h2>{{ panel.title }}</h2>
        <span v-if="panel.note" class="audit-note" :title="panel.note">{{ panel.note }}</span>
      </div>
      <asset-chart
        v-if="find(panel.code)?.data.length"
        class="audit-chart"
        v-bind="chartProps(find(panel.code)!)"
        chart-theme="audit"
        embedded
        @select="forward"
      />
      <p v-else class="audit-empty">{{
        panel.code === "2010106" ? "暂无年度测评统计数据" : "暂无统计数据"
      }}</p>
    </section>
  </div>
</template>

<script setup lang="ts">
  import { computed } from "vue";
  import AssetChart from "../../AssetChart.vue";
  import type { AssetDashboardProps, AssetSeries, AssetChartEmits } from "../../types";
  import { useDashboardSeries } from "../../hooks/useDashboardSeries";
  type Props = Pick<
    AssetDashboardProps,
    "statistics" | "comparison" | "year" | "compareYear" | "groupCode"
  >;
  const props = defineProps<Props>();
  const emit = defineEmits<AssetChartEmits>();
  const { find, chartProps } = useDashboardSeries(props);
  const forward = (series: AssetSeries, name: string, secondary?: string) =>
    emit("select", series, name, secondary);
  const auditPanels = computed(() =>
    props.groupCode === "2010100"
      ? [
          { code: "2010101", title: "等级保护定级是否覆盖公司所有信息系统", note: "" },
          { code: "2010104", title: "等保备案系统定级分布", note: "" },
          {
            code: "2010106",
            title: "本年度开展等保测评情况",
            note: "仅统计三级及以上等保系统；测评报告日期在本年度的计为已开展",
          },
        ]
      : props.statistics.series.map((series) => ({
          code: series.code,
          title: series.title,
          note: "",
        })),
  );
</script>
