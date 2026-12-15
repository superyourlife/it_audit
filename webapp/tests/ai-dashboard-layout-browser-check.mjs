// Real Vue/CSS layout regression with local fixtures; no business API calls.
import { createRequire } from "node:module";
import { resolve } from "node:path";
import { mkdir } from "node:fs/promises";
import assert from "node:assert/strict";

const require = createRequire(import.meta.url);
const { createServer } = require("vite");
const vue = require("@vitejs/plugin-vue");
const { chromium } = require(
  process.env.ASSET_PLAYWRIGHT_MODULE ||
    resolve(
      process.env.USERPROFILE,
      ".cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright",
    ),
);
const output = resolve(process.argv[2] || "node_modules/.cache/ai-dashboard-layout");
await mkdir(output, { recursive: true });
const base = "/src/projects/information-technology-ledger/views/institution-profile-management";
const entry = `
import { createApp, h, ref } from 'vue';
import AiDashboard from '${base}/components/dashboards/AiDashboard.vue';
import '${base}/styles/index.scss';
const codes = ['1090102','1090106','1090104','1090105'];
const labels = [['外购','自研'],['内部使用','对外服务'],['人机对话','文字生成','其他'],['合规管理','其他','投资研究','智能客服','风险管理']];
createApp({ setup() {
  const mode = ref('normal'); window.setFixture = value => mode.value = value;
  return () => h('main', { class: 'asset-page ai-page' }, [h(AiDashboard, {
    year:'2026', compareYear:'2025',
    statistics:{totals:{records:65,institutions:3},series:codes.map((code,i)=>({
      code,title:code,kind:'COUNT',unit:'个',
      data:(mode.value === 'empty' ? [] : mode.value === 'dense' ? Array.from({length:25},(_,j)=>'类别'+j) : labels[i])
        .map((name,j)=>({name,value:65-j}))
    }))},
    onSelect:(series,name)=>window.lastSelection={code:series.code,name}
  })]);
}}).mount('#app');`;
const server = await createServer({
  configFile: false,
  root: process.cwd(),
  appType: "custom",
  plugins: [
    {
      name: "ai-layout-fixture",
      resolveId: (id) => (id === "virtual:ai-layout" ? "\0ai-layout" : undefined),
      load: (id) => (id === "\0ai-layout" ? entry : undefined),
      configureServer(server) {
        server.middlewares.use((request, response, next) => {
          if (request.url !== "/__ai_layout") return next();
          response.setHeader("Content-Type", "text/html; charset=utf-8");
          response.end(
            '<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1"><style>body{margin:0}</style></head><body><div id="app"></div><script type="module" src="/@id/virtual:ai-layout"></script></body></html>',
          );
        });
      },
    },
    vue(),
  ],
  css: { postcss: { plugins: [] } },
  cacheDir: "node_modules/.cache/ai-layout-vite",
  server: { host: "127.0.0.1", port: 0 },
  optimizeDeps: { noDiscovery: true, include: ["vue", "echarts"] },
  logLevel: "error",
});
let browser;
try {
  await server.listen();
  browser = await chromium.launch({ channel: "msedge", headless: true });
  const page = await browser.newPage();
  const errors = [];
  page.on("pageerror", (error) => errors.push(error.message));
  await page.goto(`http://127.0.0.1:${server.httpServer.address().port}/__ai_layout`);
  await page.locator(".ai-bar").first().waitFor();
  for (const width of [1920, 1440, 1280, 1200, 1024, 760]) {
    await page.setViewportSize({ width, height: 1000 });
    for (const mode of ["normal", "dense", "empty"]) {
      await page.evaluate((mode) => window.setFixture(mode), mode);
      await page.waitForFunction(
        (mode) =>
          document.querySelectorAll(".ai-bar").length ===
          (mode === "empty" ? 19 : mode === "dense" ? 119 : 22),
        mode,
      );
      for (const facet of await page.locator(".ai-facet").all()) {
        const counts = (await facet.locator(".ai-bar-value").allTextContents()).map(Number);
        assert.deepEqual(counts, [...counts].sort((a, b) => b - a));
        if (mode === "empty") assert.ok(counts.every((count) => count === 0));
      }
      const failures = await page.evaluate(() => {
        const failures = [];
        for (const facet of document.querySelectorAll(".ai-facet")) {
          const list = facet.querySelector(".ai-bars");
          const rect = list.getBoundingClientRect();
          const parent = facet.getBoundingClientRect();
          if (rect.bottom > parent.bottom + 1) failures.push("list escapes facet");
          const bars = [...list.querySelectorAll(".ai-bar")].map((el) =>
            el.getBoundingClientRect(),
          );
          for (let i = 1; i < bars.length; i++)
            if (bars[i].top < bars[i - 1].bottom + 3) failures.push("overlapping bars");
          if (
            list.scrollHeight > list.clientHeight + 1 &&
            getComputedStyle(list).overflowY !== "auto"
          )
            failures.push("missing scroll");
        }
        return failures;
      });
      assert.deepEqual(failures, [], `${width}px ${mode}`);
      if (mode === "dense") {
        const last = page.locator('[data-facet="1090106"] .ai-bar').filter({ hasText: "类别24" });
        await last.click();
        assert.deepEqual(await page.evaluate(() => window.lastSelection), {
          code: "1090106",
          name: "类别24",
        });
      }
      if (mode === "normal")
        await page.locator(".ai-quad").screenshot({ path: resolve(output, `ai-${width}.png`) });
    }
  }
  assert.deepEqual(errors, []);
  console.log(
    "PASS: 6 viewport widths × normal/dense/empty; bar spacing, containment, scroll and selection.",
  );
} finally {
  await browser?.close();
  await server.close();
}
