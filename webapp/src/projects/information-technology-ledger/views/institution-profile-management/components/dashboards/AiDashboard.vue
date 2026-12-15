<template>
  <div class="ai-board">
    <section class="ai-card ai-quad">
      <div class="ai-head"><h2>大模型应用分布</h2><span class="ai-unit">个</span></div>
      <div class="ai-quad-grid">
        <section v-for="facet in facets" :key="facet.series.code" class="ai-facet" :data-facet="facet.series.code">
          <h3>{{ facet.title }}</h3>
          <div class="ai-bars">
            <button
              v-for="item in facet.items"
              :key="item.name"
              type="button"
              class="ai-bar"
              :title="`${item.name}：${item.value}个${comparison ? '；' + compareYear + '年：' + comparisonValue(facet.series.code, item.name) : ''}`"
              @click="emit('select', facet.series, item.name)"
            >
              <span class="ai-bar-label">{{ item.name }}</span>
              <span class="ai-bar-track"
                ><i :style="{ width: segmentWidth(item.value, facet.maximum) }"></i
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
        <p class="ai-note">按所选年度及上一年度的半年区间统计，更早上线的应用合并展示</p>
        <asset-chart
          v-if="find('1090110')"
          class="ai-chart"
          v-bind="aiChartProps('1090110')"
          interactive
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
  import { computed } from "vue";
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
  const facetDefinitions = [
    { code: "1090102", title: "按建设模式", categories: ["自研", "合作开发", "外购"] },
    { code: "1090106", title: "按应用服务模式", categories: ["内部使用", "人机协同", "对客服务"] },
    {
      code: "1090104",
      title: "按主要功能",
      categories: ["文字生成", "人机对话", "代码生成或优化", "图片生成", "声音合成", "视频合成", "其他"],
    },
    {
      code: "1090105",
      title: "按应用场景",
      categories: ["客户营销", "投资研究", "合规管理", "风险控制", "交易执行", "其他"],
    },
  ];
  const facets = computed(() =>
    facetDefinitions.map(({ code, title, categories }) => {
      const series = find(code) ?? { code, title, kind: "COUNT", unit: "个", data: [] };
      const counts = new Map(series.data.map((item) => [item.name, Number(item.value)]));
      const names = new Set([...categories, ...counts.keys()]);
      const items = Array.from(names, (name) => ({ name, value: counts.get(name) ?? 0 }))
        .sort((a, b) => b.value - a.value);
      return { series, title, items, maximum: items[0]?.value ?? 0 };
    }),
  );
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
