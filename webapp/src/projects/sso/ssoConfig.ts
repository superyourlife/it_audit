export const isZzjsHttpSsoEnabled =
  import.meta.env.VITE_APP_SYSTEM === "zzjs_http" &&
  import.meta.env.VITE_ZZJS_HTTP_SSO_ENABLE === "true";

// 证网 SSO 包继续按浏览器环境区分 CAS 和企微；企微专用包只开启企微登录。
export const isZzjsWeChatSsoEnabled =
  isZzjsHttpSsoEnabled ||
  (import.meta.env.VITE_APP_SYSTEM === "zzjs_we_chat" &&
    import.meta.env.VITE_ZZJS_WE_CHAT_SSO_ENABLE === "true");

export const zzjsHttpCasLoginUrl =
  import.meta.env.VITE_ZZJS_HTTP_CAS_LOGIN_URL ||
  "http://zneris-aknewsim.csrc.gov.cn/urms/cas/login";

export const zzjsWeChatConfig = {
  authorizeUrl:
    import.meta.env.VITE_ZZJS_WE_CHAT_AUTHORIZE_URL ||
    "https://zx.csits.org.cn/connect/oauth2/authorize",
  corpId: import.meta.env.VITE_ZZJS_WE_CHAT_CORP_ID?.trim() || "",
  agentId: import.meta.env.VITE_ZZJS_WE_CHAT_AGENT_ID?.trim() || "",
};
