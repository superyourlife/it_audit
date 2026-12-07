import { PROCESS_CARD_LIST } from "../admin-workflow-new/views/run-management/const";
import { setToken, getToken, setTenantId } from "../admin-workflow-new/workflow-base/http/utils";
import { FORM_DATA_KEY } from "../admin-workflow-new/constants/storage";
export const LOGIN_TYPE = {
  MESSAGE: "message",
  QUERY: "query",
};

export const TOPIC_TYPE = {
  // 准备好了
  READY: "READY",
  // 刷新页面
  REFRESH: "REFRESH",
  // 初始化信息
  INIT_INFO: "INIT_INFO",
  // 刷新token
  REFRESH_TOKEN: "REFRESH_TOKEN",
  // 刷新tenantId
  REFRESH_TENANT_ID: "REFRESH_TENANT_ID",
  // 认证过期
  EXPIRATION: "EXPIRATION",
  // 流程提交成功
  PROCESS_SUBMIT_SUCCESS: "PROCESS_SUBMIT_SUCCESS",
  // 外部向表单内提交的信息
  FORM_DATA: "FORM_DATA",
};

export async function getWorkflowCardAuthorization() {
  return new Promise(async (resolve, reject) => {
    // 解析location.href上的参数
    const searchParams = Object.fromEntries(new URL(location.href).searchParams.entries());
    const { token, tenantId } = searchParams as any;
    if (token || tenantId) {
      token && setToken(token);
      tenantId && setTenantId(tenantId);
      setLoginType(LOGIN_TYPE.QUERY);
      setMessageListener();
      // stripAuthParamsFromUrl(true);
      resolve(null);
      return;
    }
    // 如果不需要通过postMessage来认证，直接resolve即可
    if (searchParams.loginType === LOGIN_TYPE.MESSAGE) {
      // 通过PostMessage / onMessage 来认证
      await loginWithMessage();
      setMessageListener();
      resolve(null);
      return;
    }
    resolve(null);
  });
}


export async function processSubmitCb(page: PROCESS_CARD_LIST) {
  postMessage(TOPIC_TYPE.PROCESS_SUBMIT_SUCCESS, {
    page,
  });
}

function loginWithMessage() {
  return new Promise((resolve, reject) => {
    window.addEventListener("message", initInfo);
    postMessage(TOPIC_TYPE.READY);
    function initInfo(event) {
      const { topic, body } = event.data;
      const { token, tenantId } = body ?? {};
      if (topic === TOPIC_TYPE.INIT_INFO) {
        token && setToken(token);
        tenantId && setTenantId(tenantId);
        setLoginType(LOGIN_TYPE.MESSAGE);
      }
      window.removeEventListener("message", initInfo);
      resolve(null);
    }
  });
}

function setMessageListener() {
  window.addEventListener("message", (event) => {
    const { topic, body } = event.data;
    const { token, tenantId, formData } = body ?? {};
    switch (topic) {
      // 刷新页面
      case TOPIC_TYPE.REFRESH:
        window.location.reload();
        break;
      // 刷新token
      case TOPIC_TYPE.REFRESH_TOKEN:
        token && setToken(token);
        break;
      // 刷新tenantId
      case TOPIC_TYPE.REFRESH_TENANT_ID:
        tenantId && setTenantId(tenantId);
        break;
      // 获取表单数据，存储到sessionStorage
      case TOPIC_TYPE.FORM_DATA:
        window[FORM_DATA_KEY] = formData;
        break;
    }
  });
}

export function handleExpirationWithLoginType() {
  return new Promise((resolve) => {
    const loginType = getLoginType();
    if (!loginType) {
      resolve(false);
      return;
    }
    // removeLoginType();
    postMessage(TOPIC_TYPE.EXPIRATION, { token: getToken() });
    resolve(true);
  });
}

function postMessage(topic, body = {}, origin = undefined) {
  window.top?.postMessage({ topic, body }, origin ?? "*");
}

function setLoginType(type) {
  sessionStorage.setItem("loginType", type);
}

function getLoginType() {
  return sessionStorage.getItem("loginType");
}
