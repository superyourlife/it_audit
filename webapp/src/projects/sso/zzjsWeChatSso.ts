import { getJWT } from "@szkingdom.koca/template/utils";
import type { Router } from "vue-router";
import { isZzjsWeChatSsoEnabled, zzjsWeChatConfig } from "./ssoConfig";
import {
  getSsoCredential,
  getSsoLoginType,
  getSsoQueryParameter,
  removeSsoCredential,
} from "./ssoLogin";

const LOGIN_PATH = "/sso-login";
const EXCLUDED_PATHS = [LOGIN_PATH, "/sso-logout", "/login"];
const REDIRECT_STORAGE_KEY = "ZZJS_WE_CHAT_SSO_REDIRECT";
const STATE_STORAGE_KEY = "ZZJS_WE_CHAT_SSO_STATE";
const ATTEMPT_STORAGE_KEY = "ZZJS_WE_CHAT_SSO_ATTEMPT";

export { isZzjsWeChatSsoEnabled };

export function getWeChatSsoRedirect(route?: string | null) {
  if (!route?.startsWith("/") || route.startsWith("//")) {
    return "/";
  }
  const target = new URL(route, window.location.origin);
  if (target.origin !== window.location.origin || EXCLUDED_PATHS.includes(target.pathname)) {
    return "/";
  }
  for (const name of ["code", "state", "token", "loginType"]) {
    target.searchParams.delete(name);
  }
  return `${target.pathname}${target.search}${target.hash}`;
}

export function createZzjsWeChatSsoRouterGuard(router: Router) {
  if (!isZzjsWeChatSsoEnabled) {
    return;
  }
  router.beforeEach((to) => {
    if (
      getSsoLoginType() !== "zzjs_we_chat" ||
      window.self !== window.top ||
      EXCLUDED_PATHS.includes(to.path) ||
      to.query.token ||
      getJWT() ||
      sessionStorage.getItem("token")
    ) {
      return true;
    }

    const code = getSsoCredential("zzjs_we_chat");
    const state = getSsoQueryParameter("state");
    const savedRedirect = sessionStorage.getItem(REDIRECT_STORAGE_KEY);
    // OAuth 回调落在入口 pathname，由守卫转入登录页，保留授权前保存的业务地址。
    const redirect = getWeChatSsoRedirect(
      savedRedirect && (code || state) ? savedRedirect : to.fullPath,
    );
    sessionStorage.setItem(REDIRECT_STORAGE_KEY, redirect);
    // 同时兼容入口自带 code 的场景，hash 中的凭据需随路由一起转交。
    return {
      path: LOGIN_PATH,
      query: {
        redirect,
        code: code || undefined,
        state: state || undefined,
      },
      replace: true,
    };
  });
}

export function buildWeChatAuthorizeUrl(
  config: { authorizeUrl: string; corpId: string; agentId: string },
  state: string,
) {
  const corpId = config.corpId.trim();
  const agentId = config.agentId.trim();
  if (!corpId || !agentId) {
    throw new Error("sso.weChatConfigMissing");
  }
  let authorizeUrl: URL;
  try {
    authorizeUrl = new URL(config.authorizeUrl);
  } catch {
    throw new Error("sso.weChatConfigMissing");
  }
  if (!["https:", "http:"].includes(authorizeUrl.protocol)) {
    throw new Error("sso.weChatConfigMissing");
  }
  authorizeUrl.searchParams.set("appid", corpId);
  authorizeUrl.searchParams.set(
    "redirect_uri",
    `${window.location.origin}${window.location.pathname}`,
  );
  authorizeUrl.searchParams.set("response_type", "code");
  authorizeUrl.searchParams.set("scope", "snsapi_base");
  authorizeUrl.searchParams.set("agentid", agentId);
  authorizeUrl.searchParams.set("state", state);
  authorizeUrl.hash = "wechat_redirect";
  return authorizeUrl.toString();
}

export function startZzjsWeChatSso(redirectRoute?: string | null) {
  if (
    !isZzjsWeChatSsoEnabled ||
    getSsoLoginType() !== "zzjs_we_chat" ||
    window.self !== window.top ||
    sessionStorage.getItem(ATTEMPT_STORAGE_KEY)
  ) {
    return false;
  }
  const randomBytes = window.crypto.getRandomValues(new Uint8Array(16));
  const state = Array.from(randomBytes, (value) => value.toString(16).padStart(2, "0")).join("");
  const authorizeUrl = buildWeChatAuthorizeUrl(zzjsWeChatConfig, state);
  const savedRedirect = sessionStorage.getItem(REDIRECT_STORAGE_KEY);
  sessionStorage.setItem(
    REDIRECT_STORAGE_KEY,
    getWeChatSsoRedirect(savedRedirect || redirectRoute),
  );
  sessionStorage.setItem(STATE_STORAGE_KEY, state);
  sessionStorage.setItem(ATTEMPT_STORAGE_KEY, "true");
  window.location.replace(authorizeUrl);
  return true;
}

export function consumeZzjsWeChatCode() {
  const code = getSsoCredential("zzjs_we_chat");
  const state = getSsoQueryParameter("state");
  const expectedState = sessionStorage.getItem(STATE_STORAGE_KEY);
  const attempted = sessionStorage.getItem(ATTEMPT_STORAGE_KEY);
  // 发请求前即清理一次性凭据，避免请求中途刷新重复换票。
  removeSsoCredential("zzjs_we_chat");
  sessionStorage.removeItem(STATE_STORAGE_KEY);
  sessionStorage.setItem(ATTEMPT_STORAGE_KEY, "true");
  if ((expectedState && state !== expectedState) || (!expectedState && attempted)) {
    throw new Error("sso.weChatStateInvalid");
  }
  return code;
}

export function consumeZzjsWeChatSsoRedirect(fallbackRedirect?: string | null) {
  const redirect = sessionStorage.getItem(REDIRECT_STORAGE_KEY);
  clearZzjsWeChatSso();
  return getWeChatSsoRedirect(redirect || fallbackRedirect);
}

export function clearZzjsWeChatSso() {
  for (const key of [REDIRECT_STORAGE_KEY, STATE_STORAGE_KEY, ATTEMPT_STORAGE_KEY]) {
    sessionStorage.removeItem(key);
  }
}
