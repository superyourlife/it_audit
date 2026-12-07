/**
 * 不要修改此文件；
 * 如需扩展，请在该文件夹下新建文件，避免升级模块后丢失扩展内容
 */

import { getCurrentInstance } from "vue";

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

  return {
    $http: getCurrentInstance()?.proxy!.$http,
    ...globalContent,
  };
};
