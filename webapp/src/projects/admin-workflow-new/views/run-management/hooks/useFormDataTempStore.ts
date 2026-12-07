import { onMounted, getCurrentInstance } from "vue";
import ApiList from "/@/projects/admin-workflow-new/url.config";
/**
 * 缓存key
 */
const FORM_DATA_TEMP_STORE_KEY = "FORM_DATA_TEMP_STORE_KEY";

/**
 * 缓存间隔 2s
 */
const CACHE_INTERVAL = 2 * 1000;

/**
 * 缓存的最大数量
 */
const MAX_CACHE_COUNT = 5;

/**
 * 过期时间（单位 毫秒）；默认 2小时过期
 */
const EXPIRE_TIME = 2 * 60 * 60 * 1000;

export const useFormDataTempStore = ({
  getFormData,
  updateFormData,
  cacheKey,
}: {
  getFormData: () => any;
  updateFormData: (data) => void;
  cacheKey: string;
}) => {
  const { $http, $confirm } = getCurrentInstance()?.proxy!;
  const formDatasCache = ref(null);
  let currentUser: {
    userNo: string;
  } | null = null;

  onMounted(async () => {
    setOriginData(getFormData());
    currentUser = (await $http.post(ApiList.userInfo)).data;
    // 清理过期的缓存
    clearExpiredCache();
    init();
  });

  async function init() {
    const store = getStore();
    // 当前用户和缓存中的用户不一致时，清除缓存
    if (!store?.userNo || currentUser?.userNo !== store?.userNo) {
      clearStore();
      initTimer();
      return;
    }
    // 当前表单的缓存
    const cache = getCacheItem();
    // 没有缓存，初始化定时器
    if (!cache) {
      initTimer();
      return;
    }
    // 有缓存，提示用户是否使用缓存
    $confirm("有未提交的数据，是否恢复？", "提示", {
      type: "warning",
    })
      .then(() => {
        formDatasCache.value = cache;
        updateFormData(cache);
        setOriginData(cache);
      })
      .catch(() => {})
      .finally(() => {
        removeCacheItem();
        initTimer();
      });
  }

  let timer: number = 0;
  let originFormData = "";

  /**
   * 初始化定时器，定时获取表单数据
   */
  function initTimer() {
    if (timer) {
      clearInterval(timer);
    }
    timer = setInterval(async () => {
      const data = await getFormData();
      /**
       * 如果没有originFormData，说明是第一次获取数据，不需要缓存
       */
      if (!originFormData) {
        setOriginData(data);
        return;
      }
      if (originFormData === JSON.stringify(data)) {
        return;
      }

      setOriginData(data);
      setFormDataToCache(data);
    }, CACHE_INTERVAL);
  }

  /**
   * 记录上一次表单的状态，只有表单数据不一致时才会更新缓存，当没有表单数据时，返回空字符串
   * @param data 表单数据
   * @returns
   */
  function setOriginData(data) {
    if (!data) return;
    if (Object.keys(data).length === 0) {
      originFormData = "";
      return;
    }
    originFormData = JSON.stringify(data);
  }

  /**
   * 缓存当前表单数据
   * @param data string 表单数据
   */
  function setFormDataToCache(data) {
    const cache = getStoreCache() || {};
    const tempData = {
      ...cache,
      [cacheKey]: {
        time: +new Date(),
        value: data,
      },
    };
    saveCache(tempData);
  }

  /**
   * 获取缓存数据，包含缓存的store和用户Id
   * @returns Record<string, any> | null 缓存数据
   */
  function getStore() {
    let jsonStr = localStorage.getItem(FORM_DATA_TEMP_STORE_KEY);
    if (!jsonStr) {
      return null;
    }
    try {
      const store = JSON.parse(jsonStr);
      return store;
    } catch (e) {
      clearStore();
      return null;
    }
  }

  /**
   * 获取缓存，返回缓存对象
   * @returns Record<string, any>
   */
  function getStoreCache() {
    const store = getStore();
    return store?.cache;
  }

  /**
   * 获取当前表单的缓存
   * @returns
   */
  function getCacheItem() {
    const cache = getStoreCache();
    const cacheItem = cache?.[cacheKey];
    const now = +new Date();
    // 过期了
    if (!cacheItem?.time || now - cacheItem.time > EXPIRE_TIME) {
      removeCacheItem();
      return null;
    }
    return cacheItem?.value;
  }

  /**
   * 缓存数据
   * @param data 所有缓存cache
   */
  function saveCache(data) {
    const keys = Object.keys(data);
    // 超过存储的最大数量，删除最早的一条
    if (keys.length > MAX_CACHE_COUNT) {
      const oldestKey = keys.reduce((oldest, key) => {
        return data[key].time < data[oldest].time ? key : oldest;
      }, keys[0]);
      delete data[oldestKey];
    }
    localStorage.setItem(
      FORM_DATA_TEMP_STORE_KEY,
      JSON.stringify({
        userNo: currentUser?.userNo,
        cache: data,
      }),
    );
  }

  /**
   * 去除所有表单缓存（比如切换用户登录后）
   */
  function clearStore() {
    localStorage.removeItem(FORM_DATA_TEMP_STORE_KEY);
  }

  /**
   * 移除当前表单的缓存
   */
  const removeCacheItem = () => {
    const cache = getStoreCache();
    if (cache) {
      delete cache[cacheKey];
      saveCache(cache);
    }
  };

  /**
   * 清理过期的缓存
   * @returns void
   */
  function clearExpiredCache() {
    const cache = getStoreCache();
    if (!cache) {
      return;
    }
    const now = +new Date();
    for (const key in cache) {
      if (now - cache[key].time > EXPIRE_TIME) {
        delete cache[key];
      }
    }
    saveCache(cache);
  }

  /**
   * 提交等操作前需要去除缓存
   * @param isClearInterval 是否清除定时器，比如提交需要清除定时器，暂存操作不需要清除定时器
   */
  function beforeSubmit(isClearInterval = false) {
    if (isClearInterval) {
      clearInterval(timer);
    } else {
      // 不清理定时器，需要更新一下originFormData，做好下一次缓存的准备
      getFormData().then((data) => {
        setOriginData(data);
      });
    }
    // 无论什么情况，都需要清除缓存
    removeCacheItem();
  }

  return {
    formDatasCache,
    beforeSubmit,
  };
};
