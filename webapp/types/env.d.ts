/// <reference types="vite/client" />

export interface ImportMetaEnv {
  VITE_AI_ASSIST_IFRAME_URL: string;
  VITE_AI_ASSIST_TOP_MARGIN: string;
  VITE_AI_ASSIST_API_KEY: string;
  VITE_AI_ASSIST_THEME: string;
  VITE_APP_SYSTEM?: string;
  VITE_ZZJS_HTTP_SSO_ENABLE?: string;
  VITE_ZZJS_HTTP_CAS_LOGIN_URL?: string;
  VITE_ZZJS_WE_CHAT_SSO_ENABLE?: string;
  VITE_ZZJS_WE_CHAT_AUTHORIZE_URL?: string;
  VITE_ZZJS_WE_CHAT_CORP_ID?: string;
  VITE_ZZJS_WE_CHAT_AGENT_ID?: string;
}
