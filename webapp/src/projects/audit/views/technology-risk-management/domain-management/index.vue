<template>
  <page-wrapper fixed-height content-full-height class="tech-risk-domain-page">
    <domain-list v-if="state.view === 'list'" @enter="handleEnterDomain" />
    <domain-detail
      v-else-if="state.view === 'detail'"
      :domain-id="state.domainId"
      @back="handleBack"
      @open="handleOpenModule"
      @open-models="handleOpenModels"
    />
    <object-management
      v-else-if="state.view === 'objects'"
      :domain-id="state.domainId"
      @back="handleBack"
    />
    <metric-management
      v-else-if="state.view === 'metrics'"
      :domain-id="state.domainId"
      @back="handleBack"
    />
    <time-strategy-management
      v-else-if="state.view === 'strategies'"
      :domain-id="state.domainId"
      @back="handleBack"
    />
    <summary-strategy-management
      v-else-if="state.view === 'summaryStrategies'"
      :domain-id="state.domainId"
      @back="handleBack"
    />
    <rating-standard-management
      v-else-if="state.view === 'ratings'"
      :domain-id="state.domainId"
      @back="handleBack"
    />
  </page-wrapper>
</template>

<script setup lang="ts">
  import { reactive } from "vue";
  import { useRouter } from "vue-router";

  import DomainDetail from "./components/DomainDetail.vue";
  import DomainList from "./components/DomainList.vue";
  import MetricManagement from "./components/MetricManagement.vue";
  import ObjectManagement from "./components/ObjectManagement.vue";
  import RatingStandardManagement from "./components/RatingStandardManagement.vue";
  import TimeStrategyManagement from "./components/TimeStrategyManagement.vue";
  import SummaryStrategyManagement from "./components/SummaryStrategyManagement.vue";
  import {
    backDomainView,
    createDomainManagementState,
    createModelManagementLocation,
    enterDomain,
    openDomainModule,
    type DomainModuleView,
  } from "./view-state";

  const router = useRouter();
  const state = reactive(createDomainManagementState());

  function handleEnterDomain(domainId: string): void {
    enterDomain(state, domainId);
  }

  function handleOpenModule(view: DomainModuleView): void {
    openDomainModule(state, view);
  }

  function handleBack(): void {
    backDomainView(state);
  }

  async function handleOpenModels(): Promise<void> {
    await router.push(createModelManagementLocation(state.domainId));
  }
</script>

<style scoped>
  .tech-risk-domain-page {
    height: 100%;
    min-height: 0;
    padding: 18px;
    background: #f5f7fa;
    color: #27384c;
  }
</style>
