---
name: koca-hooks-setting
description: KOCA TEMPLATE 项目中 setting 类型 Hooks 的使用方法，用于获取全局配置、菜单配置、页面路径等系统设置信息。
---

## 编写指南

setting 类型的 Hooks 提供系统配置相关的功能，包括全局配置、菜单配置、页面路径等。

### useGlobSetting

获取全局变量 `env` 变量。

**返回值类型：**

```ts
useGlobSetting = (): Readonly<GlobConfig>

export interface GlobConfig {
  // Site title
  title: string; // 站点名
  //  Service interface url prefix
  urlPrefix?: string;
  // Project abbreviation
  shortName: string;
  logo?: string;
  collapsedLogo?: string;
  customConfig?: Recordable;
  moduleUrlPrefix?: Recordable;
}
```

**使用示例：**

```ts
import { useGlobSetting } from '@szkingdom.koca/template/hooks';

const { title, logo, collapsedLogo } = useGlobSetting();
```

**使用场景：**
- 需要获取站点标题、Logo 等全局配置
- 需要获取接口前缀配置
- 需要获取自定义配置项

### useMenuSetting

获取菜单相关配置，如菜单当前的折叠状态，菜单类型，菜单宽度，菜单折叠触发按钮的位置等。

**返回值：**

```ts
export function useMenuSetting() {
  return {
    setMenuSetting,
    toggleCollapsed,
    getMenuFixed,
    getRealWidth,
    getMenuType,
    getMenuMode,
    getShowMenu,
    getCollapsed,
    getMiniWidthNumber,
    getCalcContentWidth,
    getMenuWidth,
    getTrigger,
    getAboutus,
    getSplit,
    getMenuTheme,
    getCanDrag,
    getCollapsedShowTitle,
    getIsHorizontal,
    getIsSidebarType,
    getAccordion,
    getShowTopMenu,
    getShowHeaderTrigger,
    getTopMenuAlign,
    getMenuHidden,
    getIsTopMenu,
    getMenuBgColor,
    getShowSidebar,
    getIsMixMode,
    getIsMixSidebar,
    getCloseMixSidebarOnChange,
    getMixSideTrigger,
    getMixSideFixed,
    mixSideHasChildren,
  };
}
```

**使用示例：**

```ts
import { useMenuSetting } from '@szkingdom.koca/template/hooks';

const { getCollapsedShowTitle, getCollapsed } = useMenuSetting();
```

**使用场景：**
- 需要获取菜单折叠状态
- 需要获取菜单类型和模式
- 需要控制菜单显示和隐藏
- 需要获取菜单宽度和位置信息

### usePagePath

获取页面路径常量。

**返回值：**

```ts
export function usePagePath(){
  const { BASE_HOME, BASE_LOGIN, ABOUTUS_PAGE, ERROR_PAGE } = pagePath;

  return {
    pagePath,
    BASE_HOME, // 首页url
    BASE_LOGIN, // 登录页url
    ABOUTUS_PAGE, // 关于页url
    ERROR_PAGE   // 错误页url
  }
}
```

**使用示例：**

```ts
import { usePagePath } from '@szkingdom.koca/template/hooks';

if (to.path === usePagePath().BASE_LOGIN) {
  // ...
}
```

**使用场景：**
- 需要跳转到系统内置页面（首页、登录页等）
- 需要判断当前路由是否为特定页面
- 需要统一管理页面路径常量

### useRootSetting

获取项目当前的配置。

**返回值：**
- `getApiPrefix`: 获取模块 `api` 前缀

**使用示例：**

```ts
import { useRootSetting } from '@szkingdom.koca/template/hooks';

const { getApiPrefix } = useRootSetting();
const moduleName = getApiPrefix.value.PARAM_URL_PREFIX;
```

**使用场景：**
- 需要获取 API 前缀配置
- 需要根据模块获取不同的接口前缀
- 需要动态配置接口地址

### 注意事项

- `useGlobSetting` 返回的是只读对象，不能直接修改
- `useMenuSetting` 返回的方法需要使用 `unref` 或 `.value` 访问响应式值
- `usePagePath` 返回的是常量，可以直接使用
- `useRootSetting` 的 `getApiPrefix` 是响应式的，需要使用 `.value` 访问
