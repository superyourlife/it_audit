import assert from "node:assert/strict";
import { readFileSync, readdirSync } from "node:fs";
import { resolve } from "node:path";
import { test } from "node:test";
import { requirePackage } from "./packages.mjs";

const ts = requirePackage("typescript", "5.");
const sfc = requirePackage("@vue/compiler-sfc", "3.5.13");
const root = resolve("src/projects/app-security");
const moduleCache = new Map();
function moduleUrl(relativePath) {
  if (moduleCache.has(relativePath)) return moduleCache.get(relativePath);
  const source = readFileSync(resolve(root, relativePath), "utf8");
  let output = ts.transpileModule(source, {
    compilerOptions: { target: ts.ScriptTarget.ES2022, module: ts.ModuleKind.ES2022 },
  }).outputText;
  output = output.replace(/from ["'](\.[^"']+)["']/g, (_, path) => {
    const dependency = resolve(root, relativePath, "..", `${path}.ts`).slice(root.length + 1);
    return `from "${moduleUrl(dependency)}"`;
  });
  const url = `data:text/javascript;base64,${Buffer.from(output).toString("base64")}`;
  moduleCache.set(relativePath, url);
  return url;
}
const config = await import(moduleUrl("config.ts"));
const response = await import(moduleUrl("services/response.ts"));
const urls = await import(moduleUrl("services/url.config.ts"));

// 提取实际配置的响应转换函数，保留生产中 body 数组 -> {total,data} 的处理。
const adaptorSource = readFileSync(resolve("src/settings/request.adaptor.ts"), "utf8");
const adaptorAst = ts.createSourceFile(
  "request.adaptor.ts",
  adaptorSource,
  ts.ScriptTarget.Latest,
  true,
);
const formatterNode = adaptorAst.statements.find(
  (node) => ts.isFunctionDeclaration(node) && node.name?.text === "responseFormatter",
);
assert.ok(formatterNode);
const formatterCode = ts.transpileModule(formatterNode.getText(adaptorAst), {
  compilerOptions: { target: ts.ScriptTarget.ES2022 },
}).outputText;
const formatResponse = new Function(
  "useAppStoreWithOut",
  `${formatterCode}; return responseFormatter;`,
)(() => ({ getAppSettings: { JWT_TOKEN_ENABLE: false } }));

async function apiWithResponse(payload) {
  let source = ts.transpileModule(readFileSync(resolve(root, "services/api.ts"), "utf8"), {
    compilerOptions: { target: ts.ScriptTarget.ES2022, module: ts.ModuleKind.ES2022 },
  }).outputText;
  source = source.replace(
    /import \{ httpClient \} from ["']@szkingdom.koca\/template\/utils["'];/,
    `const httpClient = { post: async () => (${JSON.stringify(payload)}) };`,
  );
  source = source.replace(/from ["'](\.[^"']+)["']/g, (_, path) => {
    const dependency = resolve(root, "services", `${path}.ts`).slice(root.length + 1);
    return `from "${moduleUrl(dependency)}"`;
  });
  return import(`data:text/javascript;base64,${Buffer.from(source).toString("base64")}`);
}

for (const kind of ["filing", "certification"]) {
  test(`${kind}证监局经过实际请求适配器转换后仍正确解析`, async () => {
    const names = [
      "上海市",
      "北京市",
      "合肥市",
      "天津市",
      "杭州市",
      "深圳市",
      "石家庄市",
      "长沙市",
    ];
    const raw = { code: "0", msg: "请求处理成功", detail: "", head: {}, body: names };
    const formatted = formatResponse({ data: raw, headers: {} }, { isTransformResponse: true });
    assert.equal(formatted.total, names.length);
    assert.deepEqual(formatted.data, names);
    const api = await apiWithResponse(formatted);
    assert.deepEqual(await api.queryBureaus(kind), names);
    // 既有分页解析仍保留总数，不通过修改公共拆包来解决下拉问题。
    assert.deepEqual(response.readPage({ total: 105, data: [{ id: "1" }] }), {
      rows: [{ id: "1" }],
      total: 105,
    });
  });
}

test("证监局兼容原始、转换后、外层data响应和空数组，保留业务名称", async () => {
  const names = ["浙局（业务填写）", "上海市", "浙局（业务填写）", "", "   "];
  for (const payload of [
    names,
    { body: names },
    { data: { body: names } },
    { total: names.length, data: names },
    { data: { total: names.length, data: names } },
  ]) {
    const api = await apiWithResponse(payload);
    assert.deepEqual(await api.queryBureaus("filing"), ["浙局（业务填写）", "上海市"]);
  }
  const empty = formatResponse(
    { data: { code: "0", body: [] }, headers: {} },
    { isTransformResponse: true },
  );
  const api = await apiWithResponse(empty);
  assert.deepEqual(await api.queryBureaus("certification"), []);
});

test("三类页面字段和筛选项与原型及后端一致", () => {
  assert.deepEqual(
    config.pageConfig.news.fields.map((field) => field.key),
    ["title", "type", "date"],
  );
  assert.equal(config.pageConfig.filing.columns.length, 18 - 2);
  for (const fields of [
    config.pageConfig.filing.fields,
    config.pageConfig.filing.columns,
    config.pageConfig.filing.filters,
  ]) {
    assert.ok(fields.some((field) => field.key === "unifiedSocialCreditCode"));
  }
  assert.equal(config.pageConfig.certification.columns.length, 11 - 2);
  assert.deepEqual(
    config.pageConfig.certification.filters.map((field) => field.key),
    ["appName", "platform", "org", "orgType", "bureau", "inspector", "certNo", "status"],
  );
});

test("备案和认证的机构类型及所属证监局覆盖列表、筛选和编辑配置", () => {
  assert.deepEqual(config.defaultDict.orgTypes, ["证券", "基金", "期货", "会管单位"]);
  for (const kind of ["filing", "certification"]) {
    for (const scope of ["fields", "columns", "filters"]) {
      const fields = config.pageConfig[kind][scope];
      assert.equal(fields.filter((field) => field.key === "bureau").length, 1);
      const type = fields.filter((field) => field.key === "orgType");
      assert.equal(type.length, 1);
      assert.equal(type[0].control, "select");
      assert.equal(type[0].options, "orgTypes");
      assert.ok(!type[0].required);
    }
  }
});

test("备案和认证证监局仅筛选改为下拉，分别查询业务表名称接口", () => {
  assert.equal(urls.apiUrl("filing", "bureaus"), "it-situation/api/safe-manage/filing/bureaus");
  assert.equal(
    urls.apiUrl("certification", "bureaus"),
    "it-situation/api/safe-manage/certification/bureaus",
  );
  assert.equal(urls.bureauUrl, undefined);
  assert.deepEqual(config.defaultDict.bureaus, []);
  for (const kind of ["filing", "certification"]) {
    const field = config.pageConfig[kind].filters.find((item) => item.key === "bureau");
    assert.equal(field.control, "select");
    assert.equal(field.options, "bureaus");
    assert.equal(
      config.pageConfig[kind].fields.find((item) => item.key === "bureau").control,
      undefined,
    );
  }
});

test("筛选不额外拼接通配符，清空日期后不保留旧条件，导出不含分页", () => {
  const query = config.buildQuery({ title: "A_%", type: "", appName: "测试" }, [
    "2026-10-01",
    "2026-10-15",
  ]);
  assert.deepEqual(query, {
    title: "A_%",
    appName: "测试",
    dateFrom: "2026-10-01",
    dateTo: "2026-10-15",
  });
  assert.deepEqual(config.buildQuery({ title: "" }, null), {});
  assert.ok(!("pageNum" in query));
  assert.ok(!("pageSize" in query));
});

test("备案编辑要求机构名称和信用代码必填", () => {
  for (const key of ["org", "unifiedSocialCreditCode"]) {
    assert.equal(
      config.pageConfig.filing.fields.find((field) => field.key === key)?.required,
      true,
    );
    assert.ok(!config.pageConfig.filing.filters.find((field) => field.key === key)?.required);
  }
  assert.ok(!config.pageConfig.certification.fields.find((field) => field.key === "org")?.required);
});

test("其它平台显示具体内容，空值使用统一占位符", () => {
  assert.equal(
    config.displayValue({ platform: "其它", other: "定制平台" }, "platform"),
    "定制平台",
  );
  assert.equal(config.displayValue({}, "title"), "-");
});

test("备案多平台兼容单值、去重解析和其它平台说明展示", () => {
  assert.deepEqual(config.platformValues(undefined), []);
  assert.deepEqual(config.platformValues(" /  / "), []);
  assert.deepEqual(config.platformValues("Android"), ["Android"]);
  assert.deepEqual(config.platformValues(" Android / iOS / Android /其它 /"), [
    "Android",
    "iOS",
    "其它",
  ]);
  assert.equal(
    config.displayValue({ platform: "Android/iOS/其它", other: "定制平台" }, "platform"),
    "Android/iOS/定制平台",
  );
  assert.equal(config.displayValue({ platform: "Android/iOS" }, "platform"), "Android/iOS");
  assert.equal(config.displayValue({ platform: "其它" }, "platform"), "其它");
  assert.equal(
    config.displayValue({ detectionDate: "2025-10-21" }, "detectionDate"),
    "2025年10月21日",
  );
  assert.equal(config.displayValue({ ipv6TrafficRatio: "0" }, "ipv6TrafficRatio"), "0");
});

test("兼容 Result/MapResult/分页响应，不丢失总数", () => {
  const row = { id: "1", title: "资讯" };
  assert.deepEqual(response.readPage({ body: { data: [row], total: 105 } }), {
    rows: [row],
    total: 105,
  });
  assert.deepEqual(response.readPage({ data: { body: { rows: [row], totalCount: 30 } } }), {
    rows: [row],
    total: 30,
  });
  assert.deepEqual(response.readPage({ body: [] }), { rows: [], total: 0 });
  assert.deepEqual(response.unwrapData({ body: { newsTypes: ["资讯"] } }), { newsTypes: ["资讯"] });
  assert.equal(response.unwrapData({ data: { body: "news-id" } }), "news-id");
});

test("资讯与名单文件接口使用实际 Controller 路径", () => {
  assert.equal(urls.apiUrl("news", "import"), "it-situation/api/safe-manage/news/导入");
  assert.equal(
    urls.apiUrl("news", "import-template"),
    "it-situation/api/safe-manage/news/下载导入模板",
  );
  assert.equal(urls.apiUrl("news", "export"), "it-situation/api/safe-manage/news/导出");
  assert.equal(urls.apiUrl("filing", "import"), "it-situation/api/safe-manage/filing/import");
  assert.equal(
    urls.apiUrl("certification", "export"),
    "it-situation/api/safe-manage/certification/export",
  );
});

function walk(directory) {
  return readdirSync(directory, { withFileTypes: true }).flatMap((item) => {
    const path = resolve(directory, item.name);
    return item.isDirectory() ? walk(path) : [path];
  });
}
for (const filename of walk(root).filter((path) => path.endsWith(".vue"))) {
  test(`Vue组件编译：${filename.slice(root.length + 1)}`, () => {
    const { descriptor, errors } = sfc.parse(readFileSync(filename, "utf8"), { filename });
    assert.deepEqual(errors, []);
    const script = sfc.compileScript(descriptor, {
      id: "app-security-check",
      inlineTemplate: true,
    });
    const compiled = ts.transpileModule(script.content, {
      compilerOptions: { target: ts.ScriptTarget.ES2022 },
      reportDiagnostics: true,
    });
    const failures = (compiled.diagnostics || []).filter(
      (item) => item.category === ts.DiagnosticCategory.Error,
    );
    assert.deepEqual(failures, []);
    for (const style of descriptor.styles) {
      const source = style.src
        ? readFileSync(resolve(filename, "..", style.src), "utf8")
        : style.content;
      const result = sfc.compileStyle({
        filename,
        source,
        id: "app-security-check",
        scoped: style.scoped,
        preprocessLang: style.lang,
        preprocessCustomRequire: (name) => requirePackage(name),
      });
      assert.deepEqual(result.errors, []);
    }
  });
}

test("导入明确区分增量/全量，保存须等待附件上传完成，详情不直接注入HTML", () => {
  const importer = readFileSync(resolve(root, "components/ImportDialog.vue"), "utf8");
  const editor = readFileSync(resolve(root, "components/RecordDialog.vue"), "utf8");
  assert.ok(importer.includes("增量导入：追加资讯"));
  assert.ok(importer.includes("确认全量覆盖"));
  assert.ok(editor.includes('sandbox=""'));
  assert.ok(editor.includes("saving.value || uploading.value"));
  assert.ok(!editor.includes('v-html="'));
  assert.ok(editor.includes('import { KuiRichtext } from "@szkingdom.koca.pro/richtext"'));
  assert.ok(editor.includes('script-src="/tinymce/tinymce.min.js"'));
});

test("权限与部门接口集中配置，写入口受服务端权限结果控制", () => {
  assert.equal(urls.permissionsUrl, "it-situation/api/safe-manage/permissions");
  assert.equal(urls.departmentUrl, "it-situation/api/user-department");
  const permission = readFileSync(
    resolve(root, "composables/useAppSecurityPermissions.ts"),
    "utf8",
  );
  assert.ok(permission.includes("const canWrite = ref(false)"));
  assert.ok(permission.includes("result?.canWrite === true"));
  const editor = readFileSync(resolve(root, "components/RecordDialog.vue"), "utf8");
  assert.ok(editor.includes('props.mode === "view" || !props.canWrite'));
  const importer = readFileSync(resolve(root, "components/ImportDialog.vue"), "utf8");
  assert.ok(importer.includes("!props.canWrite"));
});
