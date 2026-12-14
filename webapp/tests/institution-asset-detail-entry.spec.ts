/** @jest-environment node */
import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { compileScript, compileStyleAsync, compileTemplate, parse } from "@vue/compiler-sfc";
import ts from "typescript";
import * as Vue from "vue";
import { createMemoryHistory, createRouter } from "vue-router";
import * as categories from "../src/projects/data-fill-management/views/edit-fill-content/model/categories";

const editor = "src/projects/data-fill-management/views/edit-fill-content/";
const ledger =
  "src/projects/information-technology-ledger/views/institution-asset-ledger/index.vue";
const detail = "src/projects/data-fill-management/views/report-result/component/detail.vue";

test.each(["select", "save"])("form route resolves without a dynamic menu (%s)", (queryType) => {
  const source = readFileSync(resolve("src/router/routes/data-fill-management.ts"), "utf8");
  const javascript = ts.transpileModule(source, {
    compilerOptions: { module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2020 },
  }).outputText;
  const module = { exports: {} as { default: Parameters<typeof createRouter>[0]["routes"] } };
  new Function("require", "module", "exports", javascript)(
    () => ({ LAYOUT: { render: () => null } }),
    module,
    module.exports,
  );
  const router = createRouter({ history: createMemoryHistory(), routes: module.exports.default });
  const url =
    "/data-fill-management/views/edit-fill-content/index?orgCode=HG00001" +
    "&orgName=上海证券交易所&reportYear=2026&categoryCode=1010000&queryType=" +
    queryType +
    "&source=institution-asset-ledger";
  const matched = router.resolve(url);
  expect(matched.name).toBe("HistoryUpdateEditFillContent");
  expect(matched.matched).toHaveLength(2);
  expect(matched.query).toMatchObject({ orgCode: "HG00001", reportYear: "2026", queryType });
  expect(matched.meta.hideMenu).toBe(true);
  expect(router.resolve("/data-fill-management/views/report-result/component/detail").name).toBe(
    "DataFillReportDetail",
  );
});

function setup<T>(path: string, query: Record<string, string> = {}) {
  const route = Vue.reactive({ query });
  const push = jest.fn();
  const select = jest.fn().mockResolvedValue({ marker: "selected-year" });
  const download = jest.fn().mockResolvedValue(undefined);
  const post = jest.fn().mockResolvedValue(undefined);
  const markRead = jest.fn().mockResolvedValue(undefined);
  const filename = resolve(process.cwd(), path);
  const { descriptor } = parse(readFileSync(filename, "utf8"), { filename });
  const script = compileScript(descriptor, { id: path });
  const javascript = ts.transpileModule(script.content, {
    compilerOptions: { module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2020 },
  }).outputText;
  const component = {
    exports: {} as { default: { setup: (props: object, context: object) => T } },
  };
  const dependency = (id: string): unknown => {
    if (id === "vue")
      return {
        ...Vue,
        onMounted: jest.fn(),
        onActivated: jest.fn(),
        onDeactivated: jest.fn(),
        onBeforeUnmount: jest.fn(),
        provide: jest.fn(),
      };
    if (id === "vue-router") return { useRoute: () => route, useRouter: () => ({ push }) };
    if (id === "@szkingdom.koca/template/hooks")
      return { usePermission: () => ({ isAuth: () => true }) };
    if (id === "@szkingdom.koca/template/utils") return { httpClient: { post } };
    if (id === "element-plus") return { ElMessage: { success: jest.fn(), warning: jest.fn() } };
    if (id.endsWith("/services/ledger-api")) return {};
    if (id.endsWith("/model/categories")) return categories;
    if (id.endsWith("/model/formData"))
      return {
        cacheCategoryData: jest.fn(),
        responseBody: (value: unknown) => value,
        isRecord: (value: unknown) => !!value && typeof value === "object",
      };
    if (id.endsWith("/model/categoryQuery"))
      return {
        createCategoryQuery: () => ({
          invalidate: jest.fn(),
          load: async (context: unknown, fetch: (query: unknown) => Promise<unknown>) => ({
            current: true,
            data: await fetch(context),
          }),
        }),
      };
    if (id === "../../edit-fill-content/services/api")
      return {
        selectByCategoryCode: select,
        downloadByCategoryCode: download,
        getOwnerOrg: jest.fn().mockResolvedValue({ orgCode: query.orgCode, orgType: "ZQGS" }),
      };
    if (id === "../../notice-management/services/api")
      return { getInstitutionWorkNoticeDetail: markRead };
    if (id.endsWith("/services/api")) return {};
    if (id === "../url.config")
      return { default: { DownloadRegulatorReportDetail2: "existing-export" } };
    if (id.endsWith(".vue") || id.endsWith(".svg")) return {};
    throw new Error(`Unexpected dependency: ${id}`);
  };
  new Function("require", "module", "exports", "window", javascript)(
    dependency,
    component,
    component.exports,
    { history: { length: 1 } },
  );
  const scope = Vue.effectScope();
  const bindings = scope.run(() => component.exports.default.setup({}, { expose: jest.fn() }))!;
  return { bindings, route, push, select, download, post, markRead, stop: () => scope.stop() };
}

test("asset ledger opens latest form data with LAST and passes row year without versions", () => {
  const ctx = setup<{ queryModel: { reportYear: string }; openDetail: (row: object) => void }>(
    ledger,
  );
  ctx.bindings.queryModel.reportYear = "2026";
  ctx.bindings.openDetail({
    orgCode: "A",
    orgName: "机构A",
    reportYear: "2025",
    reportVersion: "basic-version",
    reportVersions: { "1010000": "basic-version", "1030000": "annual-version" },
    websiteUrl: "not-in-url",
  });
  expect(ctx.push).toHaveBeenCalledWith({
    path: "/data-fill-management/views/edit-fill-content/index",
    query: {
      orgCode: "A",
      orgName: "机构A",
      noticeId: "LAST",
      reportYear: "2025",
      categoryCode: "1010000",
      queryType: "select",
      source: "institution-asset-ledger",
    },
  });
  ctx.stop();
});

test("form entry selects the readonly page for detail and preserves the editable entry", () => {
  const ctx = setup<{ isDetail: Vue.ComputedRef<boolean> }>(editor + "index.vue", {
    queryType: "select",
  });
  expect(ctx.bindings.isDetail.value).toBe(true);
  ctx.route.query.queryType = "save";
  expect(ctx.bindings.isDetail.value).toBe(false);
  ctx.stop();
});

test("asset ledger leaves missing business values blank, preserves zero and opens latest detail without a year", () => {
  const ctx = setup<{
    formatCount: (value: unknown, unit: string) => string;
    openDetail: (row: object) => void;
  }>(ledger);
  for (const value of [null, undefined, ""]) {
    expect(ctx.bindings.formatCount(value, "个")).toBe("");
  }
  expect(ctx.bindings.formatCount(0, "个")).toBe("0 个");
  expect(ctx.bindings.formatCount(12.5, "万元")).toBe("12.5 万元");
  ctx.bindings.openDetail({ orgCode: "A", orgName: "未填报机构", reportYear: null });
  expect(ctx.push).toHaveBeenCalledWith({
    path: "/data-fill-management/views/edit-fill-content/index",
    query: {
      orgCode: "A",
      orgName: "未填报机构",
      noticeId: "LAST",
      reportYear: undefined,
      categoryCode: "1010000",
      queryType: "select",
      source: "institution-asset-ledger",
    },
  });
  ctx.stop();
});

interface DetailBindings {
  context: Vue.ComputedRef<{ version: string; noticeId: string; reportYear: string }>;
  activeKey: Vue.Ref<string>;
  navigationReady: Vue.Ref<boolean>;
  visibleCategoryCodes: Vue.Ref<string[]>;
  activeFormRef: Vue.Ref<{ setFormData: jest.Mock } | null>;
  loadCategoryData: () => Promise<void>;
  refreshFromRoute: () => Promise<void>;
  exportReportDetail: () => Promise<void>;
  goBack: () => void;
}
test.each(["2025", undefined])("ledger route parameters use existing detail query and download behavior (%s)", async (year) => {
  const ctx = setup<DetailBindings>(detail, {
    orgCode: "A",
    noticeId: "LAST",
    categoryCode: "1030000",
    source: "institution-asset-ledger",
    ...(year ? { reportYear: year } : {}),
  });
  ctx.bindings.navigationReady.value = true;
  ctx.bindings.activeFormRef.value = { setFormData: jest.fn() };
  await ctx.bindings.loadCategoryData();
  const context = {
    orgCode: "A",
    noticeId: "LAST",
    categoryCode: "1030000",
    version: "",
    queryType: "select",
    reportYear: year || "",
  };
  expect(ctx.select).toHaveBeenCalledWith({ ...context, year: year || "" });
  await ctx.bindings.exportReportDetail();
  const { reportYear, ...downloadParams } = context;
  expect(ctx.download).toHaveBeenCalledWith({ ...downloadParams, year: reportYear });
  expect(ctx.post).not.toHaveBeenCalled();
  ctx.bindings.goBack();
  expect(ctx.push).toHaveBeenCalledWith(
    "/information-technology-ledger/views/institution-asset-ledger/index",
  );
  ctx.stop();
});

test.each([ledger, detail, editor + "index.vue", editor + "EditFillContent.vue"])(
  "script, template and SCSS compile: %s",
  async (path) => {
    const filename = resolve(process.cwd(), path);
    const { descriptor, errors } = parse(readFileSync(filename, "utf8"), { filename });
    expect(errors).toEqual([]);
    const script = compileScript(descriptor, { id: path });
    expect(
      compileTemplate({
        source: descriptor.template!.content,
        filename,
        id: path,
        compilerOptions: { bindingMetadata: script.bindings },
      }).errors,
    ).toEqual([]);
    for (const style of descriptor.styles)
      expect(
        (
          await compileStyleAsync({
            source: style.content,
            filename,
            id: "data-v-detail-entry",
            scoped: true,
            preprocessLang: "scss",
          })
        ).errors,
      ).toEqual([]);
  },
);
