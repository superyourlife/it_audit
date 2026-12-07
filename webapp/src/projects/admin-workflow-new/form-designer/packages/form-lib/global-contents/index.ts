/**
 * 不要修改此文件，否则会导致全局变量丢失
 */
import { nextTick, getCurrentInstance } from "vue";

export const useGlobalContent = () => {
  const modules: any = import.meta.glob("./*.ts", { eager: true });

  let globalContent: any = {};

  for (const path in modules) {
    if (typeof modules[path].default !== "function") {
      globalContent = {
        ...globalContent,
        ...(modules[path].default || {}),
      };
    } else {
      globalContent = {
        ...globalContent,
        ...(modules[path].default() || {}),
      };
    }
  }
  // const api = useAPI();
  return {
    nextTick,
    // api,
    httpClient: getCurrentInstance()?.proxy!.$http,
    $http: getCurrentInstance()?.proxy!.$http,
    ...globalContent,
  };
};
