<template>
  <article
    class="asset-chart"
    :class="[embedded ? 'is-embedded' : 'chart-card', `chart-${variant}`]"
    :data-chart-kind="variant"
  >
    <h2 v-if="!embedded" class="chart-title"
      >{{ series.title }}<span class="unit">{{ series.unit }}</span></h2
    >
    <p v-if="series.kind === 'VENDOR_STACK' && !embedded" class="vendor-stack-note"
      >按类型与厂商统计填报记录数（个）；厂商取前 5 名，其余合并为「其他」</p
    >
    <div :class="embedded ? 'chart-surface' : 'chart-wrap'">
      <div ref="container" class="chart-canvas" role="img" :aria-label="series.title"></div>
      <p v-if="!series.data.length && series.code !== '1060108'" class="chart-empty">
        当前筛选范围暂无统计数据
      </p>
    </div>
    <p v-if="error" class="chart-error">{{ error }}</p>
    <p
      v-if="series.kind.startsWith('MAP') && series.data.some((item) => item.name === '未识别')"
      class="chart-error"
      >地址未识别：{{ series.data.find((item) => item.name === "未识别")?.value }}
      {{ series.unit }}（保留在总量中）</p
    >
  </article>
</template>

<script setup lang="ts">
  import { computed, onBeforeUnmount, onMounted, ref, watch } from "vue";
  import type { ECharts } from "echarts";
  import type { AssetChartProps, AssetChartEmits } from "./types";
  import { assetChartOption, assetChartVariant } from "./charts";
  import { chartSelection } from "./charts/interaction";
  const props = defineProps<AssetChartProps>();
  const emit = defineEmits<AssetChartEmits>();
  const container = ref<HTMLElement>();
  const error = ref("");
  const variant = computed(() => assetChartVariant(props));
  let chart: ECharts | undefined;
  let observer: ResizeObserver | undefined;
  let disposed = false;
  let paintId = 0;
  const clearOnBlank = (event: { target?: unknown }) => {
    if (props.interactive && !event.target) emit("clearProvince");
  };
  async function paint() {
    if (!container.value || disposed) return;
    const id = ++paintId;
    try {
      const echarts = await import("echarts");
      if (disposed || id !== paintId) return;
      const map = props.series.kind.startsWith("MAP");
      if (map && !echarts.getMap("asset-china")) {
        const response = await fetch(`${import.meta.env.BASE_URL}echarts-map-offline/china.json`);
        if (!response.ok) throw new Error("地图资源不可用");
        const json = await response.json();
        if (disposed || id !== paintId) return;
        echarts.registerMap("asset-china", json);
      }
      chart ??= echarts.init(container.value);
      chart.off("click");
      chart.getZr().off("click", clearOnBlank);
      if (props.interactive) {
        chart.on("click", (event) => {
          const selection = chartSelection(props, event);
          if (selection) emit("select", ...selection);
        });
        if (map) chart.getZr().on("click", clearOnBlank);
      }
      chart.setOption(assetChartOption(props), true);
      error.value = "";
    } catch (failure) {
      if (!disposed && id === paintId)
        error.value = failure instanceof Error ? failure.message : "图表加载失败";
    }
  }
  watch(
    () => [
      props.series,
      props.comparison,
      props.year,
      props.compareYear,
      props.mapTheme,
      props.chartTheme,
      props.interactive,
      props.province,
      props.roomSummary,
    ],
    paint,
  );
  onMounted(() => {
    if (typeof ResizeObserver !== "undefined" && container.value) {
      observer = new ResizeObserver(() => chart?.resize());
      observer.observe(container.value);
    }
    void paint();
  });
  onBeforeUnmount(() => {
    disposed = true;
    observer?.disconnect();
    chart?.dispose();
  });
</script>

<style scoped lang="scss">
  .chart-surface {
    position: relative;
    width: 100%;
    min-height: 0;
    flex: 1;
  }
</style>
