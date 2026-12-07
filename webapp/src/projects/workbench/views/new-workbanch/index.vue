<template>
  <page-wrapper fixed-height content-full-height>
    <div ref="viewportRef" class="new-workbench">
      <div
        class="new-workbench-slot"
        :style="{ width: `${canvasSlotWidth}px`, height: `${canvasSlotHeight}px` }"
      >
        <div
          ref="canvasRef"
          class="new-workbench-canvas"
          :style="{ transform: `scale(${canvasScale})` }"
        >
          <WorkbenchPanel title="行业网络和信息安全关键指标" :detail-to="workbenchLinks.indicators">
            <div class="indicator-grid">
              <article
                v-for="indicator in indicators"
                :key="indicator.title"
                class="indicator-card"
                :style="{
                  '--indicator-color': indicator.color,
                  '--indicator-bg': indicator.background,
                }"
              >
                <h3>{{ indicator.title }}</h3>
                <dl>
                  <div
                    v-for="metric in indicator.metrics"
                    :key="metric.label"
                    class="indicator-metric"
                  >
                    <dt :title="metric.label">{{ metric.label }}</dt>
                    <dd
                      ><strong>{{ metric.value }}</strong
                      ><small>{{ metric.unit }}</small></dd
                    >
                  </div>
                </dl>
              </article>
            </div>
          </WorkbenchPanel>

          <div class="workbench-grid">
            <div class="workbench-column asset-column">
              <WorkbenchPanel title="行业科技资产底数概览" :detail-to="workbenchLinks.assets">
                <dl class="asset-grid">
                  <div v-for="asset in assets" :key="asset.label" class="stat-tile">
                    <dt>{{ asset.label }}</dt>
                    <dd
                      ><strong>{{ asset.value }}</strong
                      ><small>{{ asset.unit }}</small></dd
                    >
                  </div>
                </dl>
              </WorkbenchPanel>
              <WorkbenchPanel
                title="通报预警预览"
                :detail-to="workbenchLinks.notices"
                class="notice-panel"
              >
                <span v-if="noticesFailed">统计加载失败</span>
                <dl v-else class="notice-grid">
                  <div v-for="notice in notices" :key="notice.noticeType" class="notice-item">
                    <dt>{{ notice.noticeTypeName }}</dt
                    ><dd>{{ notice.noticeCount }}</dd>
                  </div>
                </dl>
              </WorkbenchPanel>
            </div>

            <nav class="security-overview" aria-label="证券期货业网络和信息安全业务入口">
              <SecurityOverviewSvg :entries="overviewEntries" />
            </nav>

            <div class="workbench-column monitor-column">
              <WorkbenchPanel title="网络攻防监测" @detail="openMonitorDetail('network')">
                <div class="network-content">
                  <div class="period-options" role="group" aria-label="网络攻防统计周期">
                    <kui-button
                      v-for="period in monitoringPeriods"
                      :key="period.value"
                      type="text"
                      :class="['period-button', { 'is-active': activePeriod === period.value }]"
                      :aria-pressed="activePeriod === period.value"
                      @click="activePeriod = period.value"
                      >{{ period.label }}</kui-button
                    >
                  </div>
                  <template v-if="networkStats">
                    <div class="attack-summary stat-tile">
                      <h3>监测发现攻击总数</h3>
                      <div class="attack-total">
                        <p
                          ><strong>{{ networkStats.attacks }}</strong
                          ><small>条</small></p
                        >
                        <span>共{{ networkStats.institutions }}家接入机构</span>
                      </div>
                    </div>
                    <div class="intelligence-summary stat-tile">
                      <h3>威胁情报下发数量</h3>
                      <dl class="intelligence-grid">
                        <div v-for="item in networkStats.intelligence" :key="item.label">
                          <dt>{{ item.label }}</dt>
                          <dd
                            ><strong>{{ item.value }}</strong
                            ><small>条</small></dd
                          >
                        </div>
                      </dl>
                    </div>
                  </template>
                  <kui-empty v-else class="network-empty" empty-text="该周期暂无监测数据" />
                </div>
              </WorkbenchPanel>

              <WorkbenchPanel title="交易运行监测" @detail="openMonitorDetail('trading')">
                <template #actions>
                  <kui-tooltip content="当前为设计示例数据，尚未接入实时监测接口" placement="top">
                    <span
                      ><kui-button type="text" class="refresh-button" disabled
                        >刷新</kui-button
                      ></span
                    >
                  </kui-tooltip>
                </template>
                <ul class="incident-list">
                  <li
                    v-for="incident in tradingIncidents"
                    :key="incident.name"
                    :class="incident.level"
                  >
                    <div class="incident-heading">
                      <h3><i aria-hidden="true"></i>{{ incident.name }}</h3>
                      <p
                        ><span>异常时长</span><strong>{{ incident.duration }}</strong></p
                      >
                    </div>
                    <ul class="incident-tags" aria-label="异常类型">
                      <li v-for="tag in incident.tags" :key="tag">{{ tag }}</li>
                    </ul>
                  </li>
                </ul>
              </WorkbenchPanel>

              <WorkbenchPanel
                title="行业专用软件漏洞库"
                :detail-to="workbenchLinks.vulnerabilities"
              >
                <dl class="vulnerability-grid">
                  <div v-for="item in vulnerabilities" :key="item.label" class="stat-tile">
                    <dt>{{ item.label }}</dt>
                    <dd
                      ><strong>{{ item.value }}</strong
                      ><small>{{ item.unit }}</small></dd
                    >
                  </div>
                </dl>
              </WorkbenchPanel>
            </div>
          </div>

          <kui-dialog
            v-model="monitorDetailVisible"
            :title="detailKind === 'network' ? '网络攻防监测详情' : '交易运行监测详情'"
            width="min(680px, calc(100vw - 32px))"
            append-to-body
            :show-footer="false"
            close-on-press-escape
          >
            <div class="monitor-detail">
              <p class="detail-note"
                >当前展示 Figma 设计示例数据，供页面预览，尚未接入实时监测接口。</p
              >
              <template v-if="detailKind === 'network'">
                <p class="detail-period">统计周期：{{ activePeriodLabel }}</p>
                <dl v-if="networkStats" class="detail-stats">
                  <div
                    ><dt>监测发现攻击总数</dt><dd>{{ networkStats.attacks }} 条</dd></div
                  >
                  <div
                    ><dt>接入机构</dt><dd>{{ networkStats.institutions }} 家</dd></div
                  >
                  <div v-for="item in networkStats.intelligence" :key="item.label">
                    <dt>{{ item.label }}</dt
                    ><dd>{{ item.value }} 条</dd>
                  </div>
                </dl>
                <kui-empty v-else empty-text="该周期暂无监测数据" />
              </template>
              <dl v-else class="detail-stats">
                <div v-for="incident in tradingIncidents" :key="incident.name">
                  <dt>{{ incident.name }} · {{ incident.tags.join("、") }}</dt
                  ><dd>{{ incident.duration }}</dd>
                </div>
              </dl>
            </div>
          </kui-dialog>
        </div>
      </div>
    </div>
  </page-wrapper>
</template>

<script lang="ts" setup name="NewWorkbench">
  import { computed, nextTick, onBeforeUnmount, onMounted, ref } from "vue";
  import { queryWarningNoticeTypeSummary, type WorkbenchWarningNoticeTypeSummary } from "../../services/api";
  import SecurityOverviewSvg from "./components/SecurityOverviewSvg.vue";
  import WorkbenchPanel from "./components/WorkbenchPanel.vue";
  import {
    assets,
    dailyNetworkStats,
    indicators,
    monitoringPeriods,
    overviewEntries,
    tradingIncidents,
    vulnerabilities,
    workbenchLinks,
    type MonitoringPeriod,
  } from "./data";

  const notices = ref<WorkbenchWarningNoticeTypeSummary[]>([]);
  const noticesFailed = ref(false);
  onMounted(async () => {
    try {
      notices.value = await queryWarningNoticeTypeSummary();
    } catch {
      noticesFailed.value = true;
    }
  });

  const activePeriod = ref<MonitoringPeriod>("day");
  const networkStats = computed(() => (activePeriod.value === "day" ? dailyNetworkStats : null));
  const activePeriodLabel = computed(
    () => monitoringPeriods.find((period) => period.value === activePeriod.value)?.label ?? "本日",
  );
  const monitorDetailVisible = ref(false);
  const detailKind = ref<"network" | "trading">("network");

  const DESIGN_CANVAS_WIDTH = 1680;
  const DESIGN_CANVAS_HEIGHT = 994;
  const viewportRef = ref<HTMLElement>();
  const canvasRef = ref<HTMLElement>();
  const canvasScale = ref(1);
  const canvasSlotWidth = ref(DESIGN_CANVAS_WIDTH);
  const canvasSlotHeight = ref(DESIGN_CANVAS_HEIGHT);
  let canvasResizeObserver: ResizeObserver | undefined;
  let canvasScaleFrame = 0;

  function syncCanvasScale() {
    const viewport = viewportRef.value;
    if (!viewport) return;

    const scale = Math.min(1, viewport.clientWidth / DESIGN_CANVAS_WIDTH);
    // Read the layout box, not animated descendants' scrollable overflow.
    const canvasHeight = canvasRef.value?.offsetHeight || DESIGN_CANVAS_HEIGHT;
    canvasScale.value = scale;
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

  function openMonitorDetail(kind: "network" | "trading") {
    detailKind.value = kind;
    monitorDetailVisible.value = true;
  }
</script>

<style scoped lang="scss">
  .new-workbench {
    box-sizing: border-box;
    height: 100%;
    min-height: 0;
    overflow: auto;
    scrollbar-gutter: stable;
    background: #eef3fb;
  }

  .new-workbench-slot {
    position: relative;
    flex: none;
  }

  .new-workbench-canvas {
    --workbench-primary: #3475ff;
    --workbench-text: #333;
    --workbench-muted: #777;
    position: absolute;
    top: 0;
    left: 0;
    width: 1680px;
    min-height: 994px;
    overflow: hidden;
    transform-origin: top left;
    container-type: inline-size;
    color: var(--workbench-text);
    font-size: 14px;
    font-variant-numeric: tabular-nums;
  }

  :where(h3, p, dl, dd, ul) {
    margin: 0;
  }
  :where(ul, li) {
    padding: 0;
    list-style: none;
  }
  .indicator-grid {
    display: grid;
    grid-template-columns: repeat(7, minmax(0, 1fr));
    gap: 10px;
    padding: 16px 12px;
  }

  .indicator-card {
    min-width: 0;
    min-height: 120px;
    padding: 10px;
    border-left: 3px solid var(--indicator-color);
    border-radius: 4px;
    background: linear-gradient(110deg, var(--indicator-bg), #fff);
  }

  .indicator-card h3 {
    margin-bottom: 8px;
    font-size: 14px;
    font-weight: 500;
    line-height: 20px;
  }
  .indicator-metric {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    gap: 6px;
    min-width: 0;
    height: 24px;
    line-height: 24px;
  }
  .indicator-metric dt {
    overflow: hidden;
    color: var(--workbench-muted);
    font-size: 12px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  .indicator-metric dd {
    flex-shrink: 0;
    white-space: nowrap;
  }
  .indicator-metric strong {
    font-size: 16px;
  }
  .new-workbench small {
    margin-left: 5px;
    color: #999;
    font-size: 12px;
    font-weight: 400;
  }

  .workbench-grid {
    display: grid;
    grid-template-columns: minmax(0, 1fr) minmax(0, 1.51fr) minmax(0, 1fr);
    align-items: stretch;
    gap: 10px;
    margin-top: 10px;
  }
  .workbench-column {
    display: flex;
    min-width: 0;
    min-height: 0;
    flex-direction: column;
    gap: 10px;
  }
  .asset-column > .workbench-panel,
  .monitor-column > .workbench-panel {
    display: flex;
    min-height: 0;
    flex-direction: column;
  }
  .asset-column > .workbench-panel:first-child {
    flex: 460 1 0;
  }
  .asset-column > .notice-panel {
    flex: 314 1 0;
  }
  .monitor-column > .workbench-panel:nth-child(1) {
    flex: 310 1 0;
  }
  .monitor-column > .workbench-panel:nth-child(2) {
    flex: 288 1 0;
  }
  .monitor-column > .workbench-panel:nth-child(3) {
    flex: 166 1 0;
  }
  .asset-grid,
  .notice-grid,
  .vulnerability-grid {
    display: grid;
    min-height: 0;
    flex: 1;
    grid-auto-rows: minmax(0, 1fr);
    align-content: stretch;
    gap: 12px;
    padding: 16px 20px;
  }
  .asset-grid,
  .notice-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .stat-tile {
    box-sizing: border-box;
    min-width: 0;
    padding: 16px;
    background: linear-gradient(110deg, #f4f7fd, #fff);
  }
  .stat-tile dt,
  .intelligence-grid dt {
    margin-bottom: 8px;
    color: var(--workbench-muted);
    line-height: 20px;
  }
  .stat-tile strong {
    font-size: 20px;
    line-height: 26px;
  }
  .stat-tile dd {
    white-space: nowrap;
  }
  .notice-grid {
    gap: 6px 10px;
  }
  .notice-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    min-width: 0;
    min-height: 52px;
    padding: 0 12px;
    border: 1px solid #e9eef6;
    border-radius: 4px;
    background: linear-gradient(110deg, #f5f8fe, #fff);
  }
  .notice-item dt {
    color: var(--workbench-muted);
  }
  .notice-item dd {
    color: var(--workbench-primary);
    font-size: 16px;
    font-weight: 600;
  }

  .security-overview {
    display: flex;
    align-items: center;
    justify-content: center;
    min-width: 0;
    overflow: hidden;
    background: #fff;
  }

  .network-content {
    min-height: 0;
    flex: 1;
    padding: 16px 20px;
  }
  .period-options {
    display: flex;
    width: max-content;
    margin: 0 0 12px auto;
    border: 1px solid #e8e8f1;
    border-radius: 4px;
  }
  .period-button {
    position: relative;
    width: 56px;
    height: 26px;
    margin: 0;
    padding: 0;
    border: 1px solid transparent;
    border-radius: 3px;
    color: #999;
    font-size: 12px;
  }
  .period-button.is-active {
    border-color: var(--workbench-primary);
    background: #edf3ff;
    color: var(--workbench-primary);
  }
  .network-content h3 {
    margin-bottom: 8px;
    font-size: 14px;
    font-weight: 500;
    line-height: 20px;
  }

  .network-content .stat-tile strong {
    line-height: 24px;
  }

  .intelligence-grid dt {
    margin-bottom: 6px;
  }
  .attack-summary {
    margin-bottom: 12px;
    padding-top: 12px;
    padding-bottom: 12px;
  }
  .attack-total {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 4px 12px;
  }
  .attack-total > span {
    color: var(--workbench-muted);
  }
  .intelligence-summary {
    padding-top: 12px;
    padding-bottom: 12px;
  }
  .intelligence-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 8px;
  }
  .network-empty {
    min-height: 190px;
  }
  .refresh-button {
    height: auto;
    margin: 0;
    padding: 0;
    font-size: 12px;
  }

  .incident-list {
    display: grid;
    min-height: 0;
    flex: 1;
    gap: 6px;
    padding: 16px 20px;
  }
  .incident-list > li {
    padding: 8px 16px;
    border-radius: 4px;
    background: #f9f0f1;
  }
  .incident-list > li.warning {
    background: #fbf7ef;
  }
  .incident-heading {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 4px 10px;
  }
  .incident-heading h3 {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    font-weight: 500;
    line-height: 20px;
  }
  .incident-heading i {
    width: 6px;
    height: 6px;
    border: 2px solid #f9c4c4;
    border-radius: 50%;
    background: #ed6262;
  }
  .warning .incident-heading i {
    border-color: #ffe0a2;
    background: #f4ad39;
  }
  .incident-heading p {
    display: flex;
    align-items: baseline;
    gap: 8px;
  }
  .incident-heading p span {
    color: var(--workbench-muted);
    font-size: 12px;
  }
  .incident-heading strong {
    color: #e62618;
    font-size: 18px;
    line-height: 22px;
  }
  .incident-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 4px;
    margin-top: 6px;
    padding-left: 18px;
  }
  .incident-tags li {
    padding: 1px 8px;
    background: #ececf0;
    color: #555b66;
    font-size: 12px;
    line-height: 20px;
  }
  .vulnerability-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 10px;
  }
  .vulnerability-grid .stat-tile {
    padding: 16px 12px;
  }

  .monitor-detail {
    color: #333;
    font-size: 14px;
    line-height: 1.6;
  }
  .detail-note {
    margin: 0 0 16px;
    padding: 12px;
    border-radius: 4px;
    background: #f4f7fd;
    color: #777;
  }
  .detail-period {
    margin: 0 0 8px;
  }
  .detail-stats {
    margin: 0;
  }
  .detail-stats > div {
    display: flex;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 8px;
    padding: 12px 0;
    border-bottom: 1px solid #eef0f4;
  }
  .detail-stats dd {
    margin: 0;
    font-weight: 600;
  }

  @container (max-width: 1400px) {
    .workbench-grid {
      grid-template-columns: minmax(0, 467fr) minmax(0, 706fr) minmax(0, 467fr);
      aspect-ratio: 1660 / 784;
    }
    .asset-grid {
      gap: 6px 8px;
      padding: 8px 12px;
    }
    .stat-tile {
      padding: 6px 10px;
    }
    .stat-tile dt,
    .intelligence-grid dt {
      margin-bottom: 3px;
      line-height: 16px;
    }
    .stat-tile strong {
      font-size: 18px;
      line-height: 22px;
    }
    .notice-grid {
      gap: 4px 8px;
      padding: 8px 12px;
    }
    .notice-item {
      min-height: 0;
      padding: 0 10px;
    }
    .notice-item dd {
      font-size: 15px;
    }
    .network-content {
      padding: 8px 12px;
    }
    .period-options {
      margin-bottom: 6px;
    }
    .period-button {
      height: 22px;
    }
    .network-content h3 {
      margin-bottom: 2px;
      line-height: 18px;
    }
    .attack-summary {
      margin-bottom: 6px;
      padding: 6px 10px;
    }
    .intelligence-summary {
      padding: 6px 10px;
    }
    .intelligence-grid dt {
      margin-bottom: 0;
    }
    .intelligence-grid dd strong {
      font-size: 18px;
      line-height: 22px;
    }
    .incident-list {
      gap: 4px;
      padding: 8px 10px;
    }
    .incident-list > li {
      padding: 5px 10px;
    }
    .incident-heading h3 {
      line-height: 18px;
    }
    .incident-heading strong {
      font-size: 16px;
      line-height: 18px;
    }
    .incident-tags {
      margin-top: 2px;
    }
    .incident-tags li {
      font-size: 11px;
      line-height: 15px;
    }
    .vulnerability-grid {
      gap: 8px;
      padding: 8px 10px;
    }
    .vulnerability-grid .stat-tile {
      padding: 6px 10px;
    }
  }
  @container (max-width: 980px) {
    .indicator-grid {
      grid-template-columns: repeat(4, minmax(0, 1fr));
    }
  }
  @container (max-width: 1100px) {
    .workbench-grid {
      aspect-ratio: auto;
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
    .asset-column > .workbench-panel:first-child,
    .asset-column > .notice-panel,
    .monitor-column > .workbench-panel:nth-child(1),
    .monitor-column > .workbench-panel:nth-child(2),
    .monitor-column > .workbench-panel:nth-child(3) {
      display: block;
      flex: none;
    }
    .asset-grid,
    .notice-grid,
    .vulnerability-grid,
    .network-content,
    .incident-list {
      flex: none;
    }
    .security-overview {
      --overview-max-width: 620px;
      grid-column: 1 / -1;
      grid-row: 2;
    }
  }
  @container (max-width: 600px) {
    .workbench-grid {
      grid-template-columns: 1fr;
    }
    .indicator-grid {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
    .security-overview {
      grid-column: auto;
      grid-row: auto;
    }
    .notice-item {
      font-size: 12px;
    }
  }
</style>
