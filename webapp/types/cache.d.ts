import type {
  LockInfo,
  UserInfo,
  PermissionState,
  DemoCacheState,
} from "@szkingdom.koca/template/types/store";
import type { ProjectConfig } from "@szkingdom.koca/template/types/config";
import type { RouteLocationNormalized } from "vue-router";
import {
  ROLES_KEY,
  PROJ_CFG_KEY,
  MULTIPLE_TABS_KEY,
  PERMISSIONS_KEY,
} from "@szkingdom.koca/template/enums";

// 定义字典数据缓存的KEY，用于在缓存内存取数据字典
export const DEMO_CACHE_KEY = "DEMO_CACHE_KEY";

export interface BasicStore {
  [TOKEN_KEY]: string | number | null | undefined;
  [USER_INFO_KEY]: UserInfo;
  [ROLES_KEY]: string[];
  [LOCK_INFO_KEY]: LockInfo;
  [PROJ_CFG_KEY]: ProjectConfig;
  [PERMISSIONS_KEY]: PermissionState;
  [MULTIPLE_TABS_KEY]: RouteLocationNormalized[];
  [DEMO_CACHE_KEY]: DemoCacheState;
}
