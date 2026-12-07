import { Base642Obj } from "/@/projects/report-base/http/utils";

export function getUrlParam() {
  const { href } = window.location;
  const res = transUrlParam(href);
  return Base642Obj(res.data);
}

export function transUrlParam(url) {
  const index = url.indexOf("?");
  const res: any = {};
  if (index > -1) {
    const queryString = url.slice(url.indexOf("?") + 1);
    const pairs = queryString.split("&");
    pairs.forEach((item) => {
      if (!item) {
        return;
      }
      const kv = item.split("=");
      res[kv[0]] = kv?.[1] || "";
    });
  }
  return res;
}

// 预处理元数据，将签章配置属性复制到sheet上
export function presetMeta(data) {
  const { custom } = data;
  const { sheets } = data;
  for (const key in sheets) {
    const sheet = sheets[key];
    if (custom.signature?.enabled) {
      sheet.custom.signature = custom.signature;
    }
    sheet.rowCount += 1; // 末尾行有遮罩
  }
  return data;
}

export function transParamValue(param) {
  const { type, value } = param;
  if ((type == "ARRAY" || type == "OBJECT") && typeof value == "string") {
    try {
      return JSON.parse(value);
    } catch (e) {}
  }
  return value;
}
