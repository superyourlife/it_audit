// 实际Vue页面与CSS，使用本地HTTP客户端夹具；不代表实际后端联调。
import { createRequire } from "node:module";
import { resolve } from "node:path";
import { mkdir, readFile } from "node:fs/promises";
import assert from "node:assert/strict";
const require = createRequire(import.meta.url);
const { createServer } = require("vite");
const vue = require("@vitejs/plugin-vue");
const { chromium } = require(
  resolve(
    process.env.USERPROFILE,
    ".cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright",
  ),
);
const output = resolve("node_modules/.cache/workbench-overview");
const indicatorFixture = JSON.parse(
  await readFile(resolve("tests/fixtures/workbench-indicators.json"), "utf8"),
);
await mkdir(output, { recursive: true });
const entry = `
import {createApp,h} from 'vue';
import {createRouter,createMemoryHistory} from 'vue-router';
import Workbench from '/src/projects/workbench/views/regulator-workbench/index.vue';
const router=createRouter({history:createMemoryHistory(),routes:[{path:'/:pathMatch(.*)*',component:{render:()=>null}}]});
router.afterEach(to=>window.lastNavigation={path:to.path,query:to.query});
const app=createApp(Workbench);app.use(router);
app.component('page-wrapper',{setup:(_,ctx)=>()=>h('main',{style:'height:100vh'},ctx.slots.default?.())});
app.directive('loading',{});app.mount('#app');`;
const client = `
const types=['NETWORK_RISK','THREAT_INTEL','SOFTWARE_VULN','MINISTRY_NOTICE','TRADE_RISK','APP_SECURITY','ZERO_REPORT','OTHER'];
const names=['网络安全风险','威胁情报','行业专用软件漏洞','其他部委通报事项','交易运行风险','APP合规安全','重保零报告','其他事项'];
window.apiCalls=[];
export const httpClient={async post(url){
window.apiCalls.push(url);const mode=new URLSearchParams(location.search).get('mode');
if(mode==='error')throw new Error('fixture failure');
const empty=mode==='empty';
if(url.includes('techRisk/workbench/indicators'))return {data:empty?{batchId:null,metrics:[]}:${JSON.stringify(indicatorFixture)}};
if(url.includes('warning-notice/overview'))return {data:{categoryStatuses:["PUBLISHED","PENDING_AUDIT"],categories:types.map((noticeType,i)=>({noticeType,noticeTypeName:names[i],count:empty?0:i+1,total:empty?0:36})),
notices:empty?[]:['PUBLISHED','AUDIT_REJECTED','PENDING_AUDIT','COMPLETED'].map((noticeStatus,i)=>({noticeId:'N'+i,title:'真实通报'+i,noticeType:types[i],noticeStatus,deadlineTime:'2026-12-01T18:00:00',targetOrgCount:12,readCount:8,feedbackCount:5,overdueCount:2}))}};
if(url.includes('fill-notice/overview'))return {data:empty?[]:Array.from({length:6},(_,i)=>({noticeId:'F'+i,title:'真实填报通知'+i,startTime:'2026-11-01T09:00:00',deadlineTime:'2026-12-01T18:00:00',noticeStatus:['YXF','YJZ','YFB'][i%3]}))};
const values=empty?{loginCount:0,visitorCount:0,averageVisitMinutes:0,visitFrequency:0}:{loginCount:125,visitorCount:18,averageVisitMinutes:2.25,visitFrequency:4.17};
return {data:{startDate:'2026-10-21',endDate:'2026-11-19',generatedAt:'2026-11-19T12:00:00',current:values,previous:{...values,loginCount:0},today:values,
daily:Array.from({length:30},(_,i)=>({...values,date:new Date(Date.UTC(2026,9,21+i)).toISOString().slice(0,10),loginCount:empty?0:i}))}};
}};`;
const server = await createServer({
  configFile: false,
  root: process.cwd(),
  appType: "custom",
  plugins: [
    {
      name: "workbench-fixture",
      enforce: "pre",
      resolveId(id) {
        if (id === "virtual:workbench") return "\0workbench";
        if (id === "@szkingdom.koca/template/utils") return "\0client";
        if (id === "@szkingdom.koca/template/hooks/setting/useRootSetting") return "\0settings";
      },
      load(id) {
        if (id === "\0workbench") return entry;
        if (id === "\0client") return client;
        if (id === "\0settings")
          return "export const useRootSetting=()=>({getApiPrefix:{value:{AUDIT_URL_PREFIX:'audit/'}}});";
      },
      configureServer(instance) {
        instance.middlewares.use((req, res, next) => {
          if (req.url?.split("?")[0] !== "/__workbench") return next();
          res.setHeader("Content-Type", "text/html; charset=utf-8");
          res.end(
            '<!doctype html><html><head><style>body{margin:0}</style></head><body><div id="app"></div><script type="module" src="/@id/virtual:workbench"></script></body></html>',
          );
        });
      },
    },
    vue(),
  ],
  css: { postcss: { plugins: [] } },
  cacheDir: "node_modules/.cache/workbench-overview-vite",
  server: { host: "127.0.0.1", port: 0 },
  optimizeDeps: { noDiscovery: true, include: ["vue", "vue-router"] },
  logLevel: "error",
});
let browser;
try {
  await server.listen();
  browser = await chromium.launch({ channel: "msedge", headless: true });
  const page = await browser.newPage({ viewport: { width: 1920, height: 1200 } });
  const errors = [];
  page.on("pageerror", (error) => errors.push(error.message));
  const address = `http://127.0.0.1:${server.httpServer.address().port}/__workbench`;
  await page.goto(address);
  await page.getByText("真实填报通知0", { exact: true }).waitFor();
  assert.equal(await page.locator(".warning-table tbody tr").count(), 4);
  assert.match(await page.locator(".warning-category").first().textContent(), /网络安全风险/);
  assert.equal(await page.locator(".warning-title").first().textContent(), "真实通报0");
  assert.equal(await page.locator(".fill-table tbody tr").count(), 6);
  assert.equal(await page.locator(".analytics-panel button").count(), 0);
  assert.equal(await page.locator(".analytics-value strong").first().textContent(), "125");
  assert.match(await page.locator(".fill-table").textContent(), /已封板/);
  assert.match(await page.locator(".realtime-heading").textContent(), /2026-11-19 12:00:00/);
  assert.equal(await page.evaluate(() => window.apiCalls.length), 4);
  assert.equal(await page.locator(".indicator-card").count(), 7);
  assert.equal(await page.locator(".indicator-metrics > div").count(), 22);
  assert.match(await page.locator(".indicator-panel").textContent(), /IT人员比例/);
  assert.deepEqual(await page.locator(".indicator-heading h3").allTextContents(), [
    "安全治理",
    "关基安全",
    "运行安全",
    "人工智能安全",
    "网络安全",
    "数据安全",
    "供应链安全",
  ]);
  assert(
    !/中央处理器国产化率|云平台国产化率|重要及核心数据总量|年度信息技术投入总额/.test(
      await page.locator(".indicator-panel").textContent(),
    ),
  );
  assert.match(await page.locator(".indicator-panel").textContent(), /人工智能模型备案覆盖率/);
  assert(
    !/已备案AI模型|安全评估覆盖率|18.6/.test(await page.locator(".indicator-panel").textContent()),
  );
  assert(
    await page
      .locator(".indicator-card")
      .evaluateAll((cards) => cards.every((card) => card.scrollHeight <= card.clientHeight + 1)),
  );
  await page.locator(".warning-category").first().click();
  await page.waitForFunction(() => window.lastNavigation?.query.noticeType === "NETWORK_RISK");
  assert.deepEqual(await page.evaluate(() => window.lastNavigation.query), { noticeType: "NETWORK_RISK" });
  assert.equal(await page.locator(".warning-category strong").first().textContent(), "1");
  await page.locator(".warning-table .inline-action").first().click();
  await page.waitForFunction(() => window.lastNavigation?.query.noticeId === "N0");
  await page.locator(".fill-panel .panel-link").click();
  await page.waitForFunction(
    () => window.lastNavigation?.path === "/data-fill-management/views/notice-management/index",
  );
  for (const width of [1920, 1280]) {
    await page.setViewportSize({ width, height: 1200 });
    await page.locator(".warning-table-scroll").evaluate((element) => {
      element.scrollLeft = 0;
    });
    await page.screenshot({ path: resolve(output, `normal-${width}.png`), fullPage: true });
    assert(
      await page.evaluate(() => document.documentElement.scrollWidth <= window.innerWidth + 1),
    );
  }
  await page.goto(address + "?mode=empty");
  await page.getByText("暂无填报通知", { exact: true }).waitFor();
  assert.equal(await page.locator(".indicator-panel strong").count(), 22);
  assert(
    await page
      .locator(".indicator-panel strong")
      .evaluateAll((values) => values.every((value) => value.textContent === "--")),
  );
  assert.equal(await page.locator(".analytics-value strong").first().textContent(), "0");
  assert(
    await page
      .locator(".trend-bars span")
      .evaluateAll((bars) => bars.every((bar) => bar.style.height === "0%")),
  );
  await page.goto(address + "?mode=error");
  await page.getByText("埋点统计加载失败", { exact: true }).waitFor();
  await page.getByText("行业关键指标加载失败", { exact: true }).waitFor();
  assert.equal(await page.locator(".indicator-panel strong").count(), 22);
  assert(
    await page
      .locator(".indicator-panel strong")
      .evaluateAll((values) => values.every((value) => value.textContent === "--")),
  );
  assert.equal(await page.locator(".analytics-value strong").first().textContent(), "--");
  assert.match(await page.locator(".warning-table").textContent(), /通报预警加载失败/);
  assert.match(await page.locator(".fill-table").textContent(), /填报通知加载失败/);
  assert.deepEqual(errors, []);
  console.log(
    JSON.stringify({
      passed: true,
      screenshots: output,
      checks: ["normal", "empty", "error", "navigation", "1920/1280 layout"],
    }),
  );
} finally {
  await browser?.close();
  await server.close();
}
