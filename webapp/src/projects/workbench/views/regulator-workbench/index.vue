<template>
  <page-wrapper fixed-height content-full-height dense :content-style="{ margin: '0' }">
    <div ref="viewportRef" class="regulator-workbench">
      <div
        class="workbench-slot"
        :style="{ width: `${canvasSlotWidth}px`, height: `${canvasSlotHeight}px` }"
      >
        <div
          ref="canvasRef"
          class="workbench-canvas"
          :style="{
            height: `${canvasDesignHeight}px`,
            transform: `scale(${canvasScale})`,
          }"
        >
          <div class="workbench-inner">
            <section class="workbench-card indicator-panel" aria-label="行业关键指标">
              <WorkbenchPanelHeader
                title="行业关键指标"
                large
                @detail="go(workbenchLinks.indicators)"
              />
              <div v-if="indicatorsError" class="panel-state">行业关键指标加载失败</div>
              <div
                v-loading="indicatorsLoading"
                class="indicator-grid"
                :aria-busy="indicatorsLoading"
              >
                <article
                  v-for="indicator in indicatorGroups"
                  :key="indicator.title"
                  class="indicator-card"
                  :style="{
                    '--indicator-color': indicator.color,
                    '--indicator-background': indicator.background,
                  }"
                >
                  <header class="indicator-heading">
                    <h3>{{ indicator.title }}</h3>
                  </header>
                  <dl class="indicator-metrics">
                    <div
                      v-for="metric in indicator.metrics"
                      :key="metric.code"
                      :title="metric.description"
                    >
                      <dt>{{ metric.label }}</dt>
                      <dd>
                        <strong>{{ metric.value }}</strong>
                        <small>{{ metric.unit }}</small>
                      </dd>
                    </div>
                  </dl>
                </article>
              </div>
            </section>

            <div class="workbench-main-grid">
              <section class="workbench-card warning-panel" aria-label="通报预警预览">
                <WorkbenchPanelHeader title="通报预警预览" @detail="go(workbenchLinks.notices)" />
                <div
                  v-loading="warningsLoading"
                  class="warning-panel-body"
                  :aria-busy="warningsLoading"
                >
                  <div class="warning-category-grid">
                    <button
                      v-for="category in warningCategories"
                      :key="category.noticeType"
                      type="button"
                      class="warning-category"
                      @click="openCategory(category.noticeType)"
                    >
                      <span>{{ category.noticeTypeName }}</span>
                      <strong
                        >{{ category.count }}</strong
                      >
                    </button>
                  </div>

                  <div class="table-scroll warning-table-scroll">
                    <table class="warning-table">
                      <thead>
                        <tr>
                          <th>通报标题</th>
                          <th>通报类型</th>
                          <th>截止时间</th>
                          <th>状态</th>
                          <th>操作</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="row in warningRows" :key="row.noticeId">
                          <td class="warning-title-cell">
                            <span class="warning-title" :title="row.title">{{ row.title }}</span>
                          </td>
                          <td>
                            <span :class="['type-tag', `is-${row.typeTone}`]">{{ row.type }}</span>
                          </td>
                          <td class="nowrap-cell">{{ row.deadline }}</td>
                          <td class="status-cell">
                            <div class="status-stack">
                              <span :class="['status-line', `is-${row.status}`]">
                                <i aria-hidden="true"></i>
                                {{ row.statusLabel }}
                              </span>
                              <div v-if="row.progress.length" class="progress-line">
                                <span
                                  v-for="segment in row.progress"
                                  :key="segment.label"
                                  :class="{ 'is-danger': segment.tone === 'danger' }"
                                >
                                  {{ segment.label }}
                                  <b>{{ segment.value }}</b>
                                </span>
                              </div>
                            </div>
                          </td>
                          <td>
                            <button
                              type="button"
                              class="inline-action"
                              @click="openWarning(row.noticeId)"
                            >
                              <img :src="handleIcon" alt="" />
                              <span>处理</span>
                            </button>
                          </td>
                        </tr>
                        <tr v-if="!warningsLoading && !warningRows.length">
                          <td colspan="5" class="panel-state">{{
                            warningsError ? "通报预警加载失败" : "暂无通报预警"
                          }}</td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                </div>
              </section>

              <section class="workbench-card analytics-panel" aria-label="埋点数据统计">
                <WorkbenchPanelHeader title="埋点数据统计" detail-label="">
                  <template #meta>
                    <span class="panel-meta">统计周期：近30天</span>
                  </template>
                </WorkbenchPanelHeader>
                <div
                  v-loading="analyticsLoading"
                  class="analytics-body"
                  :aria-busy="analyticsLoading"
                >
                  <span v-if="analyticsError" class="panel-state">埋点统计加载失败</span>
                  <div class="analytics-grid">
                    <article
                      v-for="metric in analyticsMetrics"
                      :key="metric.title"
                      class="analytics-card"
                    >
                      <h3 class="analytics-title">{{ metric.title }}</h3>
                      <div class="analytics-value-row">
                        <p class="analytics-value">
                          <strong>{{ metric.value }}</strong>
                          <small>{{ metric.unit }}</small>
                        </p>
                        <span :class="['metric-comparison', `is-${metric.trend}`]">
                          <span>{{ metric.comparison }}</span>
                          <img
                            v-if="metric.trend !== 'flat'"
                            :src="metric.trend === 'up' ? trendUpIcon : trendDownIcon"
                            alt=""
                          />
                        </span>
                      </div>
                      <div class="trend-bars" :aria-label="`${metric.title}每日趋势`" role="img">
                        <span
                          v-for="(bar, index) in metric.bars"
                          :key="index"
                          :style="{
                            height: barHeight(
                              bar.value,
                              metric.bars.map((item) => item.value),
                            ),
                          }"
                          :title="`${bar.date}：${bar.value}${metric.unit}`"
                        ></span>
                      </div>
                    </article>
                  </div>

                  <div class="realtime-card">
                    <div class="realtime-heading">
                      <h3>今日实时</h3>
                      <span>更新时间：{{ formatTime(analytics?.generatedAt) }}</span>
                    </div>
                    <dl class="realtime-metrics">
                      <div v-for="item in realtimeMetrics" :key="item.label">
                        <dt>{{ item.label }}</dt>
                        <dd>
                          <strong>{{ item.value }}</strong>
                          <small>{{ item.unit }}</small>
                        </dd>
                      </div>
                    </dl>
                  </div>
                </div>
              </section>
            </div>

            <section class="workbench-card fill-panel" aria-label="数据填报概览">
              <WorkbenchPanelHeader title="数据填报概览" @detail="go(workbenchLinks.fill)" />
              <div v-loading="fillLoading" class="fill-body" :aria-busy="fillLoading">
                <table class="fill-table">
                  <thead>
                    <tr>
                      <th>名称</th>
                      <th>任务起止日期</th>
                      <th>任务状态</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="row in fillRows" :key="row.noticeId">
                      <td :title="row.title">{{ row.title }}</td>
                      <td>{{ row.period }}</td>
                      <td>
                        <span :class="['status-line', `is-${row.status}`]">
                          <i aria-hidden="true"></i>
                          {{ row.statusLabel }}
                        </span>
                      </td>
                    </tr>
                    <tr v-if="!fillLoading && !fillRows.length">
                      <td colspan="3" class="panel-state">{{
                        fillError ? "填报通知加载失败" : "暂无填报通知"
                      }}</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </section>
          </div>
        </div>
      </div>
    </div>
  </page-wrapper>
</template>

<script setup lang="ts">
  import { computed, nextTick, onBeforeUnmount, onMounted, ref } from "vue";
  import { useRouter } from "vue-router";
  import handleIcon from "./images/handle.svg";
  import trendDownIcon from "./images/trend-down.svg";
  import trendUpIcon from "./images/trend-up.svg";
  import WorkbenchPanelHeader from "./components/WorkbenchPanelHeader.vue";
  import { workbenchLinks } from "./data";
  import { queryIndustryIndicators, type IndustryIndicators } from "../../services/indicators";
  import { industryGroups } from "./industry-indicators";
  import {
    queryWarningOverview,
    queryAnalyticsOverview,
    queryFillOverview,
    type WarningOverview,
    type AnalyticsOverview,
    type FillOverviewRow,
  } from "../../services/api";
  import {
    analyticsCards,
    todayMetrics,
    warningRows as createWarningRows,
    fillRows as createFillRows,
    barHeight,
    formatTime,
  } from "./overview";

  defineOptions({ name: "RegulatorWorkbench" });

  const DESIGN_CANVAS_WIDTH = 1680;
  const DESIGN_CANVAS_HEIGHT = 998;
  const viewportRef = ref<HTMLElement>();
  const canvasRef = ref<HTMLElement>();
  const canvasScale = ref(1);
  const canvasDesignHeight = ref(DESIGN_CANVAS_HEIGHT);
  const canvasSlotWidth = ref(DESIGN_CANVAS_WIDTH);
  const canvasSlotHeight = ref(DESIGN_CANVAS_HEIGHT);
  let canvasResizeObserver: ResizeObserver | undefined;
  let canvasScaleFrame = 0;

  const router = useRouter();
  const indicators = ref<IndustryIndicators | null>(null);
  const indicatorsLoading = ref(false);
  const indicatorsError = ref(false);
  const indicatorGroups = computed(() => industryGroups(indicators.value));

  async function loadIndicators() {
    indicatorsLoading.value = true;
    indicatorsError.value = false;
    try {
      indicators.value = await queryIndustryIndicators();
      indicatorsError.value = indicators.value === null;
    } catch {
      indicators.value = null;
      indicatorsError.value = true;
    } finally {
      indicatorsLoading.value = false;
      await nextTick();
      scheduleCanvasScale();
    }
  }
  const warnings = ref<WarningOverview | null>(null);
  const analytics = ref<AnalyticsOverview | null>(null);
  const fill = ref<FillOverviewRow[]>([]);
  const warningsLoading = ref(false);
  const analyticsLoading = ref(false);
  const fillLoading = ref(false);
  const warningsError = ref(false);
  const analyticsError = ref(false);
  const fillError = ref(false);
  const warningCategories = computed(() => warnings.value?.categories ?? []);
  const warningRows = computed(() => createWarningRows(warnings.value));
  const analyticsMetrics = computed(() => analyticsCards(analytics.value));
  const realtimeMetrics = computed(() => todayMetrics(analytics.value));
  const fillRows = computed(() => createFillRows(fill.value));

  async function loadWarnings() {
    warningsLoading.value = true;
    warningsError.value = false;
    try {
      warnings.value = await queryWarningOverview();
      warningsError.value = warnings.value === null;
    } catch {
      warnings.value = null;
      warningsError.value = true;
    } finally {
      warningsLoading.value = false;
    }
  }

  async function loadAnalytics() {
    analyticsLoading.value = true;
    analyticsError.value = false;
    try {
      analytics.value = await queryAnalyticsOverview();
      analyticsError.value = analytics.value === null;
    } catch {
      analytics.value = null;
      analyticsError.value = true;
    } finally {
      analyticsLoading.value = false;
    }
  }

  async function loadFill() {
    fillLoading.value = true;
    fillError.value = false;
    try {
      const rows = await queryFillOverview();
      fill.value = rows ?? [];
      fillError.value = rows === null;
    } catch {
      fill.value = [];
      fillError.value = true;
    } finally {
      fillLoading.value = false;
    }
  }

  function openCategory(noticeType: string) {
    void router.push({ path: workbenchLinks.notices, query: { noticeType, noticeStatus: "PUBLISHED" } });
  }

  function openWarning(noticeId: string) {
    void router.push({ path: "/warning-notice/regulator/Detail", query: { noticeId } });
  }

  function go(path: string) {
    void router.push(path);
  }

  function syncCanvasScale() {
    const viewport = viewportRef.value;
    if (!viewport) return;

    const viewportWidth = viewport.clientWidth;
    if (viewportWidth <= 0) return;

    const scale = viewportWidth / DESIGN_CANVAS_WIDTH;
    const fillCanvasHeight = viewport.clientHeight / scale;
    const contentHeight = canvasRef.value?.firstElementChild?.scrollHeight ?? 0;
    const canvasHeight = Math.max(DESIGN_CANVAS_HEIGHT, fillCanvasHeight, contentHeight);

    canvasScale.value = scale;
    canvasDesignHeight.value = canvasHeight;
    canvasSlotWidth.value = DESIGN_CANVAS_WIDTH * scale;
    canvasSlotHeight.value = Math.ceil(canvasHeight * scale);
  }

  function scheduleCanvasScale() {
    if (canvasScaleFrame) return;
    canvasScaleFrame = requestAnimationFrame(() => {
      canvasScaleFrame = 0;
      syncCanvasScale();
    });
  }

  onMounted(async () => {
    void loadIndicators();
    void loadWarnings();
    void loadAnalytics();
    void loadFill();
    await nextTick();
    syncCanvasScale();
    canvasResizeObserver = new ResizeObserver(scheduleCanvasScale);
    if (viewportRef.value) canvasResizeObserver.observe(viewportRef.value);
    if (canvasRef.value) canvasResizeObserver.observe(canvasRef.value);
  });

  onBeforeUnmount(() => {
    canvasResizeObserver?.disconnect();
    if (canvasScaleFrame) cancelAnimationFrame(canvasScaleFrame);
  });
</script>

<style scoped lang="scss">
  .panel-state {
    color: #777;
    text-align: center;
  }

  .regulator-workbench {
    box-sizing: border-box;
    width: 100%;
    height: 100%;
    min-height: 0;
    overflow: auto;
    background: #eef3fb;
    color: #36373a;
    font-family: "PingFang SC", "Microsoft YaHei", "Helvetica Neue", Arial, sans-serif;
    font-variant-numeric: tabular-nums;
    scrollbar-gutter: stable;
  }

  .workbench-slot {
    position: relative;
    flex: none;
  }

  .workbench-canvas {
    position: absolute;
    top: 0;
    left: 0;
    width: 1680px;
    min-height: 998px;
    background: #eef3fb;
    transform-origin: top left;
    will-change: transform;
  }

  .workbench-inner {
    display: flex;
    box-sizing: border-box;
    width: 100%;
    height: auto;
    min-height: 998px;
    flex-direction: column;
    padding: 10px;
  }

  .workbench-card {
    display: flex;
    min-width: 0;
    box-sizing: border-box;
    flex-direction: column;
    gap: 16px;
    overflow: hidden;
    padding: 16px 0;
    border-radius: 8px;
    background: #ffffff;
  }

  .indicator-panel {
    min-height: 212px;
    flex: none;
  }

  .indicator-grid {
    display: grid;
    grid-template-columns: repeat(7, minmax(0, 1fr));
    gap: 10px;
    padding: 0 12px;
  }

  .indicator-card {
    display: flex;
    min-width: 0;
    min-height: 120px;
    box-sizing: border-box;
    flex-direction: column;
    gap: 8px;
    padding: 12px;
    border-left: 3px solid var(--indicator-color);
    border-radius: 4px;
    background: var(--indicator-background);
  }

  .indicator-heading {
    display: flex;
    min-width: 0;
    align-items: center;
  }

  .indicator-heading h3 {
    overflow: hidden;
    width: 100%;
    margin: 0;
    color: #333333;
    font-size: 14px;
    font-weight: 600;
    line-height: 20px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .indicator-metrics {
    display: flex;
    min-width: 0;
    flex-direction: column;
    gap: 4px;
    margin: 0;
  }

  .indicator-metrics > div {
    display: flex;
    min-width: 0;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    line-height: 18px;
  }

  .indicator-metrics dt {
    color: #666666;
    font-size: 12px;
    font-weight: 500;
    overflow-wrap: anywhere;
  }

  .indicator-metrics dd {
    display: flex;
    flex: none;
    align-items: flex-end;
    gap: 4px;
    margin: 0;
    white-space: nowrap;
  }

  .indicator-metrics strong {
    color: #333333;
    font-family: "DIN", "DIN Alternate", "Roboto Condensed", "PingFang SC", sans-serif;
    font-size: 16px;
    font-weight: 700;
    line-height: 18px;
  }

  .indicator-metrics small {
    color: #909298;
    font-size: 12px;
    font-weight: 500;
    line-height: 18px;
  }

  .workbench-main-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px;
    margin-top: 10px;
    flex: none;
  }

  .warning-panel,
  .analytics-panel {
    height: 442px;
  }

  .warning-panel-body {
    display: flex;
    min-width: 0;
    flex-direction: column;
    gap: 10px;
    padding: 0 20px;
  }

  .warning-category-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 10px;
  }

  .warning-category {
    display: flex;
    min-width: 0;
    height: 42px;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    padding: 0 12px;
    border: 1px solid #edf0f6;
    border-radius: 4px;
    background: linear-gradient(180deg, rgba(53, 115, 243, 0.05) 0%, rgba(53, 115, 243, 0) 100%);
    color: #666666;
    cursor: pointer;
    font: inherit;
    font-size: 12px;
    font-weight: 500;
    text-align: left;
  }

  .warning-category > span {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .warning-category strong {
    flex: none;
    color: #3573f3;
    font-family: "DIN", "DIN Alternate", "Roboto Condensed", "PingFang SC", sans-serif;
    font-size: 16px;
    font-weight: 700;
    line-height: 18px;
  }

  .warning-category small {
    color: #909298;
    font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
    font-size: 12px;
    font-weight: 500;
  }

  .warning-category:hover {
    border-color: #cbd9f8;
    background: linear-gradient(180deg, rgba(53, 115, 243, 0.08) 0%, rgba(53, 115, 243, 0.02) 100%);
  }

  .warning-category:focus-visible,
  .inline-action:focus-visible {
    border-radius: 2px;
    outline: 2px solid rgba(53, 115, 243, 0.55);
    outline-offset: 2px;
  }

  .table-scroll {
    min-width: 0;
    overflow-x: auto;
    scrollbar-width: thin;
  }

  .warning-table-scroll {
    overflow-x: auto;
    overflow-y: hidden;
    border-radius: 8px 8px 0 0;
    background: #ffffff;
  }

  .warning-table {
    width: 100%;
    min-width: 785px;
    table-layout: fixed;
    border-collapse: collapse;
    font-size: 12px;
  }

  .warning-table th,
  .warning-table td {
    box-sizing: border-box;
    padding: 0 10px;
    border-bottom: 1px solid #edf0f6;
    text-align: left;
    vertical-align: middle;
  }

  .warning-table th {
    height: 32px;
    background: #f8f8f8;
    color: #282828;
    font-weight: 600;
    line-height: 20px;
    text-align: center;
  }

  .warning-table td {
    height: 56px;
    background: #ffffff;
    color: #333333;
    font-weight: 500;
  }

  .warning-table th:nth-child(1),
  .warning-table td:nth-child(1) {
    width: 174px;
  }

  .warning-table th:nth-child(2),
  .warning-table td:nth-child(2) {
    width: 129px;
  }

  .warning-table th:nth-child(3),
  .warning-table td:nth-child(3) {
    width: 150px;
  }

  .warning-table th:nth-child(4),
  .warning-table td:nth-child(4) {
    width: 270px;
  }

  .warning-table th:nth-child(5),
  .warning-table td:nth-child(5) {
    width: 62px;
  }

  .warning-table tbody tr:hover td {
    background: #fbfcff;
  }

  .warning-title-cell {
    overflow: hidden;
  }

  .warning-title {
    display: -webkit-box;
    overflow: hidden;
    line-height: 17px;
    text-overflow: ellipsis;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
  }

  .nowrap-cell {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .status-cell {
    padding: 0 6px 0 10px;
    line-height: 19px;
  }

  .status-stack {
    display: flex;
    min-height: 56px;
    flex-direction: column;
    justify-content: center;
    gap: 4px;
  }

  .progress-line {
    display: flex;
    align-items: center;
    gap: 10px;
    color: #666666;
    font-size: 12px;
    font-weight: 500;
    line-height: 17px;
    white-space: nowrap;
  }

  .progress-line > span {
    display: inline-flex;
    align-items: center;
    gap: 4px;
  }

  .progress-line b {
    color: #3573f3;
    font-family: "DIN", "DIN Alternate", "Roboto Condensed", "PingFang SC", sans-serif;
    font-weight: 500;
  }

  .progress-line .is-danger {
    color: #666666;
  }

  .progress-line .is-danger b {
    color: #c52b20;
  }

  .type-tag {
    display: inline-flex;
    max-width: 100%;
    height: 24px;
    align-items: center;
    justify-content: center;
    overflow: hidden;
    padding: 0 8px;
    border-radius: 2px;
    font-size: 12px;
    font-weight: 500;
    line-height: 17px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .type-tag.is-network {
    background: #ebf2ff;
    color: #3573f3;
  }

  .type-tag.is-vulnerability {
    background: #ffeceb;
    color: #c63025;
  }

  .type-tag.is-intelligence {
    background: #fff3eb;
    color: #a36438;
  }

  .type-tag.is-operation {
    background: #ebedff;
    color: #636aa8;
  }

  .status-line {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    color: #5b5d62;
    font-size: 12px;
    font-weight: 500;
    line-height: 19px;
    white-space: nowrap;
  }

  .status-line i {
    position: relative;
    display: inline-block;
    width: 10px;
    height: 10px;
    flex: none;
    border-radius: 50%;
    background: #f4f5f5;
  }

  .status-line i::after {
    position: absolute;
    inset: 2.5px;
    border-radius: 50%;
    background: #5b5d62;
    content: "";
  }

  .status-line.is-published {
    color: #2a9256;
  }

  .status-line.is-published i {
    background: #dff1e7;
  }

  .status-line.is-published i::after {
    background: #2a9256;
  }

  .status-line.is-rejected {
    color: #a2231a;
  }

  .status-line.is-rejected i {
    background: #f4dedc;
  }

  .status-line.is-rejected i::after {
    background: #a2231a;
  }

  .status-line.is-ended i {
    background: #f4f5f5;
  }

  .status-line.is-ended i::after {
    background: #5b5d62;
  }

  .inline-action {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    padding: 0;
    border: 0;
    background: transparent;
    color: #3573f3;
    cursor: pointer;
    font: inherit;
    font-size: 12px;
    font-weight: 500;
    white-space: nowrap;
  }

  .inline-action img {
    display: block;
    width: 12px;
    height: 12px;
  }

  .inline-action:hover {
    color: #1f5ed9;
    text-decoration: underline;
    text-underline-offset: 2px;
  }

  .panel-meta {
    color: #909298;
    font-size: 12px;
    white-space: nowrap;
  }

  .analytics-body {
    display: flex;
    min-width: 0;
    flex-direction: column;
    gap: 16px;
    padding: 0 20px;
  }

  .analytics-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16px;
  }

  .analytics-card {
    display: flex;
    min-width: 0;
    height: 124px;
    box-sizing: border-box;
    flex-direction: column;
    gap: 8px;
    padding: 16px 24px;
    border: 1px solid #edf0f6;
    border-radius: 4px;
    background: linear-gradient(180deg, rgba(53, 115, 243, 0.05) 0%, rgba(53, 115, 243, 0) 100%);
  }

  .analytics-title {
    overflow: hidden;
    width: 100%;
    margin: 0;
    color: #666666;
    font-size: 14px;
    font-weight: 500;
    line-height: 20px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .analytics-value-row {
    display: flex;
    min-width: 0;
    align-items: center;
    justify-content: space-between;
    gap: 10px;
  }

  .metric-comparison {
    display: inline-flex;
    flex: none;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    line-height: 18px;
    white-space: nowrap;
  }

  .metric-comparison img {
    display: block;
    width: 5.45px;
    height: 10px;
  }

  .metric-comparison.is-up {
    color: #d91622;
  }

  .metric-comparison.is-down {
    color: #1eb031;
  }

  .analytics-value {
    display: flex;
    align-items: flex-end;
    gap: 4px;
    margin: 0;
  }

  .analytics-value strong {
    color: #333333;
    font-family: "DIN", "DIN Alternate", "Roboto Condensed", "PingFang SC", sans-serif;
    font-size: 20px;
    font-weight: 700;
    line-height: 24px;
  }

  .analytics-value small {
    color: #909298;
    font-size: 12px;
    font-weight: 500;
    line-height: 20px;
  }

  .trend-bars {
    display: flex;
    height: 32px;
    align-items: flex-end;
    justify-content: space-between;
    margin-top: auto;
  }

  .trend-bars span {
    width: 6px;
    flex: none;
    border-radius: 1px 1px 0 0;
    background: linear-gradient(180deg, rgba(53, 115, 243, 0.5) 0%, rgba(53, 115, 243, 0.8) 100%);
  }

  .trend-bars span:nth-last-child(-n + 4) {
    background: linear-gradient(180deg, rgba(53, 115, 243, 0.7) 0%, #3573f3 100%);
  }

  .realtime-card {
    display: flex;
    height: 82px;
    box-sizing: border-box;
    flex-direction: column;
    justify-content: center;
    gap: 10px;
    padding: 16px 20px;
    border: 1px solid #edf0f6;
    border-radius: 4px;
    background: linear-gradient(180deg, rgba(53, 115, 243, 0.05) 0%, rgba(53, 115, 243, 0) 100%);
  }

  .realtime-heading {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 12px;
  }

  .realtime-heading h3 {
    margin: 0;
    color: #36373a;
    font-size: 14px;
    font-weight: 600;
    line-height: 20px;
  }

  .realtime-heading span {
    color: #909298;
    font-size: 12px;
    font-weight: 500;
    line-height: 20px;
    white-space: nowrap;
  }

  .realtime-metrics {
    display: flex;
    align-items: flex-start;
    justify-content: flex-start;
    gap: 48px;
    margin: 0;
  }

  .realtime-metrics > div {
    display: flex;
    min-width: 0;
    flex: none;
    align-items: center;
    gap: 6px;
    white-space: nowrap;
  }

  .realtime-metrics dt {
    color: #5b5d62;
    font-size: 12px;
    font-weight: 500;
  }

  .realtime-metrics dd {
    display: flex;
    align-items: baseline;
    gap: 6px;
    margin: 0;
  }

  .realtime-metrics strong {
    color: #36373a;
    font-family: "DIN", "DIN Alternate", "Roboto Condensed", "PingFang SC", sans-serif;
    font-size: 16px;
    font-weight: 500;
  }

  .realtime-metrics small {
    color: #909298;
    font-size: 12px;
  }

  .fill-panel {
    min-height: 304px;
    flex: 1;
    margin-top: 10px;
  }

  .fill-body {
    min-width: 0;
    overflow-x: auto;
    padding: 0 20px;
    scrollbar-width: thin;
  }

  .fill-table {
    width: 100%;
    min-width: 900px;
    table-layout: fixed;
    border-collapse: separate;
    border-spacing: 0;
    border-radius: 8px;
    font-size: 12px;
  }

  .fill-table tr {
    height: 32px;
  }

  .fill-table th,
  .fill-table td {
    height: 32px;
    box-sizing: border-box;
    padding: 0 10px;
    border-bottom: 1px solid #edf0f6;
    line-height: 17px;
    text-align: left;
    vertical-align: middle;
  }

  .fill-table th {
    background: #f8f8f8;
    color: #282828;
    font-weight: 600;
    line-height: 20px;
    text-align: center;
  }

  .fill-table td {
    background: #ffffff;
    color: #333333;
    font-weight: 500;
  }

  .fill-table th:nth-child(1),
  .fill-table td:nth-child(1) {
    width: 59%;
  }

  .fill-table th:nth-child(2),
  .fill-table td:nth-child(2) {
    width: 33%;
  }

  .fill-table th:nth-child(3),
  .fill-table td:nth-child(3) {
    width: 8%;
  }

  .fill-table tbody tr:hover td {
    background: #fbfcff;
  }

  .fill-table td:first-child {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
</style>
