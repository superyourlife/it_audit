import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { randomFillSync } from "node:crypto";
import { compileScript, compileStyle, parse } from "@vue/compiler-sfc";
import { flushPromises, mount } from "@vue/test-utils";
import { transpileModule, ModuleKind } from "typescript";
import { createMemoryHistory, createRouter } from "vue-router";
import { getJWT, httpClient, setJWT } from "@szkingdom.koca/template/utils";
import {
  getSsoCredential,
  getSsoLoginType,
  removeSsoCredential,
} from "../src/projects/sso/ssoLogin";
import {
  buildWeChatAuthorizeUrl,
  consumeZzjsWeChatCode,
  createZzjsWeChatSsoRouterGuard,
  getWeChatSsoRedirect,
  startZzjsWeChatSso,
} from "../src/projects/sso/zzjsWeChatSso";
import { shouldRedirectToZzjsHttpCas } from "../src/projects/sso/zzjsHttpSso";

jest.mock("@szkingdom.koca/template/utils", () => ({
  getJWT: jest.fn(() => ""),
  setJWT: jest.fn(),
  setSessionStorage: jest.fn((key: string, value: string) => sessionStorage.setItem(key, value)),
  setLocalStorage: jest.fn((key: string, value: string) => localStorage.setItem(key, value)),
  httpClient: { get: jest.fn() },
}));
jest.mock("@szkingdom.koca/template/hooks", () => ({
  useI18n: () => ({ t: (key: string) => key }),
  useRootSetting: () => ({ getApiPrefix: { value: { AUTHCENTER_URL_PREFIX: "it-authcenter/" } } }),
}));
jest.mock("../src/projects/sso/ssoConfig", () => ({
  isZzjsHttpSsoEnabled: true,
  isZzjsWeChatSsoEnabled: true,
  zzjsHttpCasLoginUrl: "https://cas.example.com/login",
  zzjsWeChatConfig: {
    authorizeUrl: "https://open.weixin.qq.com/connect/oauth2/authorize",
    corpId: "ww-test-corp",
    agentId: "1000001",
  },
}));

const config = jest.requireMock("../src/projects/sso/ssoConfig");
const mockGet = httpClient.get as jest.Mock;
const mockGetJWT = getJWT as jest.Mock;
const locationDescriptor = Object.getOwnPropertyDescriptor(window, "location")!;
const source = readFileSync(resolve(process.cwd(), "src/projects/sso/SsoLogin.vue"), "utf8");
const { descriptor, errors } = parse(source, { filename: "SsoLogin.vue" });
const script = compileScript(descriptor, { id: "sso-test", inlineTemplate: true });
const compiled = transpileModule(script.content, {
  compilerOptions: { module: ModuleKind.CommonJS },
}).outputText;
const componentModule = { exports: { default: {} } };
const localRequire = (id: string) =>
  id.startsWith("./") ? require(`../src/projects/sso/${id.slice(2)}`) : require(id);
new Function("require", "module", "exports", compiled)(
  localRequire,
  componentModule,
  componentModule.exports,
);

function mockNavigation() {
  const replace = jest.fn();
  const currentUrl = new URL(window.location.href);
  Object.defineProperty(window, "location", {
    configurable: true,
    value: {
      origin: currentUrl.origin,
      pathname: currentUrl.pathname,
      href: currentUrl.href,
      search: currentUrl.search,
      hash: currentUrl.hash,
      replace,
    },
  });
  return replace;
}

function createTestRouter() {
  return createRouter({
    history: createMemoryHistory(),
    routes: [{ path: "/:pathMatch(.*)*", component: { template: "<div />" } }],
  });
}

async function renderLogin(query = "") {
  const router = createTestRouter();
  await router.push(`/sso-login${query}`);
  const wrapper = mount(componentModule.exports.default, { global: { plugins: [router] } });
  await flushPromises();
  return { router, wrapper };
}

beforeEach(() => {
  jest.restoreAllMocks();
  jest.clearAllMocks();
  Object.defineProperty(window, "location", locationDescriptor);
  Object.defineProperty(window, "crypto", {
    configurable: true,
    value: { getRandomValues: (bytes: Uint8Array) => randomFillSync(bytes) },
  });
  window.history.replaceState({}, "", "/portal/index.html#/sso-login");
  sessionStorage.clear();
  localStorage.clear();
  jest.spyOn(window.navigator, "userAgent", "get").mockReturnValue("MicroMessenger wxwork");
  mockGet.mockReset();
  mockGetJWT.mockReturnValue("");
  config.isZzjsWeChatSsoEnabled = true;
  config.zzjsWeChatConfig.corpId = "ww-test-corp";
});

afterEach(() => {
  Object.defineProperty(window, "location", locationDescriptor);
});

test("SSO 页面脚本、模板和样式可以编译", () => {
  expect(errors).toEqual([]);
  expect(script.content).toContain("setup");
  const style = compileStyle({
    id: "sso-test",
    filename: "SsoLogin.vue",
    source: descriptor.styles[0].content,
    scoped: true,
  });
  expect(style.errors).toEqual([]);
});

test("静默授权参数包含 CorpId、AgentId、snsapi_base 和部署子路径回调", () => {
  const url = new URL(buildWeChatAuthorizeUrl(config.zzjsWeChatConfig, "state-1"));
  expect(Object.fromEntries(url.searchParams)).toEqual({
    appid: "ww-test-corp",
    agentid: "1000001",
    response_type: "code",
    scope: "snsapi_base",
    state: "state-1",
    redirect_uri: `${window.location.origin}/portal/index.html`,
  });
  expect(url.hash).toBe("#wechat_redirect");
});

test("允许配置授权网关并保留网关自身参数", () => {
  const url = new URL(
    buildWeChatAuthorizeUrl(
      { authorizeUrl: "https://gateway.example.com/authorize?tenant=one", corpId: "ww-corp" },
      "state-2",
    ),
  );
  expect(url.origin).toBe("https://gateway.example.com");
  expect(url.searchParams.get("tenant")).toBe("one");
  expect(url.searchParams.has("agentid")).toBe(false);
});

test.each(["", "javascript:alert(1)", "invalid-url"])("拒绝无效授权地址：%s", (authorizeUrl) => {
  expect(() => buildWeChatAuthorizeUrl({ authorizeUrl, corpId: "ww-corp" }, "state")).toThrow(
    "sso.weChatConfigMissing",
  );
});

test("无 code 时只自动授权一次，并保存原业务路由", () => {
  const replace = mockNavigation();
  expect(startZzjsWeChatSso("/report?id=42#detail")).toBe(true);
  expect(startZzjsWeChatSso("/other")).toBe(false);
  expect(replace).toHaveBeenCalledTimes(1);
  const url = new URL(replace.mock.calls[0][0]);
  expect(url.searchParams.get("state")).toMatch(/^[a-f0-9]{32}$/);
  expect(sessionStorage.getItem("ZZJS_WE_CHAT_SSO_REDIRECT")).toBe("/report?id=42#detail");
  expect(sessionStorage.getItem("ZZJS_WE_CHAT_SSO_STATE")).toBe(url.searchParams.get("state"));
});

test("未登录访问业务页自动进入 SSO，转交 hash code 并保留业务参数", async () => {
  window.history.replaceState({}, "", "/portal/index.html#/report?id=42&code=wx-code&state=s");
  const router = createTestRouter();
  createZzjsWeChatSsoRouterGuard(router);
  await router.push("/report?id=42&code=wx-code&state=s");
  expect(router.currentRoute.value.path).toBe("/sso-login");
  expect(router.currentRoute.value.query.code).toBe("wx-code");
  expect(sessionStorage.getItem("ZZJS_WE_CHAT_SSO_REDIRECT")).toBe("/report?id=42");
});

test("OAuth 回调没有 hash 时转入 SSO，并保留授权前的业务页", async () => {
  window.history.replaceState({}, "", "/portal/index.html?code=wx-code&state=s");
  sessionStorage.setItem("ZZJS_WE_CHAT_SSO_REDIRECT", "/report?id=42#detail");
  const router = createTestRouter();
  createZzjsWeChatSsoRouterGuard(router);
  await router.push("/");
  expect(router.currentRoute.value.path).toBe("/sso-login");
  expect(router.currentRoute.value.query.code).toBe("wx-code");
  expect(router.currentRoute.value.query.state).toBe("s");
  expect(sessionStorage.getItem("ZZJS_WE_CHAT_SSO_REDIRECT")).toBe("/report?id=42#detail");
});

test.each(["/login", "/sso-login", "/sso-logout"])("自动授权不拦截 %s", async (path) => {
  const router = createTestRouter();
  createZzjsWeChatSsoRouterGuard(router);
  await router.push(path);
  expect(router.currentRoute.value.path).toBe(path);
});

test.each(["token", "JWT", "disabled", "browser"])("已有凭据或未启用时不拦截：%s", async (mode) => {
  if (mode === "token") sessionStorage.setItem("token", "existing-token");
  if (mode === "JWT") mockGetJWT.mockReturnValue("existing-jwt");
  if (mode === "disabled") config.isZzjsWeChatSsoEnabled = false;
  if (mode === "browser")
    jest.spyOn(window.navigator, "userAgent", "get").mockReturnValue("Chrome");
  const router = createTestRouter();
  createZzjsWeChatSsoRouterGuard(router);
  await router.push("/report?id=42");
  expect(router.currentRoute.value.fullPath).toBe("/report?id=42");
});

test.each(["https://other.example.com", "//other.example.com", "/\\other.example.com", "/login"])(
  "回跳地址限制在站内业务路由：%s",
  (path) => expect(getWeChatSsoRedirect(path)).toBe("/"),
);

test("请求前清理 search 和 hash 中的 code/state，同时保留其他参数", () => {
  window.history.replaceState(
    {},
    "",
    "/portal/index.html?code=search-code&state=s&keep=1#/sso-login?code=hash-code&state=s&redirect=%2Freport",
  );
  sessionStorage.setItem("ZZJS_WE_CHAT_SSO_STATE", "s");
  expect(consumeZzjsWeChatCode()).toBe("search-code");
  expect(window.location.search).toBe("?keep=1");
  expect(window.location.hash).toBe("#/sso-login?redirect=%2Freport");
  expect(() => consumeZzjsWeChatCode()).toThrow("sso.weChatStateInvalid");
});

test("code 换取 Token 后写入兼容缓存并回到原业务页", async () => {
  window.history.replaceState({}, "", "/portal/index.html?code=wx-code&state=s#/sso-login");
  sessionStorage.setItem("ZZJS_WE_CHAT_SSO_STATE", "s");
  sessionStorage.setItem("ZZJS_WE_CHAT_SSO_REDIRECT", "/report?id=42#detail");
  mockGet.mockImplementation(async () => {
    expect(getSsoCredential("zzjs_we_chat")).toBeNull();
    return { data: { status: 0, token: "system-token", userId: "u1", code: "wx-code" } };
  });
  const { router, wrapper } = await renderLogin();
  expect(mockGet).toHaveBeenCalledWith("it-authcenter/api/custom/sso_login", {
    credential: "wx-code",
    loginType: "zzjs_we_chat",
  });
  expect(setJWT).toHaveBeenCalledWith("system-token");
  expect(sessionStorage.getItem("token")).toBe("system-token");
  expect(localStorage.getItem("token")).toBe("system-token");
  expect(router.currentRoute.value.path).toBe("/report");
  expect(router.currentRoute.value.query).toEqual({
    id: "42",
    token: "system-token",
    loginType: "sso",
  });
  expect(router.currentRoute.value.hash).toBe("#detail");
  expect(sessionStorage.getItem("ZZJS_WE_CHAT_SSO_ATTEMPT")).toBeNull();
  wrapper.unmount();
});

test("游客 Token 忽略原业务回跳并进入欢迎页", async () => {
  window.history.replaceState({}, "", "/portal/index.html?code=wx-code&state=s#/sso-login");
  sessionStorage.setItem("ZZJS_WE_CHAT_SSO_STATE", "s");
  sessionStorage.setItem("ZZJS_WE_CHAT_SSO_REDIRECT", "/report?id=42#detail");
  mockGet.mockResolvedValue({ data: { token: "guest-token", guest: true } });

  const { router, wrapper } = await renderLogin();

  expect(setJWT).toHaveBeenCalledWith("guest-token");
  expect(router.currentRoute.value.path).toBe("/home");
  expect(router.currentRoute.value.query).toEqual({
    token: "guest-token",
    loginType: "sso",
  });
  expect(router.currentRoute.value.hash).toBe("");
  wrapper.unmount();
});

test("兼容外部入口直接传入的 hash code", async () => {
  window.history.replaceState({}, "", "/portal/index.html#/sso-login?code=portal-code");
  mockGet.mockResolvedValue({ body: { token: "system-token" } });
  const { router, wrapper } = await renderLogin("?redirect=%2Freport");
  expect(mockGet).toHaveBeenCalledWith(expect.any(String), {
    credential: "portal-code",
    loginType: "zzjs_we_chat",
  });
  expect(router.currentRoute.value.path).toBe("/report");
  wrapper.unmount();
});

test("state 不匹配时不换票，并显示重新授权及普通登录按钮", async () => {
  window.history.replaceState({}, "", "/portal/index.html?code=wx-code&state=wrong#/sso-login");
  sessionStorage.setItem("ZZJS_WE_CHAT_SSO_STATE", "expected");
  const { wrapper } = await renderLogin();
  expect(mockGet).not.toHaveBeenCalled();
  expect(wrapper.text()).toContain("sso.weChatStateInvalid");
  expect(wrapper.findAll("button")).toHaveLength(2);
  expect(getSsoCredential("zzjs_we_chat")).toBeNull();
  wrapper.unmount();
});

test.each(["request-rejected", "missing-token"])("换票异常停止自动重试：%s", async (failure) => {
  window.history.replaceState({}, "", "/portal/index.html?code=wx-code#/sso-login");
  if (failure === "request-rejected") mockGet.mockRejectedValue(new Error("user locked"));
  else mockGet.mockResolvedValue({ data: {} });
  const { wrapper } = await renderLogin("?redirect=%2Freport");
  expect(mockGet).toHaveBeenCalledTimes(1);
  expect(wrapper.text()).toContain("sso.weChatFailed");
  expect(wrapper.findAll("button")).toHaveLength(2);
  const replace = mockNavigation();
  expect(startZzjsWeChatSso("/report")).toBe(false);
  await wrapper.findAll("button")[0].trigger("click");
  expect(replace).toHaveBeenCalledTimes(1);
  expect(sessionStorage.getItem("ZZJS_WE_CHAT_SSO_REDIRECT")).toBe("/report");
  wrapper.unmount();
});

test("授权回调没有 code 时展示失败，刷新后仍不会循环跳转", async () => {
  sessionStorage.setItem("ZZJS_WE_CHAT_SSO_ATTEMPT", "true");
  const replace = mockNavigation();
  const { wrapper } = await renderLogin();
  expect(replace).not.toHaveBeenCalled();
  expect(mockGet).not.toHaveBeenCalled();
  expect(wrapper.text()).toContain("sso.weChatFailed");
  wrapper.unmount();
});

test("缺少 CorpId 时展示配置错误，仍可进入普通登录", async () => {
  config.zzjsWeChatConfig.corpId = "";
  const { wrapper } = await renderLogin();
  expect(wrapper.text()).toContain("sso.weChatConfigMissing");
  const replace = mockNavigation();
  await wrapper.findAll("button")[1].trigger("click");
  expect(replace).toHaveBeenCalledWith(`${window.location.origin}/portal/index.html#/login`);
  wrapper.unmount();
});

test("普通浏览器继续使用 CAS Ticket 换票及原业务回跳", async () => {
  jest.spyOn(window.navigator, "userAgent", "get").mockReturnValue("Chrome");
  expect(getSsoLoginType()).toBe("zzjs_http");
  expect(shouldRedirectToZzjsHttpCas("/report")).toBe(true);
  window.history.replaceState({}, "", "/portal/index.html#/sso-login?ticket=ST-ticket");
  expect(shouldRedirectToZzjsHttpCas("/sso-login")).toBe(false);
  sessionStorage.setItem("ZZJS_HTTP_SSO_REDIRECT", "/report?id=42");
  mockGet.mockResolvedValue({ data: { token: "cas-token" } });
  const { router, wrapper } = await renderLogin();
  expect(mockGet).toHaveBeenCalledWith(expect.any(String), {
    credential: "ST-ticket",
    loginType: "zzjs_http",
  });
  expect(router.currentRoute.value.path).toBe("/report");
  removeSsoCredential("zzjs_http");
  expect(getSsoCredential("zzjs_http")).toBeNull();
  wrapper.unmount();
});
