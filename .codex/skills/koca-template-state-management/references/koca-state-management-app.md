---
name: koca-state-management-app
description: KOCA TEMPLATE AppStore 的使用方法，包括获取系统配置、顶栏配置、菜单配置等。
---

## 编写指南

AppStore 用于管理系统级别的配置和状态信息。

### 导入和使用

```ts
import { useAppStoreWithOut } from "@szkingdom.koca/template/store";
const appStore = useAppStoreWithOut();
```

### State 类型

```ts
interface AppState {
  darkMode?: ThemeEnum;
  pageLoading: boolean;              // 页面加载状态
  projectConfig: ProjectConfig | null; // 项目配置
  frameUrlList: FrameUrlList;          // API 配置
  apiPrefix: Record<string, string>;   // 各模块的 URL 前缀
  appSettings: AppSetting;              // 应用设置
  apiEncryptEnable: boolean;           // bex 请求加密开关
  activeTopMenuId: number | string;    // 当前激活的一级菜单 id
  mixSider: MixSider;
  tags: Tags;                          // 导航栏状态
  layout: LayoutEnum;
  frontProfiles: FrontConfig;
  appTheme: String;
}
```

### 常用 Getters

**获取全部系统配置：**

```ts
appStore.getProjectConfig
```

**获取顶栏 Header 配置：**

```ts
appStore.getHeaderSetting
```

**获取菜单 Menu 配置：**

```ts
appStore.getMenuSetting
```

**获取多页签配置：**

```ts
appStore.getMultiTabsSetting
```

**获取当前选择的一级菜单 id：**

```ts
appStore.getActiveTopMenuId
```

### 常用 Actions

**设置当前选中的一级菜单：**

```ts
await appStore.setTopMenu('1110000')
```

**方法签名：**

```ts
async setTopMenu(menuId: string | number)
```

### 使用场景

- 获取项目全局配置信息
- 获取 UI 组件配置（顶栏、菜单、多页签等）
- 切换一级菜单
- 获取 API 前缀配置
- 获取应用设置
