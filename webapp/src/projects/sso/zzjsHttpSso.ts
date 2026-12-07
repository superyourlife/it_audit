import { getJWT } from "@szkingdom.koca/template/utils";
import type { Router } from "vue-router";
import { getSsoCredential, getSsoLoginType, removeSsoCredential } from "./ssoLogin";
import { isZzjsHttpSsoEnabled, zzjsHttpCasLoginUrl } from "./ssoConfig";

const SSO_LOGIN_PATH = "/sso-login";
const NORMAL_LOGIN_PATH = "/login";
const DEFAULT_REDIRECT_PATH = "/";
const REDIRECT_STORAGE_KEY = "ZZJS_HTTP_SSO_REDIRECT";
const RECOVERY_STORAGE_KEY = "ZZJS_HTTP_SSO_RECOVERY";

export { isZzjsHttpSsoEnabled };

export function getCurrentHashRoute() {
  const hashRoute = window.location.hash.replace(/^#/, "");
  return normalizeInternalRoute(hashRoute || DEFAULT_REDIRECT_PATH);
}

export function hasCasTicket() {
  return Boolean(getZzjsHttpCasTicket());
}

export function getZzjsHttpCasTicket() {
  return getSsoCredential("zzjs_http");
}

function hasLoginToken() {
  return Boolean(getJWT() || sessionStorage.getItem("token"));
}

function normalizeInternalRoute(route?: string | null) {
  if (!route || !route.startsWith("/") || route.startsWith("//")) {
    return DEFAULT_REDIRECT_PATH;
  }
  return route;
}

function getSsoRedirectRoute(route?: string | null) {
  const normalizedRoute = normalizeInternalRoute(route);
  const path = normalizedRoute.split(/[?#]/, 1)[0] || DEFAULT_REDIRECT_PATH;

  if (path === NORMAL_LOGIN_PATH || path === SSO_LOGIN_PATH) {
    return DEFAULT_REDIRECT_PATH;
  }
  return normalizedRoute;
}

function getCasServiceUrl() {
  return `${window.location.origin}${window.location.pathname}#/sso-login`;
}

export function shouldRedirectToZzjsHttpCas(path: string) {
  if (
    !isZzjsHttpSsoEnabled ||
    getSsoLoginType() !== "zzjs_http" ||
    window.self !== window.top ||
    hasLoginToken()
  ) {
    return false;
  }

  if (path === NORMAL_LOGIN_PATH) {
    return false;
  }

  if (path === SSO_LOGIN_PATH && hasCasTicket()) {
    return false;
  }

  return true;
}

export function redirectToZzjsHttpCas(redirectRoute?: string | null) {
  if (!isZzjsHttpSsoEnabled || getSsoLoginType() !== "zzjs_http") {
    return false;
  }

  const savedRedirectRoute = sessionStorage.getItem(REDIRECT_STORAGE_KEY);
  sessionStorage.setItem(
    REDIRECT_STORAGE_KEY,
    redirectRoute == null && savedRedirectRoute
      ? savedRedirectRoute
      : getSsoRedirectRoute(redirectRoute),
  );

  const casLoginUrl = new URL(zzjsHttpCasLoginUrl);
  casLoginUrl.searchParams.set("service", getCasServiceUrl());
  window.location.href = casLoginUrl.toString();
  return true;
}

export function createZzjsHttpSsoRouterGuard(router: Router) {
  if (!isZzjsHttpSsoEnabled) {
    return;
  }

  router.beforeEach((to) => {
    if (!shouldRedirectToZzjsHttpCas(to.path)) {
      return true;
    }

    return redirectToZzjsHttpCas(to.fullPath) ? false : true;
  });
}

export function removeZzjsHttpCasTicket() {
  removeSsoCredential("zzjs_http");
}

export function consumeZzjsHttpSsoRedirect(fallbackRedirect?: string | null) {
  const redirectRoute = sessionStorage.getItem(REDIRECT_STORAGE_KEY);
  sessionStorage.removeItem(REDIRECT_STORAGE_KEY);
  return getSsoRedirectRoute(redirectRoute || fallbackRedirect);
}

export function restartZzjsHttpSso(redirectRoute?: string | null) {
  if (
    !isZzjsHttpSsoEnabled ||
    getSsoLoginType() !== "zzjs_http" ||
    sessionStorage.getItem(RECOVERY_STORAGE_KEY) === "true"
  ) {
    return false;
  }

  sessionStorage.setItem(RECOVERY_STORAGE_KEY, "true");
  return redirectToZzjsHttpCas(redirectRoute);
}

export function clearZzjsHttpSsoRecovery() {
  sessionStorage.removeItem(RECOVERY_STORAGE_KEY);
}
