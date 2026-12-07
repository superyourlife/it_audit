import { cloneDeep } from "lodash-es";

const CACHE = {};

export async function requestWithCache(cacheId, task) {
  if (cacheId in CACHE) {
    return cloneDeep(CACHE[cacheId]);
  }
  return task().then((res) => {
    CACHE[cacheId] = res;
    return res;
  });
}
