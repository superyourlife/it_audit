/*
 * @Descripttion:
 * @Author: 徐雨 <xuyu@szkingdom.com>
 * @Date: 2025-06-17 09:57:36
 * @LastEditors: 徐雨 <xuyu@szkingdom.com>
 * @LastEditTime: 2025-06-17 09:58:55
 */
import { createStorage as create } from "../store/modules/storageCache";

const enableStorageEncryption = !import.meta.env.DEV;
export const DEFAULT_CACHE_TIME = 60 * 60 * 24 * 7;

const createOptions = (storage, options = {}) => {
  return {
    // No encryption in debug mode
    hasEncrypt: enableStorageEncryption,
    storage,
    prefixKey: "",
    ...options,
  };
};

export const createStorage = (storage = sessionStorage, options = {}) => {
  return create(createOptions(storage, options));
};
export const createLocalStorage = (options = {}) => {
  return createStorage(localStorage, { ...options, timeout: DEFAULT_CACHE_TIME });
};

export function getJWT() {
  const fn = createLocalStorage();
  return fn.get("JWT_TOKEN__");
}
