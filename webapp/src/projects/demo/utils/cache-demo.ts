/**
 * 本文件以缓存字典数据为例演示如何使用框架提供的缓存api 缓存业务数据
 */

import { CacheTypeEnum } from "@szkingdom.koca/template/enums";
import { BasicKeys, Persistent } from "@szkingdom.koca/template/utils/cache/persistent";

// 定义缓存数据的位置
const dictCacheType = CacheTypeEnum.LOCAL;

const isLocal = dictCacheType === CacheTypeEnum.LOCAL;

export function getDemoCache<T>(key: BasicKeys) {
  const fn = isLocal ? Persistent.getLocal : Persistent.getSession;
  return fn(key) as T;
}

export function setDemoCache(key: BasicKeys, value) {
  const fn = isLocal ? Persistent.setLocal : Persistent.setSession;
  return fn(key, value, true);
}

export function clearDemoCache(immediate = true) {
  const fn = isLocal ? Persistent.clearLocal : Persistent.clearSession;
  return fn(immediate);
}
