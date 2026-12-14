/** @jest-environment node */
import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { compileScript, compileTemplate, parse } from "@vue/compiler-sfc";
import ts from "typescript";
import * as Vue from "vue";
import dayjs from "dayjs";
import * as statuses from "../src/projects/data-fill-management/views/report-result/reportStatus";
import urls from "../src/projects/data-fill-management/views/history-update/url.config";
import * as reportListRefresh from "../src/projects/data-fill-management/views/history-update/reportListRefresh";

const filename = resolve("src/projects/data-fill-management/views/history-update/index.vue");
const { descriptor } = parse(readFileSync(filename, "utf8"), { filename });
const script = compileScript(descriptor, { id: "history-task-type" });
const js = ts.transpileModule(script.content, {
  compilerOptions: { module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2020 },
}).outputText;

function createPage() {
  const post = jest.fn().mockResolvedValue({ code: "0", data: [], total: 20 });
  let activate: (() => void) | undefined;
  const load = (name: string): unknown => {
    if (name === "vue") {
      return {
        ...Vue,
        onMounted: jest.fn(),
        onActivated: (callback: () => void) => {
          activate = callback;
        },
      };
    }
    if (name === "vue-router") return { useRouter: () => ({ push: jest.fn() }) };
    if (name === "element-plus") return { ElMessage: { error: jest.fn(), success: jest.fn() } };
    if (name === "@szkingdom.koca/template/utils/http/request")
      return { httpClient: { post, get: jest.fn() } };
    if (name === "./url.config") return { default: urls };
    if (name === "./reportListRefresh") return reportListRefresh;
    if (name === "../edit-fill-content/services/api") return { selectByCategoryCode: jest.fn() };
    if (name === "../report-result/reportStatus") return statuses;
    if (name === "dayjs") return { default: dayjs };
    if (name.endsWith(".svg") || name.endsWith(".vue")) return { default: {} };
    throw new Error(`Unknown dependency ${name}`);
  };
  const module = {
    exports: {} as {
      default: {
        setup: (
          props: object,
          context: object,
        ) => {
          queryModel: { versionType: string; reportYear: string; auditStatus: string };
          currentPage: Vue.Ref<number>;
          pageSize: Vue.Ref<number>;
          taskTypeOptions: { label: string; value: string }[];
          queryPage: (page?: number) => Promise<void>;
          resetQuery: () => void;
          openSubmitAudit: (row: Record<string, unknown>) => void;
          confirmSubmitAudit: () => Promise<void>;
          pagedRows: Vue.ComputedRef<Record<string, unknown>[]>;
          submitAuditDisabled: Vue.ComputedRef<boolean>;
          submitAuditVisible: Vue.Ref<boolean>;
          normalizeHistoryRow: (
            row: Record<string, unknown>,
            index: number,
          ) => { taskTypeDisplay: string };
        };
      };
    },
  };
  new Function("require", "module", "exports", js)(load, module, module.exports);
  return {
    page: module.exports.default.setup({}, { expose: jest.fn() }),
    post,
    activate: () => activate?.(),
  };
}

test("task type control and table share the two requested labels and real source codes", () => {
  const { page } = createPage();
  expect(page.taskTypeOptions).toEqual([
    { label: "主动报送", value: "REALTIME" },
    { label: "年度报送", value: "NOTICE" },
  ]);
  expect(page.normalizeHistoryRow({ versionType: "REALTIME" }, 0).taskTypeDisplay).toBe("主动报送");
  expect(page.normalizeHistoryRow({ versionType: "NOTICE" }, 1).taskTypeDisplay).toBe("年度报送");
  expect(page.normalizeHistoryRow({}, 2).taskTypeDisplay).toBe("—");
  expect(
    compileTemplate({
      source: descriptor.template!.content,
      filename,
      id: "history-task-type",
      compilerOptions: { bindingMetadata: script.bindings },
    }).errors,
  ).toEqual([]);
});

test.each(["REALTIME", "NOTICE"])(
  "sends %s together with existing conditions and retains it on subsequent pages",
  async (versionType) => {
    const { page, post } = createPage();
    page.queryModel.versionType = versionType;
    page.queryModel.reportYear = "2026";
    page.queryModel.auditStatus = "PASS";
    await page.queryPage(1);
    await page.queryPage(2);
    expect(post.mock.calls.map((call) => call[1])).toEqual([
      expect.objectContaining({ versionType, reportYear: "2026", auditStatus: "PASS", pageNum: 1 }),
      expect.objectContaining({ versionType, reportYear: "2026", auditStatus: "PASS", pageNum: 2 }),
    ]);
  },
);

test("reset clears the task type and queries page one", async () => {
  const { page, post } = createPage();
  page.queryModel.versionType = "REALTIME";
  page.currentPage.value = 2;
  page.resetQuery();
  await new Promise((resolveWait) => setImmediate(resolveWait));
  expect(page.queryModel.versionType).toBe("");
  expect(post).toHaveBeenLastCalledWith(
    urls.TableList,
    expect.objectContaining({ versionType: "", pageNum: 1 }),
  );
});

test("refreshes a saved task on activation and submits the refreshed version after a retry", async () => {
  const { page, post, activate } = createPage();
  const task = { noticeId: "N2026", status: "NON_SUBMITTED" };
  page.queryModel.versionType = "NOTICE";
  page.pageSize.value = 20;
  post.mockResolvedValueOnce({ code: "0", data: [{ ...task, reportVersion: "19" }], total: 50 });
  await page.queryPage(2);
  activate();
  expect(post).toHaveBeenCalledTimes(1);
  page.openSubmitAudit(page.pagedRows.value[0]);
  expect(page.submitAuditVisible.value).toBe(true);

  reportListRefresh.markReportListForRefresh();
  reportListRefresh.markReportListForRefresh();
  expect(post).toHaveBeenCalledTimes(1);
  post.mockResolvedValueOnce({ code: "1", msg: "查询失败" });
  activate();
  expect(page.submitAuditVisible.value).toBe(false);
  expect(page.submitAuditDisabled.value).toBe(true);
  await page.confirmSubmitAudit();
  await new Promise((resolveWait) => setImmediate(resolveWait));
  expect(page.submitAuditDisabled.value).toBe(true);
  expect(post).toHaveBeenLastCalledWith(
    urls.TableList,
    expect.objectContaining({ versionType: "NOTICE", pageNum: 2, pageSize: 20 }),
  );

  post.mockResolvedValueOnce({ code: "0", data: [{ ...task, reportVersion: "20" }], total: 50 });
  activate();
  await new Promise((resolveWait) => setImmediate(resolveWait));
  expect(page.submitAuditDisabled.value).toBe(false);
  activate();
  expect(post).toHaveBeenCalledTimes(3);
  page.openSubmitAudit(page.pagedRows.value[0]);
  await page.confirmSubmitAudit();
  expect(post).toHaveBeenNthCalledWith(4, urls.OrgSubmit, { noticeId: "N2026", version: "20" });
});
