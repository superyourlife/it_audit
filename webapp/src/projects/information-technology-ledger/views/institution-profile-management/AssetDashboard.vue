<template>
  <div class="asset-dashboard" :data-dashboard="category">
    <system-dashboard v-if="category === '重要信息系统'" v-bind="seriesProps" :filters="filters" />
    <people-dashboard
      v-else-if="category === '人员和资金投入'"
      v-bind="seriesProps"
      :province="province"
    />
    <ai-dashboard v-else-if="category === '人工智能'" v-bind="seriesProps" @select="(...args) => emit('select', ...args)" />
    <data-dashboard v-else-if="category === '重要及核心数据'" v-bind="seriesProps" />
    <network-room-dashboard
      v-else-if="groupCode === '1120100'"
      v-bind="seriesProps"
      :province="province"
      @select="(...args) => emit('select', ...args)"
      @clear-province="emit('clearProvince')"
    />
    <audit-dashboard
      v-else-if="category === '安全评估与审计'"
      v-bind="seriesProps"
      :group-code="groupCode"
    />
    <change-dashboard v-else-if="category === '重大变更计划及记录'" v-bind="seriesProps" />
    <default-dashboard v-else v-bind="seriesProps" :category="category" />
    <p v-if="category === '重要及核心数据'" class="dashboard-scope"
      >风险评估按数据条目计数；出境评估仅表示已申报机构的开展状态，不将“未申报”等同于“不涉及出境”。</p
    >
    <p v-else-if="category !== '重要信息系统'" class="dashboard-scope"
      >{{ groupName }}：{{ statistics.totals.records }}{{ unit }}，涉及{{
        statistics.totals.institutions
      }}家机构。</p
    >
  </div>
</template>
<script setup lang="ts">
  import { computed } from "vue";
  import type { AssetDashboardProps, AssetDashboardEmits } from "./types";
  import SystemDashboard from "./components/dashboards/SystemDashboard.vue";
  import PeopleDashboard from "./components/dashboards/PeopleDashboard.vue";
  import AiDashboard from "./components/dashboards/AiDashboard.vue";
  import DataDashboard from "./components/dashboards/DataDashboard.vue";
  import NetworkRoomDashboard from "./components/dashboards/NetworkRoomDashboard.vue";
  import AuditDashboard from "./components/dashboards/AuditDashboard.vue";
  import ChangeDashboard from "./components/dashboards/ChangeDashboard.vue";
  import DefaultDashboard from "./components/dashboards/DefaultDashboard.vue";
  const props = defineProps<AssetDashboardProps>();
  const emit = defineEmits<AssetDashboardEmits>();
  const seriesProps = computed(() => ({
    statistics: props.statistics,
    comparison: props.comparison,
    year: props.year,
    compareYear: props.compareYear,
  }));
</script>
