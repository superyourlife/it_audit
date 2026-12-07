<template>
  <div class="map-layout">
    <div class="map-tools">
      <h2>机构与人员资金地域分布</h2>
      <button class="text-btn" type="button" @click="emit('clearProvince')">全国</button>
    </div>
    <section class="map-panel">
      <asset-chart
        v-if="find('PROVINCE')"
        class="map-frame"
        :series="find('PROVINCE')!"
        :year="year"
        map-theme="people"
        embedded
        @select="forward"
      />
      <img class="people-map-inset" :src="southChinaSeaUrl" alt="南海诸岛" />
    </section>
    <section class="year-card" aria-label="人员资金年度对比" tabindex="0">
      <table class="year-table">
        <thead
          ><tr
            ><th scope="col">{{ province || "全国" }}</th
            ><th scope="col">{{ year }}</th
            ><th scope="col">{{ comparison ? compareYear : "无可比年度" }}</th></tr
          ></thead
        >
        <tbody
          ><tr v-for="item in peopleRows" :key="item.code">
            <th scope="row">{{ item.name }}（{{ item.unit }}）</th
            ><td>{{ formatAssetNumber(item.current) }}</td
            ><td>{{ formatAssetNumber(item.previous) }}</td>
          </tr></tbody
        >
      </table>
    </section>
  </div>
</template>

<script setup lang="ts">
  import { computed } from "vue";
  import AssetChart from "../../AssetChart.vue";
  import southChinaSeaUrl from "../../assets/south-china-sea.svg?url";
  import type { AssetDashboardProps, AssetSeries, AssetDashboardEmits } from "../../types";
  import { useDashboardSeries } from "../../hooks/useDashboardSeries";
  import { formatAssetNumber } from "../../utils/format";
  type Props = Pick<
    AssetDashboardProps,
    "statistics" | "comparison" | "year" | "compareYear" | "province"
  >;
  const props = defineProps<Props>();
  const emit = defineEmits<Pick<AssetDashboardEmits, "select" | "clearProvince">>();
  const { find, previous } = useDashboardSeries(props);
  const forward = (series: AssetSeries, name: string, secondary?: string) =>
    emit("select", series, name, secondary);
  const peopleDefinitions = [
    { code: "1010109", name: "科技子公司", unit: "家" },
    { code: "1020101", name: "公司正式员工总人数", unit: "人" },
    { code: "1020102", name: "IT人员总人数", unit: "人" },
    { code: "1020103", name: "网络安全人员人数", unit: "人" },
    { code: "1030101", name: "年度信息技术投入金额", unit: "万元" },
    { code: "1030104", name: "年度网络和信息安全投入", unit: "万元" },
  ];
  const peopleRows = computed(() => {
    const currentTypes = find("1010104");
    const previousTypes = previous("1010104");
    const institutionRows = currentTypes
      ? [
          ...new Set([
            ...currentTypes.data.map((item) => item.name),
            ...(previousTypes?.data.map((item) => item.name) || []),
          ]),
        ].map((name) => ({
          code: `ORG_TYPE:${name}`,
          name,
          unit: "家",
          current: currentTypes.data.find((item) => item.name === name)?.value ?? 0,
          previous: previousTypes
            ? (previousTypes.data.find((item) => item.name === name)?.value ?? 0)
            : undefined,
        }))
      : [
          {
            code: "ORG_COUNT",
            name: "机构数",
            unit: "家",
            current: props.statistics.totals.institutions,
            previous: props.comparison?.totals.institutions,
          },
        ];
    return [
      ...institutionRows,
      ...peopleDefinitions.map((item) => ({
        ...item,
        current: find("PEOPLE_TOTALS")?.data.find((value) => value.name === item.code)?.value,
        previous: previous("PEOPLE_TOTALS")?.data.find((value) => value.name === item.code)?.value,
      })),
    ];
  });
</script>
