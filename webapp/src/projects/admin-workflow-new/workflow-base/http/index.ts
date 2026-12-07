import Axios, {
  type AxiosInstance,
  type AxiosRequestConfig,
} from "axios";
import type {
  PureHttpError,
  PureHttpResponse,
  PureHttpRequestConfig,
} from "./types";
import NProgress from "./progress";
import { getToken, formatToken, getTenantId } from "./utils";
import { STATUS_MSG, STATUS_ALIAS } from "./httpStatus";
import fileDownload from "js-file-download";
import { ElMessage } from "element-plus";
import { handleExpirationWithLoginType } from "../../../workflow-card/initHelper";
import ADAPTOR_MAP from "/@/projects/workflow-adaptor";

export type HttpAdaptor = {
  requestFormatter?: (config: PureHttpRequestConfig, option: any) => PureHttpRequestConfig;
  responseFormatter?: (response: any, option: any) => any;
  config?: AxiosRequestConfig;
};

const VALIDATE_STATUS = Object.keys(STATUS_MSG).map(Number);

const urlPrefix = import.meta.env.DEV ? "/api/" : "";
// const urlPrefix = '/api/';
// 相关配置请参考：www.axios-js.com/zh-cn/docs/#axios-request-config-1
const defaultConfig: AxiosRequestConfig = {
  baseURL: "/",
  // 请求超时时间
  timeout: 10000,
  headers: {
    Accept: "application/json, text/plain, */*",
    // "Content-Type": "application/json",
    "X-Requested-With": "XMLHttpRequest",
  },
  // 数组格式参数序列化（https://github.com/axios/axios/issues/5142）
  // paramsSerializer: {
  //   serialize: stringify as unknown as CustomParamsSerializer
  // }
};

class PureHttp {
  constructor(config: AxiosRequestConfig = {}) {
    this.createAxiosInstance(config);
    this.httpInterceptorsRequest();
    this.httpInterceptorsResponse();
  }

  static async create(): Promise<PureHttp> {
    let httpAdaptor: HttpAdaptor = {};
    if (ADAPTOR_MAP.http) {
      try {
        httpAdaptor = (await ADAPTOR_MAP.http()).default;
        // instance.setAdaptor(res);
      } catch (error) { }
    }
    const instance = new PureHttp(httpAdaptor?.config);
    if (httpAdaptor) {
      instance.setAdaptor(httpAdaptor);
    }
    return instance;
  }

  private createAxiosInstance(config: AxiosRequestConfig) {
    // 创建`Axios`实例对象，合并Adaptor.config和默认配置
    config = Object.assign(defaultConfig, config);
    PureHttp.axiosInstance = Axios.create(config);
  }

  private adaptor: any;

  setAdaptor(adaptor: any) {
    this.adaptor = adaptor;
  }

  /** 保存当前`Axios`实例对象 */
  private static axiosInstance: AxiosInstance;

  /** `token`过期后，暂存待执行的请求 */
  private static requests = [];

  /** 防止重复刷新`token` */
  private static isRefreshing = false;

  /** 初始化配置对象 */
  private static initConfig: PureHttpRequestConfig = {};

  /** 重连原始请求 */
  private static retryOriginalRequest(config: PureHttpRequestConfig) {
    return new Promise((resolve) => {
      PureHttp.requests.push((token: string) => {
        config.headers["Authorization"] = formatToken(token);
        resolve(config);
      });
    });
  }

  /** 请求拦截 */
  private httpInterceptorsRequest(): void {
    PureHttp.axiosInstance.interceptors.request.use(
      async (config: PureHttpRequestConfig): Promise<any> => {
        // 开启进度条动画
        NProgress.start();
        // 优先判断post/get等方法是否传入回调，否则执行初始化设置等回调
        if (typeof config.beforeRequestCallback === "function") {
          config.beforeRequestCallback(config);
          return config;
        }
        if (PureHttp.initConfig.beforeRequestCallback) {
          PureHttp.initConfig.beforeRequestCallback(config);
          return config;
        }

        if (config.method?.toUpperCase() === "GET" && config.params) {
          let url = config.url;
          url += "?";
          for (const key of Object.keys(config.params)) {
            url += `${key}=${encodeURIComponent(config.params[key])}&`;
          }
          config.url = url?.substring(0, url.length - 1);
          config.params = {};
        }
        config.url = urlPrefix + config.url;
        /** 请求白名单，放置一些不需要`token`的接口（通过设置请求白名单，防止`token`过期后再请求造成的死循环问题） */
        const whiteList = ["/refresh-token", "/login"];
        return whiteList.some((url) => config.url.endsWith(url))
          ? config
          : new Promise((resolve) => {
              const token = getToken();
              const tenantId = getTenantId();
              token && (config.headers["Authorization"] = formatToken(token));
              tenantId && (config.headers["TenantId"] = tenantId);
              resolve(config);
            });
      },
      (error) => {
        return Promise.reject(error);
      },
    );
  }

  /** 响应拦截 */
  private httpInterceptorsResponse(): void {
    const instance = PureHttp.axiosInstance;
    PureHttp.axiosInstance.interceptors.response.use(
      (response: PureHttpResponse) => {
        const $config = response.config;

        // 关闭进度条动画
        NProgress.done();
        // 优先判断post/get等方法是否传入回调，否则执行初始化设置等回调
        const { data } = response;
        // 成功的返回数据，对结果集做转换处理。
        let res;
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
          } else {
            if (data && data.code && data.code !== "0") {
              // 后台约定的错误码 不等于0报错。silentError 为 true 时不弹提示且直接 resolve，由调用方处理 code
              if (($config as any).silentError) {
                return res;
              }
              ElMessage.error(data.code + ":" + data.msg);
              return Promise.reject(data);
            }
            res.data = body;
          }
        } else {
          res = {};
        }
        return res;
      },
      async (error: PureHttpError) => {
        const { response } = error;
        const $error = error;
        $error.isCancelRequest = Axios.isCancel($error);
        // 关闭进度条动画
        NProgress.done();
        if (response && VALIDATE_STATUS.indexOf(response.status) !== -1) {
          if (response.status === STATUS_ALIAS.SESSION_EXPIRATION) {
            const handled = await handleExpirationWithLoginType();
            if (handled) {
              return;
            } else {
              window.location.href = "/#/login";
            }
          }
        }
        // 所有的响应异常 区分来源为取消请求/非取消请求
        return Promise.reject($error);
      },
    );
  }

  private requestFormatter(config: PureHttpRequestConfig, option: any = {}): PureHttpRequestConfig {
    Object.assign(config, option.config ?? {});
    // 将 option 中的自定义字段（如 silentError）挂到 config 上，方便响应拦截器读取
    if (option.silentError !== undefined) {
      (config as any).silentError = option.silentError;
    }
    config.headers = config.headers ?? {};
    if (option.downloadFile) {
      config.responseType = "blob";
    }
    if (config.data && config.data.constructor === FormData && config.headers) {
      config.headers["Content-Type"] = "multipart/form-data";
    }
    return config;
  }

  private responseFormatter(response: any, option): any {
    // 处理响应数据
    let res = response?.response;
    if (option?.downloadFile) {
      const disposition = res.headers["content-disposition"];
      if (disposition) {
        const matched = disposition.match(/filename=(.*)/i);
        matched && fileDownload(res.data, decodeURIComponent(matched[1]));
      }
    }
    return {
      ...response,
      response: res,
    };
  }

  /** 通用请求工具函数 */
  public request<T>(config: PureHttpRequestConfig, option?: any): Promise<T> {
    config = this.requestFormatter(config, option);
    if (typeof this.adaptor?.requestFormatter === "function") {
      config = this.adaptor.requestFormatter(config, option);
    }
    // 单独处理自定义请求/响应回调
    return new Promise((resolve, reject) => {
      PureHttp.axiosInstance
        .request(config)
        .then((response: any) => {
          response = this.responseFormatter(response, option);
          if (typeof this.adaptor?.responseFormatter === "function") {
            response = this.adaptor.responseFormatter(response, option);
          }
          resolve(response);
        })
        .catch((error) => {
          reject(error);
        });
    });
  }

  /** 单独抽离的`post`工具函数 */
  public post<T, P>(url: string, data?: any, option?: any): Promise<T> {
    const config = {
      method: "post",
      url,
      data,
    };
    return this.request<T>(config, option);
  }

  /** 单独抽离的`get`工具函数 */
  public get<T, P>(url: string, data?: any, option?: any): Promise<T> {
    const config = {
      method: "get",
      url,
      params: data,
    };
    return this.request<T>(config, option);
  }
}

export const http: PureHttp = await PureHttp.create();
