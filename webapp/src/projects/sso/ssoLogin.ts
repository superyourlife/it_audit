export type SsoLoginType = "zzjs_http" | "zzjs_we_chat";

export function getSsoLoginType(userAgent = navigator.userAgent): SsoLoginType {
  return /MicroMessenger|wxwork/i.test(userAgent) ? "zzjs_we_chat" : "zzjs_http";
}

function getCredentialName(loginType: SsoLoginType) {
  return loginType === "zzjs_we_chat" ? "code" : "ticket";
}

export function getSsoCredential(loginType: SsoLoginType): string | null {
  return getSsoQueryParameter(getCredentialName(loginType));
}

export function getSsoQueryParameter(name: string): string | null {
  const searchCredential = new URLSearchParams(window.location.search).get(name);
  if (searchCredential) {
    return searchCredential;
  }

  const hash = window.location.hash;
  const queryIndex = hash.indexOf("?");
  return queryIndex >= 0 ? new URLSearchParams(hash.slice(queryIndex + 1)).get(name) : null;
}

export function removeSsoCredential(loginType: SsoLoginType) {
  const names = loginType === "zzjs_we_chat" ? ["code", "state"] : ["ticket"];
  const currentUrl = new URL(window.location.href);
  let changed = false;
  for (const name of names) {
    changed = currentUrl.searchParams.has(name) || changed;
    currentUrl.searchParams.delete(name);
  }

  const queryIndex = currentUrl.hash.indexOf("?");
  if (queryIndex >= 0) {
    const hashPath = currentUrl.hash.slice(0, queryIndex);
    const hashParams = new URLSearchParams(currentUrl.hash.slice(queryIndex + 1));
    if (names.some((name) => hashParams.has(name))) {
      names.forEach((name) => hashParams.delete(name));
      const hashQuery = hashParams.toString();
      currentUrl.hash = hashQuery ? `${hashPath}?${hashQuery}` : hashPath;
      changed = true;
    }
  }

  if (changed) {
    window.history.replaceState(
      window.history.state,
      "",
      `${currentUrl.pathname}${currentUrl.search}${currentUrl.hash}`,
    );
  }
}
