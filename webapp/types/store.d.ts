import { ErrorTypeEnum, MenuModeEnum, MenuTypeEnum } from 'szkingdom.yf.koca-template-v3/enums';

// Lock screen information
export interface LockInfo {
  // Password required
  pwd?: string | undefined;
  // Is it locked?
  isLock?: boolean;
}

// Error-log information
export interface ErrorLogInfo {
  // Type of error
  type: ErrorTypeEnum;
  // Error file
  file: string;
  // Error name
  name?: string;
  // Error message
  message: string;
  // Error stack
  stack?: string;
  // Error detail
  detail: string;
  // Error url
  url: string;
  // Error time
  time?: string;
}

export interface UserInfo {
  loginType: string;
  loginName: string;
  userNo: string;
  userCode: string;
  userName: string;
  others: object;
  [key: string]: any;
}

export interface BeforeMiniState {
  menuCollapsed?: boolean;
  menuSplit?: boolean;
  menuMode?: MenuModeEnum;
  menuType?: MenuTypeEnum;
}

export interface AppSetting {
  LOGIN_CHECK: boolean;
  JWT_TOKEN_ENABLE: boolean;
  CONTENT_MARK: boolean;
}

export interface RouteState {
  path: string;
  fullPath: string;
  name: string;
  meta: object;
  query: object;
  compName: string;
}

export interface PermissionState {
  lastBuildMenuTime: number;
  backMenuList: Menu[];
}

// cache 使用示例
export interface DemoCacheState {
  data: [];
}

export interface Tags {
  // keep-alive 保活的组件列表
  aliveList: string[];
  // 已打开的tags路由列表
  routes: RouteState[];
  // 已打开的tags路由列表顺序
  orders: string[];
}
