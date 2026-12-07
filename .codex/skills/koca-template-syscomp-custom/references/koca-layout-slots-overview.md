---
name: koca-layout-slots-overview
description: KOCA TEMPLATE 项目中 layoutSlots 配置的基础概念、类型定义和使用方法。
---

## 编写指南

KOCA TEMPLATE 支持通过 `layoutSlots` 配置重载框架内部组件，如登录页、顶栏、多页签等。`layoutSlots` 配置在 `projectSetting` 中，默认值为空对象，使用平台默认组件。

### 1. layoutSlots 类型定义

```ts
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

### 2. 基本使用

`layoutSlots` 默认值为空对象，即使用平台默认组件。当需要重载某个组件时，则给其赋值。

**简单重载示例：**
```ts
// 重载顶栏
layoutSlots: {
  topbar: () => import("/@/custom.vue");
}
```

**复杂配置示例：**
```ts
// 重载顶栏的各个部分
layoutSlots: {
  topbar: {
    index: () => import("/@/custom-index.vue");
    customSpace: () => import("/@/custom-space.vue");
  }
}
```

### 3. 修改 projectSetting 配置

**版本 < 4.3.0：**
直接修改 `src/settings/projectSetting.ts` 文件对应配置项。

**版本 >= 4.3.0：**
文件已内置，需要通过 `bootstrap` 函数传入参数自定义修改：

```ts
// main.ts
import { bootstrap } from "@szkingdom.koca/template/index";
import { AppSettings } from "@szkingdom.koca/template/types/config";
import { merge } from "lodash-es";
import customProjectSetting from "/@/settings/projectSetting";

let settings: AppSettings = {} as AppSettings;
async function start() {
  settings = merge(settings, {
    projectSetting: customProjectSetting,
  });
  await bootstrap({ messages, app, settings }, async () => {
    // ...
  });
}

start();
```

**customProjectSetting 示例：**
```ts
import { HeaderToolEnum, LayoutEnum } from "@szkingdom.koca/template/enums";
import type { ProjectConfig } from "@szkingdom.koca/template/types/config";

const setting: ProjectConfig = {
  themeColor: "#4A83dc",
  layoutSlots: {
    topbar: {
      tools: [
        HeaderToolEnum.FULLSCREEN,
        HeaderToolEnum.LOCALE,
      ],
    },
    logo: () => import("/@/kace-layout/customLogo.vue"),
  },
  menuSetting: {
    type: LayoutEnum.MIX_SIDEBAR_SUB,
  },
};

export default setting;
```

### 4. 支持重载的组件

- **topbar**: 顶栏组件，支持整体重载或部分重载（index、tenantSelect、settingDrawer、customSpace、tools）
- **tagbar**: 多页签组件，支持整体重载或工具图标配置
- **sider**: 侧边栏组件
- **login**: 登录页组件
- **aboutus**: 关于我们视图组件
- **routerLayout**: 路由布局组件（用于自定义整个布局结构）
- **homePage**: 首页组件
- **trigger**: 菜单折叠收起触发器组件
- **logo**: Logo 组件

### 5. 注意事项

- **缓存清理**: 修改了项目配置后，需要手动清空 `sessionStorage` 缓存，刷新重新登录后方可生效
- **组件导入**: 使用动态导入 `() => import("...")` 的方式导入自定义组件
- **默认行为**: `layoutSlots` 默认值为空对象，不配置时使用平台默认组件
- **版本差异**: 不同版本的配置方式可能不同，需要根据版本号选择正确的配置方法
