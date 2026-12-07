import { ref } from "vue";
import { STATUS_ALIAS, STATUS_MSG } from "@szkingdom.koca/template/constants";
import { USER_NO_KEY } from "@szkingdom.koca/template/enums";
import { useGlobSetting, usePagePath } from "@szkingdom.koca/template/hooks";
import { router } from "@szkingdom.koca/template/router";
import { LOCALE } from "@szkingdom.koca/template/settings/localeSetting";
import {
  useAppStoreWithOut,
  useErrorLogStoreWithOut,
  useUserStoreWithOut,
  useLocaleStoreWithOut
} from "@szkingdom.koca/template/store/modules";
import {
  encrypt_ECB,
  removeSessionStorage,
  setLocalStorage,
  setSessionStorage,
  setJWT,
  getJWT,
  removeJWT,
  getTerminalInfo,
} from "@szkingdom.koca/template/utils";
import { createSessionStorage } from "@szkingdom.koca/template/utils/cache";
import { isDevMode } from "@szkingdom.koca/template/utils/env";
import { IKocaOptions, IKocaResponse } from "@szkingdom.koca/template/utils/http/request";
import type { AxiosError, AxiosRequestConfig, AxiosResponse } from "axios";
import { ElMessage } from "element-plus";
import fileDownload from "js-file-download";
import { getRequestErrorMessage } from "./request-error-message";

let messageId: any = null;
const messageText = ref<string[]>([]);
const globSetting = useGlobSetting();
const ss = createSessionStorage();
const VALIDATE_STATUS = Object.keys(STATUS_MSG).map(Number);
// 消息提示构造
function alertMessage(url: string, msgDuration: number, message: string) {
  if (msgDuration === 0) {
    if (!messageId) {
      messageText.value = [{ url, message }];
      messageId = ElMessage({
        showClose: true,
        customClass: "kframe-request-group-message",
        message: () =>
          h("div", { style: { paddingRight: "31px", flex: 1 } }, [
            h(
              "div",
              {
                style: {
                  fontWeight: "bold",
                  fontSize: "16px",
                  lineHeight: 1,
                  marginBottom: "12px",
                },
              },
              "错误提示",
            ),
            messageText.value.map((item, index) =>
              h("div", [
                h("div", { style: { color: "rgba(0,0,0,0.6)" } }, `${index + 1}】${item.url}:`),
                h(
                  "span",
                  {
                    style: {
                      borderBottom: "1px dashed rgba(0,0,0,0.6)",
                      color: "rgba(0,0,0,0.94)",
                      wordBreak: "break-all",
                    },
                  },
                  `${item.message}`,
                ),
              ]),
            ),
          ]),
        type: "error",
        dangerouslyUseHTMLString: true,
        duration: 0,
        onClose() {
          messageId = null;
        },
      });
    }
  } else {
    ElMessage({
      showClose: true,
      duration: msgDuration || 3000,
      message: message,
      type: "error",
    });
  }
}

// 请求体转换方法
function requestFormatter(config: AxiosRequestConfig, option: IKocaOptions) {
    const locale = useLocaleStoreWithOut()?.getLocale || LOCALE.ZH_CN;

  const appStore = useAppStoreWithOut();
  const lang =
   locale === "en" ? "en-US" :locale || LOCALE.ZH_CN;
  config.headers = {
    Accept: "application/json",
    "Content-Type": "application/json;charset=UTF-8",
    "Access-Control-Allow-Origin": "*",
    Lang: lang,
  };
  if (appStore.getAppSettings.JWT_TOKEN_ENABLE) {
    const token = getJWT();
    if (token) {
      const Authorization = "Bearer " + (token || "");
      config.headers["Authorization"] = Authorization;
    }
  } else {
    removeJWT();
    removeSessionStorage("token");
  }
  if (option.headers) {
    config.headers = Object.assign(config.headers, option.headers);
  }
  // 超时设置
  if (option.timeout) {
    config.timeout = option.timeout;
  }
  // Axios的其他配置可以在option.config中设置
  if (option.config) {
    Object.assign(config, option.config);
  }

  // 文件下载
  if (option.downloadFile) {
    config.responseType = "blob";
  }
  // 文件预览
  if ((option as any).previewFile) {
    config.responseType = "blob";
  }

  if (option.responseType) {
    config.responseType = option.responseType;
  }

  if (config.data && config.data.constructor === FormData && config.headers) {
    delete config.headers["Accept"];
    delete config.headers["Content-Type"];
  }
  return config;
}

// 转换结果集的方法。
function responseFormatter(response: AxiosResponse, option: IKocaOptions) {
  const appStore = useAppStoreWithOut();
  let res: IKocaResponse;
  if (appStore.getAppSettings.JWT_TOKEN_ENABLE) {
    const token = response.headers["authorization"];
    if (token) {
      setJWT(token);
      //兼容v2
      setSessionStorage("token", token, false);
      setLocalStorage("token", token, false);
    }
  }

  const { isTransformResponse, isReturnNativeResponse } = option;
  if (isReturnNativeResponse) {
    return response;
  }
  if (!isTransformResponse) {
    return response.data;
  }
  // 文件下载
  if (option.downloadFile) {
    const disposition = response.headers["content-disposition"];
    if (disposition) {
      const matched = disposition.match(/filename=(.*)/i);
      matched && fileDownload(response.data, decodeURIComponent(matched[1].replaceAll(/"/g, "")));
    }
    res = {
      response: response,
      data: response.data,
      msg: response.data?.msg,
      code: response.data?.code,
    };
  } else {
    const { data } = response;
    // 成功的返回数据，对结果集做转换处理。
    if (data) {
      res = {
        response: response,
        code: data.code,
        msg: data.msg,
        detail: data.detail,
      };
      const { body } = data;
      if (body) {
        if (body.constructor === Array) {
          // 后台直接返回数组
          res.total = body.length;
          res.data = body;
        } else if (body.constructor === Object && body.total !== undefined && body.data) {
          // 后台分页
          res.total = body.total;
          res.data = body.data;
        } else {
          // 其他情况
          res.data = body;
        }
      }
    } else {
      res = {} as IKocaResponse;
    }
  }
  return res;
}

// 拦截器 请求前触发
function interceptorsRequest(config: AxiosRequestConfig) {
  const userStore = useUserStoreWithOut();
  const appStore = useAppStoreWithOut();
  // axios的GET请求，不会对[]等特殊字符转码
  if (config.method?.toUpperCase() === "GET" && config.params) {
    let url = config.url;
    url += "?";
    for (const key of Object.keys(config.params)) {
      url += `${key}=${encodeURIComponent(config.params[key])}&`;
    }
    config.url = url?.substring(0, url.length - 1);
    config.params = {};
  }

  if (userStore.getTenantId()) {
    config.headers["tenantId"] = userStore.getTenantId();
  }

  if (appStore.getProjectConfig?.checkHardwareEnable) {
    const terminalInfo = getTerminalInfo();
    if (terminalInfo) {
      config.headers["Hardware-Info"] = encrypt_ECB(terminalInfo, "");
    }
  }
  // if (config.url && config.url.startsWith('/')) {
  //   config.baseURL = '';
  // }
  if (
    config.data &&
    config?.headers &&
    config.headers["Content-Type"] === "application/x-www-form-urlencoded"
  ) {
    config.data = JSON.stringify(config.data);
  }
  return config;
}

// 拦截器，处理请求应答
async function interceptorsResponse(response: AxiosResponse) {
  const userStore = useUserStoreWithOut();
  useAppStoreWithOut();
  const locale = useLocaleStoreWithOut()?.getLocale || LOCALE.ZH_CN;
  const { status, headers } = response;
  let { data } = response;
  const contentTypeKey = Object.keys(headers).find((key) => key.toLowerCase() === "content-type");
  if (contentTypeKey && headers[contentTypeKey].includes("application/json")) {
    // 文件下载，如果返回的是json数据，需要转换格式为JSON:
    if (data instanceof Blob) {
      try {
        data = JSON.parse(await data.text());
      } catch {
        return Promise.reject(response);
      }
    }

    if (status >= 200 && status < 300) {
      if (data && data.code && data.code !== "0") {
        // 后台约定的错误码 不等于0报错。
        return Promise.reject(data);
      }
      return Promise.resolve(response);
    } else if (VALIDATE_STATUS.indexOf(status) !== -1) {
      if (status === STATUS_ALIAS.SESSION_EXPIRATION) {
        const fullPath = router.currentRoute.value.fullPath;
        userStore.logout(!fullPath);
        if (fullPath && !fullPath.startsWith(usePagePath().BASE_LOGIN)) {
          if (data.body && data.body.redirectUri) {
            window.location.href = `${data.body.redirectUri}?redirect=${fullPath}`;
          } else {
            router.push(`${usePagePath().BASE_LOGIN}?redirect=${fullPath}`);
          }
        }
      }
      const msg = STATUS_MSG[status]
        ? STATUS_MSG[status][locale]
        : STATUS_MSG["unknown"][locale];
      return Promise.reject({ status, msg });
    }
  }

  return Promise.resolve(response);
}

function errorFormatter(
  error: AxiosError & Recordable,
  option: IKocaOptions,
  config: AxiosRequestConfig,
) {
  const errorLogStore = useErrorLogStoreWithOut();
  errorLogStore.addAjaxErrorInfo(error);
  let message = "";
  if (error.isAxiosError) {
    if (error.response) {
      message = error.response.status + ": " + error.response.statusText;
    } else if (error.code) {
      message = error.code && error.code + ": " + error.message;
    } else {
      // 断网时没有code
      message = error.message;
    }
  }
  const backendMessage = getRequestErrorMessage(error, config?.url);
  if (backendMessage) {
    message = backendMessage;
  }
  messageText.value.push({ url: config?.url, message });
  // 解决token验证过期,返回登录页面,因为发送多次请求,导致消息多次提示的问题.
  if (error.status && error.status === STATUS_ALIAS.SESSION_EXPIRATION) {
    if (ss.get(USER_NO_KEY)) {
      alertMessage(config.url, option.msgDuration, message);
    }
    ss.remove(USER_NO_KEY);
  } else {
    alertMessage(config.url, option.msgDuration, message);
  }
  throw error;
}

export const adaptorOptions: IKocaOptions = {
  requestFormatter,
  responseFormatter,
  interceptorsRequest,
  interceptorsResponse,
  errorFormatter,
  // 默认等待类型 0-无提示，1-loading提示（ElmentUI-Loading），2-进度条提示（nprogress插件）
  waiting_tip: 2,
  // 那些返回状态当做成功返回 401：会话过期，403：无权限。429: 访问次数过于频繁，请稍候再试
  validateStatus(status: number) {
    return VALIDATE_STATUS.indexOf(status) !== -1 || (status >= 200 && status < 300);
  },
  // 是否返回原生响应头 比如：需要获取响应头时使用该属性
  isReturnNativeResponse: false,
  // 是否需要对返回数据进行处理
  isTransformResponse: true,
  // 是否拼接请求url：开发环境拼接'/api'前缀，防止资源全部代理为代理服务器上的资源；生产环境不拼接
  joinPrefix: isDevMode(),
  urlPrefix: globSetting.urlPrefix,
};

// const requestAdaptorOptions = Object.assign({}, kocaOptions, adaptorOptions);
// export const httpClient = new AxiosClass(requestAdaptorOptions);
