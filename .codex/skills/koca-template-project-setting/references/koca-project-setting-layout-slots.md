---
name: koca-project-setting-layout-slots
description: KOCA TEMPLATE 通过 layoutSlots 重载框架组件配置
---

## 重载框架组件

平台支持开发者用户重载框架内部组件，如登录页、顶栏等。

### 类型定义

```typescript
export interface ToolItem {
  component: Component;
  class: string;
  props: object;
}

layoutSlots?: {
  /**
   * @description 自定义顶栏视图
   */
  topbar?:
    | Component
    | {
        index?: Component;
        tenantSelect?: Component;
        settingDrawer?: Component;
        customSpace?: Component;
        tools: (string | ToolItem)[];
      };
  // 自定义多页签视图
  tagbar?:
    | Component
    | {
        tools: (string | ToolItem)[];
      };
  sider?: Component;
  // 自定义登录页视图
  login?: Component;
  // 关于我们视图
  aboutus?: Component;
  // 自定义框架视图
  routerLayout?: Component;
  // 首页
  homePage?: Component;
  // 菜单折叠收起触发器
  trigger?: Component;
  logo?: Component;
};
```

### 基本使用

`layoutSlots` 默认值为空对象，即使用平台默认组件，当需要重载某个组件时，则给其赋值。

```typescript
// 重载顶栏
layoutSlots: {
  topbar: () => import("/@/custom.vue");
}
```

### 自定义 Logo（V4.3.0）

使用 `layoutSlots: { logo: Component }` 可自定义顶栏右侧图标：

```typescript
layoutSlots: {
  logo: () => import("/@/kace-layout/logo.vue"),
}
```

### 自定义顶栏右侧工具图标（V4.3.0）

使用 `layoutSlots: { topbar: {tools: (string | ToolItem)}}` 可自定义顶栏右侧图标。

**默认配置：**

```typescript
import { HeaderToolEnum, TagbarToolEnum } from "@szkingdom.koca/template/enums";

layoutSlots: {
  topbar: {
    tools: [
      HeaderToolEnum.SEARCH, // 菜单搜索
      HeaderToolEnum.FULLSCREEN, // 全屏
      HeaderToolEnum.LOCALE, // 中英文切换
      HeaderToolEnum.MESSAGE, // 消息通知（默认关闭）
      HeaderToolEnum.ABOUT, // 关于
    ],
  },
}
```

可通过减少或增加该配置实现在右侧工具栏新增内容。

**自定义菜单搜索功能：**

```typescript
import { HeaderToolEnum } from "@szkingdom.koca/template/enums";

layoutSlots: {
  topbar: {
    tools: [
      { component: () => import("/@/kace-layout/search.vue") },
      HeaderToolEnum.FULLSCREEN,
      HeaderToolEnum.LOCALE,
    ],
  },
}
```

通过调整数据项顺序可调整展示项顺序。

### 使用场景

- **重载登录页**: 通过 `login` 配置自定义登录页组件
- **重载顶栏**: 通过 `topbar` 配置自定义顶栏组件或工具图标
- **重载多页签**: 通过 `tagbar` 配置自定义多页签组件
- **自定义 Logo**: 通过 `logo` 配置自定义 Logo 组件
