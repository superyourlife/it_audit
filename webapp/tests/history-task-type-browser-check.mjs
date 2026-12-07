// Real history page and tree table with explicit API fixtures; no live database or services.
import assert from "node:assert/strict";
import { createRequire } from "node:module";
import { mkdir } from "node:fs/promises";
import { resolve } from "node:path";
const require = createRequire(import.meta.url);
const { createServer } = require("vite");
const vue = require("@vitejs/plugin-vue");
const { chromium } = require(
  resolve(
    process.env.USERPROFILE,
    ".cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright",
  ),
);
const output = process.argv[2] || resolve("node_modules/.cache/history-task-type");
if (!output) throw new Error("Pass screenshot output directory");
await mkdir(output, { recursive: true });
const common = { reportYear: "2024", status: "PASS", updateTime: "2026-10-29 10:00:00" };
const notice = {
  ...common,
  versionKey: "NOTICE:N2024",
  versionType: "NOTICE",
  noticeId: "N2024",
  versionName: "2024年度历史补录",
  reportVersion: "000003",
  selectedForm: "1020100;1080000",
  selectedFormNames: "人员投入;门户网站",
  startTime: "2026-11-01 00:00:00",
  deadlineTime: "2026-11-30 23:59:59",
  auditOption: "资料齐全，审核通过",
};
const autonomous = {
  ...common,
  versionKey: "REALTIME:TASK-A",
  versionType: "REALTIME",
  noticeId: "TASK-A",
  versionName: "机构自主变更任务A",
  reportVersion: "000010",
  selectedForm: "1010000;1020300;1020400;1080000;1120300;2020200",
  selectedFormNames:
    "机构基本信息;分管信息技术的公司领导;信息科技部门信息;门户网站;互联网资源信息;重大变更记录",
};
const rows = [
  {
    ...notice,
    children: [
      {
        ...notice,
        recordId: 222,
        annualRecordId: 222,
        realtimeRecordId: 223,
        subVersionName: "sub版本3",
      },
      {
        ...notice,
        recordId: 222,
        annualRecordId: null,
        realtimeRecordId: 222,
        reportVersion: "000002",
        subVersionName: "sub版本2",
      },
      {
        ...notice,
        recordId: 221,
        annualRecordId: 221,
        realtimeRecordId: 221,
        reportVersion: "000001",
        subVersionName: "sub版本1",
      },
    ],
  },
  {
    ...autonomous,
    children: [{ ...autonomous, recordId: 333, realtimeRecordId: 333, subVersionName: "sub版本1" }],
  },
  {
    ...autonomous,
    versionKey: "REALTIME:TASK-B",
    noticeId: "TASK-B",
    versionName: "机构自主变更任务B",
    status: "NON_SUBMITTED",
    children: [
      {
        ...autonomous,
        versionKey: "REALTIME:TASK-B",
        noticeId: "TASK-B",
        versionName: "机构自主变更任务B",
        status: "NON_SUBMITTED",
        recordId: 334,
        realtimeRecordId: 334,
        subVersionName: "sub版本1",
      },
    ],
  },
];
const modules = {
  http: `window.__historyCalls=[]; export const httpClient={
    get:async()=>({code:'0',data:[{reportYear:'2024'}]}),
    post:async(url,data)=>{window.__historyCalls.push({url,data});const all=${JSON.stringify(rows)}; const filtered=all.filter(row=>!data.versionType||row.versionType===data.versionType);return {code:'0',total:filtered.length,data:filtered}}};`,
  router: "export const useRouter=()=>({push:async()=>{}});",
  entry: `import {createApp,h} from 'vue'; import ElementPlus,* as E from 'element-plus';
    import 'element-plus/dist/index.css';
    import Page from '/src/projects/data-fill-management/views/history-update/index.vue';
    const app=createApp(Page); app.use(ElementPlus);
    for(const [name,component] of Object.entries({KuiForm:E.ElForm,KuiFormItem:E.ElFormItem,
      KuiRow:E.ElRow,KuiCol:E.ElCol,KuiDate:E.ElDatePicker,KuiButton:E.ElButton,KuiPagination:E.ElPagination})) app.component(name,component);
    app.component('KuiSelect',{props:['modelValue','options'],emits:['update:modelValue'],
      setup:(p,{emit,attrs})=>()=>h(E.ElSelect,{...attrs,modelValue:p.modelValue,
        'onUpdate:modelValue':v=>emit('update:modelValue',v)},()=>p.options.map(o=>h(E.ElOption,o)))});
    app.component('PageWrapper',{setup:(_, {slots})=>()=>h('main',slots.default?.())});app.mount('#app');`,
};
const fixturePlugin = {
  name: "history-browser-fixtures",
  enforce: "pre",
  resolveId(id) {
    if (id === "/__history_http.js") return "\0history-http";
    if (id === "/__history_router.js") return "\0history-router";
    if (id === "virtual:history-entry") return "\0history-entry";
  },
  load(id) {
    if (id.startsWith("\0history-")) return modules[id.slice(9)];
  },
  configureServer(server) {
    server.middlewares.use((request, response, next) => {
      if (request.url !== "/__history_check") return next();
      response.setHeader("Content-Type", "text/html; charset=utf-8");
      response.end(
        '<!doctype html><html lang="zh-CN"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>历史记录检查</title><style>body{margin:0;font-family:Microsoft YaHei,sans-serif}</style><div id="app"></div><script type="module" src="/@id/virtual:history-entry"></script></html>',
      );
    });
  },
};
const server = await createServer({
  configFile: false,
  appType: "custom",
  root: process.cwd(),
  plugins: [fixturePlugin, vue()],
  resolve: {
    alias: {
      "@szkingdom.koca/template/utils/http/request": "/__history_http.js",
      "vue-router": "/__history_router.js",
    },
  },
  css: { postcss: { plugins: [] } },
  cacheDir: "node_modules/.cache/history-browser-check",
  server: { host: "127.0.0.1", port: 0 },
  logLevel: "error",
  optimizeDeps: { noDiscovery: true, entries: [], include: ["vue", "element-plus", "dayjs"] },
});
let browser, page;
const errors = [];
try {
  await server.listen();
  browser = await chromium.launch({ channel: "msedge", headless: true });
  page = await browser.newPage({ viewport: { width: 2100, height: 1100 } });
  page.on("pageerror", (error) => errors.push(error.message));
  await page.goto(`http://127.0.0.1:${server.httpServer.address().port}/__history_check`);
  await page.getByText("2024年度历史补录", { exact: true }).first().waitFor();
  const table = page.locator(".history-table");
  const visibleRows = () => table.locator(".el-table__row:visible");
  assert.equal(await visibleRows().count(), 3);
  const select = page
    .locator(".query-form .el-form-item")
    .filter({ hasText: "任务类型" })
    .locator(".el-select");
  async function choose(label, code, expectedRows) {
    await select.click();
    await page.getByRole("option", { name: label, exact: true }).click();
    await page.getByRole("button", { name: "查询", exact: true }).click();
    await page.waitForFunction(
      (type) => window.__historyCalls.at(-1)?.data.versionType === type,
      code,
    );
    await page.waitForFunction(
      (expected) =>
        document.querySelectorAll(".history-table .el-table__row--level-0").length === expected,
      expectedRows,
    );
  }
  await choose("主动报送", "REALTIME", 2);
  assert.equal(await visibleRows().getByText("主动报送", { exact: true }).count(), 2);
  assert.equal(await visibleRows().getByText("年度报送", { exact: true }).count(), 0);
  await choose("年度报送", "NOTICE", 1);
  assert.equal(await visibleRows().getByText("年度报送", { exact: true }).count(), 1);
  await table.locator(".el-table__expand-icon").first().click();
  await page.waitForFunction(
    () =>
      [...document.querySelectorAll(".history-table .el-table__row")].filter(
        (row) => row.getClientRects().length,
      ).length === 4,
  );
  assert.equal(await table.getByText("sub版本3", { exact: true }).count(), 1);
  await select.hover();
  await select.locator(".el-select__caret").click();
  await page.getByRole("button", { name: "查询", exact: true }).click();
  await page.waitForFunction(
    () =>
      !window.__historyCalls.at(-1)?.data.versionType &&
      document.querySelectorAll(".history-table .el-table__row--level-0").length === 3,
  );
  await choose("主动报送", "REALTIME", 2);
  await page.getByRole("button", { name: "重置", exact: true }).click();
  await page.waitForFunction(
    () =>
      window.__historyCalls.at(-1)?.data.versionType === "" &&
      document.querySelectorAll(".history-table .el-table__row--level-0").length === 3,
  );
  assert.equal(await page.evaluate(() => window.__historyCalls.at(-1).data.pageNum), 1);
  for (const width of [1920, 1280]) {
    await page.setViewportSize({ width, height: 1000 });
    await page.screenshot({
      path: resolve(output, `history-task-type-${width}.png`),
      fullPage: true,
    });
  }
  assert.deepEqual(errors, []);
  console.log(
    JSON.stringify({
      result: "passed",
      checks:
        "task type options, filtered requests and rows, child versions, clear/reset, 1920/1280 layout",
      screenshots: output,
    }),
  );
} catch (error) {
  if (page) {
    await page.screenshot({ path: resolve(output, "history-failure.png"), fullPage: true });
    console.error(
      JSON.stringify({ errors, body: (await page.locator("body").innerText()).slice(0, 1500) }),
    );
  }
  throw error;
} finally {
  await browser?.close();
  await server.close();
}
