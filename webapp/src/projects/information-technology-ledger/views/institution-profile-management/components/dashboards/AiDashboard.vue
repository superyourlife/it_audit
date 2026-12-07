<template>
  <div class="ai-board">
    <section class="ai-card ai-quad">
      <div class="ai-head"><h2>大模型应用分布</h2><span class="ai-unit">个</span></div>
      <div class="ai-quad-grid">
        <section v-for="code in aiFacetCodes" :key="code" class="ai-facet" :data-facet="code">
          <h3>{{ facetNames[code] }}</h3>
          <div class="ai-bars">
            <p v-if="!find(code)?.data.length" class="empty-note">暂无数据</p>
            <button
              v-for="item in find(code)?.data || []"
              :key="item.name"
              type="button"
              class="ai-bar"
              :title="`${item.name}：${item.value}个${comparison ? '；' + compareYear + '年：' + comparisonValue(code, item.name) : ''}`"
              @click="emit('select', find(code)!, item.name)"
            >
              <span class="ai-bar-label">{{ item.name }}</span>
              <span class="ai-bar-track"
                ><i :style="{ width: segmentWidth(item.value, facetMaximum(code)) }"></i
              ></span>
              <span class="ai-bar-value">{{ formatAssetNumber(item.value) }}</span>
            </button>
          </div>
        </section>
      </div>
    </section>
    <div class="ai-bottom">
      <section class="ai-card"
        ><div class="ai-head"><h2>上线时间分布</h2><span class="ai-unit">个</span></div>
        <p class="ai-note">以实际填报月份按半年统计</p>
        <asset-chart
          v-if="find('1090110')"
          class="ai-chart"
          v-bind="aiChartProps('1090110')"
          chart-theme="ai"
          embedded
          @select="forward"
        />
      </section>
      <section class="ai-card ai-governance">
        <div class="ai-head"><h2>人工智能应用备案情况</h2></div>
        <asset-chart
          class="ai-chart"
          v-bind="aiChartProps('1090301')"
          chart-theme="ai"
          embedded
          @select="forward"
        />
      </section>
      <section v-for="code in ['1090108', '1090109']" :key="code" class="ai-card">
        <div class="ai-head"
          ><h2>{{
            code === "1090108" ? "人工智能应用是否涉及交易执行" : "涉及交易执行的应用客户量分布"
          }}</h2
          ><span class="ai-unit">个</span></div
        >
        <asset-chart
          class="ai-chart"
          v-bind="aiChartProps(code)"
          chart-theme="ai"
          embedded
          @select="forward"
        />
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
  import AssetChart from "../../AssetChart.vue";
  import type { AssetDashboardProps, AssetSeries, AssetChartEmits } from "../../types";
  import { useDashboardSeries } from "../../hooks/useDashboardSeries";
  import { formatAssetNumber, segmentWidth } from "../../utils/format";
  type Props = Pick<AssetDashboardProps, "statistics" | "comparison" | "year" | "compareYear">;
  const props = defineProps<Props>();
  const emit = defineEmits<AssetChartEmits>();
  const { find, previous, chartProps } = useDashboardSeries(props);
  const forward = (series: AssetSeries, name: string, secondary?: string) =>
    emit("select", series, name, secondary);
  const aiFacetCodes = ["1090102", "1090106", "1090104", "1090105"];
  const facetNames: Record<string, string> = {
    "1090102": "按建设模式",
    "1090104": "按主要功能",
    "1090105": "按应用场景",
    "1090106": "按应用服务模式",
  };
  const facetMaximum = (code: string) =>
    Math.max(1, ...(find(code)?.data.map((item) => Number(item.value)) || []));
  const comparisonValue = (code: string, name: string) =>
    formatAssetNumber(previous(code)?.data.find((item) => item.name === name)?.value || 0);

  const aiFallback = (code: string): AssetSeries => ({
    code,
    title:
      code === "1090301"
        ? "人工智能应用备案情况"
        : code === "1090108"
          ? "是否涉及交易执行"
          : "涉及交易执行的应用客户量分布",
    kind: code === "1090109" ? "TRADING" : "COUNT",
    unit: "个",
    data: [],
  });
  const aiChartProps = (code: string) => chartProps(find(code) || aiFallback(code));
</script>
