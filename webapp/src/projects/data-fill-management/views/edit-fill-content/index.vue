<template>
  <ReportDetail v-if="isDetail" />
  <EditFillContent v-else />
</template>

<script lang="ts" setup name="HistoryUpdateEditFillContent">
  import { computed } from "vue";
  import { useRoute } from "vue-router";
  import EditFillContent from "./EditFillContent.vue";
  import ReportDetail from "../report-result/component/detail.vue";

  const route = useRoute();
  const isDetail = computed(() => route.query.queryType === "select");
</script>
