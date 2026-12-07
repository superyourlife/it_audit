<template>
  <div v-loading="loading" class="domain-detail-view">
    <header class="prototype-page-header">
      <div>
        <h2>{{ domain?.domainName || "领域详情" }}</h2>
        <p>领域编码：{{ domain?.domainCode || "—" }} · {{ stateText }}</p>
      </div>
      <div class="header-actions">
        <kui-button @click="emit('back')">返回领域列表</kui-button>
        <kui-button @click="editorVisible = true">编辑领域</kui-button>
      </div>
    </header>

    <section class="overview-panel">
      <div class="panel-title">
        <span>领域概览</span>
        <strong>配置完整度 {{ completeness.percent }}%</strong>
      </div>
      <div class="overview-grid">
        <div
          ><span>对象</span><strong>{{ domain?.objectCount || 0 }} 个</strong></div
        >
        <div
          ><span>跑分指标</span><strong>{{ domain?.scoreMetricCount || 0 }} 个</strong></div
        >
        <div
          ><span>统计指标</span><strong>{{ domain?.statMetricCount || 0 }} 个</strong></div
        >
        <div
          ><span>时间策略</span><strong>{{ domain?.strategyCount || 0 }} 个</strong></div
        >
        <div
          ><span>评级标准</span><strong>{{ domain?.ratingCount || 0 }} 套</strong></div
        >
        <div
          ><span>关联模型</span><strong>{{ domain?.modelCount || 0 }} 个</strong></div
        >
      </div>
      <div class="completeness-todos">
        <strong>待处理事项</strong>
        <div v-if="completeness.missing.length" class="todo-actions">
          <kui-button
            v-for="item in completeness.missing"
            :key="item.key"
            type="text"
            @click="openMissingItem(item.key)"
          >
            补充{{ item.label }}
          </kui-button>
        </div>
        <kui-tag v-else type="success">领域已具备建模条件</kui-tag>
      </div>
    </section>

    <section class="description-panel">
      <div>
        <span>领域说明</span>
        <p>{{ domain?.domainDesc || "暂无领域说明" }}</p>
      </div>
      <div>
        <span>默认时间策略</span>
        <p>{{ domain?.defaultTimeStrategyId ? "已配置" : "未配置" }}</p>
      </div>
    </section>

    <div class="module-grid">
      <article v-for="module in moduleCards" :key="module.key" class="module-card">
        <span class="module-symbol">{{ module.symbol }}</span>
        <div>
          <h3>{{ module.title }}</h3>
          <p>{{ module.description }}</p>
          <strong>{{ module.summary }}</strong>
        </div>
        <kui-button type="primary" @click="openModule(module.key)">进入管理</kui-button>
      </article>
    </div>

    <domain-editor v-if="domain" v-model="editorVisible" :domain="domain" @saved="loadDomain" />
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, ref, watch } from "vue";

  import { queryDomains, type TechRiskDomain } from "../api";
  import { calculateDomainCompleteness, type DomainCompletenessKey } from "../domain-completeness";
  import type { DomainModuleView } from "../view-state";
  import DomainEditor from "./DomainEditor.vue";

  type ModuleKey = DomainModuleView | "models";

  interface ModuleCard {
    key: ModuleKey;
    title: string;
    symbol: string;
    description: string;
    summary: string;
  }

  const props = defineProps<{
    domainId: string;
  }>();

  const emit = defineEmits<{
    (event: "back"): void;
    (event: "open", view: DomainModuleView): void;
    (event: "openModels"): void;
  }>();

  const domain = ref<TechRiskDomain>();
  const loading = ref(false);
  const editorVisible = ref(false);

  const stateText = computed(() => (domain.value?.state === "1" ? "启用" : "停用"));
  const completeness = computed(() => calculateDomainCompleteness(domain.value || {}));

  const moduleCards = computed<ModuleCard[]>(() => [
    {
      key: "objects",
      title: "对象管理",
      symbol: "▦",
      description: "对象分类树、同步接入、手动创建和场景管理",
      summary: `${domain.value?.objectCount || 0} 个对象 / ${domain.value?.sceneCount || 0} 个场景`,
    },
    {
      key: "metrics",
      title: "指标管理",
      symbol: "◇",
      description: "指标分类、固定处理类与运算公式",
      summary: `跑分 ${domain.value?.scoreMetricCount || 0} 个 / 统计 ${domain.value?.statMetricCount || 0} 个`,
    },
    {
      key: "strategies",
      title: "时间策略",
      symbol: "◷",
      description: "固定日期口径或领域动态处理类",
      summary: `${domain.value?.strategyCount || 0} 个策略`,
    },
    {
      key: "summaryStrategies",
      title: "汇总策略",
      symbol: "⇄",
      description: "统计结果的汇总范围和执行顺序",
      summary: "模型统计结果使用",
    },
    {
      key: "ratings",
      title: "评级标准",
      symbol: "★",
      description: "得分区间到等级的映射，名称可自定义",
      summary: `${domain.value?.ratingCount || 0} 套标准`,
    },
    {
      key: "models",
      title: "模型管理",
      symbol: "▤",
      description: "查看和维护当前领域的模型及版本",
      summary: `${domain.value?.modelCount || 0} 个关联模型`,
    },
  ]);

  async function loadDomain(): Promise<void> {
    loading.value = true;
    try {
      const domains = (await queryDomains()).data || [];
      domain.value = domains.find((item) => item.id === props.domainId);
    } finally {
      loading.value = false;
    }
  }

  function openModule(key: ModuleKey): void {
    if (key === "models") {
      emit("openModels");
      return;
    }
    emit("open", key);
  }

  function openMissingItem(key: DomainCompletenessKey): void {
    if (key === "models") {
      emit("openModels");
      return;
    }
    emit("open", key);
  }

  watch(() => props.domainId, loadDomain);
  onMounted(loadDomain);
</script>

<style scoped>
  .prototype-page-header,
  .header-actions,
  .panel-title,
  .module-card,
  .completeness-todos,
  .todo-actions {
    display: flex;
    align-items: center;
  }

  .prototype-page-header,
  .panel-title {
    justify-content: space-between;
  }

  .panel-title strong {
    color: #27384c;
    font-size: 14px;
  }

  .prototype-page-header {
    margin-bottom: 16px;
  }

  .prototype-page-header h2 {
    margin: 0 0 6px;
    color: #1f2937;
    font-size: 20px;
  }

  .prototype-page-header p,
  .module-card p,
  .description-panel span,
  .overview-grid span {
    color: #7b8794;
  }

  .prototype-page-header p,
  .module-card p {
    margin: 0;
  }

  .header-actions {
    gap: 8px;
  }

  .overview-panel,
  .description-panel,
  .module-card {
    border: 1px solid #dce3eb;
    border-radius: 6px;
    background: #fff;
  }

  .overview-panel,
  .description-panel {
    margin-bottom: 14px;
  }

  .panel-title {
    padding: 14px 18px;
    border-bottom: 1px solid #e7ebf0;
    font-weight: 600;
  }

  .overview-grid {
    display: grid;
    grid-template-columns: repeat(6, 1fr);
    padding: 22px 18px;
  }

  .overview-grid div {
    padding: 0 20px;
    border-right: 1px solid #edf0f4;
  }

  .overview-grid div:last-child {
    border: 0;
  }

  .overview-grid strong,
  .overview-grid span {
    display: block;
  }

  .overview-grid strong {
    margin-top: 8px;
    color: #27384c;
    font-size: 22px;
  }

  .completeness-todos {
    gap: 10px;
    padding: 12px 18px;
    border-top: 1px solid #edf0f4;
  }

  .todo-actions {
    flex-wrap: wrap;
    gap: 4px;
  }

  .description-panel {
    display: grid;
    grid-template-columns: 2fr 1fr;
    gap: 24px;
    padding: 18px;
  }

  .description-panel p {
    margin: 8px 0 0;
    color: #344456;
  }

  .module-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(340px, 1fr));
    gap: 14px;
  }

  .module-card {
    gap: 16px;
    min-height: 106px;
    padding: 18px;
  }

  .module-card > div {
    min-width: 0;
    flex: 1;
  }

  .module-card h3 {
    margin: 0 0 7px;
    color: #26384b;
  }

  .module-card strong {
    display: block;
    margin-top: 8px;
    color: #46617d;
  }

  .module-symbol {
    display: grid;
    width: 46px;
    height: 46px;
    flex: none;
    place-items: center;
    border-radius: 8px;
    background: #edf4fc;
    color: #2a60a2;
    font-size: 25px;
  }
</style>
