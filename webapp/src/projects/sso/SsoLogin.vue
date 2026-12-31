<template>
  <main class="sso-login">
    <p role="status">{{ statusText }}</p>
    <button v-if="showWeChatRetry" type="button" @click="retryWeChatLogin">
      {{ t("sso.retryWeChat") }}
    </button>
    <button v-if="showNormalLogin" type="button" @click="goToNormalLogin">
      {{ t("sso.normalLogin") }}
    </button>
  </main>
</template>

<script lang="ts" setup name="SsoLogin">
  import { onMounted, ref } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { useI18n, useRootSetting } from "@szkingdom.koca/template/hooks";
  import { getRequestErrorMessage } from "@/settings/request-error-message";
  import {
    httpClient,
    setJWT,
    setLocalStorage,
    setSessionStorage,
  } from "@szkingdom.koca/template/utils";
  import {
    clearZzjsHttpSsoRecovery,
    consumeZzjsHttpSsoRedirect,
    isZzjsHttpSsoEnabled,
    restartZzjsHttpSso,
  } from "./zzjsHttpSso";
  import { getSsoCredential, getSsoLoginType, removeSsoCredential } from "./ssoLogin";
  import {
    clearZzjsWeChatSso,
    consumeZzjsWeChatCode,
    consumeZzjsWeChatSsoRedirect,
    isZzjsWeChatSsoEnabled,
    startZzjsWeChatSso,
  } from "./zzjsWeChatSso";

  interface SsoTokenResult {
    token?: string;
    guest?: boolean;
    body?: { token?: string; guest?: boolean };
  }

  const route = useRoute();
  const router = useRouter();
  const { t } = useI18n();
  const { getApiPrefix } = useRootSetting();
  const statusText = ref(t("sso.authenticating"));
  const showNormalLogin = ref(false);
  const showWeChatRetry = ref(false);

  function getFallbackRedirect() {
    return typeof route.query.redirect === "string" ? route.query.redirect : "/";
  }

  function goToNormalLogin() {
    removeSsoCredential(getSsoLoginType());
    clearZzjsWeChatSso();
    // 重新加载以重置框架的 isSSO 状态，保证认证过期后也能进入普通登录。
    window.location.replace(`${window.location.origin}${window.location.pathname}#/login`);
  }

  function getResponseToken(response: SsoTokenResult & { data?: SsoTokenResult }) {
    const token =
      response?.body?.token ??
      response?.data?.body?.token ??
      response?.data?.token ??
      response?.token;
    return typeof token === "string" && token.trim() ? token : undefined;
  }

  function isGuestLogin(response: SsoTokenResult & { data?: SsoTokenResult }) {
    return Boolean(
      response?.body?.guest ??
      response?.data?.body?.guest ??
      response?.data?.guest ??
      response?.guest,
    );
  }

  function getBackendErrorMessage(error?: unknown) {
    if (!error || typeof error !== "object") {
      return "";
    }
    return getRequestErrorMessage(error as Record<string, unknown>);
  }

  function showWeChatError(error?: unknown) {
    const key =
      error instanceof Error &&
      ["sso.weChatConfigMissing", "sso.weChatStateInvalid"].includes(error.message)
        ? error.message
        : "sso.weChatFailed";
    statusText.value = getBackendErrorMessage(error) || t(key);
    showNormalLogin.value = true;
    showWeChatRetry.value = true;
  }

  function retryWeChatLogin() {
    const redirect = consumeZzjsWeChatSsoRedirect(getFallbackRedirect());
    removeSsoCredential("zzjs_we_chat");
    statusText.value = t("sso.authenticating");
    showNormalLogin.value = false;
    showWeChatRetry.value = false;
    try {
      if (!startZzjsWeChatSso(redirect)) {
        showWeChatError();
      }
    } catch (error) {
      showWeChatError(error);
    }
  }

  onMounted(async () => {
    const loginType = getSsoLoginType();
    const isWeChat = loginType === "zzjs_we_chat";
    if (!(isWeChat ? isZzjsWeChatSsoEnabled : isZzjsHttpSsoEnabled)) {
      await router.replace("/login");
      return;
    }

    let credential = getSsoCredential(loginType);
    const fallbackRedirect = getFallbackRedirect();

    try {
      if (!credential) {
        if (isWeChat) {
          if (!startZzjsWeChatSso(fallbackRedirect)) {
            showWeChatError();
          }
          return;
        }

        if (!restartZzjsHttpSso(fallbackRedirect)) {
          statusText.value = t("sso.casTicketMissing");
          showNormalLogin.value = true;
        }
        return;
      }

      if (isWeChat) {
        credential = consumeZzjsWeChatCode();
      }

      const response = await httpClient.get<SsoTokenResult>(
        `${getApiPrefix.value.AUTHCENTER_URL_PREFIX}api/custom/sso_login`,
        {
          credential,
          loginType,
        },
      );
      const token = getResponseToken(response);

      if (!token) {
        throw new Error("SSO token missing");
      }

      const guestLogin = isGuestLogin(response);

      setJWT(token);
      setSessionStorage("token", token, false);
      setLocalStorage("token", token, false);
      removeSsoCredential(loginType);
      clearZzjsHttpSsoRecovery();

      const requestedRedirect = isWeChat
        ? consumeZzjsWeChatSsoRedirect(fallbackRedirect)
        : consumeZzjsHttpSsoRedirect(fallbackRedirect);
      const redirect = guestLogin ? "/home" : requestedRedirect;
      const target = router.resolve(redirect);
      await router.replace({
        path: target.path,
        query: {
          ...target.query,
          token,
          loginType: "sso",
        },
        hash: target.hash,
      });
    } catch (error) {
      removeSsoCredential(loginType);
      if (isWeChat) {
        showWeChatError(error);
        return;
      }

      if (!restartZzjsHttpSso(fallbackRedirect)) {
        statusText.value = t("sso.casFailed");
        showNormalLogin.value = true;
      }
    }
  });
</script>

<style scoped>
  .sso-login {
    display: flex;
    min-height: 100vh;
    align-items: center;
    justify-content: center;
    flex-direction: column;
    gap: 16px;
    color: #303133;
  }

  button {
    padding: 8px 18px;
    border: 1px solid #409eff;
    border-radius: 4px;
    background: #409eff;
    color: #fff;
    cursor: pointer;
  }
</style>
