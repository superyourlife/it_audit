import assert from "node:assert/strict";
import { createRequire } from "node:module";
const require = createRequire(import.meta.url);
const { createServer } = require("vite"),
  vue = require("@vitejs/plugin-vue");
const { chromium } = require(process.env.PLAYWRIGHT_PATH || "playwright");
const root = "/src/projects/warning-notice/custom-form/";
const form = {
  filename: "模板.xlsx",
  multiple: false,
  fields: Array.from({ length: 30 }, (_, i) => ({
    id: "f" + i,
    label: "字段" + i,
    instruction: "",
    type: "text",
    required: false,
    dict: [],
  })),
};
const boot = `import {createApp,h,ref} from 'vue';import Element from 'element-plus';import 'element-plus/dist/index.css';
import Table from '${root}FeedbackTable.vue';import Designer from '${root}FormDesigner.vue';
import Institution from '${root}InstitutionForm.vue';
import {emptyNoticeForm} from '${root}types.ts';
const draftForm=ref(emptyNoticeForm());
const form=ref(${JSON.stringify(form)});const app=createApp({setup:()=>()=>h('main',[
 h(Institution,{class:'owner',form:{...form.value,fields:[{...form.value.fields[0],required:true}]},readonly:false,
 receipt:{receiptId:'r',customRevision:3,feedbackStatus:'FORM_RETURN',customRowsJson:'[{"f0":"正式答案"}]'},
 draft:'[{"f0":"补正草稿"}]',events:[{node:'FORM_RETURN',opinion:'需补正',actor:'监管',eventTime:'2026-12-01'}]}),
 h(Designer,{modelValue:draftForm.value,'onUpdate:modelValue':v=>draftForm.value=v}),
 h(Table,{form:{...form.value,multiple:true},orgLabel:v=>v,canReview:true,receipts:[{orgName:'测试机构',submitTime:'2026-12-01',receiptId:'a',customRevision:2,feedbackStatus:'FORM_REVIEW',customRowsJson:'[{"f0":"第一笔"},{"f0":"第二笔"}]'}]})])});app.use(Element);app.mount('#app');`;
const mock = `export const downloadFormTemplate=()=>window.downloadRequested=true,parseFormTemplate=async()=>(${JSON.stringify(form)});
export const formatDateTimeText=v=>v,reviewForm=async(...args)=>window.reviewArgs=args,saveFormRows=async(...args)=>window.formArgs=args;`;
const fixture = {
  name: "form-fixture",
  enforce: "pre",
  resolveId(id, from) {
    if (id === "virtual:form-entry") return "\0form-entry";
    if (from?.includes("custom-form/") && id === "../services/api") return "\0form-api";
  },
  load(id) {
    if (id === "\0form-entry") return boot;
    if (id === "\0form-api") return mock;
  },
  configureServer(server) {
    server.middlewares.use((req, res, next) => {
      if (req.url !== "/fixture") return next();
      res.setHeader("Content-Type", "text/html;charset=utf-8");
      res.end(
        '<meta name="viewport" content="width=device-width"><div id="app"></div><script type="module" src="/@id/virtual:form-entry"></script>',
      );
    });
  },
};
const server = await createServer({
  configFile: false,
  root: process.cwd(),
  plugins: [fixture, vue()],
  css: { postcss: { plugins: [] } },
  cacheDir: "node_modules/.cache/warn-form-check",
  server: { host: "127.0.0.1", port: 0 },
  logLevel: "error",
  optimizeDeps: { noDiscovery: true, entries: [], include: ["vue", "element-plus"] },
});
let browser;
try {
  await server.listen();
  browser = await chromium.launch({ channel: "msedge" });
  const page = await browser.newPage({ viewport: { width: 1150, height: 800 } });
  const errors = [];
  page.on("pageerror", (e) => errors.push(e.message));
  await page.goto("http://127.0.0.1:" + server.httpServer.address().port + "/fixture");
  const owner = page.locator(".owner");
  assert.equal(await owner.locator("input").inputValue(), "补正草稿");
  await owner.locator("input").fill("新的草稿");
  await owner.getByRole("button", { name: "保存草稿" }).click();
  assert.deepEqual(await page.evaluate(() => window.formArgs), ["r", 3, [{ f0: "新的草稿" }], false]);
  await owner.locator("input").fill("");
  await owner.getByRole("button", { name: "提交审核" }).click();
  await page.getByText("第 1 条 · 字段0：必填", {exact:true}).waitFor();
  const designer = page.locator(".designer");
  assert.equal(await designer.locator("tbody tr").count(), 0);
  assert.ok(await designer.getByRole("button", { name: "机构端预览" }).isDisabled());
  await designer.getByRole("button", { name: "下载默认模板" }).click();
  assert.equal(await page.evaluate(() => window.downloadRequested), true);
  assert.equal(await designer.locator("tbody tr").count(), 0);
  await designer.getByRole("button", { name: "新增字段" }).click();
  assert.equal(await designer.locator("tbody tr").count(), 1);
  assert.equal(await designer.locator("tbody td:first-child input").inputValue(), "");
  await designer.getByRole("button", { name: "删除" }).click();
  await designer.locator('input[type="file"]').setInputFiles({
    name: "模板.xlsx", mimeType: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", buffer: Buffer.from("mock"),
  });
  await designer.getByText("模板.xlsx", { exact: true }).waitFor();
  assert.equal(await designer.locator("tbody tr").count(), 30);
  await page.getByRole("button", { name: "新增字段", exact: true }).click();
  assert.equal(await page.locator(".designer tbody tr").count(), 31);
  await page.locator(".designer tbody tr").last().getByRole("button", { name: "删除" }).click();
  await page.getByText("允许多条明细", { exact: true }).click();
  await page.getByRole("button", { name: "机构端预览" }).click();
  await page.locator(".designer").getByRole("button", { name: "新增明细" }).click();
  assert.equal(await page.locator(".designer fieldset").count(), 2);
  await page.getByRole("button", { name: "返回配置" }).click();
  for (const width of [1150, 520]) {
    await page.setViewportSize({ width, height: 800 });
    const geometry = await page
      .locator(".feedback-table .el-scrollbar__wrap")
      .first()
      .evaluate((el) => ({
        inner: el.scrollWidth,
        view: el.clientWidth,
        page: document.documentElement.scrollWidth,
      }));
    assert.ok(
      geometry.inner > geometry.view && geometry.page <= width + 2,
      JSON.stringify(geometry),
    );
  }
  await page.getByRole("row").filter({ hasText: "第二笔" }).getByRole("button", { name: "审核" }).click();
  const review = page.getByRole("dialog", { name: /整份审核（共 2 条明细）/ });
  await review.getByText("第一笔", { exact: true }).waitFor();
  await review.getByText("第二笔", { exact: true }).waitFor();
  await page.getByPlaceholder("审核意见（驳回时必填）").fill("请补充");
  await page.getByRole("button", { name: "驳回补正" }).click();
  assert.deepEqual(await page.evaluate(() => window.reviewArgs), ["a", 2, "REJECT", "请补充"]);
  assert.deepEqual(errors, []);
  console.log("Field editing, repeating rows, scoped scrolling and review action passed.");
} finally {
  await browser?.close();
  await server.close();
}
