/*
 * @Author: penghq penghq@szkingdom.com
 * @Date: 2024-07-03 13:16:20
 * @LastEditors: penghq penghq@szkingdom.com
 * @LastEditTime: 2024-07-04 15:28:34
 * @FilePath: /koca-bpm/web/admin-workflow-new/src/projects/admin-workflow-new/workflow-base/http/utils.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
export const TokenKey = "token";
export const TenantIdKey = "tenantId";

/** 获取`token` */
export function getToken() {
  // 此处与`TokenKey`相同，此写法解决初始化时`Cookies`中不存在`TokenKey`报错
  return localStorage.getItem(TokenKey) ?? sessionStorage.getItem(TokenKey);
}

/**
 * 获取tenantId
 * @param token
 * @returns
 */
export function getTenantId() {
  return localStorage.getItem(TenantIdKey) ?? sessionStorage.getItem(TenantIdKey);
}

/**
 *
 * @param tenantId
 * @returns
 */
export function setTenantId(tenantId: string) {
  localStorage.setItem(TenantIdKey, tenantId);
}

/**
 *
 * @param token
 * @returns
 */
export function setToken(token: string) {
  localStorage.setItem(TokenKey, token);
}

/** 格式化token（jwt格式） */
export const formatToken = (token: string): string => {
  return "Bearer " + token;
};

export function handleSessionExpiration() {}

export function Obj2Base64(data: Record<string, any>) {
  // 编码，因为base64只支持ascii码
  const res: any = {};
  for (const key in data) {
    res[key] = encodeURIComponent(data[key]);
  }
  return btoa(JSON.stringify(res));
}

export function Base642Obj(str: string) {
  try {
    const data = JSON.parse(atob(str));
    for (const key in data) {
      data[key] = decodeURIComponent(data[key]);
    }
    return data;
  } catch (e) {
    throw new Error("参数解析错误");
  }
}
