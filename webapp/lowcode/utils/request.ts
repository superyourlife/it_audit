/**
 * @ Author: Jing Xu
 * @ Create Time: 2023-02-10 11:07:26
 * @ Description:
 */

import axios from "axios";
import { ElNotification } from "element-plus";
import isArray from "lodash/isArray";
import isEmpty from "lodash/isEmpty";

axios.interceptors.response.use((res) => {
  // 请求状态是200 并且后端设置的状态编码也是200
  if (res.status === 200) {
    if (res.data.code === 0) {
      return res.data.body;
    } else if (!!res.headers?.["content-disposition"]) {
      return res;
    } else {
      return Promise.reject({
        response: {
          data: res.data,
          status: res.status,
        },
      });
    }
  } else {
    return res;
  }
});
axios.interceptors.response.use(undefined, (error) => {
  const data = error.response ? error.response.data : error;
  // 通知
  const status = error.response?.status || 431;
  ElNotification({
    type: "error",
    title: "错误",
    message: status === 431 ? "查询条件太多，浏览器扛不住了。。" : data.msg || data.message || "请求处理失败",
    duration: 2000,
  });
  return Promise.reject(error);
});

const request = {
  init: function (conf) {
    for (let i in conf) {
      this[i] = conf[i];
    }
    console.log(this);
  },
  get: function (url, params, timeout = 10000) {
    return new Promise(function (resolve, reject) {
      axios
        .get(url, { params }, { timeout })
        .then(resolve)
        .catch((err) => reject(err));
    });
  },
  post: function (url, params) {
    return new Promise(function (resolve, reject) {
      axios
        .post(url, params)
        .then(resolve)
        .catch((err) => {
          reject(err);
        });
    });
  },
  put: function (url, params) {
    return new Promise(function (resolve, reject) {
      axios
        .put(url, params)
        .then(resolve)
        .catch((err) => reject(err));
    });
  },
  delete(url, params) {
    return new Promise(function (resolve, reject) {
      axios
        .delete(url, { data: params })
        .then(resolve)
        .catch((err) => reject(err));
    });
  },
  //JSON格式
  postJson: function (url, params) {
    return new Promise(function (resolve, reject) {
      axios({
        url: url,
        method: "post",
        headers: { "Content-Type": "application/json" },
        data: params,
      })
        .then(resolve)
        .catch((err) => {
          reject(err);
        });
    });
  },
  //formData格式
  postFormData: function (url, params) {
    return new Promise(function (resolve, reject) {
      axios({
        url: url,
        method: "post",
        headers: {
          "Content-Type": "application/x-www-form-urlencoded",
        },
        data: params,
      })
        .then(resolve)
        .catch((err) => reject(err));
    });
  },
  originAxios: axios,
  createAxios: function () {
    // 返回一个新的数据流
    return axios.create;
  },
  setHeaderCommon: (data) => {
    for (let i in data) {
      axios.defaults.headers.common[i] = data[i];
    }
  },
  customRequest: ({ prefix, url = "", custom, type, params: beforeParams, resKey, defaultValue, transf = [] }) => {
    let postUrl;
    let params = { ...beforeParams };
    if (custom) {
      postUrl = custom;
    } else {
      postUrl = `${(window.CONFIG || {})[prefix] || ""}${url}`;
      //TODO 特殊兼容，比较脏，需要后期和后台约束接口规范
      if (params.id && (type === "post" || type === "postJson")) {
        postUrl = `${postUrl}/${params.id}`;
      }
    }

    transf.forEach((item) => {
      params[item.to] = params[item.from];
      item.del && delete params[item.from];
    });
    return new Promise((resolve, reject) => {
      request[type](postUrl, params)
        .then((res) => {
          if (resKey) {
            let ret = res;
            if (!isArray(resKey)) {
              resKey = [resKey];
            }
            resKey.forEach((item) => {
              ret = ret[item];
            });
            if (defaultValue && isEmpty(ret)) {
              ret = defaultValue;
            }
            console.log(ret);
            resolve(ret);
          } else {
            resolve(res.data);
          }
        })
        .catch((err) => {
          reject(err);
        });
    });
  },
};

export default request;
