<template>
  <div class="net-board net-room-grid">
    <section class="net-card net-map-block">
      <div class="net-head"
        ><h2>机房与机柜省级分布</h2>
        <div class="map-metric-controls">
          <button class="text-btn" type="button" @click="emit('clearProvince')">全国</button>
        </div>
      </div>
      <div class="net-map-body">
        <div class="net-map-scene">
          <asset-chart
            v-if="find('PROVINCE')"
            class="map-frame"
            :series="find('PROVINCE')!"
            :room-summary="find('ROOM_SUMMARY')"
            :province="province"
            interactive
            :year="year"
            map-theme="network"
            embedded
            @select="forward"
            @clear-province="emit('clearProvince')"
          />
          <img class="net-map-inset" :src="southChinaSeaUrl" alt="南海诸岛" />
        </div>
        <section class="net-metrics" aria-label="当前范围机房指标">
          <table class="net-metric-table"
            ><colgroup><col class="name" /><col class="num" /></colgroup>
            <thead
              ><tr
                ><th>指标</th><th>{{ province || "全国" }}</th></tr
              ></thead
            >
            <tbody
              ><tr class="room-filter-row" @click="emit('select', allRooms, '全部')"
                ><th>机房数（个）</th
                ><td
                  ><button class="text-btn" type="button">{{
                    formatAssetNumber(roomValue("ROOMS"))
                  }}</button></td
                ></tr
              >
              <tr
                v-for="item in modes"
                :key="item.name"
                class="room-filter-row"
                data-metric="mode"
                @click="emit('select', modeSeries, item.name)"
              >
                <th>{{ item.name }}（个）</th
                ><td
                  ><button class="text-btn" type="button">{{
                    formatAssetNumber(roomValue(item.group))
                  }}</button></td
                >
              </tr>
              <tr
                ><th>机柜数（个）</th><td>{{ formatAssetNumber(roomValue("CABINETS")) }}</td></tr
              >
            </tbody>
          </table>
        </section>
      </div>
    </section>
    <section class="net-card">
      <div class="net-level-head">
        <div class="net-head"><h2>机房等级分布</h2></div>
        <p class="net-note"
          >多选可重复计数，各等级之和可能大于机房总数
          {{ formatAssetNumber(statistics.totals.records) }}</p
        >
      </div>
      <asset-chart
        v-if="find('1120102')"
        class="net-level-chart"
        v-bind="chartProps(find('1120102')!)"
        chart-theme="network"
        embedded
        @select="forward"
      />
    </section>
  </div>
</template>

<script setup lang="ts">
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
  const { find, chartProps } = useDashboardSeries(props);
  const forward = (series: AssetSeries, name: string, secondary?: string) =>
    emit("select", series, name, secondary);
  const modes = [
    { name: "自建机房", group: "SELF" },
    { name: "托管机房", group: "HOSTED" },
  ];
  const allRooms: AssetSeries = {
    code: "ROOM_ALL",
    title: "机房数",
    kind: "COUNT",
    unit: "个",
    data: [],
  };
  const modeSeries: AssetSeries = {
    code: "1120103",
    title: "机房运营模式",
    kind: "COUNT",
    unit: "个",
    data: [],
  };
  const roomValue = (group: string) =>
    (find("ROOM_SUMMARY")?.data || [])
      .filter((item) => item.group === group && (!props.province || item.name === props.province))
      .reduce((sum, item) => sum + Number(item.value), 0);
</script>
